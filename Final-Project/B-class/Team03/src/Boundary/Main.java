package Boundary;

import Controllers.Platform.CommonPlatform;
import Controllers.Server.CommonServer;
import Controllers.Server.MainServer;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Server를 통해 Platform을 생성한 뒤 Boundary에 연결한다. */
public final class Main {
    public static void main(String[] args) {
        CommonServer server = new MainServer();
        if (!server.connect() || !server.getConnectStatus()) {
            System.out.println("서버 연결에 실패했습니다.");
            return;
        }
        CommonPlatform<?, ?> platform = server.getConnectedPlatform();
        if (platform == null) {
            System.out.println("플랫폼을 가져올 수 없습니다.");
            return;
        }
        run(new ControllerAdapter(platform));
    }

    public static void run(UiController controller) {
        try (Scanner input = new Scanner(System.in)) {
            Menu home = new Home(input, controller);
            home.showMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\n입력이 종료되었습니다.");
        }
    }
}
