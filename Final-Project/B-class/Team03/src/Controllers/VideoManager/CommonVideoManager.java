package Controllers.VideoManager;

import Controllers.LogPrintable;
import Controllers.DataManager.VideoDataManager;
import Entities.Video.Video;

public abstract class CommonVideoManager<VideoType extends Video>
        implements LogPrintable, VideoInteractable<VideoType> {

    protected final VideoDataManager<VideoType> videoDataManager;

    public CommonVideoManager(VideoDataManager<VideoType> videoDataManager) {
        this.videoDataManager = videoDataManager;
    }

    @Override
    public abstract void play(VideoType video);
}