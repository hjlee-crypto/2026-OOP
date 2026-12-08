package Boundary;

import java.util.List;
import java.util.Optional;

/** Boundary가 사용하는 기능 계약. 실제 Controller 호출은 Adapter에서 처리한다. */
public interface UiController {
    enum Status { SUCCESS, FAILED, UNAVAILABLE, LOGIN_REQUIRED, ALREADY_SUBSCRIBED }

    Status login(String id, String password);
    Status logOut();
    Status createAccount(String id, String nickname, String password);
    Status deleteAccount();
    boolean isLoggedIn();
    Optional<List<SearchResult>> search(String keyword);
    Status play(String videoId);
    String channelName(String channelId);
    int subscriberCount(String channelId);
    boolean isSubscribed(String channelId);
    Status subscribe(String channelId);
}
