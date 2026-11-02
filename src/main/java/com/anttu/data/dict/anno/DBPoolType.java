package com.anttu.data.dict.anno;

import java.lang.annotation.*;

/**
 * 描述
 *
 * @ClassName：DBPoolType
 * @Description：dbpool 连接池类型
 * @author：Anttu
 * @Date：24/11/2022 17:59
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface DBPoolType {
    /**
     * 数据库连接池类型
     * @return
     */
    String DBPoolType();
}
