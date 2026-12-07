package subway.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import subway.AppContext;
import subway.repository.DataStore;
import subway.ui.ConsoleInput;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 실제로 웹 서버를 띄우고 브라우저처럼 요청을 보내 전체 흐름을 확인한다 */
class WebServerTest {

    @TempDir
    Path tempDir;

    private WebServer server;

    @BeforeEach
    void setUp() throws Exception {
        AppContext context = AppContext.create(new ConsoleInput(new Scanner("")),
                new DataStore(tempDir.resolve("data.dat")));
        server = new WebServer(context, 0, Path.of("web")); // 0 = 비어 있는 포트 자동 선택
        server.start();
    }

    @AfterEach
    void tearDown() {
        server.stop();
    }

    /** 쿠키(로그인 세션)를 기억하는 브라우저 한 개 */
    private HttpClient browser() {
        return HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    }

    private HttpResponse<String> get(HttpClient client, String path) throws Exception {
        return client.send(HttpRequest.newBuilder(uri(path)).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(HttpClient client, String path, String... keyValues) throws Exception {
        StringBuilder body = new StringBuilder();
        for (int i = 0; i < keyValues.length; i += 2) {
            if (body.length() > 0) {
                body.append('&');
            }
            body.append(URLEncoder.encode(keyValues[i], StandardCharsets.UTF_8)).append('=')
                    .append(URLEncoder.encode(keyValues[i + 1], StandardCharsets.UTF_8));
        }
        HttpRequest request = HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + server.getPort() + path);
    }

    @Test
    @DisplayName("고객 주문 → 매장 제조·완료 → 고객 화면에 완료 표시까지 웹으로 동작한다")
    void fullOrderFlow() throws Exception {
        HttpClient customer = browser();
        assertEquals(200, post(customer, "/api/login", "id", "lee").statusCode());
        HttpResponse<String> added = post(customer, "/api/cart/sandwich",
                "menu", "이탈리안 BMT", "size", "CM15", "BREAD", "화이트", "SAUCE", "랜치",
                "set", "WEDGE", "drink", "탄산음료 16oz", "side", "웨지감자");
        assertEquals(200, added.statusCode());
        assertTrue(added.body().contains("웨지감자 세트"));

        HttpResponse<String> receipt = post(customer, "/api/checkout",
                "dining", "TAKE_OUT", "coupon", "-1", "points", "0", "payment", "0");
        assertEquals(200, receipt.statusCode());
        assertTrue(receipt.body().contains("\"paid\":11000")); // 7,500 + 웨지감자 세트 3,500

        HttpClient staff = browser();
        post(staff, "/api/login", "id", "staff");
        HttpResponse<String> tickets = get(staff, "/api/store/orders");
        assertTrue(tickets.body().contains("세트 선택 : 웨지감자 세트 (탄산음료 16oz / 웨지감자)"));
        assertTrue(tickets.body().contains("포장"));
        assertEquals(200, post(staff, "/api/store/start", "id", "1").statusCode());
        assertEquals(200, post(staff, "/api/store/complete", "id", "1").statusCode());

        assertTrue(get(customer, "/api/orders").body().contains("\"state\":\"완료\""));
    }

    @Test
    @DisplayName("도메인 규칙 위반은 400과 함께 이유가 그대로 전달된다")
    void domainRuleMessage() throws Exception {
        HttpClient customer = browser();
        post(customer, "/api/login", "id", "kim");
        HttpResponse<String> response = post(customer, "/api/cart/sandwich",
                "menu", "잠봉", "size", "CM15", "BREAD", "화이트",
                "TOPPING", "에그마요", "TOPPING", "페퍼로니", "TOPPING", "아보카도", "TOPPING", "베이컨");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("최대 3개"));

        HttpResponse<String> noBread = post(customer, "/api/cart/sandwich", "menu", "잠봉", "size", "CM15");
        assertEquals(400, noBread.statusCode());
        assertTrue(noBread.body().contains("반드시 선택"));
    }

    @Test
    @DisplayName("로그인하지 않으면 401, 고객이 매장 기능을 쓰면 403")
    void permissions() throws Exception {
        HttpClient anonymous = browser();
        assertEquals(401, get(anonymous, "/api/cart").statusCode());

        HttpClient customer = browser();
        post(customer, "/api/login", "id", "lee");
        assertEquals(403, get(customer, "/api/store/orders").statusCode());

        HttpClient staff = browser();
        post(staff, "/api/login", "id", "staff");
        assertEquals(403, get(staff, "/api/cart").statusCode());
    }

    @Test
    @DisplayName("화면 파일을 제공하고, web 폴더 밖의 파일은 열어 주지 않는다")
    void staticFiles() throws Exception {
        HttpClient client = browser();
        HttpResponse<String> index = get(client, "/");
        assertEquals(200, index.statusCode());
        assertTrue(index.body().contains("app.js"));
        assertEquals(404, get(client, "/../pom.xml").statusCode());
        assertEquals(404, get(client, "/%2e%2e/pom.xml").statusCode());
    }
}
