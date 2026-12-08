
package Controllers.DataManager;

import Entities.Video.Video;
import Entities.Channel;

import java.util.List;

public class VideoDataManager<T extends Video>
        extends CommonDataManager<T> {

    // 영상 ID로 조회
    public T getVideo(String videoId) {
        for (T video : data) {
            if (video.getId().equals(videoId))
                return video;
        }

        return null;
    }

    // 영상 등록
    public boolean addVideo(T video) {
        if (video == null || getVideo(video.getId()) != null)
            return false;

        // 영상의 소속 채널에도 등록
        if (video.getChannel() != null)
            video.getChannel().addVideo(video);

        return addData(video);
    }

    // 영상 삭제
    public boolean removeVideo(String videoId) {
        T video = getVideo(videoId);

        if (video == null)
            return false;

        return removeData(video);
    }

    // 영상 제목, 설명, 태그를 이용한 검색
    public List<T> searchVideo(String keyword) {
        return getData(video -> video.matches(keyword));
    }

    // 태그를 이용한 검색 (하나 이상의 태그와 일치)
    public List<T> searchVideo(List<String> tags) {
        return getData(video -> {
            for (String tag : tags) {
                for (String videoTag : video.getTags()) {
                    if (videoTag.equalsIgnoreCase(tag))
                        return true;
                }
            }

            return false;
        });
    }

    // 특정 채널의 영상 조회
    public List<T> getVideosByChannel(Channel channel) {
        return getData(video -> video.getChannel().equals(channel));
    }

    // 영상 종류별 조회
    public List<T> getVideosByType(String type) {
        return getData(video ->
                video.getVideoType().equalsIgnoreCase(type));
    }

    // 조회수 순으로 영상 조회
    public List<T> getVideosByViewCount() {
        List<T> result = getData();

        result.sort((a, b) ->
                Integer.compare(b.getViewCount(), a.getViewCount()));

        return result;
    }

    // 특정 영상의 태그 추가
    public boolean addTag(String videoId, String tag) {
        T video = getVideo(videoId);

        if (video == null || tag == null || tag.isBlank())
            return false;

        int previousSize = video.getTags().size();
        video.addTag(tag);

        return video.getTags().size() > previousSize;
    }

    // 영상 재생 횟수 증가
    public boolean increaseViewCount(String videoId) {
        T video = getVideo(videoId);

        if (video == null)
            return false;

        video.increaseViewCount();
        return true;
    }
}
