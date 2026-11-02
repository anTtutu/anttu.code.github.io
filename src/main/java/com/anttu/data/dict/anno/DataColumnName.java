package com.anttu.data.dict.anno;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 描述
 *
 * @ClassName：DataColumnName
 * @Description：数据字典的字段名称
 * @author：Anttu
 * @Date：24/11/2022 19:31
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface DataColumnName {
    /**
     * 字段名称
     * @return
     */
    String name();
}
