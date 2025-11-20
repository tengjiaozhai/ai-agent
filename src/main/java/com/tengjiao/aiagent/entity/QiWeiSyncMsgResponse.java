package com.tengjiao.aiagent.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

/**
 * 企微同步消息响应
 *
 * @author tengjiao
 * @since 2025-11-20
 */
@Data
public class QiWeiSyncMsgResponse {
    private Integer errcode;
    private String errmsg;

    @JsonProperty("next_cursor")
    private String nextCursor;

    @JsonProperty("has_more")
    private Integer hasMore;

    @JsonProperty("msg_list")
    private List<QiWeiMsg> msgList;

    /**
     * 消息id
     */
    @JsonProperty("msgid")
    private String msgId;

    @Data
    public static class QiWeiMsg {
        private String msgid;

        @JsonProperty("open_kfid")
        private String openKfId;

        @JsonProperty("external_userid")
        private String externalUserid;

        @JsonProperty("send_time")
        private Long sendTime;

        private Integer origin;

        private String msgtype;

        private Text text;
        private Image image;
        private Voice voice;
        private Video video;
        private File file;
        private Location location;
    }

    @Data
    public static class Text {
        private String content;
    }

    @Data
    public static class Image {
        @JsonProperty("media_id")
        private String mediaId;
    }

    @Data
    public static class Voice {
        @JsonProperty("media_id")
        private String mediaId;
    }

    @Data
    public static class Video {
        @JsonProperty("media_id")
        private String mediaId;
    }

    @Data
    public static class File {
        @JsonProperty("media_id")
        private String mediaId;
    }

    @Data
    public static class Location {
        private Float latitude;
        private Float longitude;
        private String name;
        private String address;
    }

    /**
     * 客服信息
     */
    @Data
    public static class KfInfo {
        /**
         * 客服id
         */
        @JsonProperty("open_kfid")
        private String openKfId;
        /**
         * 头像
         */
        private String avatar;
        /**
         * 名称
         */
        private String name;
    }
}
