import java.util.List;
import java.util.Scanner;

final class TerminalScreen {
    private static final String ESC = "\033[";
    private static final boolean ACTIVE = System.console() != null;
    private static final int COLUMNS = dimension("SHOP_COLUMNS", 80);
    private static final int ROWS = dimension("SHOP_ROWS", 25);

    private TerminalScreen() {}

    static void open() {
        if (ACTIVE) System.out.print(ESC + "?1049h");
    }

    static void close() {
        if (ACTIVE) System.out.print(ESC + "0m" + ESC + "?1049l");
    }

    static void show(String title, List<String> lines) {
        if (!ACTIVE) {
            System.out.println("\n=== " + title + " ===");
            lines.forEach(System.out::println);
            return;
        }
        int width = Math.min(COLUMNS - 2, Math.max(32, lines.stream()
                .mapToInt(TerminalScreen::width).max().orElse(0) + 6));
        String margin = " ".repeat(Math.max(0, (COLUMNS - width) / 2));
        String border = "─".repeat(width - 2);
        System.out.print(ESC + "2J" + ESC + "H");
        System.out.print("\n".repeat(Math.max(0, (ROWS - lines.size() - 6) / 2)));
        System.out.println(margin + "┌" + border + "┐");
        row(margin, width, title, true);
        System.out.println(margin + "├" + border + "┤");
        lines.forEach(text -> row(margin, width, text, false));
        System.out.println(margin + "└" + border + "┘");
    }

    static void options(List<String> lines) {
        if (!ACTIVE) {
            lines.forEach(System.out::println);
            return;
        }
        int longest = lines.stream().mapToInt(TerminalScreen::width).max().orElse(0);
        String margin = " ".repeat(Math.max(0, (COLUMNS - longest) / 2));
        System.out.println();
        lines.forEach(text -> System.out.println(margin + text));
    }

    static String read(Scanner input, String label) {
        System.out.flush();
        System.out.print((ACTIVE ? " ".repeat(Math.max(0, (COLUMNS - 32) / 2)) : "") + label + " > ");
        return input.nextLine().strip();
    }

    static String pause(Scanner input) {
        return ACTIVE ? read(input, "Enter 키로 돌아가기") : "";
    }

    static int catalogRows() {
        return ACTIVE ? Math.max(2, ROWS - 14) : Integer.MAX_VALUE;
    }

    private static void row(String margin, int width, String text, boolean title) {
        int inner = width - 4;
        StringBuilder clipped = new StringBuilder();
        int used = 0;
        for (int index = 0; index < text.length();) {
            int codePoint = text.codePointAt(index);
            int size = cellWidth(codePoint);
            if (used + size > inner) break;
            clipped.appendCodePoint(codePoint);
            used += size;
            index += Character.charCount(codePoint);
        }
        String value = clipped + " ".repeat(inner - used);
        if (title) value = ESC + "1;36m" + value + ESC + "0m";
        System.out.println(margin + "│ " + value + " │");
    }

    static int width(String text) {
        return text.codePoints().map(TerminalScreen::cellWidth).sum();
    }

    private static int cellWidth(int codePoint) {
        var script = Character.UnicodeScript.of(codePoint);
        return script == Character.UnicodeScript.HANGUL || script == Character.UnicodeScript.HAN
                || script == Character.UnicodeScript.HIRAGANA || script == Character.UnicodeScript.KATAKANA ? 2 : 1;
    }

    private static int dimension(String name, int fallback) {
        try {
            return Math.max(24, Math.min(250, Integer.parseInt(System.getenv(name))));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
