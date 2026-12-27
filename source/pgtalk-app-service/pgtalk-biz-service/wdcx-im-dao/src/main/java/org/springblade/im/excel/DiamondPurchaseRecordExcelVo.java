package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.converters.date.DateStringConverter;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.excel.converters.TimestampStringConverter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 錢包歷史
 *
 * @author Tyd
 * @date 2020/5/13 16:26
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class DiamondPurchaseRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty("流水號")
	private String transactionId;

	@ExcelProperty("錢包記錄流水號")
	private Long flowId;

	@ExcelProperty("用戶ID")
	private Long userId;

	@ExcelProperty("付款方式")
	private String payModel;

	@ExcelProperty("鑽石數量")
	private Integer buyCount;

	@ExcelProperty("贈送數量")
	private Integer sendCount;

	@ExcelProperty("支付NT$")
	private BigDecimal payMoney;

	@ExcelProperty("支付PGP")
	private BigDecimal payPgp;

	@ExcelProperty("狀態")
	private String status;

	@ExcelProperty(value = "購買時間", converter = DateStringConverter.class)
	private Date createTime;

	@ExcelProperty("備注")
	private String remark;
}

