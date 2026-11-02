package com.anttu.data.dict.anno;

import java.lang.annotation.*;

/**
 * 描述
 *
 * @ClassName：ConnectInfoType
 * @Description：数据库连接信息分类
 * @author：Anttu
 * @Date：25/11/2022 10:18
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface ConnectInfoType {
    String DataBaseType();
}
