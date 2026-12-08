package Entities.Video;

import java.util.ArrayList;
import java.util.List;
import Entities.Channel;
import Entities.Interfaces.Identifiable;
import Entities.Interfaces.Searchable;

// 영상의 공통 정보와 기능을 관리하는 추상 클래스
public abstract class Video implements Identifiable, Searchable {

    // 영상 고유번호 생성을 위한 공통 변수
    private static int nextId = 1;

    // 속성
    private final String videoId;
    private final String title;
    private final String description;
    private final Channel channel;
    private final List<String> tags;
    private int viewCount;

    // 생성자
    public Video(String title, String description, Channel channel) {
        this.videoId = "V" + nextId++;
        this.title = title;
        this.description = description;
        this.channel = channel;
        this.tags = new ArrayList<>();
        this.viewCount = 0;
    }

    // 영상 고유번호 반환
    @Override
    public String getId() {
        return videoId;
    }

    // 영상 제목 반환
    public String getTitle() {
        return title;
    }

    // 영상 설명 반환
    public String getDescription() {
        return description;
    }

    // 채널 객체 반환
    public Channel getChannel() {
        return channel;
    }

    // 태그 목록 반환
    public List<String> getTags() {
        return new ArrayList<>(tags);
    }

    // 태그 추가
    public void addTag(String tag) {
        if (!tags.contains(tag)) {
            tags.add(tag);
        }
    }

    // 조회수 반환
    public int getViewCount() {
        return viewCount;
    }

    // 조회수 증가
    public void increaseViewCount() {
        viewCount++;
    }

    // 검색어 일치 여부 확인
    @Override
    public boolean matches(String keyword) {
        keyword = keyword.toLowerCase();

        if (title.toLowerCase().contains(keyword)
                || description.toLowerCase().contains(keyword)) {
            return true;
        }

        for (String tag : tags) {
            if (tag.toLowerCase().contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    // 영상 종류를 반환하는 추상 메소드
    public abstract String getVideoType();
}