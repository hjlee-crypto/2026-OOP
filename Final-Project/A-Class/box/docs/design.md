# 객체지향 설계 자료

## 1. 클래스별 책임
| 패키지 | 클래스 | 책임 (하는 일) |
| --- | --- | --- |
| (기본) | `Main` | 메뉴 출력, 사용자 입력, 결과 메시지 출력. 기능 처리는 하지 않음 |
| product | `Product` | 상품 공통 정보(번호·이름·정가·재고), 재고 증감, 값 검사 |
| product | `NormalProduct` | 일반 상품 가격 규칙 (판매가 = 정가) |
| product | `DiscountProduct` | 할인 상품 가격 규칙 (판매가 = 정가 x (100 - 할인율) / 100) |
| product | `ProductManager` | 상품 목록 보관, 등록·조회·수정·삭제, 상품 번호 부여 |
| cart | `CartItem` | 담긴 상품 1종류와 수량, 소계 계산 |
| cart | `Cart` | 담기·제거·수량 변경·총액 계산, 재고 초과 방지 |
| order | `OrderStatus` | 주문 상태 (주문 완료 / 주문 취소) |
| order | `OrderItem` | 주문 시점의 이름·가격·수량 저장, 취소 시 재고 복구 |
| order | `Order` | 주문 1건, 총액 계산, 취소 처리 |
| order | `OrderManager` | 주문 생성(재고 확인·차감), 주문 목록, 주문 취소 |

## 2. OOP 4대 원리 적용
### 추상성
`Product`는 `abstract` 클래스입니다. "모든 상품은 판매가와 종류 이름이 있다"는 규약만 `getFinalPrice()`, `getTypeName()` 추상 메소드로 정하고, 계산 방법은 자식 클래스가 정합니다. `Product` 자체로는 객체를 만들 수 없으므로 "종류가 없는 상품"이 생기지 않습니다.

### 상속성
`NormalProduct`와 `DiscountProduct`는 `Product`를 상속합니다. 이름·가격·재고 필드와 재고 관리 메소드를 부모에 한 번만 작성하고 두 클래스가 재사용합니다. `DiscountProduct`는 할인율 필드만 추가합니다.

### 다형성
```java
// CartItem.java
public int getSubtotal() {
    return product.getFinalPrice() * quantity;
}
```
`product` 변수의 타입은 `Product`지만, 실제 객체가 `DiscountProduct`면 할인 가격이, `NormalProduct`면 정가가 계산됩니다. 상품 목록 출력(`Main.printProductList()`)도 같은 방식입니다. `DiscountProduct.getDetail()`은 부모의 `getDetail()`을 오버라이딩하여 할인율을 덧붙입니다.

**확장 예시:** "1+1 상품"을 추가하려면 `Product`를 상속한 새 클래스를 만들고 `getFinalPrice()`만 구현하면 됩니다. `Cart`, `Order`, `OrderManager`는 수정하지 않아도 됩니다.

### 은닉성
- 모든 필드는 `private`입니다.
- 재고는 `decreaseStock()`, `increaseStock()`으로만 바뀌고, 재고보다 많이 빼려 하면 값을 바꾸지 않고 `false`를 돌려줍니다.
- setter는 잘못된 값(0원 이하 가격, 빈 이름, 음수 재고)을 거부합니다.
- `getAllProducts()`, `getItems()`, `getAllOrders()`는 읽기 전용 리스트를 돌려주어 외부에서 목록을 직접 바꿀 수 없습니다.

## 3. 주요 기능의 실행 흐름
**주문하기**
1. `Main.placeOrder()` → 장바구니 출력, 주문 확인(y/n)
2. `OrderManager.placeOrder(cart)`
3. → `findOutOfStockItem(cart)`: 모든 항목에 `Product.hasStock()` 확인. 하나라도 부족하면 `null` 반환 (아무것도 바뀌지 않음)
4. → 각 항목 `Product.decreaseStock()` 후 `new OrderItem(...)`
5. → `new Order(...)`, 주문 목록에 추가, `cart.clear()`
6. `Main`이 결과(`Order` 또는 `null`)를 보고 메시지 출력

**주문 취소**
1. `Main.cancelOrder()` → `OrderManager.cancelOrder(id)`
2. → `Order.cancel()`: 이미 취소면 `false`
3. → 각 `OrderItem.restoreStock()` → `Product.increaseStock()`
4. → 상태를 `CANCELED`로 변경

## 4. 오류 처리 방식
수업에서 다룬 범위 안에서 팀원 모두가 이해하고 수정할 수 있도록 예외(`throw`, `try-catch`)를 사용하지 않았습니다.
- 객체의 메소드는 성공 여부를 `boolean`으로, 찾기·생성 결과는 객체 또는 `null`로 돌려줍니다.
- `Main`은 그 결과를 `if`로 확인해 오류 메시지를 출력합니다. 규칙 검사(객체)와 화면 출력(Main)의 책임이 나뉩니다.
- 숫자 입력은 `Main.isNumber()`가 한 글자씩 확인한 뒤 변환합니다.

## 5. SOLID 관점 검토
| 원칙 | 적용 |
| --- | --- |
| 단일 책임 (S) | 화면(Main), 상품 관리, 장바구니, 주문을 각각 다른 클래스가 담당 |
| 개방·폐쇄 (O) | 새 상품 종류는 `Product` 상속 클래스 추가만으로 가능, 기존 코드 수정 불필요 |
| 리스코프 치환 (L) | `Product` 자리에 어떤 자식 객체를 넣어도 장바구니·주문이 똑같이 동작 |

## 6. 설계 개선 이력 (초기 → 최종)
| 초기 설계 | 최종 설계 | 이유 |
| --- | --- | --- |
| 재고를 setter로만 변경 | `decreaseStock()` / `increaseStock()` 추가 | 재고 검사를 한 곳에 모으고, 주문·취소 코드가 재고 규칙을 몰라도 되도록 |
| 주문 상태를 문자열로 관리 | `OrderStatus` enum 추가 | 오타로 잘못된 상태가 들어가는 것을 방지 |
| `OrderItem`이 `Product`만 참조 | 주문 시점의 이름·가격을 따로 저장 | 주문 후 상품 가격이 수정되어도 과거 주문 금액이 바뀌지 않도록 |
| 오류를 예외(`throw`)로 처리 | `boolean`/`null` 반환 + `if` 검사 | 수업 범위 안에서 이해·수정 가능하도록, 출력 책임은 Main으로 분리 |
| 숫자 입력을 `try-catch`로 검사 | `isNumber()`로 검사 후 변환 | 예외 없이 잘못된 입력 처리 |
| 주문 시 재고를 하나씩 차감 | 먼저 전체 확인 후 한꺼번에 차감 | 중간에 재고가 부족하면 일부만 차감되는 문제 방지 |
