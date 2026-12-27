package org.springblade.third.utils;


import org.springblade.core.tool.utils.Base64Util;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * AES 加密算法工具类
 */
public class ApiAesUtils {

    /**
     * 加密算法 AES
     */
    private static final String KEY_ALGORITHM = "AES";

    private static final String CIPHER_ALGORITHM = "AES/ECB/PKCS5Padding";

    public static final String CHARSET = "UTF-8";

    /**
     * 获取新的 AES 算法 SecretKey
     * @return SecretKey
     * @throws Exception 异常
     */
    public static SecretKey getSecretKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(KEY_ALGORITHM);
        return keyGenerator.generateKey();
    }

    public static String parseByte2HexStr(byte buf[]) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < buf.length; i++) {
            String hex = Integer.toHexString(buf[i] & 0xFF);
            if (hex.length() == 1) {
                hex = '0' + hex;
            }
            sb.append(hex.toUpperCase());
        }
        return sb.toString();
    }




    /**
     * 获取 AES Key
     *
     * @date 2019/5/17 16:29
     */
    public static byte[] getAesKey() {
        try {
            // 1、创建密钥生成器
            KeyGenerator keyGenerator = KeyGenerator.getInstance(KEY_ALGORITHM);
            keyGenerator.init(128);
            // 2、产生密钥
            SecretKey secretKey = keyGenerator.generateKey();
            // 3、获取密钥
            byte[] key = secretKey.getEncoded();
            return key;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 生成密钥
     *
     * @date 2019/5/17 16:32
     */
    public static String generateKey() {
        return encodeHex(getAesKey());
    }

    /**
     * 生成加密秘钥
     *
     * @return
     */
    public static SecretKeySpec getSecretKey(final String password) {

        //返回生成指定算法密钥生成器的 KeyGenerator 对象
        KeyGenerator kg = null;
        try {
        	SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
        	random.setSeed(password.getBytes());
            kg = KeyGenerator.getInstance(KEY_ALGORITHM);

            //AES 要求密钥长度为 128
            kg.init(128, random);

            //生成一个密钥
            SecretKey secretKey = kg.generateKey();

            // 转换为AES专用密钥
            return new SecretKeySpec(secretKey.getEncoded(), KEY_ALGORITHM);

        } catch (NoSuchAlgorithmException ex) {
            Logger.getLogger(ApiAesUtils.class.getName()).log(Level.SEVERE, null, ex);
        }

        return null;
    }

    /**
     * 数据准16进制编码
     *
     * @date 2019/5/17 16:29
     */
    public static String encodeHex(final byte[] data) {
        return encodeHex(data, true);
    }

    /**
     * 数据转16进制编码
     *
     * @author Tyd
     * @date 2019/5/17 16:29
     */
    public static String encodeHex(final byte[] data, final boolean toLowerCase) {
        final char[] DIGITS_LOWER = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f' };
        final char[] DIGITS_UPPER = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };
        final char[] toDigits = toLowerCase ? DIGITS_LOWER : DIGITS_UPPER;
        final int l = data.length;
        final char[] out = new char[l << 1];
        // two characters form the hex value.
        for (int i = 0, j = 0; i < l; i++) {
            out[j++] = toDigits[(0xF0 & data[i]) >>> 4];
            out[j++] = toDigits[0x0F & data[i]];
        }
        return new String(out);
    }

    /**
     * 还原密钥
     * @param secretBytes byte[]
     * @return SecretKey
     */
    public static SecretKey restoreSecretKey(byte[] secretBytes) {
        return new SecretKeySpec(secretBytes, KEY_ALGORITHM);
    }

    /**
     * 使用SecretKey加密
     * @param source 源数据
     * @param key SecretKey
     * @return 加密后数据
     * @throws Exception 加密异常
     */
    private static byte[] encrypt(byte[] source, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        return cipher.doFinal(source);
    }

    /**
     * 使用SecretKey加密字符串
     * @param source 字符串
     * @param key SecretKey
     * @return 加密后Base64字符串
     * @throws Exception 加密异常
     */
    public static String encrypt(String source, SecretKey key) throws Exception {
        byte[] sourceData = source.getBytes(CHARSET);
        byte[] encryptedData = encrypt(sourceData, key);
        return Base64Util.encodeToString(encryptedData);
    }

    /**
     * 使用SecretKey解密
     * @param encrypt 加密数据
     * @param key SecretKey
     * @return 解密后数据
     * @throws Exception 解密异常
     */
    private static byte[] decrypt(byte[] encrypt, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key);
        return cipher.doFinal(encrypt);
    }

    /**
     * 使用SecretKey解密
     * @param encryptVal 加密Base64字符串
     * @param key SecretKey
     * @return 解密后字符串
     * @throws Exception 解密异常
     */
    public static String decrypt(String encryptVal, SecretKey key) throws Exception {
        byte[] encrypt = Base64Util.decodeFromString(encryptVal);
        byte[] decrypt = decrypt(encrypt, key);
        return new String(decrypt,CHARSET);
    }
}
