package org.springblade.im.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.io.Serializable;

/**
 * 商家Excel
 *
 * @author Tyd
 * @date 2020/5/13 13:44
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class BusinessImportExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty("區域")
	private String countryName;

	@ExcelProperty("市")
	private String provinceName;

	@ExcelProperty("區")
	private String districtName;

	@ExcelProperty("地址")
	private String address;

	@ExcelProperty("店家Logo")
	private String avatar;

	@ExcelProperty("店名")
	private String nickName;

	@ExcelProperty("緯度")
	private String latitude;

	@ExcelProperty("經度")
	private String longitude;

	@ExcelProperty("店家分類")
	private String type;

	@ExcelProperty("收款銀行")
	private String bankName;

	@ExcelProperty("分行")
	private String bankBranch;

	@ExcelProperty("銀行賬戶")
	private String account;

	@ExcelProperty("收款人")
	private String payee;

	@ExcelProperty("結賬手續費")
	private String handlingFee;

	@ExcelProperty("結賬類型")
	private String checkoutPeriod;

	@ExcelProperty("聯繫方式")
	private String contact;

	@ExcelProperty("店家介紹")
	private String introduce;

	@ExcelProperty("圖片")
	private String images;
}
