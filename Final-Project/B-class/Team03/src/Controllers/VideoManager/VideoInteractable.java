package Controllers.VideoManager;

import Entities.Video.Video;

import java.util.List;

public interface VideoInteractable<VideoType extends Video> {

    // 영상 재생 및 조회수 증가
    public void play(VideoType video);

    // 제목, 설명, 태그를 대상으로 검색
    public List<VideoType> search(String str);

    // 전달된 태그 중 하나 이상을 포함하는 영상 검색
    public List<VideoType> search(List<String> tags);

    // 영상 ID를 통해 영상 조회
    public VideoType getVideo(String videoId);

    // 영상 업로드
    public boolean upload(VideoType video);

    // Boundary에 전달할 태그 목록 반환
    public List<String> getFormattedTags(String videoId);
}