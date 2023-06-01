package com.wanda.epc.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LianYanFei
 * @version 1.0
 * @project iot-epc-module
 * @description
 * @date 2023/4/11 19:53:36
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ElectricDataVo {

    private String sign;

    private String funcid;

    private String receivetime;

    private String data;

}
