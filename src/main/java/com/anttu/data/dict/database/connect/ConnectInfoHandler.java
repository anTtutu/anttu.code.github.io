package com.anttu.data.dict.database.connect;


import com.anttu.data.dict.database.connect.domain.ConnectInfo;
import com.anttu.data.dict.vo.DataBaseInfoVo;

/**
 * 描述
 *
 * @ClassName：ConnectInfoHandler
 * @Description：数据库连接信息
 * @author：Anttu
 * @Date：25/11/2022 10:10
 */
public interface ConnectInfoHandler {
     /**
      *  接受前端传送过来的参数，根据数据库类型选择，封装数据库连接信息对象 ConnectInfo
      * @param dataBaseInfoVo
      * @return
      */
     ConnectInfo getConnect(DataBaseInfoVo dataBaseInfoVo);
}
