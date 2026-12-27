package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;
import org.springblade.im.excel.converters.TimestampStringConverter;
import org.springblade.im.excel.converters.UrlToImageConverter;

import java.io.Serializable;

/**
 * 用户记录
 *
 * @author Tyd
 * @date 2020/5/13 13:44
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(60)
public class FriendExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

    @ExcelProperty("ID")
    private Long id;

    @ExcelProperty("用戶暱稱")
    private String nickName;

    @ColumnWidth(15)
    @ExcelProperty(value = "头像", converter = UrlToImageConverter.class)
    private String headUrl;

    @ExcelProperty("手机号")
    private String mobile;

	@ExcelProperty("備注")
	private String remark;

	@ExcelProperty("是否黑名單")
	private String isBlack;

	@ExcelProperty("接收消息提示")
	private String receiveTip;

	@ExcelProperty("對方朋友圈")
	private String feedPriv;

	@ExcelProperty("我的朋友圈")
	private String ufeedPriv;

    @ExcelProperty(value = "添加時間", converter = TimestampStringConverter.class , format = "yyyy-MM-dd HH:mm:ss")
    private Long createTime;

}
