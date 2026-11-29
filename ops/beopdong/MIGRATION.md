# 법동 DB 변경 적용

법동 앱은 기동할 때 대상 MySQL 데이터베이스에 Flyway 마이그레이션을 적용한다.

## 변경 파일

- V1: 법동 기존 기본 테이블 5개(organ, user, log, purpose, purpose_log).
- V2: 방문 선택, 실제 이용 회차, 참가자를 분리하고 완료 이력과 연결한다.
- V3: 기존 이용과 PENDING 신청서를 연결하고, 신청서가 없는 기존 이용의 초안을 준비한다.
- V4: Member 통합과 종료 시 SUCCESS 이력 생성 방식으로 전환한다. 기존 합류 시각·신청서 원본은 삭제하지 않는다.
- V5: 비회원 수기 방명록용 NULL 허용, 방문 목적·비고·삭제 표시 컬럼을 추가한다. 기존 행은 deleted=false로 유지한다. 원본 방명록과 연결된 시설 기록은 삭제하지 않는다.
- V6: 성인 직접 방문용으로 log.age·gender에 NULL을 허용한다.
- V7: 수동 퇴실 시각을 기록하는 log.checked_out_at 컬럼을 추가한다.
- Hibernate ddl-auto는 none으로 유지한다. 앱 기동 시 Flyway가 미적용 버전을 실행한다.
- clean은 비활성화한다. 운영 DB에서 clean이나 볼륨 삭제를 사용하지 않는다.

## 적용 전

1. 대상이 법동인지 확인한다. 운영 DB는 beopdong_prod, 로컬은 BeopDong이다.
2. 기존 앱의 쓰기를 중단하고, DB dump와 테이블 구조를 저장한다. dump에는 개인정보가 있으므로 커밋하지 않는다.
3. 기존 DB는 SHOW TABLES와 각 테이블의 SHOW CREATE TABLE로 V1의 기본 컬럼·관계가 있는지 확인한다.
   신청서 추가 필드(name, seat, use_purpose, count, start_at, end_at)는 없어도 V2가 추가한다.
   user.birthymd 등 기본 컬럼이 다르거나 일부 테이블만 있으면 먼저 구조를 확인한다. 무조건 baseline하지 않는다.
4. 진행 중인 노래방·탁구 다인 신청이 있으면 종료까지 기다린다. 과거 count만으로 동반자 신원을 알 수 없다.
5. Flyway 실행 계정에 테이블 생성·변경·조회·쓰기와 CREATE ROUTINE, ALTER ROUTINE, EXECUTE 권한이 필요하다.
   V2는 MySQL 8의 기존 컬럼 유무를 확인하는 일회성 프로시저를 사용하고 성공 후 제거한다.

## 비어 있는 DB

1. Flyway baseline-on-migrate=false(기본값)를 유지한다.
2. 수정 앱을 대상 DB로 기동하면 V1부터 V7까지 순서대로 적용된다.
3. 기관 로그인 계정과 시설 기본값은 별도 안전한 초기 설정으로 준비한다. 마이그레이션에 비밀번호를 넣지 않는다.
   빈 DB에는 기관이 없으므로 휴식도 아직 없다. 기관 준비 후 휴식 목적을 반드시 만들고 locked=true로 설정한다.

## 테이블과 데이터가 있는 기존 DB

1. 위 구조 확인·백업을 마친 경우에만 baseline version 1을 사용한다.
2. 최초 기동 한 번에만 Spring 설정 SPRING_FLYWAY_BASELINE_ON_MIGRATE=true를 전달한다.
   앱이 기존 구조를 version 1로 등록하고 V2 이후 미적용 버전을 적용한다. 기본 application.yml의 false는 변경하지 않는다.
3. 적용 후 해당 임시 환경변수를 제거한다. 이후 기동에서는 기존 이력에 따라 새 버전만 적용된다.
4. baseline은 검증·변환 도구가 아니다. 다른 구조를 version 1로 등록해도 자동으로 맞춰주지 않는다.

## 기존 데이터 처리

- NONE: 선택 목록으로 복사하고 원본 행은 남긴다. 이전 log_purpose 테이블이 있으면 NONE 선택도 함께 복사하며 원본은 삭제하지 않는다. log_purpose에 시작된 기록이 있으면 시간 정보 없이 추정하지 않고 중단한다.
- PENDING: 이용 회차와 확인 가능한 신청자를 복사한다. 종료 시각이 지났으면 기존 행을 SUCCESS로 완료한다.
- 아직 사용 중인 PENDING 원본은 보존한다. V3에서 연결된 이용의 신청서를 미리 준비한다.
- SUCCESS: PK, 관리자 수정 이름, 기존 인원수, 좌석·시간·사용목적을 보존하고 회차를 연결한다.
- 모든 방명록에 기본 휴식을 연결한다. 예전 코드가 저장하지 않은 일반 목적 선택은 복구할 수 없다.
- 옛 다인 기록은 전체 인원수를 보존하지만 동반자 신원은 만들지 않는다. 해당 기록으로 개인별 인원 명단을 추정하지 않는다.
- 하나의 기관을 전제로 한다. 기관이 여러 개거나 새 회차 테이블이 이미 있으면 자동 이전을 중단한다.
- 활성 시설 중복, 활성 회원 중복, 시작·종료 시각 누락이 있어도 중단한다. 원본을 확인하고 처리해야 한다.

## 적용 확인

flyway_schema_history의 version 1~7이 성공했는지 확인한다. 기존 DB의 version 1은 BASELINE으로 표시된다.
purpose_usage, purpose_usage_member, visit_purpose와 purpose_log.purpose_usage_id가 있어야 한다.
log.user_id·name·phone·age·gender가 NULL을 허용하고 visit_purpose·note·deleted·checked_out_at 컬럼이 있어야 한다.
기존 회원·방명록 건수와 완료 기록의 PK·이름·인원수가 유지되는지 대조한다.
진행 중 신청을 조회한 뒤 종료 처리 시 한 회차에 완료 기록이 하나만 생기는지 확인한다.

## 실패한 경우

MySQL DDL은 일부 변경이 자동 커밋되어 전체 롤백되지 않을 수 있다.
실패했는데 이력만 repair하거나 재실행하지 않는다. 앱 쓰기를 막은 상태에서 오류·현재 구조를 확인한다.
적용 전 백업을 별도 DB에 복원하여 검증한 후 복구 대상을 정한다. 운영 DB를 덮어쓰는 복원은 별도 승인을 받는다.
롤백이 필요하면 DB 구조와 앱 이미지를 함께 고려한다. 오래된 앱만 다시 띄우는 것은 안전한 데이터 롤백이 아니다.
