# 법동 API

법동의 체크인, 방명록, 회원, 방문 목적, 시설 이용 현황을 제공하는 Spring Boot 애플리케이션입니다. Java 17을 사용합니다.

## 빌드

저장소 루트에서 법동 프로젝트를 지정해 실행합니다.

```bash
./gradlew -p apps/beopdong-api clean build
docker build -t beopdong-api:local apps/beopdong-api
```

실행 JAR는 `apps/beopdong-api/build/libs/beopdong-api.jar`에 생성됩니다.

## 로컬 실행

`.env.local.example`을 참고해 로컬 MySQL 접속 정보, 64바이트 이상의 JWT 키, 나이스 API 키를 실행 환경에 설정합니다. 예시 설정은 MySQL의 `BeopDong` 스키마, Redis DB 1, HTTP 포트 8082를 사용합니다. 앱 기동 시 Flyway가 법동 스키마의 미적용 마이그레이션을 실행합니다.

```bash
./gradlew -p apps/beopdong-api bootRun
```

실제 로컬 연결 테스트는 `BEOPDONG_LOCAL_DB_TEST=true` 또는 `BEOPDONG_LOCAL_REDIS_TEST=true`를 설정했을 때 실행합니다. 운영 배포 설정은 [법동 배포 안내](../../ops/beopdong/README.md)에 있습니다.
