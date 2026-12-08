# UML 클래스 다이어그램

GitHub에서 이 파일을 열면 아래 다이어그램이 그림으로 보입니다. (Mermaid 문법)

```mermaid
classDiagram
    direction LR

    class Product {
        <<abstract>>
        -int id
        -String name
        -int price
        -int stock
        +getFinalPrice()* int
        +getTypeName()* String
        +getSummary() String
        +getDetail() String
        +hasStock(int quantity) boolean
        +decreaseStock(int quantity) boolean
        +increaseStock(int quantity) boolean
        +setName(String name) boolean
        +setPrice(int price) boolean
        +setStock(int stock) boolean
    }

    class NormalProduct {
        +getFinalPrice() int
        +getTypeName() String
    }

    class DiscountProduct {
        -int discountRate
        +getFinalPrice() int
        +getTypeName() String
        +getDetail() String
        +setDiscountRate(int rate) boolean
    }

    class ProductManager {
        -List~Product~ products
        -int nextId
        +addNormalProduct(...) Product
        +addDiscountProduct(...) Product
        +findById(int id) Product
        +getAllProducts() List~Product~
        +updateProduct(...) boolean
        +removeProduct(int id) Product
    }

    class CartItem {
        -Product product
        -int quantity
        +getSubtotal() int
        +setQuantity(int quantity) boolean
    }

    class Cart {
        -List~CartItem~ items
        +addProduct(Product p, int quantity) boolean
        +removeProduct(int productId) boolean
        +changeQuantity(int productId, int quantity) boolean
        +getTotalPrice() int
        +clear()
    }

    class OrderItem {
        -Product product
        -String productName
        -int unitPrice
        -int quantity
        +getSubtotal() int
        +restoreStock()
    }

    class Order {
        -int id
        -List~OrderItem~ items
        -LocalDateTime orderedAt
        -OrderStatus status
        +getTotalPrice() int
        +cancel() boolean
        +getDetail() String
    }

    class OrderStatus {
        <<enumeration>>
        ORDERED
        CANCELED
    }

    class OrderManager {
        -List~Order~ orders
        -int nextId
        +placeOrder(Cart cart) Order
        +findOutOfStockItem(Cart cart) CartItem
        +cancelOrder(int orderId) boolean
        +findById(int orderId) Order
    }

    class Main {
        +main(String[] args)
    }

    Product <|-- NormalProduct : 상속
    Product <|-- DiscountProduct : 상속
    ProductManager o-- Product : 관리
    Cart *-- CartItem : 포함
    CartItem --> Product : 참조
    Order *-- OrderItem : 포함
    OrderItem --> Product : 재고 복구
    Order --> OrderStatus
    OrderManager o-- Order : 관리
    OrderManager ..> Cart : 주문 시 사용
    Main --> ProductManager
    Main --> Cart
    Main --> OrderManager
```

## 관계 설명
| 관계 | 의미 |
| --- | --- |
| `Product` ◁— `NormalProduct`, `DiscountProduct` | 상속. 공통 필드와 재고 관리는 부모에, 가격 계산은 자식에 |
| `ProductManager` ◇— `Product` | 상품 목록을 보관하고 관리 |
| `Cart` ◆— `CartItem` —> `Product` | 장바구니 항목이 상품을 참조. 소계 계산 시 `getFinalPrice()` 호출 (다형성) |
| `Order` ◆— `OrderItem` —> `Product` | 주문 시점 가격을 저장하고, 취소 시 상품 재고 복구 |
| `OrderManager` ..> `Cart` | 주문할 때만 장바구니를 받아 사용 |
| `Main` —> 세 관리 객체 | 입력을 받아 각 객체에 처리를 맡김 |
