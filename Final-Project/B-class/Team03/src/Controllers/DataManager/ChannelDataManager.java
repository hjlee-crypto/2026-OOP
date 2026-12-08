
package Controllers.DataManager;

import Entities.Channel;
import Entities.Account.Account;

import java.util.List;

public class ChannelDataManager
        extends CommonDataManager<Channel> {

    // 채널 ID로 조회
    public Channel getChannel(String channelId) {
        for (Channel channel : data) {
            if (channel.getId().equals(channelId))
                return channel;
        }

        return null;
    }

    // 채널 등록
    public boolean addChannel(Channel channel) {
        if (channel == null || getChannel(channel.getId()) != null)
            return false;

        return addData(channel);
    }

    // 채널 삭제
    public boolean removeChannel(String channelId) {
        Channel channel = getChannel(channelId);

        if (channel == null)
            return false;

        return removeData(channel);
    }

    // 채널명으로 검색
    public List<Channel> searchChannel(String keyword) {
        return getData(channel -> channel.matches(keyword));
    }

    // 소유자별 채널 조회
    public List<Channel> getChannelsByOwner(Account owner) {
        return getData(channel -> channel.getOwner().equals(owner));
    }

    // 소유자의 채널 개수
    public int getChannelCount(Account owner) {
        return getChannelsByOwner(owner).size();
    }
}
