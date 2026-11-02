package com.anttu.data.dict.anno;

import java.lang.annotation.*;

/**
 * 描述
 *
 * @ClassName：ExportFileType
 * @Description：数据字典导出文件类型
 * @author：Anttu
 * @Date：24/11/2022 17:36
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface ExportFileType {
    String FileType();
}
