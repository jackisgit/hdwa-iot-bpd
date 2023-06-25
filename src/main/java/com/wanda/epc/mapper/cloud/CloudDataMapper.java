package com.wanda.epc.mapper.cloud;

import com.wanda.epc.vo.ElectricDataVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * @description: 变压器mapper
 * @author: liurs
 * @create: 2022-11-08 15:36
 **/
@Mapper
public interface CloudDataMapper {

    /**
     * 变压器参数
     *
     * @return
     */
    List<ElectricDataVo> queryElectricData(@Param("tableName") String tableName, @Param("queryTime") String queryTime);

}