import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.common.tool.utils.DateUtils;

import java.util.Date;

/**
 * @author Tyd
 * @date 2021/07/02 11:03
 */
public class JwtTest {

	public static void main(String[] args) {
		String token = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIyMTkyMSIsImlhdCI6MTYyNzk4NzcxMywiZXhwIjoxNjI5MTk3MzEzfQ.Uf8Y1le_zXyjE69ubrTykqGyApKy_X0tPKHx8vVAbfLeCPJ90vN920u50VwQeMnc70jdh0RK0CaIvTzSgOFQlA";
		String sign = "oxRNXDM10Rs3ZSN4GEHobKSJazcSXdqyRCmhJsSOykgLYI2EgcajaIqOkTFWIMsnTZy3hRvGT4Qsw4ZVOuxImR2DnvW0WBJxCAvCMnV9LedDL7LAMZaVCHFwSMO5YOW181obN7MBXdq5zOnwcDe2zJjb6wfXzT7zzFEmv2GMjjZ0F7EgCB1pSVYkV5fJSnGqxfRqx4bFwal5PlwWYerJ89zpghZ8CgBMA9WIJtMs0kbd5cZWeqZR7b3ekPOzyRxxddQnfj9ImBctp2nRUzIJDl9gei2Le8AE01HkoWC2LjIbroCI826kKAPGeFfpGamX4nVRtHgBVmx1r7YxcVgg8GiqvqYvPa6V7P6EW3NjbmVH707POrdh4s65AeftVK6eICru31OwFRZrLvxTLkwrpcgDQK0TdJVnY2uU0VXbjGXZvqhLqOkT9qgjAOvGPi65O3y9ORXU38N7Z6CGmfc0O0O38JVM6TGXEuVfjIyKZaBIVG6NPo1aRXMJs5H6wr4L";

		Claims claims = null;
		try {
			claims = Jwts.parserBuilder()
				.setSigningKey(sign).build()
				.parseClaimsJws(token).getBody();
		} catch (ExpiredJwtException e) {
			claims = e.getClaims();
		}

		String dateTime = "2021-08-04 19:00:00";
		Date now = DateUtils.parse(dateTime, DateUtil.DATETIME_FORMAT);
		Date date = DateUtils.addDateDays(now, 13);
		System.out.println(DateUtils.formatDateTime(date));
		System.out.println(claims);
		System.out.println(DateUtils.formatDateTime(claims.getIssuedAt()));
		System.out.println(DateUtils.formatDateTime(claims.getExpiration()));
		System.out.println(date.getTime() >= claims.getExpiration().getTime());


		String newToken = Jwts.builder()
			.setHeaderParam("typ", "JWT")
			.setSubject("23762")
			.setIssuedAt(DateUtils.minusDays(now, 2))
			.setExpiration(DateUtils.addDateDays(now, 14))
			.signWith(SignatureAlgorithm.HS512, sign)
			.compact();

		System.out.println(newToken);

	}
}

