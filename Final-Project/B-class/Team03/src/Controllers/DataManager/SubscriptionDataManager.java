
package Controllers.DataManager;

import Entities.Subscription;
import Entities.Channel;
import Entities.Account.Account;

import java.util.List;

public class SubscriptionDataManager
        extends CommonDataManager<Subscription> {

    // 특정 사용자가 특정 채널을 구독하고 있는지 확인
    public boolean isSubscribed(Account user, Channel channel) {
        return getSubscription(user, channel) != null;
    }

    // 사용자와 채널을 이용한 구독 정보 조회
    public Subscription getSubscription(
            Account user, Channel channel) {

        for (Subscription subscription : data) {
            if (subscription.getUser().equals(user)
                    && subscription.getChannel().equals(channel)) {
                return subscription;
            }
        }

        return null;
    }

    // 구독 추가
    public boolean addSubscription(
            Account user, Channel channel) {

        if (user == null || channel == null)
            return false;

        if (isSubscribed(user, channel))
            return false;

        Subscription subscription =
                new Subscription(user, channel);

        if (!addData(subscription))
            return false;

        // Account Entity에도 구독 정보 반영
        user.addSubscription(subscription);

        return true;
    }

    // 구독 취소
    public boolean removeSubscription(
            Account user, Channel channel) {

        Subscription subscription =
                getSubscription(user, channel);

        if (subscription == null)
            return false;

        user.removeSubscription(subscription);

        return removeData(subscription);
    }

    // 사용자의 전체 구독 목록
    public List<Subscription> getSubscriptionsByUser(Account user) {
        return getData(subscription ->
                subscription.getUser().equals(user));
    }

    // 채널의 전체 구독자 목록
    public List<Account> getSubscribers(Channel channel) {
        return getData(subscription ->
                subscription.getChannel().equals(channel))
                .stream()
                .map(Subscription::getUser)
                .distinct()
                .toList();
    }

    // 채널의 구독자 수
    public int getSubscriberCount(Channel channel) {
        return getSubscribers(channel).size();
    }

    // 사용자가 구독한 채널 목록
    public List<Channel> getSubscribedChannels(Account user) {
        return getSubscriptionsByUser(user)
                .stream()
                .map(Subscription::getChannel)
                .distinct()
                .toList();
    }
}
