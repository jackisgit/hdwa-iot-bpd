package com.wanda.epc.device;

import com.intelligt.modbus.jlibmodbus.master.ModbusMaster;
import com.intelligt.modbus.jlibmodbus.master.ModbusMasterFactory;
import com.intelligt.modbus.jlibmodbus.serial.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author szj
 * @createTime 2023/9/15
 * @description
 */
@Slf4j
@Service
public class ModbusRTU {

    /**
     * 初始化
     * @return
     */
    public ModbusMaster init(String SerialPort) {
        SerialParameters sp = new SerialParameters();
        sp.setDevice(SerialPort);
        sp.setBaudRate(com.intelligt.modbus.jlibmodbus.serial.SerialPort.BaudRate.BAUD_RATE_9600);
        SerialUtils.setSerialPortFactory(new SerialPortFactoryJSSC());
//        SerialUtils.setSerialPortFactory(new SerialPortFactoryRXTX());
//        SerialUtils.setSerialPortFactory(new SerialPortFactoryJavaComm());
//        SerialUtils.setSerialPortFactory(new SerialPortFactoryPJC());
        ModbusMaster m = null;
        try {
            m = ModbusMasterFactory.createModbusMasterRTU(sp);
            log.error("初始化成功啦");
        } catch (Exception e) {
            log.error("初始化RTU失败"+e.getMessage());
            e.printStackTrace();
        }
        return m;
    }


    /**
     *
     * @param slaveId  从机地址
     * @param quantity 读取寄存器数量
     */
    public int[] read(String SerialPort,Integer slaveId,Integer quantity ){
        ModbusMaster init = init(SerialPort);
//        int slaveId = 1;
        int offset = 0;
//        int quantity = 2;
        int[] registerValues = new int[quantity];
        try {
            init.setResponseTimeout(60000);
            init.connect();

            log.info("RTU连接成功啦");
            registerValues = init.readHoldingRegisters(slaveId, offset, quantity);
        } catch (Exception exception) {
            log.error("数据读取失败~" + exception.getMessage());
        }
        return registerValues;
    }

    public static void main(String[] args) {
            ModbusRTU modbusRTU = new ModbusRTU();
        modbusRTU.read("COM2", 1,  4);
    }
}
