package org.springblade.im.excel.converters;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.CellData;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.alibaba.excel.util.DateUtils;
import com.alibaba.excel.util.StringUtils;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;

import java.text.ParseException;
import java.util.Date;

/**
 * 时间戳转时间字符
 *
 * @author Tyd
 * @date 2020/5/13 14:04
 */
public class TimestampStringConverter implements Converter<Long> {

    @Override
    public Class supportJavaTypeKey() {
        return Long.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Long convertToJavaData(CellData cellData, ExcelContentProperty contentProperty,
        GlobalConfiguration globalConfiguration) throws ParseException {
		return Long.parseLong(StringUtils.isEmpty(cellData.getStringValue()) ? "0" : cellData.getStringValue());
    }

	@Override
    public CellData convertToExcelData(Long value, ExcelContentProperty contentProperty,
        GlobalConfiguration globalConfiguration) {

		if (Func.isEmpty(value)) {
			return new CellData("");
		}

		if (StringUtil.INDEX_NOT_FOUND == value) {
			return new CellData("");
		}

		Date date = new Date(value);

		if (contentProperty == null || contentProperty.getDateTimeFormatProperty() == null) {
			return new CellData(DateUtils.format(date, null));
		} else {

			return new CellData(DateUtils.format(date, contentProperty.getDateTimeFormatProperty().getFormat()));
		}
    }
}
