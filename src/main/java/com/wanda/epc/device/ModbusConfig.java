package com.wanda.epc.device;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author szj
 * @createTime 2023/9/14
 * @description
 */
@Data
@ConfigurationProperties(prefix = "modbus")
@Component
public class ModbusConfig {

    /**
     * 串口名
     */
    String portName;

    /**
     * 波特率
     */
    Integer baudRate;

    /**
     * 数据位
     */
    Integer dataBits;

    /**
     * 中止位
     */
    Integer stopBits;

    /**
     * 校验位
     */
    Integer parity;
}
