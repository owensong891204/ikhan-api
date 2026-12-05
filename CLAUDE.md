# ikhan-api

익한무역 원단 사이트의 API 서버. 아래 "이 저장소" 섹션이 이 저장소 작업 규칙이고, 나머지는 세 저장소 공통 맥락이다.

## 이 저장소

- 패키지: `kr.ikhan.api` 아래 도메인별 (`material`, `fabric`(+Lot), `inbound`, `media`, `inquiry`, `content`, `auth`, `config`, `common`).
- 컨트롤러 하나에 공개(`/v1/**`)와 관리(`/admin/**`) 엔드포인트를 같이 둔다. 보안은 `SecurityConfig`: `/admin/**` 는 ROLE_ADMIN, 로그인만 공개.
- 공개 API 는 `site=DOMESTIC|EXPORT`, `locale=ko|en` 을 받아 `Locales.pick()` 으로 한 언어 값만 돌려준다. 관리 API 는 `_ko`/`_en` 둘 다.
- DTO 는 record (`*Dtos.java` 또는 컨트롤러 안 nested record). 엔티티는 Lombok `@Getter @Setter`, `BaseEntity`(id, createdAt, updatedAt).
- 스키마 변경은 반드시 Flyway 새 파일(`src/main/resources/db/migration/V{n}__*.sql`). `ddl-auto: validate` 라 엔티티와 SQL 이 어긋나면 기동 실패. H2 테스트와 PostgreSQL 둘 다에서 도는 SQL 로 쓸 것 (예약어 `value` 컬럼 금지 → `content_value` 사용 중).
- Spring Boot 4: starter 이름이 `spring-boot-starter-webmvc`, `spring-boot-starter-flyway`, 테스트 `spring-boot-starter-webmvc-test`(`org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`). BOM 은 `platform(SpringBootPlugin.BOM_COORDINATES)`.
- JPQL 에서 `:enumParam is null` 비교는 Hibernate 에서 실패한다 → boolean 파라미터로 풀기 (`FabricRepository.searchPublic` 참고).
- 테스트: `./gradlew test` (H2 PostgreSQL 모드, `src/test/resources/application-test.yml`). 기능 추가 시 `ApiSmokeTest` 에 시나리오 추가.
- 환경변수: `.env.example` 참고 (DATABASE_*, JWT_SECRET, ADMIN_EMAIL/PASSWORD, STORAGE_PUBLIC_BASE_URL, CORS_ORIGINS).

## 프로젝트 배경 (익한무역)

- 가족이 오래 운영해 온 원단 무역 회사. 주로 **B급(비급) 원단**을 취급한다 (국내는 보통 A급 위주로 판매).
- 재고: ITY, 실크, 면 등 거의 모든 소재를 **롤(돌돌이)** 형태로 보유. 물량 제한 없이 공급 가능.
- 국내 판매 + 수출. 필리핀으로 **매주 대형 컨테이너 1대** 출고.
- 목표(2026-12~): 국내 판로 확대 + 해외 바이어에게 대형 공급처로 소개.
- 사용자는 한국어로 소통한다. 답변·커밋 설명·화면 문구 기본은 한국어 (해외 사이트 문구는 영어).

## 두 사이트

| 사이트 | 경로 | 대상 | 콘셉트 | 연락 수단 |
| --- | --- | --- | --- | --- |
| 국내 쇼룸 | ikhan-front `/kr` (기본 도메인) | 도매상, 봉제공장, 소량 구매자 | 재고 쇼룸: 소재별 갤러리, 이번 주 입고 | 카카오톡 채널, 전화 |
| 해외 바이어 | ikhan-front `/global` (`EXPORT_HOSTS` 도메인) | 필리핀 등 수입상, 대량 바이어 | 대형 공급처 신뢰감: 규모 수치, 창고 사진·영상, 스펙표 | 샘플 요청 폼, WhatsApp, 이메일 |

원단은 CMS 에서 한 번 등록하고, 품목마다 `showDomestic` / `showExport` 로 어느 사이트에 노출할지 정한다. 화면 문구는 `_ko` / `_en` 두 칸.

## 저장소 3개 (GitHub: owensong891204)

