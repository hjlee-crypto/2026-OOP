package Entities;

import java.util.ArrayList;
import java.util.List;
import Entities.Account.Account;
import Entities.Video.Video;
import Entities.Interfaces.Identifiable;
import Entities.Interfaces.Searchable;

// 채널 정보를 관리하는 클래스
public class Channel implements Identifiable, Searchable {

    // 속성
    private final String channelId;
    private final String channelName;
    private final Account owner;
    private final List<Video> videos;

    // 생성자
    public Channel(String channelId, String channelName,
                   Account owner) {
        this.channelId = channelId;
        this.channelName = channelName;
        this.owner = owner;
        this.videos = new ArrayList<>();
    }

    // 채널 고유번호 반환
    @Override
    public String getId() {
        return channelId;
    }

    // 채널 이름 반환
    public String getChannelName() {
        return channelName;
    }

    // 채널주 반환
    public Account getOwner() {
        return owner;
    }

    // 영상 목록 반환
    public List<Video> getVideos() {
        return new ArrayList<>(videos);
    }

    // 영상 추가
    public void addVideo(Video video) {
        if (video.getChannel() == this && !videos.contains(video)) {
            videos.add(video);
        }
    }

    // 검색어 일치 여부 확인
    @Override
    public boolean matches(String keyword) {
        return channelName.toLowerCase()
                          .contains(keyword.toLowerCase());
    }
}