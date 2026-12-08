package Controllers.Server;

import Controllers.AccountManager.CommonAccountManager;
import Controllers.DataManager.AccountDataManager;
import Controllers.DataManager.VideoDataManager;
import Controllers.DataManager.ChannelDataManager;
import Controllers.DataManager.SubscriptionDataManager;
import Controllers.AccountManager.OurAccountManager;
import Controllers.VideoManager.CommonVideoManager;
import Controllers.VideoManager.MainVideoManager;
import Controllers.ChannelManager.CommonChannelManager;
import Controllers.ChannelManager.MainChannelManager;
import Controllers.Platform.CommonPlatform;
import Controllers.Platform.MainPlatform;
import Entities.Video.Video;
import Entities.Account.OurAccount;


public class MainServer extends CommonServer {
    private MainPlatform<OurAccount, Video> platform;

    @Override
    public boolean connect() {

        AccountDataManager<OurAccount> accountDataManager =
                new AccountDataManager<>();

        VideoDataManager<Video> videoDataManager =
                new VideoDataManager<>();

        ChannelDataManager channelDataManager =
                new ChannelDataManager();

        SubscriptionDataManager subscriptionDataManager =
                new SubscriptionDataManager();

        OurAccountManager accountManager =
                new OurAccountManager(accountDataManager);

        CommonVideoManager<Video> videoManager =
                new MainVideoManager<>(videoDataManager);

        CommonChannelManager channelManager =
                new MainChannelManager(
                        channelDataManager,
                        subscriptionDataManager,
                        accountManager
                );

        // 서버 연결 직후 초기 데이터 자동 생성
        new InitialDataLoader(
                accountManager,
                channelDataManager,
                videoDataManager,
                subscriptionDataManager
        ).load();

        platform = new MainPlatform<>(
                accountManager,
                videoManager,
                channelManager
        );

        return true;
    }

    @Override
    public boolean getConnectStatus() {
        return platform != null;
    }

    @Override
    public CommonPlatform<?, ?> getConnectedPlatform() {
        return platform;
    }
}