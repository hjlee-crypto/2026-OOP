package Boundary;

import Controllers.Platform.CommonPlatform;
import Entities.Video.Video;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** 확정된 Platform API를 Boundary의 기능 계약으로 변환한다. */
public final class ControllerAdapter implements UiController {
    private final CommonPlatform<?, ?> platform;

    public ControllerAdapter(CommonPlatform<?, ?> platform) {
        this.platform = Objects.requireNonNull(platform);
    }

    private Status status(boolean success) {
        return success ? Status.SUCCESS : Status.FAILED;
    }

    @Override
    public Status login(String id, String password) {
        return status(platform.logIn(id, password));
    }

    @Override
    public Status logOut() { return status(platform.logOut()); }

    @Override
    public boolean isLoggedIn() { return platform.isLogIn(); }

    @Override
    public Status deleteAccount() {
        if (!platform.isLogIn()) return Status.LOGIN_REQUIRED;
        return status(platform.deleteAccount());
    }

    @Override
    public Status createAccount(String id, String nickname, String password) {
        return status(platform.createAccount(id, nickname, password));
    }

    @Override
    public Optional<List<SearchResult>> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return Optional.of(List.of());
        String query = keyword.trim();
        List<SearchResult> results = new ArrayList<>();
        Map<String, String> channels = new LinkedHashMap<>();

        // Platform.search는 영상 제목, 설명, 태그를 검색한다.
        // 검색된 영상의 채널은 실제 Entity의 고유 ID로 중복 없이 표시한다.
        for (Video video : platform.search(query)) {
            if (video == null || video.getChannel() == null) continue;
            String channelId = video.getChannel().getId();
            String name = platform.getName(channelId);
            if (name == null) continue;
            results.add(new SearchResult(SearchResult.Kind.VIDEO,
                    video.getId(), video.getTitle(), channelId, name));
            channels.putIfAbsent(channelId, name);
        }

        // 별도 채널명 검색 API가 없으므로 채널 ID 직접 조회도 지원한다.
        String directId = query.toUpperCase(Locale.ROOT);
        String directName = platform.getName(directId);
        if (directName != null) channels.putIfAbsent(directId, directName);

        channels.forEach((id, name) -> results.add(new SearchResult(
                SearchResult.Kind.CHANNEL, id, name, id, name)));
        return Optional.of(List.copyOf(results));
    }

    @Override
    public Status play(String videoId) {
        return playById(platform, videoId);
    }

    // 와일드카드의 실제 영상 타입을 유지하므로 강제 캐스팅이 필요 없다.
    private static <V extends Video> Status playById(CommonPlatform<?, V> p, String id) {
        V video = p.getVideo(id);
        if (video == null) return Status.FAILED;
        p.play(video);
        return Status.SUCCESS;
    }

    @Override
    public String channelName(String channelId) { return platform.getName(channelId); }

    @Override
    public int subscriberCount(String channelId) { return platform.getSubscription(channelId); }

    @Override
    public boolean isSubscribed(String channelId) { return platform.isSubscription(channelId); }

    @Override
    public Status subscribe(String channelId) {
        if (!platform.isLogIn()) return Status.LOGIN_REQUIRED;
        if (platform.getName(channelId) == null) return Status.FAILED;
        if (platform.isSubscription(channelId)) return Status.ALREADY_SUBSCRIBED;
        return status(platform.do_subscript(channelId));
    }
}
