package org.springblade.third.model.vo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 商城商品
 *
 * @author Tyd
 * @date 2022/04/08 18:14
 */
@Data
public class PgStoreProductVO implements Serializable {

	@ApiModelProperty("標題")
	private String title;

	@ApiModelProperty("銷售價")
	private String price;

	@ApiModelProperty("原價")
	@JSONField(name = "regular_price")
	private String regularPrice;

	@ApiModelProperty("優惠價")
	@JSONField(name = "sale_price")
	private String salePrice;

	@ApiModelProperty("商品圖片")
	@JSONField(name = "feature_image")
	private String featureImage;

	@ApiModelProperty("分類")
	private List<String> categories;

	@ApiModelProperty("商品跳轉鏈接")
	private String link;

	@ApiModelProperty("商品價格")
	@JSONField(name = "price_html")
	private String priceHtml;

}
