package org.springblade.user.utils;

import io.jsonwebtoken.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springblade.core.jwt.JwtUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class JwtUtils {

	private static final Map<String, Object> keyPair = new HashMap<>();

	static {
		keyPair.put(KeyContract.PRIVATE_KEY, getRSAPrivateKey());
		keyPair.put(KeyContract.PUBLIC_KEY,getRSAPublicKey());
	}

	public static String createJWT(final Map<String, Object> header, final String payload) {
		final JwtBuilder builder = Jwts.builder()
			.setHeader(header)
			.setPayload(payload)
			.signWith((PrivateKey) keyPair.get(KeyContract.PRIVATE_KEY), SignatureAlgorithm.RS256);
		return builder.compact();
	}

	public static Jws<Claims> validateToken(String token) {
		Jws<Claims> jws = null;
		try {
			jws = Jwts.parserBuilder().setSigningKey((PublicKey) keyPair.get(KeyContract.PUBLIC_KEY)).build().parseClaimsJws(token);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
		return jws;
	}

	/**
	 * 获取PrivateKey对象
	 *
	 * @return
	 */
	private static PrivateKey getRSAPrivateKey() {
		try {
			InputStream inputStream = JwtUtil.class.getResourceAsStream("/private.key");
			String privateKeyBase64 = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
			String privateKeyPEM = privateKeyBase64.replaceAll("\\-*BEGIN.*KEY\\-*", "")
				.replaceAll("\\-*END.*KEY\\-*", "")
				.replaceAll("\r", "")
				.replaceAll("\n", "");
			Security.addProvider(new BouncyCastleProvider());
			PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyPEM));
			KeyFactory factory = KeyFactory.getInstance("RSA");
			return factory.generatePrivate(keySpec);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
		return null;
	}

	public static PublicKey getRSAPublicKey() {
		InputStream inputStream = JwtUtil.class.getResourceAsStream("/publicKey.pem");
		String publicKeyBase64 = null;
		RSAPublicKey publicKey = null;
		try {
			publicKeyBase64 = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
			String privateKeyPEM = publicKeyBase64.replaceAll("\\-*BEGIN.*KEY\\-*", "")
				.replaceAll("\\-*END.*KEY\\-*", "")
				.replaceAll("\r", "")
				.replaceAll("\n", "");
			X509EncodedKeySpec keySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(privateKeyPEM));
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			publicKey = (RSAPublicKey) keyFactory.generatePublic(keySpec);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
		return publicKey;
	}
}
