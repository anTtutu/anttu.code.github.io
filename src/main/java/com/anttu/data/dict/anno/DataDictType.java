package com.anttu.data.dict.anno;

import java.lang.annotation.*;

/**
 * 描述
 *
 * @ClassName：DataDictType
 * @Description：数据字典类型
 * @author：Anttu
 * @Date：24/11/2022 16:56
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface DataDictType {
    /**
     * 数据库服务类型
     * @return
     */
    String DataBaseType();
}
