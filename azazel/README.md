# Azazel - 비주얼노벨 제작 플랫폼

웹 기반 비주얼노벨 제작·공유 플랫폼 백엔드 API

## 기술 스택

| 영역 | 기술 |
|------|------|
| Backend | Spring Boot 3.2, Java 17 |
| Security | Spring Security + JWT |
| Database | MySQL 8.0 + JPA/Hibernate |
| Cache | Redis |
| Storage | AWS S3 |
| Search | Elasticsearch 8 |
| AI | OpenAI GPT-4o |

## 프로젝트 구조

```
src/main/java/com/azazel/
├── config/          # SecurityConfig, S3Config, RedisConfig
├── controller/      # REST API 컨트롤러
├── domain/
│   ├── entity/      # JPA 엔티티
│   └── enums/       # 열거형
├── dto/
│   ├── request/     # 요청 DTO
│   └── response/    # 응답 DTO
├── exception/       # 전역 예외 처리
├── repository/      # Spring Data JPA
├── security/        # JWT 필터, UserDetails
└── service/         # 비즈니스 로직
```

## 주요 API

### 인증
| Method | URL | 설명 |
|--------|-----|------|
| POST | `/api/auth/signup` | 회원가입 |
| POST | `/api/auth/login` | 로그인 |
| POST | `/api/auth/refresh` | 토큰 재발급 |
| POST | `/api/auth/logout` | 로그아웃 |

### 작품
| Method | URL | 설명 |
|--------|-----|------|
| GET | `/api/projects` | 공개 작품 목록 |
| GET | `/api/projects/{id}` | 작품 상세 |
| GET | `/api/projects/my` | 내 작품 목록 |
| POST | `/api/projects` | 작품 생성 |
| PATCH | `/api/projects/{id}` | 작품 수정 |
| POST | `/api/projects/{id}/publish` | 작품 공개 |
| DELETE | `/api/projects/{id}` | 작품 삭제 |
| POST | `/api/projects/{id}/collaborators` | 협업자 추가 |

### 씬
| Method | URL | 설명 |
|--------|-----|------|
| GET | `/api/episodes/{id}/scenes` | 씬 목록 |
| POST | `/api/episodes/{id}/scenes` | 씬 생성 |
| PATCH | `/api/scenes/{id}` | 씬 수정 |
| DELETE | `/api/scenes/{id}` | 씬 삭제 |
| POST | `/api/scenes/{id}/choices` | 선택지 추가 |

### 에셋 (스프라이트·BGM·SE)
| Method | URL | 설명 |
|--------|-----|------|
| GET | `/api/projects/{id}/assets` | 에셋 목록 |
| POST | `/api/projects/{id}/assets` | 에셋 업로드 |
| DELETE | `/api/projects/{id}/assets/{assetId}` | 에셋 삭제 |

### AI
| Method | URL | 설명 |
|--------|-----|------|
| GET | `/api/ai/character-names` | 캐릭터 이름 추천 |
| POST | `/api/ai/check-story` | 스토리 오류 탐지 |
| POST | `/api/ai/generate-choices` | 랜덤 선택지 생성 |
| POST | `/api/ai/worldbuilding` | 세계관 설정 생성 |
| POST | `/api/ai/detect-flow` | 씬 흐름 이상 감지 |

## 로컬 실행

### 1. 인프라 실행
```bash
docker-compose up -d
```

### 2. 환경변수 설정 (.env 또는 IDE Run Config)
```
DB_USERNAME=root
DB_PASSWORD=password
JWT_SECRET=your-256-bit-secret-key-here-make-it-long
AWS_ACCESS_KEY=your-aws-access-key
AWS_SECRET_KEY=your-aws-secret-key
AWS_S3_BUCKET=your-bucket-name
OPENAI_API_KEY=sk-...
```

### 3. 서버 실행
```bash
./gradlew bootRun
```

서버: http://localhost:8080

## JSON 스토리 구조 예시

```json
{
  "sceneId": "scene_1",
  "dialogues": [
    {
      "character": "아리아",
      "text": "안녕, 오늘 날씨가 좋네요.",
      "spriteUrl": "https://...",
      "expression": "smile"
    }
  ],
  "scriptData": {
    "set": { "hp": 10, "flag_met_aria": true }
  }
}
```

## 씬 스크립트 함수 예시

```
set hp = 10
hp = hp - 1
if hp <= 0 → next: scene_dead
```

`scriptData` JSON 필드로 저장되며 프론트엔드 엔진이 해석합니다.
