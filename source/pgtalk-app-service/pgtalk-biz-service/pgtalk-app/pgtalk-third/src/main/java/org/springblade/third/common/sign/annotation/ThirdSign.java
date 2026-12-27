package org.springblade.third.common.sign.annotation;


import org.springblade.third.model.enums.AuthType;

import java.lang.annotation.*;

/**
 * 第三方签名
 *
 * @author Tyd
 * @date 2019/5/13 19:21
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ThirdSign {

    /**
     * 默认应用授权
     *
     * @return AuthType
     */
    AuthType type() default AuthType.APPLICATION;

    /**
     * 是否走新的AES加解密
     *
     * @return boolean
     */
    boolean aesNew() default false;
}
