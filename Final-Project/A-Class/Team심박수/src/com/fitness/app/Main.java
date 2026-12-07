// 패키지 경로: src/com/fitness/app/Main.java
package com.fitness.app;

import com.fitness.repository.RecordRepository;
import com.fitness.service.ReportService;
import com.fitness.ui.ConsoleInput;
import com.fitness.ui.ConsoleUI;
import com.fitness.ui.swing.SwingUI;

import java.awt.GraphicsEnvironment;
import java.util.Scanner;

/**
 * 프로그램 진입점.
 *
 * 비즈니스 로직 없이 "필요한 객체를 만들어 연결하고(조립), 화면을 시작하는 것"만 한다.
 *  - 기본 실행           : GUI(Swing) 화면
 *  - --console 옵션 실행 : 콘솔 화면
 * 두 화면 모두 같은 RecordRepository·ReportService를 주입받아 사용한다.
 */
public class Main {

    public static void main(String[] args) {
        RecordRepository repository = new RecordRepository();
        ReportService reportService = new ReportService();

        boolean consoleMode = args.length > 0 && args[0].equals("--console");
        if (consoleMode || GraphicsEnvironment.isHeadless()) {   // 화면이 없는 환경이면 콘솔로
            try (Scanner scanner = new Scanner(System.in)) {
                new ConsoleUI(new ConsoleInput(scanner), repository, reportService).run();
            }
        } else {
            SwingUI.launch(repository, reportService);
        }
    }
}
