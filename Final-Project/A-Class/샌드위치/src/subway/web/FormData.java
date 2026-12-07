package subway.web;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 브라우저가 보낸 "a=1&b=2&b=3" 형식(URL 인코딩 폼, 쿼리 문자열)을 읽는다.
 * 같은 이름이 여러 번 오면(예: 야채 여러 개) 모두 모아 둔다.
 */
public final class FormData {

    private final Map<String, List<String>> values;

    private FormData(Map<String, List<String>> values) {
        this.values = values;
    }

    public static FormData parse(String... encodedParts) {
        Map<String, List<String>> values = new LinkedHashMap<>();
        for (String encoded : encodedParts) {
            if (encoded == null || encoded.isBlank()) {
                continue;
            }
            for (String pair : encoded.split("&")) {
                if (pair.isEmpty()) {
                    continue;
                }
                int eq = pair.indexOf('=');
                String key = decode(eq < 0 ? pair : pair.substring(0, eq));
                String value = eq < 0 ? "" : decode(pair.substring(eq + 1));
                values.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
            }
        }
        return new FormData(values);
    }

    private static String decode(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    /** 필수 값. 없으면 400 오류 */
    public String get(String key) {
        List<String> list = values.get(key);
        if (list == null || list.isEmpty() || list.get(0).isBlank()) {
            throw new ApiException(400, "'" + key + "' 값이 필요합니다.");
        }
        return list.get(0).trim();
    }

    public String getOrDefault(String key, String defaultValue) {
        List<String> list = values.get(key);
        return list == null || list.isEmpty() || list.get(0).isBlank() ? defaultValue : list.get(0).trim();
    }

    public List<String> getAll(String key) {
        return values.getOrDefault(key, List.of()).stream().filter(v -> !v.isBlank()).toList();
    }

    public int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ApiException(400, "'" + key + "'는 숫자여야 합니다.");
        }
    }

    public int getInt(String key, int defaultValue) {
        return getOrDefault(key, null) == null ? defaultValue : getInt(key);
    }
}
