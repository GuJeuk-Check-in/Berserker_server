# 구즉·법동 프로젝트 현황

## 구즉·법동 CORS 설정 (#223)

각 앱은 쉼표로 구분한 프런트 Origin 목록을 읽습니다. 구즉은 `.env`의 `GUJEUK_CORS_ALLOWED_ORIGINS`, 법동은 `.env.beopdong`의 `BEOPDONG_CORS_ALLOWED_ORIGINS`를 사용합니다. 서버별 파일 위치는 3절을 따릅니다. 실제 Origin은 각 환경의 비공개 파일에 보관하고 앱 컨테이너를 재생성해 반영합니다.

> 최종 갱신 2026-12-01. 아래 날짜가 있는 장애·검증 기록은 당시 환경 기준입니다. 구즉과 법동 모두 학교 자동 배포와 외부 HTTPS 응답을 확인했습니다.

## 1. 먼저 확인할 사항

- 2026-11-26 센터 퇴실: V7__add_log_check_out.sql로 log.checked_out_at을 추가한다. 관리자 조기 퇴실 시 패드 목록에서 제외하며 관리자 목록에는 보존한다. 관리자 목록의 checkedOut은 수동 퇴실 여부를 반환한다. 관리자 퇴실은 해당 방문의 시설 이용 중 거절한다. 퇴실한 방문으로 패드 상세 조회·선택 수정·시설 신청은 거절한다. 3시간 잔여시간 계산은 기존 서버 처리를 유지하고, 3시간 경과 시 패드 숨김은 기존 프런트에서 처리한다. 서버는 시간 경과에 따른 목록 제외·신청 차단을 추가하지 않는다. 실제 DB 적용은 하지 않았다.

- 2026-11-20 V6__support_adult_check_in.sql을 추가했다. userId 없는 성인 직접 방문을 위해 log.age·gender에 NULL을 허용한다. 미성년자 회원 정보와 관리자 수기 입력의 필수 검사는 유지한다. 격리 MySQL 8.0에서 V4→V6 적용·기존 정보 보존·개인정보 없는 성인 저장·Hibernate 스키마 검증을 통과했으며 실제 서비스 DB에는 적용하지 않았다.

- 2026-11-19 V5__support_manual_logs.sql을 추가했다. log의 회원 연결·이름·연락처에 NULL을 허용하고 visit_purpose·note·deleted를 추가한다. 방명록 삭제는 원본 및 시설 이용 기록을 보존하는 표시 방식이며, 방명록 조회와 향후 방명록 Excel 집계에서는 deleted=true를 제외한다. 격리된 MySQL 8.0에서 V4→V5 적용·기존 데이터 및 시설 연결 보존·Hibernate 스키마 검증을 통과했으며 실제 서비스 DB에는 아직 적용하지 않았다.

- 2026-11-18 법동은 신청 시 PurposeUsage와 참가 방문 목록만 저장하고, 정상·팀 조기 종료 시 SUCCESS PurposeLog 한 건을 생성하도록 변경했다. PENDING 신청서 사전 저장과 조회 시 완료 추론은 제거했다.
- 기존 EndPurposeUsageService의 completeExpiredUsages를 fixedDelay 1000ms로 실행한다. 정상 이력에는 원래 예정 종료 시각을, 조기 종료에는 요청 처리 시각을 기록한다. 자동 처리 전까지 완료 이력 기반 집계에는 짧은 지연이 있을 수 있다.
- 별도 Member Entity는 삭제하고 PurposeUsage.logs가 기존 연결 테이블을 사용한다. 단일 기기 운영 범위에 맞춰 사용자 요청으로 추가했던 합류·종료 조회의 DB 잠금은 제거했다. 별도 동시성 대응은 구현 범위에서 제외했다. 관리자의 완료 이력 수정은 원본에 반영하지 않는다.
- V4__complete_usage_on_end.sql을 작성했다. joined_at 필수 조건을 해제하고 기존 완료 이력·지난 PENDING을 완료로 맞춘다. 진행 중 PENDING 초안은 삭제하지 않고 이용 연결만 해제해, 실제 종료 시 새 SUCCESS 이력을 생성할 수 있도록 한다. V1/V2/V3는 변경하지 않았다. 2026-11-18 사용자가 제공한 서버 결과에서 법동 스테이징의 V1 baseline 및 V2~V4 success=1을 확인했다. 임시 baseline 옵션 제거 후 내부 /purpose는 HTTP 200이었다. 운영 DB 적용은 확인하지 않았다.

