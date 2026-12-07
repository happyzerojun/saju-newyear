<div align="center">
  <h1>🐐 2027 정미년 신년운세 (MVP)</h1>
  <p><a href="https://github.com/happyzerojun/saju-newyear/actions/workflows/ci.yml"><img src="https://github.com/happyzerojun/saju-newyear/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI"></a></p>
  <p><strong>40~50대가 생년월일만 넣고 2027년 월별 재물 흐름을 보는 웹 서비스</strong></p>
  <p>🧪 <b>테스트</b> 18개 (만세력 계산 9 · 주문·결제 흐름 9) &nbsp;·&nbsp; 💳 목업 결제만 &nbsp;·&nbsp; 기획·가정·ERD·API <a href="docs/PRD.md">docs/PRD.md</a></p>
</div>

## 🎯 한눈에 보기

| 문제 | 해결 | 증거 (테스트) |
|---|---|---|
| 입춘 전에 태어난 사람의 **띠가 틀린다** | 절기(입춘 시각) 기준으로 연주를 나누는 만세력 계산 | `입춘_전에_태어나면_전년도_띠`, 2024 입춘 시각 오차 10분 미만 |
| 화면에서 **금액을 바꿔 보내면** 싸게 산다 | 금액은 서버가 정하고 요청 금액이 다르면 거절 | `금액을_바꿔_보내면_거절` |
| 결제 승인이 **동시에 여러 번** 들어온다 | 같은 주문의 승인은 하나만 남김 | `동시에_다른_키로_승인해도_결제는_하나만_남는다` (4건 중 1건) |
| 다른 사람 주문의 **리포트를 열람**한다 | 주문별 접근 토큰으로만 결제·열람 | `다른_주문의_토큰으로는_결제도_열람도_못_한다` |
| 생년월일(개인정보)을 **계속 보관**한다 | 삭제 요청 즉시 삭제, 보관 기간이 지나면 파기 배치 (결제 기록은 남김) | `삭제_요청하면_생년월일과_리포트가_지워지고_결제_기록은_남는다`, `파기_배치는_보관_기간이_지난_것만_지운다` |

## 💻 Tech Stack

| 구분 | 기술 |
|---|---|
| **Backend** | ![Java 21](https://img.shields.io/badge/Java_21-007396?style=flat&logo=openjdk&logoColor=white) ![Spring Boot 3.4](https://img.shields.io/badge/Spring_Boot_3.4-6DB33F?style=flat&logo=springboot&logoColor=white) ![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=flat&logo=spring&logoColor=white) ![Gradle](https://img.shields.io/badge/Gradle_8.14-02303A?style=flat&logo=gradle&logoColor=white) |
| **Database** | ![H2](https://img.shields.io/badge/H2_파일_DB-09476B?style=flat&logo=h2database&logoColor=white) ![MySQL](https://img.shields.io/badge/MySQL_프로필-4479A1?style=flat&logo=mysql&logoColor=white) |
| **Frontend** | ![HTML_CSS_JS](https://img.shields.io/badge/HTML_CSS_JS-E34F26?style=flat&logo=html5&logoColor=white) |
| **Test / CI** | ![JUnit5](https://img.shields.io/badge/JUnit5-25A162?style=flat&logo=junit5&logoColor=white) ![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=flat&logo=githubactions&logoColor=white) |

## ✨ 화면

**▶ 내레이션 시연 영상 (53초, 목소리·배경음 포함)**

https://github.com/user-attachments/assets/ef4327b3-6d94-44e6-9983-1a3ac6be4aa2

<sub>재생이 안 되면 [영상 파일](docs/demo/narrated.mp4)을 열어 주세요.</sub>

**GIF**

`./gradlew bootRun`으로 띄운 앱을 자동으로 조작해 녹화했어요. 생년월일 입력 → 무료 미리보기(오행 막대) → 동의 후 주문 → 테스트 결제 → 월별 리포트 순서예요. 영상: [docs/demo/demo.mp4](docs/demo/demo.mp4)

<img src="docs/demo/demo.gif" width="360" alt="신년운세 시연"/>

## 실행 (맥·윈도우 공통, 설치할 DB 없음)
```bash
./gradlew bootRun        # 윈도우: gradlew.bat bootRun
# http://localhost:8080
```
- 로컬 DB는 `./data/` 아래 H2 파일. 지우면 초기화.
- 힙 512MB 상한. 8GB 노트북 기준 실측 RSS 약 360MB.
- MySQL: `--spring.profiles.active=mysql` + `DB_URL`, `DB_USER`, `DB_PASSWORD`.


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
