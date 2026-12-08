package airline;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 아주 작은 테스트 도구 (외부 라이브러리 없이 JDK만으로 실행하기 위해 직접 만들었다).
 *
 *   test("이름", () -> { ... check(조건, "실패 시 메시지"); ... });
 *   AirlineException e = expectThrows(InvalidRequestException.class, () -> ...);
 */
public final class TestSupport {

    /** 테스트 본문. 예외를 던질 수 있는 람다로 작성한다. */
    @FunctionalInterface
    public interface Body {
        void run() throws Exception;
    }

    private static int passed;
    private static final List<String> failures = new ArrayList<>();

    /** 정적 메서드만 쓰는 클래스이므로 객체 생성을 막는다. */
    private TestSupport() {
    }

    /** 테스트 묶음 제목을 출력한다. */
    public static void section(String title) {
        System.out.println();
        System.out.println("== " + title);
    }

    /** 테스트 하나를 실행하고 통과/실패를 기록·출력한다. 실패해도 다음 테스트는 계속 실행한다. */
    public static void test(String name, Body body) {
        try {
            body.run();
            passed++;
            System.out.println("  PASS  " + name);
        } catch (AssertionError | Exception e) {
            failures.add(name + " → " + e);
            System.out.println("  FAIL  " + name);
            System.out.println("        " + e);
            StackTraceElement where = findTestLine(e);
            if (where != null) {
                System.out.println("        at " + where);
            }
        }
    }

    /** 조건이 거짓이면 message로 실패시킨다. */
    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /** 기대값과 실제값이 다르면 실패시킨다. */
    public static void equal(Object expected, Object actual, String what) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(what + ": 기대값 <" + expected + "> 실제값 <" + actual + ">");
        }
    }

    /** body가 type 예외를 던져야 통과. 던진 예외를 돌려주므로 메시지도 확인할 수 있다. */
    public static <T extends Throwable> T expectThrows(Class<T> type, Body body) {
        try {
            body.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return type.cast(t);
            }
            throw new AssertionError(type.getSimpleName() + "이(가) 나와야 하는데 " + t + "이(가) 나왔습니다.", t);
        }
        throw new AssertionError(type.getSimpleName() + "이(가) 나와야 하는데 아무 예외도 나오지 않았습니다.");
    }

    /** 결과 요약을 출력하고 실패 개수를 돌려준다 */
    public static int finish() {
        System.out.println();
        System.out.println("==================================================");
        System.out.printf("결과: %d개 통과, %d개 실패%n", passed, failures.size());
        failures.forEach(f -> System.out.println("  실패: " + f));
        System.out.println("==================================================");
        return failures.size();
    }

    /** 예외 발생 위치 중 테스트 파일의 줄을 찾는다. 실패 위치 출력용. */
    private static StackTraceElement findTestLine(Throwable e) {
        for (StackTraceElement element : e.getStackTrace()) {
            if (element.getClassName().startsWith("airline.") && element.getClassName().endsWith("Test")) {
                return element;
            }
        }
        return null;
    }
}
