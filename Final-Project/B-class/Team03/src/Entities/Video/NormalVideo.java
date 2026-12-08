package Entities.Video;

import Entities.Channel;

// Video를 상속받는 일반영상 클래스
public class NormalVideo extends Video {

    // 생성자
    public NormalVideo(String title, String description,
                       Channel channel) {
        super(title, description, channel);
    }

    // 영상 종류 반환
    @Override
    public String getVideoType() {
        return "Normal";
    }
}