package com.anttu.data.dict.export.handler;

import com.anttu.data.dict.constant.DataDictConstant;
import com.anttu.data.dict.export.ExportHandler;
import com.anttu.data.dict.anno.ExportFileType;
import org.springframework.stereotype.Component;

/**
 * 描述
 *
 * @ClassName：ExcelExportHandlerImpl
 * @Description：excel 格式导出服务处理 handler 实现类
 * @author：Anttu
 * @Date：24/11/2022 17:40
 */
@Component
@ExportFileType(FileType = DataDictConstant.ExportFileType.EXCEL)
public class ExcelExportHandlerImpl implements ExportHandler {

    @Override
    public void exportFile() {

    }
}
