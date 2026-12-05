# ikhan-api

익한무역 원단 사이트의 API 서버. 국내 쇼룸·해외 바이어 사이트(ikhan-front)와 관리자 화면(ikhan-cms)이 함께 사용한다.

- Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL, Flyway
- 관리자 인증: JWT (`/admin/auth/login`)
- API 문서: 실행 후 http://localhost:8080/docs (OpenAPI JSON: `/openapi.json`)

## 로컬 실행

```bash
docker compose up -d          # PostgreSQL
export ADMIN_EMAIL=owner@example.com ADMIN_PASSWORD=change-me
./gradlew bootRun
```

처음 실행 시 관리자가 없으면 `ADMIN_EMAIL` / `ADMIN_PASSWORD` 로 첫 계정을 만든다. 환경변수 목록은 `.env.example` 참고.

## 테스트

```bash
./gradlew test   # H2(PostgreSQL 모드)로 실행
```

## 구조

| 패키지 | 내용 |
| --- | --- |
| `material` | 소재 분류 (ITY, 실크, 면 ...) |
| `fabric` | 원단 품목(Fabric)과 입고 로트(Lot) |
| `inbound` | "이번 주 입고" 피드 |
| `media` | 사진·영상 (품목, 입고, 페이지), R2 업로드 URL |
| `inquiry` | 상담·견적·샘플 요청, 새 문의 알림 |
| `content` | 사이트 문구·규모 수치 (ko/en) |
| `auth` | 관리자 계정, JWT |

## API 요약

공개 (`/v1`, 인증 없음): `site=DOMESTIC|EXPORT`, `locale=ko|en`

- `GET /v1/materials`
- `GET /v1/fabrics?site=&material=&color=&page=&size=`
- `GET /v1/fabrics/{sku}`
- `GET /v1/inbounds?limit=`
- `GET /v1/site-content`
- `GET /v1/pages/{key}/media`
- `POST /v1/inquiries`

관리 (`/admin`, `Authorization: Bearer <token>`): materials, fabrics(+lots), inbounds, media, inquiries, site-content CRUD.

## 남은 작업

- [ ] R2 서명 URL 발급 (`StorageService`)
- [ ] 새 문의 알림 채널 연결 (`InquiryNotifier`)
- [ ] 문의 접수 속도 제한(rate limit)
