package Controllers.Server;

import Controllers.LogPrintable;
import Controllers.Platform.CommonPlatform;
import Entities.Account.Account;
import Entities.Video.Video;

// 서버(Controller)들의 기본 기능을 정의합니다. 때문에 abstract class를 사용합니다.
public abstract class CommonServer implements LogPrintable {
    // Entity 클래스 확인하고 자료형 변경할 것

    //해당 함수를 오버라이딩해서 어떤 platform에 접근할 지 설정할 수 있습니다.
    public abstract boolean connect();

    // 서버 응답 여부를 출력하는 함수입니다.
    // LogPrintable의 print 함수를 오버라이딩하면 출력할 방식을 변경할 수 있습니다.
    public void ping(){
        printLog("pong");
    }

    public abstract boolean getConnectStatus();

    public abstract CommonPlatform<?, ?> getConnectedPlatform();
}
