package com.anttu.data.dict.database.handler.impl;

import com.anttu.data.dict.constant.DataDictConstant;
import com.anttu.data.dict.database.handler.DataDictHandler;
import com.anttu.data.dict.anno.DataDictType;
import com.anttu.data.dict.vo.DataBaseInfoVo;
import org.springframework.stereotype.Component;

/**
 * 描述
 *
 * @ClassName：SqliteDataDictHandlerImpl
 * @Description：sqlite 数据字典处理服务 handler 实现类
 * @author：Anttu
 * @Date：24/11/2022 17:07
 */
@Component
@DataDictType(DataBaseType = DataDictConstant.DataBaseType.SQLITE)
public class SqliteDataDictHandlerImpl implements DataDictHandler {

    @Override
    public void queryDataDict(DataBaseInfoVo dataBaseInfoVo) throws Exception {

    }
}
