// 경로: src/com/library/Main.java
package com.library;

import com.library.config.DataInitializer;
import com.library.policy.LateFeePolicyFactory;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.ui.ConsoleUI;
import com.library.ui.InputHandler;
import com.library.ui.OutputFormatter;

import java.util.Scanner;

/**
 * 애플리케이션 진입점 - 객체 조립(Composition Root)
 */
// [SOLID-DIP] 구체 클래스 생성과 의존성 연결은 여기서만 수행
public class Main {

    public static void main(String[] args) {
        // 1. Repository
        var bookRepository = new BookRepository();
        var memberRepository = new MemberRepository();
        var loanRepository = new LoanRepository();

        // 2. Policy
        var policyFactory = new LateFeePolicyFactory();

        // 3. Service
        var bookService = new BookService(bookRepository);
        var memberService = new MemberService(memberRepository, loanRepository);
        var loanService = new LoanService(bookRepository, memberRepository, loanRepository, policyFactory);

        // 4. 초기 데이터
        new DataInitializer(bookService, memberService, loanService).initialize();

        // 5. UI
        try (Scanner scanner = new Scanner(System.in)) {
            var ui = new ConsoleUI(bookService, memberService, loanService,
                    new InputHandler(scanner), new OutputFormatter());
            ui.run();
        }
    }
}
