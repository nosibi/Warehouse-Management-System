# WMS 테스트

## 1. 테스트 시나리오 설계

- 회원, 상품, 창고, 재고 및 입출고 기능이 요구사항에 따라 동작하는지 확인한다.
- 정상적인 요청뿐만 아니라 비즈니스 규칙을 위반한 요청에 대해서도 예외가 발생하는지 확인한다.
- 입출고 처리 과정에서 예외가 발생하거나 동시 요청이 들어오더라도 재고 데이터의 정합성이 유지되는지 확인한다.
- 사용자 인증 여부와 역할, 창고 접근 권한에 따라 기능이 제한되는지 확인한다.

## 2. 테스트 환경

- Java 17, Spring Boot 4.1.1
- JUnit 5, AssertJ
- H2 Database (테스트 전용 데이터베이스)
- `@SpringBootTest`를 활용한 서비스 및 데이터베이스 통합 테스트
- MockMvc, Spring Security Test를 활용한 API 및 인증·인가 테스트

`test` 프로필을 사용하여 운영 데이터베이스와 테스트 환경을 분리하고, 필요한 회원과 상품, 창고 등의 데이터를 준비하여 각 테스트를 독립적으로 수행한다.

## 3. 테스트 구성

### 3.1 MemberServiceTest

- 사용자 등록, 승인, 조회, 수정, 탈퇴 및 역할과 창고 권한에 관한 기능을 테스트한다.
- 구성

| 테스트 메서드 | 내용                | 기대 결과 |
|---|-------------------|---|
| `registerUser` | 일반 사용자 등록         | USER 역할, PENDING 상태로 저장되며 비밀번호는 암호화되어 저장된다. |
| `registerAdmin` | 관리자 계정 등록         | ADMIN 역할, APPROVED 상태로 저장되며 비밀번호는 암호화되어 저장된다. |
| `approveUser` | 가입 대기 사용자 승인      | 사용자 상태가 APPROVED로 변경된다. |
| `changeMemberRole` | 사용자 역할 변경         | 허용된 역할 변경은 성공하고 잘못된 역할 변경은 거부된다. |
| `assignWarehouseToManager` | 창고 담당자에게 창고 권한 부여 | 권한이 부여되며 중복 부여 또는 잘못된 역할에 대한 권한 부여는 거부된다. |
| `depriveWarehouseManager` | 창고 권한 박탈          | 창고 권한이 UNAUTHORIZED로 변경되며 잘못된 권한 박탈은 거부된다. |
| `findMember` | 사용자 단건 조회          | 해당 사용자의 정보가 반환된다. |
| `findMemberList` | 사용자 목록 조회          | 사용자 목록과 페이징 정보가 반환된다. |
| `updateMember` | 사용자 정보 수정          | 수정한 정보가 반영된다. |
| `deleteMember` | 사용자 탈퇴             | 사용자 정보는 유지되고 상태가 WITHDRAWN으로 변경된다. |

### 3.2 ProductServiceTest

- 상품 등록, 수정, 조회 및 논리적 삭제 기능을 테스트한다.
- 구성

| 테스트 메서드 | 내용 | 기대 결과 |
|---|---|---|
| `registerProduct` | 상품 등록 | 상품 정보가 ACTIVE 상태로 저장된다. |
| `registerException` | 동일한 SKU로 상품 등록 | 중복 등록 예외가 발생한다. |
| `updateProduct` | 상품 정보 수정 | 수정한 상품 정보가 반영된다. |
| `deleteProduct` | 상품 삭제 | 상품 정보는 유지되고 상태가 INACTIVE로 변경된다. |
| `findProduct` | 상품 단건 조회 | 해당 상품 정보가 반환된다. |
| `findAllActiveProducts` | 활성 상품 목록 조회 | ACTIVE 상품만 반환되며 페이징 정보가 조회 조건과 일치한다. |

### 3.3 WarehouseServiceTest

- 창고 정보 관리와 창고 접근 권한에 관한 기능을 테스트한다.
- 구성

| 테스트 메서드 | 내용                 | 기대 결과 |
|---|--------------------|---|
| `registerWarehouse` | 창고 등록              | 창고 정보가 저장된다. |
| `updateWarehouse` | 창고 정보 수정           | 수정한 창고 정보가 반영된다. |
| `activateWarehouse` | 비활성 창고 활성화         | 창고 상태가 ACTIVE로 변경된다. |
| `deleteWarehouse` | 창고 삭제              | 창고 정보는 유지되고 상태가 INACTIVE로 변경된다. |
| `findAllWarehouse` | 관리자의 전체 창고 조회      | 등록된 모든 창고가 반환된다. |
| `findWarehouse` | 관리자와 창고 담당자의 창고 조회 | 접근 권한이 있는 사용자는 조회에 성공하고 권한이 없는 담당자는 조회에 실패한다. |

