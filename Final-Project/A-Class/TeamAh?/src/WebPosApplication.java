import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import cart.Cart;
import discount.NoDiscount;
import discount.PercentDiscount;
import payment.CardPayment;
import payment.CashPayment;
import payment.PaymentMethod;
import product.GeneralProduct;
import product.Product;
import product.RestrictedProduct;
import sale.SaleRecord;
import service.PosService;

import java.io.IOException;
import java.awt.Desktop;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Browser adapter that delegates POS operations to the existing PosService. */
public class WebPosApplication {
    private static final PosService pos = Main.createPosService();
    private static final Object lock = new Object();
    private static boolean percentDiscount;

    public static void main(String[] args) throws IOException {
        int port = 8765;
        for (int i = 0; i < args.length; i++) {
            if ("--port".equals(args[i]) && i + 1 < args.length) port = Integer.parseInt(args[++i]);
        }
        Path webRoot = Path.of(System.getProperty("pos.webRoot", "web-pos")).toAbsolutePath().normalize();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", exchange -> handle(exchange, webRoot));
        server.start();
        String url = "http://127.0.0.1:" + port;
        System.out.println("POS 웹 화면: " + url);
        if (Boolean.parseBoolean(System.getProperty("pos.openBrowser", "true")) && Desktop.isDesktopSupported()) {
            try { Desktop.getDesktop().browse(URI.create(url)); }
            catch (Exception e) { System.err.println("브라우저에서 " + url + " 을 열어 주세요."); }
        }
    }

