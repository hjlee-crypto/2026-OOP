package Controllers.ChannelManager;

import Entities.Video.Video;

import java.util.List;

public interface ChannelInteractable {

    // 채널 이름 조회
    String getName(String channelId);

    // 채널 구독자 수 조회
    int getSubscription(String channelId);

    // 현재 로그인한 계정의 구독 여부 확인
    boolean isSubscription(String channelId);

    // 현재 로그인한 계정으로 채널 구독
    boolean do_subscript(String channelId);

    // 현재 로그인한 계정으로 채널 구독 취소
    boolean cancel_subscript(String channelId);

    // 채널에 등록된 영상 목록 조회
    List<Video> getVideos(String channelId);
}