### 3.4 StockMovementServiceTest

- 입출고 요청의 처리와 취소, 재고 변경 및 트랜잭션에 관한 기능을 테스트한다.
- 구성

| 테스트 메서드 | 내용 | 기대 결과 |
|---|---|---|
| `processInboundStockMovementWithoutInventory` | 재고 정보가 없는 상품의 입고 처리 | 재고 정보가 새로 생성되고 입고 수량이 반영된다. |
| `processInboundStockMovementWithExistingInventory` | 기존 재고가 있는 상품의 입고 처리 | 기존 재고 수량이 입고 수량만큼 증가한다. |
| `processOutboundStockMovement` | 보유 수량 이내의 상품 출고 | 재고 수량이 출고 수량만큼 감소한다. |
| `processOutboundStockMovementWithoutInventory` | 재고가 존재하지 않는 상품의 출고 | 재고 조회 예외가 발생한다. |
| `processOutboundStockMovementWithInsufficientStock` | 보유 재고보다 많은 수량의 출고 | 재고 부족 예외가 발생하고 기존 재고가 유지된다. |
| `processCompletedStockMovement` | 이미 처리된 입출고 요청 재처리 | 예외가 발생하고 중복 처리가 방지된다. |
| `cancelStockMovement` | 등록된 입출고 요청 취소 후 처리 시도 | 상태가 CANCELLED로 변경되고 재고는 유지되며 이후 처리 요청은 거부된다. |
| `rollbackStockMovementWithInsufficientStock` | 여러 상품 중 일부 상품의 재고 부족으로 출고 실패 | 앞서 변경된 재고를 포함한 모든 재고 변경이 롤백되고 요청은 PENDING 상태로 유지된다. |

### 3.5 StockMovementConcurrencyTest

- 여러 사용자가 동시에 입출고 요청을 처리하거나 취소할 때 재고와 요청 상태가 일관되게 유지되는지 테스트한다.
- 구성

| 테스트 메서드 | 내용 | 기대 결과 |
|---|---|---|
| `sameStockMovementConcurrencyTest` | 동일한 입출고 요청에 대한 동시 처리 | 한 요청만 성공하고 재고는 한 번만 변경된다. |
| `differentStockMovementConcurrencyTest` | 재고 정보가 없는 동일 창고·상품에 대한 서로 다른 입고 요청 동시 처리 | 두 요청이 모두 처리되고 하나의 재고에 입고 수량이 모두 반영된다. |
| `outboundConcurrencyTest` | 초기 재고 10개인 상품에 대해 각각 7개씩 동시 출고 | 한 요청만 성공하고 재고 부족 예외가 발생하며 최종 재고는 3개로 유지된다. |
| `processAndCancelConcurrencyTest` | 동일한 입출고 요청에 대한 처리와 취소의 동시 실행 | 처리 또는 취소 중 하나만 성공하고 최종 요청 상태에 맞게 재고가 유지된다. |

### 3.6 InventoryServiceTest

- 창고 담당자의 권한 범위에 맞게 재고가 조회되는지 테스트한다.
- 구성

| 테스트 메서드 | 내용                          | 기대 결과                                    |
|---|-----------------------------|------------------------------------------|
| `findAccessibleInventory` | 담당 창고와 미담당 창고에 동일한 상품 재고 조회 | 권한이 있는 창고의 재고만 반환되며 권한이 없는 창고의 재고는 제외된다. |

### 3.7 SecurityTest

- Spring Security를 통한 로그인과 URL 및 메서드 기반 인가, CSRF 보호 기능을 테스트한다.
- 구성

| 테스트 메서드 | 내용 | 기대 결과 |
|---|---|---|
| `loginByAccountStatus` | 정상 계정, 미승인·탈퇴 계정 및 잘못된 비밀번호를 통한 로그인 | 승인된 계정의 정상 로그인은 204, 허용되지 않은 로그인은 401을 반환한다. |
| `denyUnauthorizedRequest` | 권한이 없는 역할로 보호된 API 접근 | 403 응답을 반환하고 요청한 작업이 실행되지 않는다. |
| `denyUnauthorizedServiceCall` | 권한이 없는 사용자로 인가가 적용된 서비스 메서드 호출 | 인가 예외가 발생하고 데이터가 변경되지 않는다. |

### 3.8 MemberControllerTest

- 회원가입 요청에서 아이디, 비밀번호 등 입력값에 대한 검증이 정상적으로 동작하는지 테스트한다.
- 구성

| 테스트 메서드 | 내용 | 기대 결과 |
|---|---|---|
| `registerMemberWithValidation` | 정상적인 회원가입 요청과 규칙에 맞지 않는 아이디·비밀번호 또는 필수 정보가 누락된 요청 | 정상 요청은 가입 대기 회원으로 등록되고 잘못된 요청은 오류 응답과 함께 등록이 거부된다. |