package subway;

import subway.domain.user.Member;
import subway.domain.user.User;
import subway.exception.MemberException;
import subway.repository.DataStore;
import subway.ui.ConsoleInput;
import subway.ui.ModeFactory;

import java.nio.file.Path;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    /** 데이터 파일 위치: 프로젝트 폴더(실행 위치와 상관없이 찾음). 지우면 초기 데이터로 시작한다. */
    private static final Path DATA_FILE = ProjectPaths.root().resolve("subway-data.dat");

    public static void main(String[] args) {
        ConsoleInput input = new ConsoleInput(new Scanner(System.in));
        System.out.println("=== 서브웨이 모바일 주문 앱 ===");
        AppContext context = AppContext.create(input, new DataStore(DATA_FILE));

        try {
            while (true) {
                System.out.println("\n1. 로그인   2. 회원가입   3. 비회원 주문   0. 종료");
                System.out.println("(테스트 계정 - 고객: kim, lee / 매장: staff)");
                int choice = input.readInt("> ", 0, 3);
                if (choice == 0) {
                    break;
                }
                Optional<User> user = switch (choice) {
                    case 1 -> login(context, input);
                    case 2 -> signUp(context, input);
                    default -> Optional.of(context.getMemberService().createGuest());
                };
                if (user.isEmpty()) {
                    continue;
                }
                User u = user.get();
                System.out.println(u.getName() + "님 환영합니다. [" + u.getRoleLabel() + " 모드]");
                // 고객인지 직원인지 확인하지 않는다. User가 자기 종류를 알려주면 ModeFactory가 화면을 고른다.
                u.accept(new ModeFactory(context)).run();
                context.save();
            }
        } catch (NoSuchElementException e) {
            // 입력 스트림 종료 (테스트용 파일 입력 등)
        }
        context.save();
        System.out.println("프로그램을 종료합니다.");
    }

    private static Optional<User> login(AppContext context, ConsoleInput input) {
        String id = input.readLine("아이디 > ");
        Optional<User> user = context.getMemberService().login(id);
        if (user.isEmpty()) {
            System.out.println("  ! 존재하지 않는 아이디입니다.");
        }
        return user;
    }

    private static Optional<User> signUp(AppContext context, ConsoleInput input) {
        System.out.println("\n[회원가입]");
        String id = input.readLine("아이디 (영문·숫자 3~12자) > ");
        String name = input.readLine("이름 > ");
        try {
            Member customer = context.getMemberService().signUp(id, name);
            context.save();
            System.out.println("✔ 가입이 완료되었습니다. 신규 가입 10% 할인 쿠폰이 지급되었습니다.");
            return Optional.of(customer);
        } catch (MemberException e) {
            System.out.println("✖ " + e.getMessage());
            return Optional.empty();
        }
    }
}