| 저장소 | 역할 | 스택 | 로컬 포트 |
| --- | --- | --- | --- |
| [ikhan-api](https://github.com/owensong891204/ikhan-api) | 데이터·사진·문의의 유일한 창구. 공개 API `/v1/**`, 관리 API `/admin/**`(JWT) | Java 21, Spring Boot 4, JPA, PostgreSQL, Flyway, springdoc | 8080 (문서 `/docs`) |
| [ikhan-cms](https://github.com/owensong891204/ikhan-cms) | 직원용 관리자 화면 (원단·로트·입고·문의함·소재·사이트 문구) | Next.js 16, React, TypeScript, Tailwind | 3001 |
| [ikhan-front](https://github.com/owensong891204/ikhan-front) | 방문자 사이트, 도메인으로 국내/해외 분기 (`src/proxy.ts`) | Next.js 16 (Cache Components), React, TypeScript, Tailwind | 3000 |

흐름: front·cms → ikhan-api → PostgreSQL / 사진 저장소(Cloudflare R2 예정). cms 저장 시 front 의 `POST /api/revalidate` 로 캐시 갱신.

데이터 모델: Material(소재) · Fabric(원단 품목) · Lot(입고 로트: 색상·롤 수·창고 구역) · Inbound(이번 주 입고) · Media(사진·영상: FABRIC/INBOUND/PAGE) · Inquiry(상담·견적·샘플 요청) · SiteContent(문구·규모 수치, key+locale) · AdminUser.

## 로컬 실행 (세 저장소를 같은 폴더에 두고)

```bash
# api: Docker PostgreSQL(5432, db/user/pw = ikhan) + Java 21
cd ikhan-api && docker compose up -d
ADMIN_EMAIL=admin@ikhan.local ADMIN_PASSWORD=ikhan1234 ./gradlew bootRun   # :8080
# front
cd ikhan-front && echo "API_URL=http://localhost:8080" > .env.local && npm install && npm run dev   # :3000, /global
# cms
cd ikhan-cms && echo "NEXT_PUBLIC_API_URL=http://localhost:8080" > .env.local && npm install && npm run dev   # :3001
```

- 테스트 관리자 계정: `admin@ikhan.local` / `ikhan1234` (관리자가 한 명도 없을 때 api 첫 실행 시 생성)
- Mac 기본 Java 가 21이 아니면 `JAVA_HOME` 을 Java 21(예: Corretto 21)로 지정해서 실행.

## 참고 문서

- 사이트 아키텍처 설계: https://claude.ai/artifact/57PcLKgi5LMmxfguaLUisz
- 판로 계획: https://claude.ai/artifact/1K6tzfLXoE3vMsVt7PJKDw

## 정해진 것

- api / cms / front 세 저장소로 분리, GitHub 개인 계정.
- api 는 Java Spring, cms·front 는 React/Next.js.
- front 는 앱 하나 + 도메인 분기. 언어는 사이트로 결정 (kr=한국어, global=영어). next-intl 은 쓰지 않음.
- 가격은 기본 비공개("문의"). `priceNote` 로 안내 문구만.
- 해외 규모 수치는 실제 값만 넣는다 (지어내지 말 것). 확인된 값: 주간 컨테이너 1대.

## 남은 일 / 미정

- [ ] 사진 업로드: R2 서명 URL (`ikhan-api` StorageService, cms 사진 패널은 지금 URL 입력)
- [ ] 새 문의 알림 채널: 이메일 / 카카오 알림톡 / 텔레그램 중 미정 (`ikhan-api` InquiryNotifier)
- [ ] 도메인 (국내용·해외용) 미정 → front `EXPORT_HOSTS`
- [ ] 가격 공개 여부 최종 확인
- [ ] 디자인 (로고, 색, 사진 레이아웃), 해외 회사 소개 페이지, sitemap/OG
- [ ] cms → front 캐시 갱신 비밀값이 브라우저에 노출됨: 서버 쪽으로 옮기기
- [ ] 문의 접수 rate limit
- [ ] 배포: front Vercel, api+DB Railway 또는 AWS Lightsail 서울 (예정)
