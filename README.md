# 2027 정미년 신년운세 (MVP)

40~50대가 생년월일만 넣고 2027년 월별 재물 흐름을 보는 웹 서비스. 기획·가정·ERD·API는 [docs/PRD.md](docs/PRD.md).

## 실행 (맥·윈도우 공통, 설치할 DB 없음)
```bash
./gradlew bootRun        # 윈도우: gradlew.bat bootRun
# http://localhost:8080
```
- 로컬 DB는 `./data/` 아래 H2 파일. 지우면 초기화.
- 힙 512MB 상한. 8GB 노트북 기준 실측 RSS 약 360MB.
- MySQL: `--spring.profiles.active=mysql` + `DB_URL`, `DB_USER`, `DB_PASSWORD`.

> GitLab에는 Gradle 래퍼(`gradlew`, `gradlew.bat`, `gradle-wrapper.jar`)를 올리지 않았다. 처음 한 번 `gradle wrapper --gradle-version 8.14.3`(맥: `brew install gradle`)을 실행하거나, 프로젝트 공유 폴더의 `saju-newyear.tar.gz`를 풀어 쓴다.

## 테스트
```bash
./gradlew test
```
- 만세력: 입춘 시각(2024, 오차 10분 미만), 일주 기준점, 입춘 전후 띠, 월주·시주 규칙, 23시 규칙
- 주문·결제: 동의 필수, 멱등 승인, 금액 조작 거절, 다른 토큰 차단, 거절 후 재시도, 동시 승인 4건 중 1건만 성공, 즉시 삭제, 파기 배치

## 결제
사업자등록 전이라 **목업 결제만** 있다(`MockPaymentGateway`, 키가 `mock_`으로 시작하면 승인, `mock_fail`이면 거절). 실결제는 `PaymentGateway` 구현을 바꿔 붙인다.

## 고지
재미로 보는 참고용 운세입니다. 투자·대출·계약·건강에 관한 결정을 권하지 않습니다.
