// 경로: src/com/library/test/TestRunner.java
package com.library.test;

import java.util.ArrayList;
import java.util.List;

/**
 * 순수 Java 테스트 실행기 - main으로 실행
 */
// [SOLID-SRP] 테스트 실행과 결과 집계만 담당
public class TestRunner {

    /** 테스트 하나 (이름 + 실행 코드) */
    public record TestCase(String name, Runnable body) {
    }

    /** 테스트 묶음 (스위트 이름 + 테스트 목록) */
    private record Suite(String name, List<TestCase> tests) {
    }

    public static void main(String[] args) {
        List<Suite> suites = List.of(
                new Suite("BookServiceTest", BookServiceTest.tests()),
                new Suite("MemberServiceTest", MemberServiceTest.tests()),
                new Suite("LoanServiceTest", LoanServiceTest.tests()),
                new Suite("LateFeeTest", LateFeeTest.tests())
        );

        int total = 0;
        int passed = 0;
        List<String> failures = new ArrayList<>();

        for (Suite suite : suites) {
            System.out.println("\n■ " + suite.name());
            for (TestCase test : suite.tests()) {
                total++;
                try {
                    test.body().run();
                    passed++;
                    System.out.println("  ✅ 통과  " + test.name());
                } catch (AssertionError e) {
                    failures.add(suite.name() + " > " + test.name());
                    System.out.println("  ❌ 실패 (" + e.getMessage() + ")  " + test.name());
                } catch (Throwable e) {
                    failures.add(suite.name() + " > " + test.name());
                    System.out.println("  ❌ 실패 (예상치 못한 예외 " + e.getClass().getSimpleName()
                            + ": " + e.getMessage() + ")  " + test.name());
                }
            }
        }

        System.out.println("\n══════════════════════════════════");
        System.out.printf("총 %d개 중 %d개 통과%n", total, passed);
        if (!failures.isEmpty()) {
            System.out.println("실패 목록:");
            failures.forEach(f -> System.out.println("  - " + f));
        }
    }
}
