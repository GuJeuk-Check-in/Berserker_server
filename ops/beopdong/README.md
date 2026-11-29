# 법동 운영 배포

법동 API는 구즉 운영 EC2의 Compose 프로젝트 `gujeuk-aws-prod`에서 실행합니다. 법동 워크플로는 서버의 기존 `docker-compose.yml`에 법동 설정을 합쳐 `beopdong-mysql`과 `beopdong-app`을 기동합니다.

| 구성 요소 | 운영 설정 |
|---|---|
| 서버 디렉터리 | `/home/ubuntu/gujeuk-aws/prod` |
| 법동 앱 | `beopdong-app-prod`, EC2 포트 `8083` → 컨테이너 포트 `8080` |
| 법동 MySQL | `beopdong-mysql-prod`, 데이터베이스 `beopdong_prod`, 볼륨 `beopdong-prod-mysql-data` |
| 공유 Redis | `gujeuk-redis-prod`, 법동은 DB 1, 구즉은 DB 0 |
| 프록시 | `aws-beopdong-api.oijwef098234.com` → `host.docker.internal:8083` |

## 첫 배포 준비

1. 서버 디렉터리에 기존 구즉 운영 Compose 파일과 `.env`가 있고 운영 Redis가 실행 중인지 확인합니다.
2. 같은 디렉터리에 [운영 환경 예시](prod.env.example)를 참고해 `.env.beopdong`을 작성하고 `chmod 600 .env.beopdong`을 적용합니다. 법동 DB 계정과 root에 서로 다른 비밀번호를 사용하고, 법동 JWT 키는 UTF-8 기준 64바이트 이상의 무작위 값으로 생성합니다. 학교 검색용 `NEIS_API_KEY`도 입력합니다. 배포할 `BEOPDONG_APP_IMAGE`는 워크플로가 지정합니다.
3. 첫 기동에 필요한 가용 메모리 1,536 MiB와 디스크 여유 공간 2 GiB를 확인합니다. GitHub Actions에는 EC2 접속용 `EC2_HOST`, `EC2_USER`, `EC2_SSH_KEY`가 필요합니다.

## 배포 흐름

법동 앱은 저장소 루트에서 `./gradlew -p apps/beopdong-api clean build`로 빌드합니다. 배포 대상 변경이 `main`에 반영되면 GitHub Actions가 커밋 SHA를 붙인 `prod-<SHA>` 이미지를 GHCR에 게시합니다.

배포 작업은 [법동 Compose 설정](docker-compose.aws.yml)과 [운영 Caddyfile](../aws/Caddyfile)을 EC2에 전송합니다. 실행 중인 Caddy에 설정을 검증·적용하고, 기존 Compose 프로젝트에 법동 MySQL과 앱을 기동합니다. 법동 DB 테이블은 앱 시작 시 Flyway가 관리합니다. [법동 DB 마이그레이션](MIGRATION.md)

배포 성공 조건에는 법동 DB 계정의 연결, Spring Boot 기동, EC2에서 `GET /purpose`의 HTTP 200 응답, 앱에서 Redis PING 성공이 포함됩니다. 첫 운영 시에는 외부 도메인을 통해 초기 방문 목적과 기관 로그인을 확인합니다. 별도 웹 도메인에서 API를 호출한다면 법동 앱의 CORS 허용 목록에 프론트의 실제 주소가 필요합니다.
