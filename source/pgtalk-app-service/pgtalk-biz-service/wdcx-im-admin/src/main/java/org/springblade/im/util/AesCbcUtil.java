package org.springblade.im.util;

import org.springblade.core.tool.utils.Base64Util;
import org.springblade.core.tool.utils.DigestUtil;
import org.springframework.util.Base64Utils;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.Charset;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;


/**
 * AES的工具类
 *
 * @author Tyd
 * @date 2020/3/31 9:37
 */
public class AesCbcUtil {

    /**
     * 加密算法 AES
     */
    private static final String KEY_ALGORITHM = "AES";

    private static final String CBC_CIPHER_ALGORITHM = "AES/CBC/PKCS5Padding";

    public static final String CHARSET = "UTF-8";


    /**
     * CBC 加密
     *
     * @param encrypt
     * @param key
     * @param iv
     * @return
     * @throws Exception
     */
    public static String encrypt(String encrypt, String key, String iv) throws Exception {
        byte[] raw = key.getBytes(CHARSET);
        SecretKeySpec secretKeySpec = new SecretKeySpec(raw, KEY_ALGORITHM);
        Cipher cipher = Cipher.getInstance(CBC_CIPHER_ALGORITHM);
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv.getBytes());
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);
        byte[] encrypted = cipher.doFinal(encrypt.getBytes());
        return Base64Util.encodeToString(encrypted);
    }

    /**
     * CBC解密
     *
     * @param src
     * @param key
     * @param iv
     * @return
     * @throws Exception
     */
    public static String decrypt(String src, String key, String iv) throws Exception {
        byte[] raw = key.getBytes(CHARSET);
        SecretKeySpec secretKeySpec = new SecretKeySpec(raw, KEY_ALGORITHM);
        Cipher cipher = Cipher.getInstance(CBC_CIPHER_ALGORITHM);
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv.getBytes());
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
        byte[] encrypted = Base64Util.decodeFromString(src);
        byte[] original = cipher.doFinal(encrypted);
        String originalString = new String(original);
        return originalString;
    }

}
