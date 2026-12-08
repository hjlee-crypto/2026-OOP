package Controllers.VideoManager;

import Controllers.DataManager.VideoDataManager;
import Entities.Video.Video;

import java.util.List;

public class MainVideoManager<VideoType extends Video>
        extends CommonVideoManager<VideoType> {

    public MainVideoManager(VideoDataManager<VideoType> videoDataManager) {
        super(videoDataManager);
    }

    // 영상 재생
    @Override
    public void play(VideoType video) {

        if (video == null) {
            printErrorLog("Cannot play a null video.");
            return;
        }

        // DataManager에 등록된 영상인지 확인
        VideoType target = videoDataManager.getVideo(video.getId());

        if (target == null) {
            printErrorLog("Video does not exist.");
            return;
        }

        // 실제 등록된 Entity의 조회수를 증가
        target.increaseViewCount();

        printLog("Video played: " + target.getTitle());
    }

    // 문자열 검색
    @Override
    public List<VideoType> search(String str) {

        if (str == null || str.isBlank()) {
            return List.of();
        }

        return videoDataManager.searchVideo(str);
    }

    // 태그 검색
    @Override
    public List<VideoType> search(List<String> tags) {

        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        return videoDataManager.searchVideo(tags);
    }

    // 영상 ID 조회
    @Override
    public VideoType getVideo(String videoId) {

        if (videoId == null || videoId.isBlank()) {
            return null;
        }

        return videoDataManager.getVideo(videoId);
    }

    // 영상 업로드
    @Override
    public boolean upload(VideoType video) {

        if (video == null) {
            printErrorLog("Cannot upload a null video.");
            return false;
        }

        boolean result = videoDataManager.addVideo(video);

        if (result) {
            // 채널의 영상 목록에도 등록
            video.getChannel().addVideo(video);
            printLog("Video uploaded: " + video.getTitle());
        } else {
            printErrorLog("Video upload failed.");
        }

        return result;
    }

    @Override
    public List<String> getFormattedTags(String videoId) {

        VideoType video = getVideo(videoId);

        if (video == null) {
            return List.of();
        }

        return video.getTags().stream()
                .map(tag -> "#" + tag.replaceFirst("^#+", ""))
                .toList();
    }
}