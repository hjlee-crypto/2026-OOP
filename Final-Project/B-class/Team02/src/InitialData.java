import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class InitialData {
    private static final Pattern CSV_FIELD =
            Pattern.compile("\\G(\"(?:[^\"]|\"\")*\"|[^\",\\r\\n]*)(,|\\r\\n|\\n|\\r|\\z)");

    private InitialData() {}

    static void load(Path folder, Login login, ProductDB products) throws IOException {
        read(folder.resolve("accounts.csv"), List.of("id", "password", "name"), row ->
                login.register(row.get(0), row.get(1), row.get(2)));

        read(folder.resolve("products.csv"), List.of("sellerId", "name", "price", "stock"), row -> {
            String seller = row.get(0).strip();
            if (!login.hasAccount(seller)) {
                throw new IllegalArgumentException("등록자 아이디가 초기 계정 목록에 없습니다. " + seller);
            }
            products.add(seller, row.get(1).strip(),
                    Integer.parseInt(row.get(2).strip()), Integer.parseInt(row.get(3).strip()));
        });
    }

    private static void read(Path file, List<String> header, Consumer<List<String>> add) throws IOException {
        String source = Files.readString(file, StandardCharsets.UTF_8).replaceFirst("^\\uFEFF", "");
        Matcher fields = CSV_FIELD.matcher(source);
        List<String> row = new ArrayList<>();
        int position = 0;
        int record = 1;
        while (position < source.length()) {
            String location = file + " " + record + "번째 레코드";
            if (!fields.find() || fields.start() != position || fields.end() == position) {
                throw new IllegalArgumentException(location + "의 쉼표와 큰따옴표를 확인하세요.");
            }
            String field = fields.group(1);
            row.add(field.startsWith("\"")
                    ? field.substring(1, field.length() - 1).replace("\"\"", "\"")
                    : field);
            position = fields.end();
            if (fields.group(2).equals(",")) {
                if (position != source.length()) continue;
                row.add("");
            }
            if (record == 1) {
                if (!row.equals(header)) throw new IllegalArgumentException(file + " 첫 줄의 열 이름을 확인하세요.");
            } else if (row.size() != 1 || !row.get(0).isBlank()) {
                apply(row, header.size(), location, add);
            }
            row.clear();
            record++;
        }
        if (record == 1) throw new IllegalArgumentException(file + " 첫 줄에 열 이름을 입력하세요.");
    }

    private static void apply(List<String> row, int columns, String location, Consumer<List<String>> add) {
        if (row.size() != columns) {
            throw new IllegalArgumentException(location + "의 열 개수를 확인하세요.");
        }
        try {
            add.accept(row);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(location + "의 가격과 재고를 정수로 입력하세요.", error);
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException(location + "을 확인하세요. " + error.getMessage(), error);
        }
    }
}