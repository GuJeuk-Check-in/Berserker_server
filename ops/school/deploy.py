#!/usr/bin/python3
"""Install as /usr/local/sbin/burserker-deploy, owned and writable only by root."""
import base64
import fcntl
import json
import os
import re
import shutil
import signal
import subprocess
import sys
import syslog
import tempfile
import termios
import time
from dataclasses import dataclass
from pathlib import Path
from urllib.error import URLError
from urllib.request import Request, urlopen

ROOT = Path("/srv/burserker/stag")
REPO = "GuJeuk-Check-in/Berserker_server"
PROJECT = "burserker-stag"
SHA = r"[a-f0-9]{40}"


@dataclass(frozen=True)
class App:
    service: str
    package: str
    image_key: str
    env_file: str
    compose_file: str
    port: int
    endpoint: str


APPS = {
    "gujeuk": App("app", "gujeuk-check-in-server", "APP_IMAGE", ".env",
                  "docker-compose.yml", 8081, "/common/health/ready"),
    "beopdong": App("beopdong-app", "beopdong-api", "BEOPDONG_APP_IMAGE", ".env.beopdong",
                    "docker-compose.beopdong.yml", 8082, "/purpose"),
}
COMPOSE = ["docker", "compose", "--project-name", PROJECT,
           "--env-file", ".env", "--env-file", ".env.beopdong",
           "-f", "docker-compose.yml", "-f", "docker-compose.beopdong.yml"]
PENDING = ROOT / ".pending-deploy"


def run(*args, input_bytes=None, timeout=240):
    return subprocess.run(args, input=input_bytes, check=True, cwd=ROOT, timeout=timeout,
                          stdout=subprocess.PIPE, stderr=subprocess.PIPE).stdout


def read_request():
    if len(sys.argv) != 1 or not sys.stdin.isatty():
        raise ValueError("expected deployment terminal")
    attrs = termios.tcgetattr(0)
    attrs[3] &= ~(termios.ECHO | termios.ECHONL)
    termios.tcsetattr(0, termios.TCSANOW, attrs)
    print("SCHOOL_DEPLOY_READY", flush=True)
    signal.alarm(30)
    raw = sys.stdin.buffer.readline(4096)
    signal.alarm(0)
    if not raw.endswith(b"\n"):
        raise ValueError("incomplete deployment request")
    req = json.loads(raw)
    if (set(req) != {"service", "sha", "actor", "token"} or req["service"] not in APPS
            or not re.fullmatch(SHA, req["sha"])
            or not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9_.\[\]-]{0,99}", req["actor"])
            or not req["token"] or any(c.isspace() for c in req["token"])):
        raise ValueError("invalid deployment request")
    return req


def github(path, token):
    req = Request(f"https://api.github.com/repos/{REPO}/{path}",
                  headers={"Authorization": f"Bearer {token}", "User-Agent": "burserker-staging"})
    with urlopen(req, timeout=15) as res:
        return json.load(res)


def atomic_write(path, data):
    with tempfile.NamedTemporaryFile(dir=ROOT, delete=False) as tmp:
        try:
            tmp.write(data)
            tmp.flush()
            os.fsync(tmp.fileno())
            os.replace(tmp.name, path)
        finally:
            Path(tmp.name).unlink(missing_ok=True)


def start(app):
    run(*COMPOSE, "config", "--quiet")
    run(*COMPOSE, "up", "-d", "--no-deps", "--no-build", "--pull", "never", app.service)
    container = run(*COMPOSE, "ps", "-q", app.service).decode().strip()
    expected = json.loads(run(*COMPOSE, "config", "--format", "json"))["services"][app.service]["image"]
    running = run("docker", "inspect", "-f", "{{.Config.Image}} {{.State.Running}}", container)
    if running.decode().strip() != f"{expected} true":
        raise RuntimeError("running image does not match the requested release")
    for _ in range(60):
        try:
            with urlopen(f"http://127.0.0.1:{app.port}{app.endpoint}", timeout=3) as response:
                if response.status == 200:
                    break
        except (URLError, TimeoutError, ConnectionError):
            pass
        time.sleep(2)
    else:
        raise RuntimeError("API readiness failed")
    db_service = "mysql" if app.service == "app" else "beopdong-mysql"
    db_id = run(*COMPOSE, "ps", "-q", db_service).decode().strip()
    if run("docker", "inspect", "-f", "{{.State.Health.Status}}", db_id).strip() != b"healthy":
        raise RuntimeError("database health check failed")
    # Check the path from the application to Redis, including DNS on the Compose network.
    run(*COMPOSE, "exec", "-T", app.service, "timeout", "5", "bash", "-ec",
        'exec 3<>/dev/tcp/${REDIS_HOST}/${REDIS_PORT}; '
        'printf "PING\\r\\n" >&3; IFS= read -r reply <&3; [[ "$reply" == +PONG* ]]')