- 2026-11-11 법동 Flyway V1/V2를 추가하고 사용자 승인으로 로컬 localhost:3306/BeopDong에 적용했습니다. 운영 DB 적용은 확인하지 않았습니다.
- 로컬 적용: 회원 15명·방명록 15건·purpose_log 29건·옛 log_purpose 4건을 보존했습니다. visit_purpose 48건, purpose_usage와 참가자 각 9건을 생성했고, Hibernate 스키마 검증이 통과했습니다. 백업은 저장소 밖 C:/env/backups/beopdong에 있습니다.
- 법동은 ddl-auto: none을 유지하고 법동 전용 db/migration을 사용합니다. 기존 DB 최초 전환은 구조 확인·백업 후 version 1 baseline이 필요합니다. 기본 자동 baseline과 clean은 비활성화합니다.
- 데이터 이전과 적용·복구 절차는 [법동 DB 마이그레이션](../ops/beopdong/MIGRATION.md)을 확인합니다. 개인 환경변수나 DB dump를 출력·커밋하지 않습니다.
- 방문 인증은 협의 전까지 보류 상태입니다. 코드 변경·빌드 성공을 실제 서버 적용 완료로 해석하지 않습니다.
- 임시 MySQL 8.0에서 V1/V2·기존 데이터 이전·위험 데이터 거부·Hibernate 스키마 검증 및 실제 신청 동시성/재이용을 검증했습니다. 임시 검증 후 로컬 BeopDong 적용도 완료했습니다. 기존 연결 테스트는 Flyway를 비활성화합니다.

