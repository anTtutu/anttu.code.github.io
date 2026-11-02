package com.anttu.data.dict.database.handler;

import com.anttu.data.dict.vo.DataBaseInfoVo;

/**
 * 描述
 *
 * @ClassName：DataDictHandler
 * @Description：数据字典处理服务 handler
 * @author：Anttu
 * @Date：24/11/2022 16:51
 */
public interface DataDictHandler {
    /**
     * 查询数据字典
     */
    void queryDataDict(DataBaseInfoVo dataBaseInfoVo) throws Exception;
}
