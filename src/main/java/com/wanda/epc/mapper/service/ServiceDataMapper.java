package com.wanda.epc.mapper.service;


import com.wanda.epc.vo.ElectricDataVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


/**
 * @description: 变压器mapper
 * @author: liurs
 * @create: 2022-11-08 15:36
 **/
@Mapper
public interface ServiceDataMapper {

    /**
     * 能耗
     *
     * @return，查询时优先级3
     */
    ElectricDataVo queryElectricData(@Param("tableName") String tableName, @Param("sign") String sign, @Param("funcid") String funcid);

}
