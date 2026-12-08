package Controllers.Server;

import Controllers.LogPrintable;
import Controllers.AccountManager.OurAccountManager;
import Controllers.DataManager.ChannelDataManager;
import Controllers.DataManager.SubscriptionDataManager;
import Controllers.DataManager.VideoDataManager;

import Entities.Account.OurAccount;
import Entities.Channel;
import Entities.Video.NormalVideo;
import Entities.Video.ShortsVideo;
import Entities.Video.Video;

// MVP 실행(서버 연결) 직후 테스트용 초기 데이터를 자동으로 생성하는 클래스
// - 모든 값은 가상의 예시 데이터입니다.
// - 관계 반영(채널-영상, 계정-구독)은 DataManager가 처리하므로 여기서는 중복 호출하지 않습니다.
public class InitialDataLoader implements LogPrintable {

    // 모든 초기 계정의 공통 테스트 비밀번호
    public static final String DEFAULT_PASSWORD = "test1234!";

    private final OurAccountManager accountManager;
    private final ChannelDataManager channelDataManager;
    private final VideoDataManager<Video> videoDataManager;
    private final SubscriptionDataManager subscriptionDataManager;

    public InitialDataLoader(
            OurAccountManager accountManager,
            ChannelDataManager channelDataManager,
            VideoDataManager<Video> videoDataManager,
            SubscriptionDataManager subscriptionDataManager) {

        this.accountManager = accountManager;
        this.channelDataManager = channelDataManager;
        this.videoDataManager = videoDataManager;
        this.subscriptionDataManager = subscriptionDataManager;
    }

    // 초기 데이터 전체 생성
    public void load() {

        // 이미 데이터가 있으면 다시 만들지 않음
        if (channelDataManager.getDataCount() > 0) {
            printInformation("Initial data already exists. Skipped.");
            return;
        }

        createAccounts();
        createChannels();
        createVideos();
        createSubscriptions();

        printInformation("Initial data loaded: "
                + "channels=" + channelDataManager.getDataCount()
                + ", videos=" + videoDataManager.getDataCount()
                + ", subscriptions=" + subscriptionDataManager.getDataCount());
    }

    // -------------------------
    // 1. 계정 (8개)
    // -------------------------
    private void createAccounts() {
        // 비밀번호 해시는 OurAccountManager의 PBKDF2 로직을 그대로 사용
        accountManager.createAccount("cookmaster", "요리하는곰", DEFAULT_PASSWORD);
        accountManager.createAccount("codingcat", "코딩고양이", DEFAULT_PASSWORD);
        accountManager.createAccount("trailwalker", "산책하는여우", DEFAULT_PASSWORD);
        accountManager.createAccount("pixelgamer", "픽셀게이머", DEFAULT_PASSWORD);
        accountManager.createAccount("melodybox", "멜로디상자", DEFAULT_PASSWORD);
        accountManager.createAccount("fitnessday", "매일운동", DEFAULT_PASSWORD);
        accountManager.createAccount("viewer01", "시청자하나", DEFAULT_PASSWORD);
        accountManager.createAccount("viewer02", "시청자둘", DEFAULT_PASSWORD);
    }

    private OurAccount account(String id) {
        return accountManager.getAccount(id);
    }

    // -------------------------
    // 2. 채널 (6개)
    // -------------------------
    private void createChannels() {
        addChannel("C1", "곰셰프의 자취요리", "cookmaster");
        addChannel("C2", "코딩고양이 개발일지", "codingcat");
        addChannel("C3", "여우의 국내여행", "trailwalker");
        addChannel("C4", "픽셀 게임 리뷰", "pixelgamer");
        addChannel("C5", "멜로디상자 피아노", "melodybox");
        addChannel("C6", "10분 홈트레이닝", "fitnessday");
    }

    private void addChannel(String channelId, String name, String ownerId) {
        OurAccount owner = account(ownerId);

        if (owner == null) {
            printErrorLog("Channel owner not found: " + ownerId);
            return;
        }

        channelDataManager.addChannel(new Channel(channelId, name, owner));
    }

