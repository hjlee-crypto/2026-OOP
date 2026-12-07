package subway.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonTest {

    @Test
    @DisplayName("Map·List·문자열·숫자를 JSON으로 바꾸고 특수문자를 이스케이프한다")
    void write() {
        String json = Json.write(Json.obj("name", "\"BMT\"\n", "price", 6900, "ok", true,
                "list", List.of(1, "a"), "none", null, "tag", "<b>"));
        assertEquals("{\"name\":\"\\\"BMT\\\"\\n\",\"price\":6900,\"ok\":true,"
                + "\"list\":[1,\"a\"],\"none\":null,\"tag\":\"\\u003cb>\"}", json);
    }

    @Test
    @DisplayName("폼 데이터: 같은 이름 여러 값, 한글 디코딩, 기본값")
    void formData() {
        FormData form = FormData.parse("VEGETABLE=%EC%96%91%EC%83%81%EC%B6%94&VEGETABLE=%ED%86%A0%EB%A7%88%ED%86%A0&n=3", "x=");
        assertEquals(List.of("양상추", "토마토"), form.getAll("VEGETABLE"));
        assertEquals(3, form.getInt("n"));
        assertEquals(-1, form.getInt("coupon", -1));
        assertEquals("기본", form.getOrDefault("x", "기본"));
    }
}
