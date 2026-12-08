
package Controllers.Platform;

import Controllers.AccountManager.CommonAccountManager;
import Controllers.AccountManager.OurAccountManager;
import Controllers.ChannelManager.CommonChannelManager;
import Controllers.VideoManager.CommonVideoManager;

import Entities.Account.Account;
import Entities.Video.Video;

import java.util.List;
import java.util.Objects;

// 각 Manager에 작업을 배분하는 메인 플랫폼입니다.
public class MainPlatform<
        AccountType extends Account,
        VideoType extends Video
        >
        extends CommonPlatform<AccountType, VideoType> {

    private final CommonAccountManager<AccountType> accountManager;
    private final CommonVideoManager<VideoType> videoManager;
    private final CommonChannelManager channelManager;

    // 필요한 Manager를 외부에서 주입받습니다.
    public MainPlatform(
            CommonAccountManager<AccountType> accountManager,
            CommonVideoManager<VideoType> videoManager,
            CommonChannelManager channelManager
    ) {
        this.accountManager = Objects.requireNonNull(accountManager);
        this.videoManager = Objects.requireNonNull(videoManager);
        this.channelManager = Objects.requireNonNull(channelManager);
    }

    // -------------------------
    // AccountManager
    // -------------------------

    @Override
    public boolean logIn(String id, String password) {
        return accountManager.logIn(id, password);
    }

    @Override
    public boolean logOut() {
        return accountManager.logOut();
    }

    @Override
    public boolean isLogIn() {
        return accountManager.isLogIn();
    }

    @Override
    public boolean createAccount(String id, String nickname, String password) {
        if(!accountManager.isPlatformAccount())
            return false;

        if(accountManager instanceof OurAccountManager ourAccountManager){
            return ourAccountManager.createAccount(id, nickname, password);
        }else
            return false;
    }

    @Override
    public boolean deleteAccount(){
        if(!accountManager.isPlatformAccount())
            return false;

        if(accountManager instanceof OurAccountManager ourAccountManager){
            return ourAccountManager.deleteAccount();
        }else
            return false;
    }

    @Override
    public boolean changePassword(String password) {
        return false;
    }

    // -------------------------
    // VideoManager
    // -------------------------

    @Override
    public void play(VideoType video) {
        videoManager.play(video);
    }

    @Override
    public List<VideoType> search(String keyword) {
        return videoManager.search(keyword);
    }

    @Override
    public List<VideoType> search(List<String> tags) {
        return videoManager.search(tags);
    }

    @Override
    public boolean upload(VideoType video) {
        return videoManager.upload(video);
    }

    // 영상 ID를 이용해 영상 정보를 조회합니다.
    public VideoType getVideo(String videoId) {
        return videoManager.getVideo(videoId);
    }

    // 영상의 태그를 출력하기 위한 형태로 반환합니다.
    public List<String> getFormattedTags(String videoId) {
        return videoManager.getFormattedTags(videoId);
    }

    // -------------------------
    // ChannelManager
    // -------------------------

    @Override
    public String getName(String channelId) {
        return channelManager.getName(channelId);
    }

    @Override
    public int getSubscription(String channelId) {
        return channelManager.getSubscription(channelId);
    }

    @Override
    public boolean isSubscription(String channelId) {
        return channelManager.isSubscription(channelId);
    }

    @Override
    public boolean do_subscript(String channelId) {
        return channelManager.do_subscript(channelId);
    }

    @Override
    public boolean cancel_subscript(String channelId) {
        return channelManager.cancel_subscript(channelId);
    }

    @Override
    public List<Video> getVideos(String channelId) {
        return channelManager.getVideos(channelId);
    }
}
