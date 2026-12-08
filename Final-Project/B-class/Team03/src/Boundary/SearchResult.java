package Boundary;

import java.util.Objects;

/** 화면 표시용 DTO. 실제 Entity를 수정하거나 대체하지 않는다. */
public final class SearchResult {
    public enum Kind { VIDEO, CHANNEL }
    private final Kind kind;
    private final String id;
    private final String title;
    private final String channelId;
    private final String channel;

    public SearchResult(Kind kind, String id, String title, String channelId, String channel) {
        this.kind = Objects.requireNonNull(kind);
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
        this.channelId = Objects.requireNonNull(channelId);
        this.channel = Objects.requireNonNull(channel);
    }
    public Kind getKind() { return kind; }
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getChannelId() { return channelId; }
    public String getChannel() { return channel; }
}
