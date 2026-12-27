package org.springblade.common.utils;


import org.apache.commons.codec.digest.Sha2Crypt;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码加密工具类
 * Created by jerry on 2017/12/29.
 */
public class PasswordUtil {

//    public static String[] getEncryptPassword(String password) {
//        String salt = B64Copy.getRandomSaltForSha256();
//        return new String[]{Sha2Crypt.sha256Crypt(password.getBytes(), salt), salt};
//    }
//
    public static boolean check(String input, String password, String salt) {
        return password.equals(Sha2Crypt.sha256Crypt(input.getBytes(), salt));
    }

    public static String getSalt(){
        String salt = B64Copy.getRandomSaltForSha256();
        return salt;
    }

    public static String encrypt(String password,String salt){
        return Sha2Crypt.sha256Crypt(password.getBytes(), salt);
    }

	public static String toMd5(String str) {
		String reStr = null;

		try {
			MessageDigest md5 = MessageDigest.getInstance("MD5");
			byte[] bytes = md5.digest(str.getBytes());
			StringBuffer stringBuffer = new StringBuffer();
			byte[] var8 = bytes;
			int var7 = bytes.length;

			for(int var6 = 0; var6 < var7; ++var6) {
				byte b = var8[var6];
				int bt = b & 255;
				if (bt < 16) {
					stringBuffer.append(0);
				}

				stringBuffer.append(Integer.toHexString(bt));
			}

			reStr = stringBuffer.toString();
		} catch (NoSuchAlgorithmException var10) {
			var10.printStackTrace();
		}

		return reStr;
	}

    public static void main(String[] args){

//        $5$b7EXu8iQb1RYqKVo
//        $5$b7EXu8iQb1RYqKVo$J.RPhvYbQqNHjOSog5B5YpukhlNDpxBVFfkKo8cl.P6
//        String salt = getSalt();
//        System.out.println(salt);
        System.out.println(encrypt("123456","$5$b7EXu8iQb1RYqKVo").equals("$5$b7EXu8iQb1RYqKVo$J.RPhvYbQqNHjOSog5B5YpukhlNDpxBVFfkKo8cl.P6"));
    }


}
