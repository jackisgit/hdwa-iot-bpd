package com.wanda.epc.device;

import com.serotonin.modbus4j.ModbusMaster;
import com.serotonin.modbus4j.code.DataType;
import com.wanda.epc.param.DeviceMessage;
import io.netty.buffer.ByteBuf;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Set;

@Slf4j
@Service
public class BpdDevice extends BaseDevice {

    @Autowired
    private CommonDevice commonDevice;

    private static ModbusMaster master;

    @Autowired
    ModbusConfig modbusConfig;

    private static Object result = null;



    @PostConstruct
    public void init() {

        try {
            master = ModbusUtils.getSerialPortRtuMaster(modbusConfig.getPortName(), modbusConfig.baudRate,
                    modbusConfig.dataBits, modbusConfig.stopBits, modbusConfig.getParity());
            val number = ModbusUtils.readHoldingRegister(master, 1, 2,  DataType.FOUR_BYTE_FLOAT).intValue();

            log.info("查询出的数据【{}】", number);
        } catch (Exception e) {
            log.error("：", e);
        }
    }

    @Override
    public void sendMessage(DeviceMessage dm) {
        //如果数据变化则，发送emqx
        if (dm != null) {
            commonDevice.sendMessage(dm);
        }
    }

    @Override
    public boolean processData() {
        Set<String> outParamIdSet = deviceParamListMap.keySet();
        for (String outParam : outParamIdSet) {
            try {
                Integer address = Integer.valueOf(outParam);

//                String value = String.valueOf(readDevInfo(registerTypeId, dataTypeId_yaoce, address, unitId, quantity_yaoce));
                String value = "";
                DeviceMessage deviceMessage = deviceParamMap.get(outParam);
                if (deviceMessage != null) {
                    deviceMessage.setValue(value);
                    sendMessage(deviceMessage);
                }
                log.info("采集到{}的值为: {}", outParam, value);
            } catch (Exception e) {
                log.info("采集{}号地址数据失败: {}", outParam, e.getMessage());
            }
        }
        return false;
    }

    @Override
    public void dispatchCommand(String meter, Integer funcid, String value, String message) throws Exception {
    }

    @Override
    public boolean processData(String... obj) throws Exception {
        return false;
    }


    /**
     * @Param registerTypeId 寄存器类型
     * @Param dataTypeId 数据类型
     * @Param address 寄存器地址
     * @Param unitId 设备号
     * @Param quantity 寄存器个数
     */
//    public static Object readDevInfo(int registerTypeId, int dataTypeId, int address, int unitId, int quantity) throws Exception {
//
//    }

    private static Object readDataByType(ByteBuf buf, int type) {
        switch (type) {
            case 1: // 二进制
                return ByteUtil.intToBinary(buf.readUnsignedShort());
            case 2: // 整形
                return buf.readShort();
            case 6: // float
                return buf.readShort();
            case 4: // 浮点
                return buf.readFloat();
            case 5:
                byte[] datasSwapped = new byte[4];
                buf.readBytes(datasSwapped);
                return ByteUtil.byte2floatSwapped(datasSwapped);
            case 3: // 十六进制
                byte[] bytes = new byte[buf.capacity()];
                buf.readBytes(bytes, 0, buf.capacity());
                return ByteUtil.byteArrToHexString(bytes, true);
            default:
                byte[] datas1 = new byte[buf.readableBytes()];
                buf.readBytes(datas1);
                return ByteUtil.byteArrToHexString(datas1);
        }
    }

}