- 구즉 운영 DB의 Notion 자동 백업(#166)을 EC2에 설치·활성화했습니다. 실제 파일 첨부·격리 복원·재다운로드 해시 검증을 완료했으며 일정과 한계는 9절을 확인합니다.
- 2026-11-10 EC2의 실제 Caddyfile과 실행 중인 설정에 법동 도메인이 없는 것을 확인했습니다. 법동 외부 요청은 525, 내부 `/purpose` 요청은 `beopdong_stag.purpose` 테이블 누락으로 500이었습니다.
- 2026-11-11 develop `f6f4fe1e`의 법동 CI/CD는 성공했지만 외부 법동 stag는 여전히 525입니다. 해당 커밋의 workflow에는 Caddyfile 전송·reload가 없었습니다. 실제 서버 반영은 #187에서 추가하며, 머지·배포 후 HTTPS 정상 응답을 확인해야 합니다. 이번 서버 재확인은 SSH 시간 초과·AWS 인증 만료로 진행하지 못했습니다.
- 2026-10-29 Datadog 법동 스테이징 로그에서 JWT 키 길이 검사 실패와 앱 종료·재기동 반복을 확인했습니다. EC2 전체 CPU 사용량을 모두 법동 때문이라고 단정하지 않습니다.
- 2026-11-05 일반 EC2 SSH는 시간 초과였지만 AWS SSM을 통한 SSH 접속은 성공했습니다. 백업 작업에서 확인하지 않은 서버 env·앱 운영 상태는 별도 재확인이 필요합니다.
- API·인증의 기준은 컨트롤러·DTO·SecurityConfig입니다. 설명 문서나 과거 배포 결과만으로 현재 상태를 판단하지 않습니다.

## 2. 모노레포 구조

| 경로 | 역할 |
|---|---|
| `apps/gujeuk-api` | 구즉 체크인·회원·시설·방문 기록·예약·통계·Excel API |
| `apps/beopdong-api` | 법동 독립 Spring Boot 앱, 기관 인증·비밀번호 변경·DB/Redis 연결 |
| `shared/common` | 공통 라이브러리 자리. 현재 앱 간 공유 의존성 없음 |
| `ops/gujeuk` | 구즉 Compose, env 예시, Caddy 구성 |
| `ops/beopdong` | 법동 추가 Compose, 운영·스테이징 env 예시 |
| `ops/school` | 학교 스테이징 SSH 클라이언트와 서버 배포 프로그램 |
| `.github/workflows` | 기관별 CI/CD |

- 공통: Java 17, Spring Boot 3.5.6, Gradle, MySQL 8, Redis 7.2, Spring Security/JWT, JPA.
- 구즉 추가 구성: QueryDSL, Flyway, Apache POI, Datadog Java tracer.
- Java 패키지: `com.example.burserker.gujeuk`, `com.example.burserker.beopdong`.
- 법동은 구즉 클래스·Flyway SQL을 공유하지 않습니다. #185의 자동 DDL 설정은 이번 #179에서 법동 전용 Flyway V1/V2와 `ddl-auto: none`으로 대체합니다. 실제 DB 적용 범위는 1절과 법동 마이그레이션 안내를 확인합니다.

```bash
./gradlew :apps:gujeuk-api:bootJar
./gradlew :apps:beopdong-api:bootJar
./gradlew clean build
```

산출물은 각 모듈의 `build/libs/gujeuk-api.jar`, `build/libs/beopdong-api.jar`입니다. Docker 빌드 컨텍스트는 저장소 루트이며 Dockerfile은 각 모듈에 있습니다. 루트 `bootJar`·`bootRun`은 구즉 실행의 편의 명령입니다.

## 3. 배포 구성

| 항목 | 운영 | 스테이징 |
|---|---|---|
| 배포 브랜치·호스트 | `main` · AWS EC2 | `develop` · 학교 서버 |
| Compose 프로젝트 | `gujeuk-aws-prod` | `burserker-stag` |
| 배포 디렉터리 | `/home/ubuntu/gujeuk-aws/prod` | `/srv/burserker/stag` |
| 외부 HTTPS 진입점 | EC2 Caddy | 학교 Nginx Proxy Manager |
| 구즉 HTTP 호스트 → 컨테이너 포트 | 8080 → 8080 | 8081 → 8080 |
| 법동 HTTP 호스트 → 컨테이너 포트 | 8083 → 8080 | 8082 → 8080 |
| 구즉 MySQL DB · 볼륨 | `gujeuk_prod` · `gujeuk-aws-prod-mysql-data` | `gujeuk_stag` · `school-gujeuk-stag-mysql-data` |
| 법동 MySQL DB · 볼륨 | `beopdong_prod` · `beopdong-prod-mysql-data` | `beopdong_stag` · `school-beopdong-stag-mysql-data` |
| Redis 볼륨 | `gujeuk-aws-prod-redis-data` | `school-gujeuk-stag-redis-data` |

- 각 환경에서 `docker-compose.yml`이 구즉 앱·MySQL·Redis를, `docker-compose.beopdong.yml`이 법동 앱·MySQL을 정의합니다. 구즉은 Redis DB 0, 법동은 DB 1을 사용하므로 `FLUSHALL`은 양쪽에 영향을 줍니다.
- 운영 EC2의 두 배포는 `/home/ubuntu/gujeuk-aws/.deploy.lock`을 공유합니다. 법동 운영 앱 상한은 512MiB, JVM heap 기본값은 256MiB, MySQL 상한은 768MiB입니다. 최초 두 서비스 기동 시 가용 RAM 1536MiB와 디스크 2GiB를 요구합니다. [법동 EC2 배포 안내](../ops/beopdong/README.md)
- 게임은 과거 확인 기준으로 운영 MySQL의 별도 `gujuck_game` DB를 사용합니다. 운영 MySQL 작업 전 게임 영향도 확인합니다.

## 4. 환경변수와 JWT

- 각 배포 디렉터리에서 구즉은 `.env`, 법동은 `.env.beopdong`을 읽습니다. 학교의 두 파일은 root 소유이며 애플리케이션 비밀값과 이미지 태그를 보관합니다. 저장소의 `*.env.example`은 변수 이름을 확인하는 예시입니다.
- 법동 서버 변수 `BEOPDONG_JWT_SECRET_KEY`는 컨테이너에 `JWT_SECRET_KEY`로 전달합니다. 무작위 키는 UTF-8 기준 64바이트 이상이어야 합니다. EC2 배포는 공백만 있는 키, 짧은 키, 예시 비밀번호를 앱 교체 전에 거부합니다. 로컬 앱은 `~/env/법동_local.env`의 `JWT_SECRET_KEY`를 사용합니다.
- GitHub 저장소의 `school-staging` Environment는 배포 브랜치를 `develop`으로 제한합니다. 해당 환경의 Secrets에 게이트웨이 할당 정보를 포함한 전체 로그인명(`SCHOOL_SSH_USER`)과 비밀번호(`SCHOOL_SSH_PASSWORD`)를 보관합니다. 학교 앱의 DB·JWT·CORS 설정은 학교 서버의 비공개 env에서 관리합니다.
- env 수정은 컨테이너 재생성 후 반영됩니다. 기존 MySQL 계정 비밀번호 변경은 별도 작업입니다.

## 5. CI/CD와 기동 확인

| 이벤트 | 구즉·법동 워크플로 동작 |
|---|---|
| PR | 경로 필터에 해당하는 앱의 Java 소스 컴파일 |
| 수동 실행 | JAR 빌드·아티팩트 업로드 |
| `develop` push | 앱 JAR 및 GHCR `stag-<sha>` 이미지 생성 → 기관별 워크플로의 학교 배포 잡 실행 → 학교 앱 교체 및 외부 HTTPS 검사 |
| `main` push | 앱 JAR 및 GHCR `prod-<sha>` 이미지 생성 → 기존 EC2 운영 배포 |

- 시작점은 `.github/workflows/gujeuk-ci-cd.yml`과 `beopdong-ci-cd.yml`입니다. 두 앱 모두 공통 학교 배포 스크립트 변경 시 실행됩니다. 기존 실패 작업을 재실행하면 해당 커밋의 파일을 사용합니다.
- EC2 운영 배포에서 구즉은 내부·외부 `/purpose/all` 응답을 확인합니다. 법동은 Caddy 검증·백업·reload 후 내부 `/purpose` 200, DB SELECT, Hikari/Spring 기동 로그, 컨테이너 실행 상태, 앱에서 Redis PING을 확인합니다.
- 학교 배포 클라이언트는 고정된 SSH 호스트 키를 확인한 뒤 대화형 터미널로 접속합니다. 학교 스테이징의 root 계정으로 로그인한 뒤 `exec /usr/local/sbin/burserker-deploy`로 셸을 배포 수신기로 교체합니다. 클라이언트는 준비 응답을 받은 뒤 서비스명·커밋·실행자와 해당 잡의 단기 토큰을 전달합니다. 토큰 권한은 저장소 콘텐츠 및 패키지 읽기입니다.
- 학교 수신기는 `/srv/burserker/stag/.deploy.lock`으로 배포를 직렬화합니다. `develop` 이력과 현재 이미지 버전을 확인한 뒤 해당 커밋의 기관별 Compose 파일과 이미지 태그를 적용하고 대상 앱만 재생성합니다. 실행 이미지, 로컬 HTTP(구즉 `/common/health/ready`, 법동 `/purpose`), MySQL health, 앱에서 Redis PING을 확인합니다. 앱 교체 실패 시 이전 Compose·이미지 설정으로 복구를 시도합니다. DB 스키마의 역마이그레이션은 별도 절차입니다.
- 학교 수신기를 설치하거나 변경할 때는 관리자가 검토한 커밋의 `ops/school/deploy.py`를 학교 서버에 전달한 뒤 해당 파일이 있는 디렉터리에서 `sudo install -o root -g root -m 0755 deploy.py /usr/local/sbin/burserker-deploy`를 실행합니다. 앱 배포 워크플로는 수신기 자체를 갱신하지 않습니다.

## 6. 주소·프록시·관측

| 용도 | 운영 | 학교 스테이징 |
|---|---|---|
| 구즉 API | `https://aws-api.oijwef098234.com` | `https://aws-stag.oijwef098234.com` |
| 법동 API | `https://aws-beopdong-api.oijwef098234.com` | `https://aws-beopdong-stag-api.oijwef098234.com` |
| 구즉·법동 프런트 Origin | 운영 비공개 env | 학교 비공개 env |

- 학교 Nginx Proxy Manager는 기존 스테이징 도메인의 HTTPS 요청을 기관별 HTTP 포트로 전달합니다. 학교 CD의 외부 검사는 구즉 도메인의 `/purpose/all`, 법동 도메인의 `/purpose`에서 각각 200을 요구합니다. 이 검사는 서버 수신기가 성공을 보고한 뒤 실행됩니다.
- 운영 EC2 Caddy 구성은 `/home/ubuntu/gujeuk-aws/proxy`에서 관리합니다. 게임 API 주소는 `https://game-api.oijwef098234.com`입니다. EC2 접근 절차는 [AWS_EC2_ACCESS.md](AWS_EC2_ACCESS.md)를 참고합니다.
- 2026-12-01 두 학교 앱에서 `stag-e91c1a3d528e6abca0d85462e31d1e0493f9942c` 실행과 외부 HTTP 200을 확인했습니다. 두 워크플로 모두 EC2 배포 잡을 건너뛰었습니다. [구즉 배포](https://github.com/GuJeuk-Check-in/Berserker_server/actions/runs/46448694671) · [법동 배포](https://github.com/GuJeuk-Check-in/Berserker_server/actions/runs/46448694657)
- 기존 EC2의 스테이징 쓰기를 중단하고 MySQL 두 개와 Redis의 최종 백업을 별도로 복원해 검증했습니다. 이후 스테이징 컨테이너 5개, 볼륨 3개, 네트워크 1개, 전용 이미지 태그 2개와 배포 디렉터리를 제거했습니다.
- EC2 Caddy에서 두 스테이징 호스트를 제거하고 무중단 reload 후 두 운영 API의 HTTP 200을 확인했습니다. 다음 정식 머지 전에는 `main`의 이전 Caddyfile을 재배포하면 EC2에 해당 호스트 설정이 다시 생길 수 있습니다.
- EC2에서는 Datadog에서 컨테이너 지표와 법동 로그를 확인한 이력이 있습니다. 구즉 이미지에는 Java tracer가 포함되며 법동 Dockerfile에는 tracer가 없습니다. 학교 서버로 이전한 에이전트는 Discord AI 에이전트입니다. 2026-12-05 학교 CT121에 인프라·Docker 지표용 Datadog Agent를 추가했습니다. 같은 Datadog 조직에서 `host:burserker-school-stag` 또는 `env:stag`로 조회합니다. CPU·메모리·디스크·Docker 검사와 지표 전송을 확인했습니다.
- 학교 Agent는 앱과 별도의 Compose 프로젝트 `school-monitoring`으로 실행합니다. `/srv/burserker/stag`에서 `docker compose -p school-monitoring -f docker-compose.datadog.yml up -d`로 적용합니다. 설정 원본은 `ops/school/docker-compose.datadog.yml`이며 `DD_API_KEY`와 `DD_SITE`는 서버의 권한 600인 `.env.datadog`에서 읽습니다. 로그와 APM 수집은 비활성화했습니다.

## 7. 구즉 예약 기능

- 공개 `POST /user/reservation`은 예약만 생성하며 체크인·방문 횟수를 변경하지 않습니다. 기관 ID는 기존 회원가입과 같은 1을 사용합니다.
- 전화번호가 비면 이름으로, 있으면 이름을 비교하지 않고 전화번호로 회원을 단건 조회합니다. 요청·DB 전화번호의 하이픈을 제거해 비교하며 동일 조건의 회원이 여러 명이면 단건 조회 오류가 발생합니다.
- 모든 방문 목적을 예약할 수 있으며, `sub_include=true`이면 하위 방문목적 단위로만 예약합니다. 한국 시간 당일 날짜와 09:30~20:30의 1시간 슬롯을 사용하고 지난 시각 검사는 없습니다. 같은 예약 단위·날짜·시각은 DB 유니크 제약 `uk_reservation_slot`으로 한 건만 허용합니다.
- V23은 구즉 기관(ID 1)에 `PC`와 고정 하위 방문목적 PC 1~4번을 넣습니다. `purpose.sub_fixed=true`이면 관리자가 하위 항목을 추가·수정·삭제하거나 해당 방문목적을 삭제할 수 없습니다.
- V24는 `purpose`에 방문목적 설명 컬럼 `description VARCHAR(100) NULL`을 추가합니다. 구즉 DB의 모든 기관에 적용되며 기존 행은 `NULL`로 남습니다. 실제 스테이징·운영 적용 여부는 별도 확인해야 합니다.
- 한 회원은 같은 날짜·시각에 한 시설만(`uk_reservation_user_time`, V20), 같은 예약 단위는 하루에 한 번만(`uk_reservation_user_daily_unit`, V21) 예약할 수 있습니다. 예약 단위는 상위 방문목적이며 하위 단위 예약이면 하위 방문목적까지 구분합니다. 공개 예약과 기관 예약 모두 저장 전 사전 검사로 409를 반환하고, 동시 요청으로 DB 제약에 걸려도 같은 409로 변환합니다.
- V20·V21은 기존 예약에 중복이 있으면 실패하고, 구즉은 기동 시 Flyway를 실행하므로 앱 기동도 실패합니다. 배포 전 대상 DB에서 아래 읽기 전용 쿼리가 모두 0건인지 확인합니다. 중복이 있으면 대상·건수를 공유하고 정리 방법을 확인받은 뒤 배포합니다.

```sql
SELECT user_id, reservation_date, start_time, COUNT(*) FROM purpose_reservation
GROUP BY user_id, reservation_date, start_time HAVING COUNT(*) > 1;

SELECT user_id, purpose_id, slot_sub_purpose_id, reservation_date, COUNT(*) FROM purpose_reservation
GROUP BY user_id, purpose_id, slot_sub_purpose_id, reservation_date HAVING COUNT(*) > 1;
```

- 회원가입에 `reservationTime`이 있으면 회원 생성 → 체크인 → 예약 순서로 같은 트랜잭션에서 처리합니다. 없으면 기존 가입·체크인만 수행하며 `visitTime`은 필수입니다.
- V14~V16은 목적 예약 여부·예약 테이블·이름·선택적 전화번호 변경입니다. 실제 운영 적용 여부는 별도 확인해야 합니다.
- 예약 가능 목적·시간 조회 API와 종료 문자 발송은 구현 범위에 포함되지 않았습니다. 문자 서비스는 미정입니다.

## 8. 데이터·운영 안전 기준

- 구즉은 Flyway와 `ddl-auto: update`를 함께 사용하므로 앱 기동이 DB를 변경할 수 있습니다. 현재 마이그레이션은 V1~V24이며 V13은 과거 펫 테이블 삭제입니다. 적용 대상 DB와 이력을 확인합니다.
- DB 변경·복원 전 대상 환경·DB·볼륨을 확인하고 백업합니다. 복원은 `docker compose exec -T`를 사용합니다. 운영 데이터 삭제는 대상·건수를 조회한 후 명시적 확인을 받습니다.
- Compose 프로젝트·볼륨 이름을 임의 변경하거나 `docker compose down -v`를 정리 명령으로 사용하지 않습니다. Caddy·공유 Redis·운영 MySQL 작업 전 다른 서비스 영향을 확인합니다.
- secret·토큰·비밀번호·SSH 키·Webhook·DB dump를 출력·문서화·커밋하지 않습니다. 로그는 범위를 제한하고 전체 컨테이너 Env는 출력하지 않습니다. 과거 자격증명 노출의 정리·교체 완료 여부는 별도 확인합니다.
- SSH 문제 해결을 위해 다른 관리자의 보안 그룹 규칙을 삭제하지 않습니다. 홈서버 Wi-Fi 변경·RTC 절전·DB 승격·cloudflared 명령을 AWS 운영 절차로 사용하지 않습니다. 장비별 금지사항은 `AGENTS.md`를 따릅니다.
- 로컬 검증 성공과 서버 배포 완료를 구분합니다. 인프라·env·배포·DB 구성을 변경하면 이 문서도 함께 갱신합니다.

## 9. 검증 기록과 남은 작업

- #187: 로컬 actionlint·YAML·shell script 문법 검사를 통과했습니다. Caddy 전송·적용을 기존 법동 배포에 추가했습니다. 격리된 Caddy 컨테이너에서 정상 reload, 잘못된 설정 거부, reload 실패 후 복구를 확인했고 파일 bind mount도 유지됐습니다. 실제 EC2 적용·외부 HTTPS 정상화는 머지 후 배포에서 확인해야 합니다.

### 구즉 Notion DB 백업 (#166, 2026-11-06)

- EC2 `/home/ubuntu/gujeuk-notion-backup`에 설치했다. systemd가 KST 자정 페이지 생성, 01:00~19:00 매 정각 전체 덤프, 19:30 최종 덤프, 매 5분 기존 파일 업로드 재시도를 실행한다. 노트북·SSH 연결 유지에 의존하지 않는다.
- `gujeuk_prod`만 덤프한다. 게임 DB와 binlog는 수집하지 않고 운영 DB 수정·복원·기존 앱 재시작을 수행하지 않는다. 파일은 `data/YYYY-MM-DD/`에 보관한 후 Notion API로 보낸다.
- 페이지 제목은 `YYYY.MM.DD / [PROD]Gujeuk_DB`다. 본문은 전체 DUMP 파일 → 시간대별 DUMP 파일(01:00~19:00) → 오류 내용이다. 상태·시간별 덤프 수·최종 덤프 시각·오류 내용 속성을 제거하고 오류는 본문에 기록한다. 기존 첨부는 보존한다.
- 백업 실패 시 임시 파일을 완료로 취급하지 않고 업로드 실패 시 완료 파일을 재사용한다. 배포·백업 잠금과 디스크 여유 검사, 단일 DB 지정, 비공개 토큰을 유지한다. 분할 업로드·설치 시 복원 강제·별도 운영 복원 검증 도구를 제거했다.
- 사용자 요청으로 이번 PR의 백업 테스트 소스와 테스트 전용 CI를 제외했다. 기존 실제 운영 초기·최종 파일 2개는 Notion 첨부·격리 복원·재다운로드 SHA-256 검증을 마쳤다. 11월 6일 자정 페이지가 실제 자동 생성된 것을 확인했다.
- 토큰·실제 설정·덤프는 커밋하지 않는다. Notion 404는 연결의 콘텐츠 접근 권한을 부여해 해결했다. Mac의 CA 경로 문제는 `SSL_CERT_FILE=/etc/ssl/cert.pem`으로 검증을 유지해 해결했다. 현재 Notion 파일당 한도는 5MiB다.
- 후속 리뷰 반영: 배포 잠금은 로컬 덤프 생성 구간에서만 유지하고 Notion 전송 전에 해제한다. 백업 간 중복 방지 잠금은 유지한다. 과거 오류 기록은 보존하되 이틀 전 이전 오류 날짜만으로는 Notion 갱신을 반복하지 않는다. 이 후속 수정은 아직 EC2에 적용하지 않았다.
- PR #167의 머지와 서버 설치는 별개다. 서버 코드와 Notion 양식을 반영하고 재시도 서비스의 종료 코드 0을 확인했다. 5분 일정과 충돌한 시간당 4회 실행 제한을 제거했다. 전체 덤프는 무손실·PITR 보장이 아니며 야간 간격은 5시간 30분이다. 자동 삭제·외부 누락 알림은 없다.

- #135: 과거 로컬 격리 환경에서 Compose 결합, 법동 DB/Redis 연결, 구즉 자원 유지 검증을 수행했습니다. 임시 구즉 앱은 경량 stand-in이었으며 업무 API 검증은 아닙니다.
- #142: 과거 로컬 예약 마이그레이션·빌드를 검증했습니다. 요청에 따라 해당 작업의 구즉 테스트 소스는 제거했고 법동 연결 테스트는 유지합니다.
- 법동 연결 테스트는 `BEOPDONG_LOCAL_DB_TEST=true`와 개인 env가 있을 때 실행하는 opt-in 테스트입니다. 일반 CI의 건너뜀을 실제 DB/Redis 연결 성공으로 해석하지 않습니다.
- #148: Java 17 법동 JAR 빌드가 통과했고 산출물에 헬스체크 컨트롤러·정적 기본 페이지가 없음을 확인했습니다. HTTP 검사 없이 컨테이너 실행·Hikari/Spring 로그의 성공·실패 조합 4개를 검증했습니다. 운영·스테이징 Compose의 JWT 분리 전달·짧은/빈 키 거부·구즉 설정 보존 및 workflow YAML/bash 문법 검사도 통과했습니다. 서버 적용은 하지 않았습니다.
- #148 JWT 사전 검사 보완: 운영·스테이징 각각 짧은 키, 빈 키, 공백·탭·줄바꿈·유니코드 공백, 정상 ASCII/UTF-8 키, 앞뒤 공백을 포함한 유효 키의 9개 경우와 Compose를 거친 공백 64개 입력의 거부를 검증했습니다.
- 서버 작업: 각 환경 `.env.beopdong`의 `BEOPDONG_JWT_SECRET_KEY` 준비 → 수정 커밋 배포 → 정상 기동·재시작 중단·CPU 안정 여부 확인. 법동 외부 도메인·APM 연결도 별도 확인합니다.