def recover():
    if not PENDING.exists():
        return
    app = APPS[(PENDING / "service").read_text()]
    for filename in (app.env_file, app.compose_file):
        atomic_write(ROOT / filename, (PENDING / filename).read_bytes())
    start(app)
    shutil.rmtree(PENDING)


def deploy(req):
    org, sha, token = req["service"], req["sha"], req["token"]
    app = APPS[org]
    prefix = f"ghcr.io/gujeuk-check-in/{app.package}:stag-"
    if github(f"compare/{sha}...develop?per_page=1", token)["status"] not in ("identical", "ahead"):
        raise ValueError("commit outside develop")
    config = json.loads(run(*COMPOSE, "config", "--format", "json"))
    current = config["services"][app.service]["image"]
    if not re.fullmatch(re.escape(prefix) + SHA, current):
        raise ValueError("unexpected current image pin")
    previous_sha = current[len(prefix):]
    if previous_sha != sha:
        status = github(f"compare/{previous_sha}...{sha}?per_page=1", token)["status"]
        if status != "ahead":
            raise ValueError("out-of-order staging deployment")
    content = github(f"contents/ops/{org}/docker-compose.aws.yml?ref={sha}", token)
    new_compose = base64.b64decode(content["content"])
    image = prefix + sha
    env_path = ROOT / app.env_file
    new_env, changed = re.subn(rf"(?m)^{app.image_key}=.*$", f"{app.image_key}={image}",
                               env_path.read_text())
    if changed != 1:
        raise ValueError("missing or duplicate image pin")

    with tempfile.TemporaryDirectory(dir=ROOT) as auth:
        os.environ["DOCKER_CONFIG"] = auth
        try:
            run("docker", "login", "ghcr.io", "--username", req["actor"], "--password-stdin",
                input_bytes=token.encode())
            run("docker", "pull", image)
        finally:
            os.environ.pop("DOCKER_CONFIG", None)

    work = Path(tempfile.mkdtemp(dir=ROOT))
    try:
        for filename in (app.env_file, app.compose_file):
            shutil.copyfile(ROOT / filename, work / filename)
        (work / "service").write_text(org)
        work.rename(PENDING)
    finally:
        if work.exists():
            shutil.rmtree(work)
    try:
        atomic_write(ROOT / app.compose_file, new_compose)
        atomic_write(env_path, new_env.encode())
        updated = json.loads(run(*COMPOSE, "config", "--format", "json"))
        if (updated["name"] != PROJECT or updated["volumes"] != config["volumes"]
                or updated["services"][app.service]["image"] != image
                or updated["services"][app.service]["ports"] != config["services"][app.service]["ports"]):
            raise ValueError("unexpected stage project, image, volumes or ports")
        start(app)
    except Exception:
        recover()
        raise
    shutil.rmtree(PENDING)


if __name__ == "__main__":
    try:
        os.umask(0o077)
        # Parent login shell and client cannot override the Docker endpoint, Compose or PATH.
        os.environ.clear()
        os.environ.update(PATH="/usr/sbin:/usr/bin:/sbin:/bin", HOME="/root")
        req = read_request()
        with (ROOT / ".deploy.lock").open("a") as lock:
            fcntl.flock(lock, fcntl.LOCK_EX)
            recover()
            deploy(req)
    except Exception as exc:
        # Report a safe class only. API responses, command lines and stderr may contain credentials.
        syslog.syslog(syslog.LOG_ERR, f"burserker school deployment failed: {type(exc).__name__}")
        print("SCHOOL_DEPLOY_FAILED", flush=True)
        sys.exit(1)
    print("SCHOOL_DEPLOY_OK", flush=True)
