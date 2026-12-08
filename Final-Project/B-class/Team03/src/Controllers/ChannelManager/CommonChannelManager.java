package Controllers.ChannelManager;

import Controllers.LogPrintable;
import Controllers.AccountManager.CommonAccountManager;
import Controllers.DataManager.ChannelDataManager;
import Controllers.DataManager.SubscriptionDataManager;

import Entities.Account.Account;
import Entities.Channel;
import Entities.Subscription;
import Entities.Video.Video;

import java.util.List;

public abstract class CommonChannelManager
        implements ChannelInteractable, LogPrintable {

    protected final ChannelDataManager channelDataManager;
    protected final SubscriptionDataManager subscriptionDataManager;

    protected final CommonAccountManager<? extends Account> accountManager;

    public CommonChannelManager(
            ChannelDataManager channelDataManager,
            SubscriptionDataManager subscriptionDataManager,
            CommonAccountManager<? extends Account> accountManager) {

        this.channelDataManager = channelDataManager;
        this.subscriptionDataManager = subscriptionDataManager;
        this.accountManager = accountManager;
    }

    // 채널 ID를 통해 실제 채널 Entity 조회
    protected Channel getChannel(String channelId) {
        if (channelId == null || channelId.isBlank()) {
            return null;
        }

        return channelDataManager.getChannel(channelId);
    }

    // 현재 로그인한 계정 조회
    protected Account getCurrentAccount() {
        return accountManager.getCurrentAccount();
    }

    // 채널 이름 조회
    @Override
    public String getName(String channelId) {

        Channel channel = getChannel(channelId);

        if (channel == null) {
            return null;
        }

        return channel.getChannelName();
    }

    // 구독자 수 조회
    @Override
    public int getSubscription(String channelId) {

        Channel channel = getChannel(channelId);

        if (channel == null) {
            return 0;
        }

        return subscriptionDataManager
                .getSubscribers(channel)
                .size();
    }

    // 현재 계정의 구독 여부 확인
    @Override
    public boolean isSubscription(String channelId) {

        Channel channel = getChannel(channelId);
        Account account = getCurrentAccount();

        if (channel == null || account == null) {
            return false;
        }

        return subscriptionDataManager
                .getSubscription(account, channel) != null;
    }

    // 채널 구독
    @Override
    public boolean do_subscript(String channelId) {

        Channel channel = getChannel(channelId);
        Account account = getCurrentAccount();

        if (channel == null || account == null) {
            printErrorLog("Channel or account does not exist.");
            return false;
        }

        if (isSubscription(channelId)) {
            printInformation("Already subscribed.");
            return false;
        }

        Subscription subscription = new Subscription(account, channel);

        if (!subscriptionDataManager.addSubscription(account, channel)) {
            printErrorLog("Subscription failed.");
            return false;
        }

        account.addSubscription(subscription);

        printLog("Subscription successful: " + channel.getChannelName());

        return true;
    }

    // 채널 구독 취소
    @Override
    public boolean cancel_subscript(String channelId) {

        Channel channel = getChannel(channelId);
        Account account = getCurrentAccount();

        if (channel == null || account == null) {
            return false;
        }

        Subscription subscription =
                subscriptionDataManager.getSubscription(account, channel);

        if (subscription == null) {
            printInformation("Subscription does not exist.");
            return false;
        }

        if (!subscriptionDataManager.removeSubscription(account, channel)) {
            return false;
        }

        account.removeSubscription(subscription);

        printLog("Subscription canceled: " + channel.getChannelName());

        return true;
    }

    // 채널 영상 목록 조회
    @Override
    public List<Video> getVideos(String channelId) {

        Channel channel = getChannel(channelId);

        if (channel == null) {
            return List.of();
        }

        return channel.getVideos();
    }
}