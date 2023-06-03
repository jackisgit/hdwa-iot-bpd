package com.wanda.epc.mapper.electric;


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
public interface ElectricDataMapper {

    /**
     * 当前值，查询时优先级1
     *
     * @return
     */
    ElectricDataVo queryElectricData(@Param("tableName") String tableName, @Param("sign") String sign, @Param("funcid") String funcid);

    /**
     * 月值，查询时优先级2
     *
     * @return
     */
    ElectricDataVo queryMonthData(@Param("tableName") String tableName, @Param("sign") String sign, @Param("funcid") String funcid);

    /**
     * 通断开关，查询时优先级4
     *
     * @return
     */
    ElectricDataVo queryDiscretedata(@Param("tableName") String tableName, @Param("sign") String sign, @Param("funcid") String funcid);

    /**
     * 变压器特殊点位查询
     *
     * @return
     */
    List<ElectricDataVo> queryElectricData1(@Param("tableName") String tableName, @Param("queryTimeStart") String queryTimeStart, @Param("queryTime") String queryTime, @Param("sign") String sign, @Param("funcid") String funcid);

}