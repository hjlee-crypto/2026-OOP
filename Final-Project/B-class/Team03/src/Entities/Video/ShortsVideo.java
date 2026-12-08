package Entities.Video;

import Entities.Channel;

// Video를 상속받는 쇼츠영상 클래스
public class ShortsVideo extends Video {

    // 생성자
    public ShortsVideo(String title, String description,
                       Channel channel) {
        super(title, description, channel);
    }

    // 영상 종류 반환
    @Override
    public String getVideoType() {
        return "Shorts";
    }
}