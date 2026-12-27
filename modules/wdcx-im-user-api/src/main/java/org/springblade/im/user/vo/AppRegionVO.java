package org.springblade.im.user.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author Tyd
 * @date 2020/12/23 11:49
 */
@Data
public class AppRegionVO {

    /**
     * 名字
     */
    private String name;


    /**
     * 市
     */
    private List<CityVO> city;

    @Data
    public static class CityVO implements Serializable {

        /**
         * 名字
         */
        private String name;

        /**
         * 区
         */
        private List<String> area;
    }

}
