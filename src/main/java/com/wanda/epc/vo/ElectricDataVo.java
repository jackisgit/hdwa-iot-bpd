package com.wanda.epc.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program: iot_epc
 * @description: 变压器数据采集
 * @author: abao
 * @create: 2024-06-17
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ElectricDataVo {

    private String sign;

    private String funcid;

    private String receivetime;

    private Double data;

}