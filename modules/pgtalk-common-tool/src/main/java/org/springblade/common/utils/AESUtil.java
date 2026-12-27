package org.springblade.common.utils;

import org.springblade.core.tool.utils.Base64Util;
import org.springblade.core.tool.utils.HexUtil;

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
public class AESUtil {

    /**
     * 加密算法 AES
     */
    private static final String KEY_ALGORITHM = "AES";

    private static final String CIPHER_ALGORITHM = "AES/ECB/PKCS5Padding";

    private static final String CBC_CIPHER_ALGORITHM = "AES/CBC/PKCS5Padding";

    public static final String CHARSET = "UTF-8";

	public static final String PUBLIC_KEY = "abcdef0123456789";

	public static final String PUBLIC_IV = "0123456789abcdef";

    public static byte[] encrypt(String src, byte[] key)
            throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException,
            BadPaddingException {
        SecretKey secretKey = new SecretKeySpec(key, KEY_ALGORITHM);
        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] cipherBytes = cipher.doFinal(src.getBytes(Charset.forName("utf-8")));
        return cipherBytes;
    }

    public static byte[] decrypt(String src, byte[] key) throws Exception {
        SecretKey secretKey = new SecretKeySpec(key, KEY_ALGORITHM);
        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] hexBytes = Base64Util.decodeFromString(src);
        byte[] plainBytes = cipher.doFinal(hexBytes);
        return plainBytes;
    }

    /**
     * 使用SecretKey加密字符串
     * @param source 字符串
     * @param key SecretKey
     * @return 加密后Base64字符串
     * @throws Exception 加密异常
     */
    public static String encrypt(String source, String key) throws Exception {
        byte[] encryptedData = encrypt(source, key.getBytes());
        return Base64Util.encodeToString(encryptedData);
    }

    /**
     * 使用SecretKey解密
     * @param encrypt 加密数据
     * @param key SecretKey
     * @return 解密后数据
     * @throws Exception 解密异常
     */
    public static String decrypt(String encrypt, String key) throws Exception {
        byte[] decrypt = decrypt(encrypt, key.getBytes("UTF-8"));
        return new String(decrypt,"UTF-8");
    }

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

    public static String encryptHex(String encrypt, String key, String iv) throws Exception {
        byte[] raw = key.getBytes(CHARSET);
        SecretKeySpec secretKeySpec = new SecretKeySpec(raw, KEY_ALGORITHM);
        Cipher cipher = Cipher.getInstance(CBC_CIPHER_ALGORITHM);
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv.getBytes());
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);
        byte[] encrypted = cipher.doFinal(encrypt.getBytes());
        return HexUtil.encodeToString(encrypted);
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

    public static String decryptHex(String src, String key, String iv) throws Exception {
        byte[] raw = key.getBytes(CHARSET);
        SecretKeySpec secretKeySpec = new SecretKeySpec(raw, KEY_ALGORITHM);
        Cipher cipher = Cipher.getInstance(CBC_CIPHER_ALGORITHM);
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv.getBytes());
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
        byte[] encrypted = HexUtil.decode(src);
        byte[] original = cipher.doFinal(encrypted);
        String originalString = new String(original);
        return originalString;
    }

}
