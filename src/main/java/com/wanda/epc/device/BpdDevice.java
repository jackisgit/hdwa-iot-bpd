package com.wanda.epc.device;

import cn.hutool.core.util.NumberUtil;
import com.digitalpetri.modbus.master.ModbusTcpMaster;
import com.digitalpetri.modbus.master.ModbusTcpMasterConfig;
import com.digitalpetri.modbus.requests.ReadCoilsRequest;
import com.digitalpetri.modbus.requests.ReadDiscreteInputsRequest;
import com.digitalpetri.modbus.requests.ReadHoldingRegistersRequest;
import com.digitalpetri.modbus.requests.ReadInputRegistersRequest;
import com.digitalpetri.modbus.responses.ReadCoilsResponse;
import com.digitalpetri.modbus.responses.ReadDiscreteInputsResponse;
import com.digitalpetri.modbus.responses.ReadHoldingRegistersResponse;
import com.digitalpetri.modbus.responses.ReadInputRegistersResponse;
import com.wanda.epc.param.DeviceMessage;
import io.netty.buffer.ByteBuf;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class BpdDevice extends BaseDevice {

    @Autowired
    private CommonDevice commonDevice;

    /**
     * ModbusIp
     */
    @Value("${modbus.serverIP}")
    private String serverIp;
    /**
     * ModbusPort
     */
    @Value("${modbus.port}")
    private Integer port;

    @Value("${modbus.diQuantity}")
    private Integer diQuantity;

    @Value("${modbus.diDataTypeId}")
    private Integer diDataTypeId;

    @Value("${modbus.diRegisterTypeId}")
    private Integer diRegisterTypeId;

    @Value("${modbus.aiQuantity}")
    private Integer aiQuantity;

    @Value("${modbus.aiDataTypeId}")
    private Integer aiDataTypeId;

    @Value("${modbus.aiRegisterTypeId}")
    private Integer aiRegisterTypeId;

    private static ModbusTcpMaster master = null;

    private static Object result = null;

    /***
     * 设备号
     */
    @Value("${modbus.unitId}")
    private int unitId;

    @PostConstruct
    public void init() {
        ModbusTcpMasterConfig config = new ModbusTcpMasterConfig.
                Builder(serverIp).
                setPort(port).
                build();
        master = new ModbusTcpMaster(config);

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
        for (Map.Entry<String, List<DeviceMessage>> entry : deviceParamListMap.entrySet()) {
            String[] outParam = entry.getKey().split("_");
            List<DeviceMessage> deviceMessageList = entry.getValue();
            try {
                //AI/DI 寄存器类型
                String type = outParam[0];
                //寄存器地址
                int address = Integer.parseInt(outParam[1]);
                String value;
                if ("DI".equals(type)) {
                    value = String.valueOf(readDevInfo(diRegisterTypeId, diDataTypeId, address, unitId, diQuantity));
                } else {
                    value = String.valueOf(readDevInfo(aiRegisterTypeId, aiDataTypeId, address, unitId, aiQuantity));
                }

                for (DeviceMessage deviceMessage : deviceMessageList) {
                    if (Objects.equals(deviceMessage.getParamName(), "breakerStatus")) {
                        if (NumberUtil.isNumber(value) && NumberUtil.equals(NumberUtil.toBigDecimal(value), BigDecimal.ZERO)) {
                            // 分闸
                            deviceMessage.setValue("0");
                        } else {
                            // 合闸
                            deviceMessage.setValue("1");
                        }
                        log.info("采集到{}分合闸的值为: {}", outParam, deviceMessage.getValue());
                    } else {
                        log.info("采集到{}其它数据: {}", outParam, value);
                        deviceMessage.setValue(value);
                    }
                    sendMessage(deviceMessage);
                }
            } catch (Exception e) {
                log.error("采集{}号地址数据失败: {}", outParam, e);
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
    public static Object readDevInfo(int registerTypeId, int dataTypeId, int address, int unitId, int quantity) throws Exception {
        address = Math.max(0, address);
        // 读写线圈
        if (registerTypeId == 1) {
            log.info("读写线圈读取数据入参为【address：{}；quantity：{}；unitId：{}】", address, quantity, unitId);
            CompletableFuture<ReadCoilsResponse> future = master
                    .sendRequest(new ReadCoilsRequest(address, Math.max(1, quantity)), unitId);
            // 工具类做的同步返回.实际使用推荐结合业务进行异步处理
            ReadCoilsResponse readCoilsResponse = future.get();
            if (readCoilsResponse != null) {
                ByteBuf buf = readCoilsResponse.getCoilStatus();
                result = buf.readBoolean();
                // number或boolean
                if ((boolean) result) {
                    result = 1;
                } else {
                    result = 0;
                }
                ReferenceCountUtil.release(readCoilsResponse);
            }
        }
        // 读输入点开关量
        else if (registerTypeId == 2) {
            CompletableFuture<ReadDiscreteInputsResponse> future = master
                    .sendRequest(new ReadDiscreteInputsRequest(address, Math.max(1, quantity)), unitId);
            // 工具类做的同步返回.实际使用推荐结合业务进行异步处理
            ReadDiscreteInputsResponse discreteInputsResponse = future.get();
            if (discreteInputsResponse != null) {
                ByteBuf buf = discreteInputsResponse.getInputStatus();
                // number或boolean
                if (result instanceof Boolean) {
                    if ((boolean) result) {
                        result = 1;
                    } else {
                        result = 0;
                    }
                }
                ReferenceCountUtil.release(discreteInputsResponse);
            }
        }
        // 读写寄存器(HOLDING REGISTER)
        else if (registerTypeId == 3) {
            log.info("读写寄存器读取数据入参为【address：{}；quantity：{}；unitId：{}】", address, quantity, unitId);
            CompletableFuture<ReadHoldingRegistersResponse> future = master
                    .sendRequest(new ReadHoldingRegistersRequest(address, Math.max(1, quantity)), unitId);
            // 工具类做的同步返回.实际使用推荐结合业务进行异步处理
            ReadHoldingRegistersResponse readHoldingRegistersResponse = future.get(5, TimeUnit.SECONDS);
            if (readHoldingRegistersResponse != null) {
                ByteBuf buf = readHoldingRegistersResponse.getRegisters();
                result = readDataByType(buf, dataTypeId);
                ReferenceCountUtil.release(readHoldingRegistersResponse);
            }
        }
        // 只读寄存器
        else if (registerTypeId == 4) {
            CompletableFuture<ReadInputRegistersResponse> future = master
                    .sendRequest(new ReadInputRegistersRequest(address, Math.max(1, quantity)), unitId);
            // 工具类做的同步返回.实际使用推荐结合业务进行异步处理
            ReadInputRegistersResponse readInputRegistersResponse = future.get();
            if (readInputRegistersResponse != null) {
                ByteBuf buf = readInputRegistersResponse.getRegisters();
                result = readDataByType(buf, dataTypeId);
                ReferenceCountUtil.release(readInputRegistersResponse);
            }
        }
        return result;
    }

    private static Object readDataByType(ByteBuf buf, int type) {
        switch (type) {
            // 二进制
            case 1:
                return ByteUtil.intToBinary(buf.readUnsignedShort());
            // 整形
            case 2:
                return buf.readShort();
            // 十六进制
            case 3:
                byte[] bytes = new byte[buf.capacity()];
                buf.readBytes(bytes, 0, buf.capacity());
                return ByteUtil.byteArrToHexString(bytes, true);
            // 浮点
            case 4:
                return buf.readFloat();
            // 浮点(高低位交换)
            case 5:
                byte[] datasSwapped = new byte[4];
                buf.readBytes(datasSwapped);
                return ByteUtil.byte2floatSwapped(datasSwapped);
            // 浮点 buf->float
            case 6:
                byte[] data = new byte[4];
                buf.readBytes(data);
                // 使用 ByteBuffer 将字节数组转换为浮点数
                return ByteBuffer.wrap(data).getFloat();
            default:
                byte[] datas1 = new byte[buf.readableBytes()];
                buf.readBytes(datas1);
                return ByteUtil.byteArrToHexString(datas1);
        }
    }
}