    private static void handle(HttpExchange exchange, Path webRoot) throws IOException {
        String path = exchange.getRequestURI().getPath();
        try {
            if (path.startsWith("/api/")) {
                synchronized (lock) { api(exchange, path); }
            } else {
                serveFile(exchange, webRoot, path);
            }
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, Map.of("ok", false, "error", safeMessage(e)));
        } catch (Exception e) {
            sendJson(exchange, 500, Map.of("ok", false, "error", "요청 처리 중 오류가 발생했습니다."));
            e.printStackTrace(System.err);
        }
    }

    private static void api(HttpExchange x, String path) throws IOException {
        if ("GET".equals(x.getRequestMethod()) && "/api/state".equals(path)) {
            sendJson(x, 200, state());
            return;
        }
        if (!"POST".equals(x.getRequestMethod())) {
            sendJson(x, 405, Map.of("ok", false, "error", "지원하지 않는 요청입니다."));
            return;
        }
        Map<String, String> form = readForm(x);
        switch (path) {
            case "/api/scan" -> {
                pos.addToCart(required(form, "barcode"));
                sendJson(x, 200, Map.of("ok", true, "state", state()));
            }
            case "/api/lookup" -> {
                Product product = pos.findProduct(required(form, "barcode"));
                if (product == null) throw new IllegalArgumentException("등록되지 않은 상품입니다.");
                Map<String, Object> found = new LinkedHashMap<>();
                found.put("barcode", product.getBarcode());
                found.put("name", product.getName());
                found.put("price", product.getPrice());
                found.put("stock", product.getStock());
                found.put("discountable", product.isDiscountable());
                found.put("restricted", !product.canSell(false));
                sendJson(x, 200, Map.of("ok", true, "product", found));
            }
            case "/api/remove" -> {
                pos.removeFromCart(required(form, "barcode"));
                sendJson(x, 200, Map.of("ok", true, "state", state()));
            }
            case "/api/clear" -> {
                pos.clearCart();
                pos.setDiscountPolicy(new NoDiscount());
                percentDiscount = false;
                sendJson(x, 200, Map.of("ok", true, "state", state()));
            }
            case "/api/discount" -> {
                percentDiscount = Boolean.parseBoolean(form.getOrDefault("enabled", "false"));
                pos.setDiscountPolicy(percentDiscount ? new PercentDiscount() : new NoDiscount());
                sendJson(x, 200, Map.of("ok", true, "state", state()));
            }
            case "/api/pay/cash" -> {
                CashPayment payment = new CashPayment(parseInt(form, "received"));
                SaleRecord record = pos.checkout(payment, Boolean.parseBoolean(form.getOrDefault("adultConfirmed", "false")));
                percentDiscount = false;
                sendJson(x, 200, Map.of("ok", true, "state", state(), "receipt", receipt(record), "change", payment.getChange()));
            }
            case "/api/pay/card" -> {
                PaymentMethod payment = new CardPayment(required(form, "cardNumber"), pos.getCardServer());
                SaleRecord record = pos.checkout(payment, Boolean.parseBoolean(form.getOrDefault("adultConfirmed", "false")));
                percentDiscount = false;
                sendJson(x, 200, Map.of("ok", true, "state", state(), "receipt", receipt(record)));
            }
            case "/api/receipt" -> {
                int index = parseInt(form, "index");
                List<SaleRecord> records = pos.getSaleRecords();
                if (index < 0 || index >= records.size()) throw new IllegalArgumentException("영수증을 찾을 수 없습니다.");
                sendJson(x, 200, Map.of("ok", true, "receipt", receipt(records.get(index))));
            }
            default -> sendJson(x, 404, Map.of("ok", false, "error", "요청을 찾을 수 없습니다."));
        }
    }

    private static Map<String, Object> state() {
        List<Map<String, Object>> products = new ArrayList<>();
        for (Product p : pos.getProducts()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("barcode", p.getBarcode());
            item.put("name", p.getName());
            item.put("price", p.getPrice());
            item.put("stock", p.getStock());
            item.put("discountable", p.isDiscountable());
            item.put("restricted", !p.canSell(false));
            products.add(item);
        }
        Cart cart = pos.getCart();
        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = 0; i < cart.getSize(); i++) {
            Product p = cart.getProduct(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("barcode", p.getBarcode());
            item.put("name", p.getName());
            item.put("quantity", cart.getQuantity(i));
            item.put("unitPrice", p.getPrice());
            item.put("lineTotal", p.getPrice() * cart.getQuantity(i));
            item.put("restricted", !p.canSell(false));
            items.add(item);
        }
        List<Map<String, Object>> sales = new ArrayList<>();
        List<SaleRecord> records = pos.getSaleRecords();
        for (int i = 0; i < records.size(); i++) {
            SaleRecord r = records.get(i);
            Map<String, Object> sale = new LinkedHashMap<>();
            sale.put("index", i);
            sale.put("saleTime", r.getSaleTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            sale.put("itemDetails", r.getItemDetails());
            sale.put("subtotal", r.getSubtotal());
            sale.put("discountAmount", r.getDiscountAmount());
            sale.put("finalAmount", r.getFinalAmount());
            sale.put("paymentMethod", r.getPaymentMethod());
            sales.add(sale);
        }
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("products", products);
        s.put("items", items);
        s.put("count", items.stream().mapToInt(i -> (int) i.get("quantity")).sum());
        s.put("subtotal", pos.getSubtotal());
        s.put("discount", pos.getDiscountAmount());
        s.put("total", pos.getFinalAmount());
        s.put("discountEnabled", percentDiscount);
        s.put("sales", sales);
        s.put("totalSales", pos.getTotalSales());
        return s;
    }

    private static String receipt(SaleRecord r) {
        return "===== 판매 영수증 =====\n판매 시간: " + r.getSaleTime() + "\n--------------------\n"
                + r.getItemDetails() + "--------------------\n상품 총금액: " + r.getSubtotal() + "원\n할인금액: "
                + r.getDiscountAmount() + "원\n결제금액: " + r.getFinalAmount() + "원\n결제수단: "
                + r.getPaymentMethod() + "\n====================";
    }

    private static Map<String, String> readForm(HttpExchange x) throws IOException {
        String raw = new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> values = new LinkedHashMap<>();
        for (String pair : raw.split("&")) {
            if (pair.isEmpty()) continue;
            String[] parts = pair.split("=", 2);
            values.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    parts.length == 2 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "");
        }
        return values;
    }

    private static String required(Map<String, String> form, String name) {
        String value = form.get(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("필수 입력값이 없습니다.");
        return value.trim();
    }

    private static int parseInt(Map<String, String> form, String name) {
        try { return Integer.parseInt(required(form, name)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("숫자로 입력해 주세요."); }
    }

    private static void serveFile(HttpExchange x, Path root, String requestPath) throws IOException {
        String name = "/".equals(requestPath) ? "index.html" : requestPath.substring(1);
        Path file = root.resolve(name).normalize();
        if (!file.startsWith(root)) {
            byte[] notFound = "Not found".getBytes(StandardCharsets.UTF_8);
            x.sendResponseHeaders(404, notFound.length);
            x.getResponseBody().write(notFound);
            x.close();
            return;
        }
        String type = name.endsWith(".css") ? "text/css; charset=utf-8"
                : name.endsWith(".js") ? "application/javascript; charset=utf-8" : "text/html; charset=utf-8";
        x.getResponseHeaders().set("Content-Type", type);
        x.getResponseHeaders().set("Cache-Control", "no-store");
        byte[] bytes;
        if (Files.isRegularFile(file)) {
            bytes = Files.readAllBytes(file);
        } else {
            try (var resource = WebPosApplication.class.getResourceAsStream("/web-pos/" + name)) {
                if (resource == null) {
                    byte[] notFound = "Not found".getBytes(StandardCharsets.UTF_8);
                    x.sendResponseHeaders(404, notFound.length);
                    x.getResponseBody().write(notFound);
                    x.close();
                    return;
                }
                bytes = resource.readAllBytes();
            }
        }
        x.sendResponseHeaders(200, bytes.length);
        x.getResponseBody().write(bytes);
        x.close();
    }

    private static void sendJson(HttpExchange x, int status, Object value) throws IOException {
        byte[] bytes = json(value).getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        x.getResponseHeaders().set("Cache-Control", "no-store");
        x.sendResponseHeaders(status, bytes.length);
        x.getResponseBody().write(bytes);
        x.close();
    }

    private static String json(Object value) {
        if (value == null) return "null";
        if (value instanceof String s) return "\"" + escapeJson(s) + "\"";
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        if (value instanceof Map<?, ?> map) {
            List<String> pairs = new ArrayList<>();
            map.forEach((k, v) -> pairs.add(json(String.valueOf(k)) + ":" + json(v)));
            return "{" + String.join(",", pairs) + "}";
        }
        if (value instanceof Iterable<?> items) {
            List<String> values = new ArrayList<>();
            for (Object item : items) values.add(json(item));
            return "[" + String.join(",", values) + "]";
        }
        return json(value.toString());
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
                .replace("\r", "\\r").replace("\t", "\\t");
    }

    private static String safeMessage(IllegalArgumentException e) {
        return e.getMessage() == null ? "입력값을 확인해 주세요." : e.getMessage();
    }
}
