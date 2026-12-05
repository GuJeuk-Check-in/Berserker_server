"""Submit one Actions deployment to the interactive school SSH receiver."""

import base64
import json
import logging
import os
import sys
import time

import paramiko


HOST = "xquare.xyz"
PORT = 22022
HOST_KEY = "AAAAC3NzaC1lZDI1NTE5AAAAIEW1kFmT/xi4QpOATBhNfVdO8OsVGABDNED0TKVtHRbP"


def wait_for(channel, markers, seconds):
    deadline = time.monotonic() + seconds
    pending = b""
    while time.monotonic() < deadline:
        channel.settimeout(max(0.1, deadline - time.monotonic()))
        chunk = channel.recv(4096)
        if not chunk:
            raise EOFError
        lines = (pending + chunk).split(b"\n")
        pending = lines.pop()
        for line in lines:
            marker = line.rstrip(b"\r")
            if marker in markers:
                return marker
        if len(pending) > 65536:
            raise ValueError
    raise TimeoutError


def deploy():
    for key in ("SCHOOL_SSH_USER", "SCHOOL_SSH_PASSWORD"):
        if not os.environ.get(key):
            sys.exit(f"{key} is missing from school-staging.")
    with paramiko.SSHClient() as client:
        # SSHClient checks its host key table before attempting authentication.
        key = paramiko.Ed25519Key(data=base64.b64decode(HOST_KEY))
        client.get_host_keys().add(f"[{HOST}]:{PORT}", key.get_name(), key)
        client.connect(
            HOST, port=PORT, username=os.environ["SCHOOL_SSH_USER"],
            password=os.environ["SCHOOL_SSH_PASSWORD"], allow_agent=False,
            look_for_keys=False, timeout=20, banner_timeout=20, auth_timeout=30,
        )
        with client.invoke_shell(term="dumb") as channel:
            channel.sendall(b"exec /usr/local/sbin/burserker-deploy\n")
            wait_for(channel, {b"SCHOOL_DEPLOY_READY"}, 45)
            payload = {
                "service": os.environ["SERVICE"],
                "sha": os.environ["GITHUB_SHA"],
                "actor": os.environ["GITHUB_ACTOR"],
                "token": os.environ["GHCR_TOKEN"],
            }
            channel.sendall((json.dumps(payload) + "\n").encode())
            result = wait_for(channel, {b"SCHOOL_DEPLOY_OK", b"SCHOOL_DEPLOY_FAILED"}, 900)
            if result != b"SCHOOL_DEPLOY_OK":
                sys.exit("School receiver reported deployment failure.")


if __name__ == "__main__":
    # Keep SSH banners, challenges and echoed input out of Actions logs.
    logging.disable(logging.CRITICAL)
    try:
        deploy()
    except Exception as error:
        sys.exit(f"School SSH deployment failed ({type(error).__name__}).")
