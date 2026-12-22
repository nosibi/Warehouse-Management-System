# WMS Frontend (React + JavaScript, Vite)

## 실행
```powershell
cd frontend
npm install
npm run dev        # Vite가 터미널에 표시하는 주소 사용
```
Spring 서버(`localhost:8080`)를 먼저 띄우세요. `/api`, `/login`, `/logout`은 Vite가 8080으로 프록시합니다. 5173 포트가 이미 사용 중이면 Vite가 5174, 5175 등 다른 포트로 시작할 수 있습니다.
기본 관리자 계정은 백엔드 `AdminInitializer`가 만드는 `admin` 계정입니다.

## 로그인 연동
로그인 화면은 `/signin`이고, `POST /login`은 Spring Security의 formLogin 처리 경로입니다. 프론트는 성공 응답 204, 인증 실패 응답 401을 기대합니다. CSRF 쿠키가 없으면 공개 경로에 OPTIONS 요청을 보내고, 로그인 시 쿠키 값을 X-XSRF-TOKEN 헤더로 전달합니다.

## 구조
```
src/
  api.js        fetch 래퍼(세션 쿠키, CSRF, 캐시 미사용, 401 처리), 로그인/로그아웃
                MANAGER_PRODUCTS = 창고 담당자용 상품 목록 API 경로(백엔드와 다르면 여기만 수정)
  auth.jsx      로그인 사용자(GET /api/v1/members) 컨텍스트
  hooks.js      useWarehouses (관리자: 전체 창고 / 담당자: 권한 있는 창고, status 포함)
  Scene.jsx     창고 + 지게차 SVG 배경 일러스트
  App.jsx       라우팅 + 역할별 가드
  Layout.jsx    상단 내비게이션
  pages/        Login, Register, Home, Inventory, Movements, History, Products, Warehouses, Members, Me
```

## 홈 화면
로그인 후 홈에는 메뉴 선택 타일 대신 WMS의 역할과 업무 흐름을 소개하는 스크롤형 화면이 표시됩니다. 화면 상단의 메뉴를 누르면 재고, 입출고, 이력 등 해당 업무 화면으로 이동합니다.

## 역할별 메뉴
| 역할 | 메뉴 |
|---|---|
| ADMIN | 홈, 재고 현황, 입출고 이력, 상품·창고·회원 관리, 내 정보 |
| WAREHOUSE_MANAGER | 홈(담당 창고), 재고 현황, 입출고(등록→처리), 입출고 이력, 내 정보 |
| USER | 홈, 내 정보 |
