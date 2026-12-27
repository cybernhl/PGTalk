package org.springblade.common.json;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * 大数据类型返回前端显示
 *
 * @author Tyd
 * @date 2020/6/15 11:26
 */
public class BigDecimalToStringSerialize extends JsonSerializer<BigDecimal> {

	@Override
	public void serialize(BigDecimal value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
		if (value != null && !"".equals(value)) {
			gen.writeString(value.stripTrailingZeros().toPlainString());
		} else {
			gen.writeString(BigDecimal.ZERO.stripTrailingZeros().toPlainString());
		}
	}
}
