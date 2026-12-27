package org.springblade.im.live.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 直播活動頁面詳情
 *
 * @author Tyd
 * @date 2022-12-19 11:21
 */
@Data
public class LiveActivityPageDetail implements Serializable {

    /**
     * 活動圖片配置
     */
    @ApiModelProperty(value = "活動圖片配置")
    private String activityBanner;

    /**
     * 未選中時tab顔色
     */
    @ApiModelProperty(value = "未選中時tab顔色")
    private String unselectedTabColor;
    /**
     * 未選中時字體顔色
     */
    @ApiModelProperty(value = "未選中時字體顔色")
    private String unselectedFontColor;

    /**
     * 選中時tab顔色
     */
    @ApiModelProperty(value = "選中時tab顔色")
    private String selectedTabColor;
    /**
     * 選中時字體顔色
     */
    @ApiModelProperty(value = "選中時字體顔色")
    private String selectedFontColor;

    @ApiModelProperty(value = "tab內容")
    private List<Tab> tabs;

    @Data
    public static class Tab implements Serializable {

        @ApiModelProperty(value = "標題")
        private String title;

        @ApiModelProperty(value = "內容類型 0 榜單 1 圖片")
        private Integer contentType;

        @ApiModelProperty(value = "內容")
        private String content;

        @ApiModelProperty(value = "狀態")
        private Integer status;

        @ApiModelProperty(value = "排序")
        private Integer sort;
    }
}
