package org.springblade.im.connnection.util;


import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 消息加密
 *
 * @author Tyd
 * @date 2020-09-03 20:15
 */
@Component
public class EncryptUtil {

    public static final String DES = "DES";

    /**
     * 解码
     */
    private final static Base64.Decoder DECODER = Base64.getDecoder();
    /**
     * 编码
     */
    private final static Base64.Encoder ENCODER = Base64.getEncoder();

    /**编码格式；默认使用uft-8*/
    public static String charset = "utf-8";

	/**
     * 加密 并用base64编码
     * @param data
     * @return
     * @throws Exception
     */
    public String encrypt(String data,String key){
    	String strs="";
        try {
        	 byte[] bt = encrypt(data.getBytes(charset), key.getBytes(charset));
             strs = ENCODER.encodeToString(bt);
		} catch (Exception e) {
			// TODO: handle exception
		}
        return strs;
    }

    private byte[] encrypt(byte[] data, byte[] key){
    	try {
    		// 生成一个可信任的随机数源
            SecureRandom sr = new SecureRandom();

            // 从原始密钥数据创建DESKeySpec对象
            DESKeySpec dks = new DESKeySpec(key);

            // 创建一个密钥工厂，然后用它把DESKeySpec转换成SecretKey对象
            SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(DES);
            SecretKey securekey = keyFactory.generateSecret(dks);

            // Cipher对象实际完成加密操作
            Cipher cipher = Cipher.getInstance(DES);

            // 用密钥初始化Cipher对象
            cipher.init(Cipher.ENCRYPT_MODE, securekey, sr);

            return cipher.doFinal(data);
		} catch (Exception e) {
			// TODO: handle exception
		}
        return null;
    }

    /**
     * 解密 后并用base64解码
     * @param data
     * @return
     * @throws IOException
     * @throws Exception
     */
    public String decrypt(String data,String key){
        if (data == null)
            return null;

        try {
        	byte[] buf = DECODER.decode(data);
            byte[] bt = decrypt(buf, key.getBytes(charset));
            return new String(bt, charset);
		} catch (Exception e) {
			// TODO: handle exception
		}
        return null;
    }

    private  byte[] decrypt(byte[] data, byte[] key) throws Exception {
        // 生成一个可信任的随机数源
        SecureRandom sr = new SecureRandom();

        // 从原始密钥数据创建DESKeySpec对象
        DESKeySpec dks = new DESKeySpec(key);

        // 创建一个密钥工厂，然后用它把DESKeySpec转换成SecretKey对象
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(DES);
        SecretKey securekey = keyFactory.generateSecret(dks);

        // Cipher对象实际完成解密操作
        Cipher cipher = Cipher.getInstance(DES);

        // 用密钥初始化Cipher对象
        cipher.init(Cipher.DECRYPT_MODE, securekey, sr);

        return cipher.doFinal(data);
    }

}
