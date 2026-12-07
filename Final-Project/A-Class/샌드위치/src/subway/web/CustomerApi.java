package subway.web;

import subway.AppContext;
import subway.domain.discount.Coupon;
import subway.domain.menu.MenuCatalog;
import subway.domain.menu.MenuItem;
import subway.domain.menu.Sandwich;
import subway.domain.menu.SandwichMenu;
import subway.domain.menu.SandwichSize;
import subway.domain.menu.SetMenu;
import subway.domain.menu.SetType;
import subway.domain.menu.ingredient.Ingredient;
import subway.domain.menu.ingredient.IngredientType;
import subway.domain.order.Cart;
import subway.domain.order.DiningOption;
import subway.domain.order.Order;
import subway.domain.payment.PaymentMethod;
import subway.domain.payment.Rechargeable;
import subway.domain.user.Customer;
import subway.service.OrderService;

import java.util.List;
import java.util.function.Predicate;

/**
 * 고객 화면의 기능. 콘솔의 CustomerMode와 같은 일을 하지만 입력을 웹 요청으로 받는다.
 * 규칙 검사(재료 개수, 쿠폰 조건, 잔액 등)는 여기서 하지 않고 도메인 객체와 OrderService에 맡긴다.
 */
public class CustomerApi {

    private final AppContext context;
    private final MenuCatalog catalog;
    private final OrderService orderService;

    public CustomerApi(AppContext context) {
        this.context = context;
        this.catalog = context.getCatalog();
        this.orderService = context.getOrderService();
    }

    public void register(WebServer server) {
        server.route("GET", "/api/me", r -> {
            CustomerSession s = r.requireLogin().asCustomer();
            return JsonViews.me(s.getUser(), s.getCart().getTotalPrice());
        });

        server.route("GET", "/api/cart", r -> JsonViews.cart(r.requireLogin().asCustomer().getCart()));

        server.route("POST", "/api/cart/sandwich", r -> {
            Cart cart = r.requireLogin().asCustomer().getCart();
            cart.add(buildItem(r.form()));
            return JsonViews.cart(cart);
        });

        server.route("POST", "/api/cart/side", r -> {
            Cart cart = r.requireLogin().asCustomer().getCart();
            String name = r.form().get("name");
            cart.add(find(catalog.getSideItems(), s -> s.getName().equals(name), "사이드 메뉴 " + name));
            return JsonViews.cart(cart);
        });

        server.route("POST", "/api/cart/remove", r -> {
            Cart cart = r.requireLogin().asCustomer().getCart();
            cart.remove(r.form().getInt("index"));
            return JsonViews.cart(cart);
        });

        server.route("POST", "/api/checkout", r -> {
            CustomerSession s = r.requireLogin().asCustomer();
            Customer customer = s.getUser();
            DiningOption dining = parseEnum(DiningOption.class, r.form().get("dining"), "식사 방법");
            Coupon coupon = pick(customer.getUsableCoupons(), r.form().getInt("coupon", -1), "쿠폰");
            PaymentMethod payment = pick(customer.getPaymentMethods(), r.form().getInt("payment"), "결제 수단");
            if (payment == null) {
                throw new ApiException(400, "결제 수단을 선택해 주세요.");
            }
            Order order = orderService.placeOrder(customer, s.getCart(), dining, coupon,
                    r.form().getInt("points", 0), payment);
            context.save();
            return JsonViews.receipt(order);
        });

        server.route("GET", "/api/orders", r -> {
            Customer customer = r.requireLogin().asCustomer().getUser();
            List<Order> orders = orderService.findOrdersOf(customer);
            return orders.stream().sorted((a, b) -> b.getId() - a.getId()).map(JsonViews::orderSummary).toList();
        });

        server.route("POST", "/api/orders/cancel", r -> {
            Customer customer = r.requireLogin().asCustomer().getUser();
            Order order = orderService.findById(r.form().getInt("id"))
                    .orElseThrow(() -> new ApiException(404, "존재하지 않는 주문입니다."));
            orderService.cancel(order, customer); // 본인 주문인지, 취소 가능한 상태인지는 서비스와 상태 객체가 검사
            context.save();
            return JsonViews.orderSummary(order);
        });

        server.route("POST", "/api/charge", r -> {
            CustomerSession s = r.requireLogin().asCustomer();
            PaymentMethod method = pick(s.getUser().getPaymentMethods(), r.form().getInt("payment"), "결제 수단");
            if (!(method instanceof Rechargeable rechargeable)) {
                throw new ApiException(400, "충전할 수 없는 결제 수단입니다.");
            }
            rechargeable.charge(r.form().getInt("amount"));
            context.save();
            return JsonViews.me(s.getUser(), s.getCart().getTotalPrice());
        });
    }

    /** 화면에서 고른 값으로 샌드위치(또는 세트)를 만든다. 규칙 위반은 Sandwich가 예외로 알려준다. */
    private MenuItem buildItem(FormData form) {
        String menuName = form.get("menu");
        SandwichMenu menu = find(catalog.getSandwichMenus(), m -> m.getName().equals(menuName), "메뉴 " + menuName);
        SandwichSize size = parseEnum(SandwichSize.class, form.get("size"), "크기");

        Sandwich sandwich = new Sandwich(menu, size, catalog.getExclusionBaseIngredients());
        for (IngredientType type : IngredientType.values()) {
            for (String name : form.getAll(type.name())) {
                Ingredient ingredient = find(catalog.getIngredients(type), i -> i.getName().equals(name),
                        type.getLabel() + " " + name);
                sandwich.addIngredient(ingredient);
            }
        }
        sandwich.setToasted(Boolean.parseBoolean(form.getOrDefault("toasted", "false")));
        sandwich.validate(); // 빵 미선택 등은 여기서 거절

        String set = form.getOrDefault("set", "");
        if (set.isEmpty()) {
            return sandwich;
        }
        SetType setType = parseEnum(SetType.class, set, "세트");
        String drink = form.get("drink");
        String side = form.get("side");
        return new SetMenu(sandwich,
                find(catalog.getDrinks(), d -> d.getName().equals(drink), "음료 " + drink),
                find(catalog.getSetSides(setType), x -> x.getName().equals(side), "사이드 " + side));
    }

    private static <T> T find(List<T> list, Predicate<T> condition, String what) {
        return list.stream().filter(condition).findFirst()
                .orElseThrow(() -> new ApiException(400, what + "을(를) 찾을 수 없습니다."));
    }

    /** 목록에서 번호로 고른다. -1이면 선택 안 함(null) */
    private static <T> T pick(List<T> list, int index, String what) {
        if (index == -1) {
            return null;
        }
        if (index < 0 || index >= list.size()) {
            throw new ApiException(400, what + " 선택이 올바르지 않습니다.");
        }
        return list.get(index);
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String value, String what) {
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            throw new ApiException(400, what + " 값이 올바르지 않습니다: " + value);
        }
    }
}