    // -------------------------
    // 3. 영상 (12개: 일반 6 + 쇼츠 6)
    // -------------------------
    private void createVideos() {
        addVideo(new NormalVideo("5분 완성 계란볶음밥",
                        "자취생을 위한 초간단 볶음밥 레시피", ch("C1")),
                128, "요리", "자취", "볶음밥");
        addVideo(new ShortsVideo("라면 더 맛있게 끓이는 법",
                        "물 조절 하나로 달라지는 라면", ch("C1")),
                342, "요리", "라면");

        addVideo(new NormalVideo("자바 상속 30분 정리",
                        "추상 클래스와 인터페이스 차이를 예제로 설명", ch("C2")),
                215, "Java", "OOP", "프로그래밍");
        addVideo(new ShortsVideo("ECB 패턴 1분 요약",
                        "Entity, Control, Boundary 한 번에 이해하기", ch("C2")),
                97, "Java", "설계");

        addVideo(new NormalVideo("가을 둘레길 걷기 브이로그",
                        "단풍이 예쁜 둘레길 코스 소개", ch("C3")),
                64, "여행", "브이로그");
        addVideo(new ShortsVideo("바다 일출 타임랩스",
                        "새벽 바닷가 일출 30초", ch("C3")),
                180, "여행", "풍경");

        addVideo(new NormalVideo("인디 게임 TOP 5 리뷰",
                        "올해 즐겨 한 인디 게임 다섯 가지", ch("C4")),
                256, "게임", "리뷰");
        addVideo(new ShortsVideo("보스전 노데미지 클리어",
                        "가상의 액션 게임 보스전 하이라이트", ch("C4")),
                411, "게임", "하이라이트");

        addVideo(new NormalVideo("잔잔한 피아노 모음 1시간",
                        "공부할 때 듣기 좋은 피아노 연주", ch("C5")),
                533, "음악", "피아노", "공부");
        addVideo(new ShortsVideo("동요를 재즈로 편곡해 보기",
                        "익숙한 멜로디의 재즈 버전", ch("C5")),
                89, "음악", "재즈");

        addVideo(new NormalVideo("10분 전신 스트레칭",
                        "아침에 하기 좋은 스트레칭 루틴", ch("C6")),
                301, "운동", "스트레칭", "홈트");
        addVideo(new ShortsVideo("하루 1분 플랭크 챌린지",
                        "매일 1분 플랭크로 코어 강화", ch("C6")),
                152, "운동", "챌린지");
    }

    private Channel ch(String channelId) {
        return channelDataManager.getChannel(channelId);
    }

    // 태그와 조회수를 설정한 뒤 VideoDataManager에 등록
    // (addVideo 내부에서 channel.addVideo가 호출되므로 별도 호출하지 않음)
    private void addVideo(Video video, int viewCount, String... tags) {
        if (video.getChannel() == null) {
            printErrorLog("Channel not found for video: " + video.getTitle());
            return;
        }

        for (String tag : tags) {
            video.addTag(tag);
        }

        for (int i = 0; i < viewCount; i++) {
            video.increaseViewCount();
        }

        videoDataManager.addVideo(video);
    }

    // -------------------------
    // 4. 구독 (12개)
    // -------------------------
    private void createSubscriptions() {
        subscribe("viewer01", "C1");
        subscribe("viewer01", "C2");
        subscribe("viewer01", "C5");
        subscribe("viewer02", "C3");
        subscribe("viewer02", "C4");
        subscribe("viewer02", "C6");
        subscribe("codingcat", "C1");
        subscribe("codingcat", "C4");
        subscribe("cookmaster", "C2");
        subscribe("trailwalker", "C5");
        subscribe("pixelgamer", "C2");
        subscribe("melodybox", "C6");
    }

    // SubscriptionDataManager.addSubscription 내부에서
    // Subscription 생성 + user.addSubscription까지 처리됨
    private void subscribe(String userId, String channelId) {
        OurAccount user = account(userId);
        Channel channel = ch(channelId);

        if (user == null || channel == null) {
            printErrorLog("Subscription skipped: " + userId + " -> " + channelId);
            return;
        }

        subscriptionDataManager.addSubscription(user, channel);
    }
}