import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new java.io.PrintStream(System.err, true, StandardCharsets.UTF_8));
        Login login = new Login();
        ProductDB products = new ProductDB();
        try {
            InitialData.load(Path.of("src", "data"), login, products);
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("초기 데이터를 불러올 수 없습니다. " + error.getMessage());
            System.exit(1);
            return;
        }
        try (Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
            TerminalScreen.open();
            try {
                login.run(products, input);
            } finally {
                TerminalScreen.close();
            }
        }
    }
}