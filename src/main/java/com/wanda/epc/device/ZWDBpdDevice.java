package com.wanda.epc.device;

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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;


/**
 * @author Liurs
 * @project iot-epc-module
 * @description 中万达变配电采集器
 * @date 2023/03/02 15:44:36
 */
@Slf4j
@Service
public class ZWDBpdDevice extends BaseDevice{

    private final static Logger logger = LoggerFactory.getLogger(ZWDBpdDevice.class);


    @Autowired
    CommonDevice commonDevice;

    /**
     * ModbusIp
     */
    @Value("${modbus.serverIPZWD}")
    private String serverIp;

    /**
     * ModbusPort
     */
    @Value("${modbus.port}")
    private Integer port;

    private static ModbusTcpMaster master;

    private static Object  result = null;


    /***
     * 寄存器类型
     */
    private static int registerTypeId = 3;

    /***
     * 数据类型 遥测点 float
     */
    private static int dataTypeId_yaoce = 4;


    /***
     * 数据类型 遥信点 二进制
     */
    private static int dataTypeId_yaoxin = 1;

    /***
     * 设备号
     */
    private static int unitId = 1;

    /***
     * 线圈长度 遥测点 2
     */
    private static int quantity_yaoce = 2;

    /***
     * 线圈长度 遥信点 1
     */
    private static int quantity_yaoxin = 1;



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
        Set<String> outParamIdSet = deviceParamListMap.keySet();
        for (String  outParam :outParamIdSet) {
            try {
                if (outParam.contains(serverIp)){
                    String[] split = outParam.split("_");
                    //遥测点  modbusIp_寄存器地址
                    if (split.length==2){
                        Integer address = Integer.valueOf(split[1]) +1;
                        String value = String.valueOf(readDevInfo(registerTypeId, dataTypeId_yaoce, address, unitId, quantity_yaoce));
                        List<DeviceMessage> deviceMessagesList = deviceParamListMap.get(outParam);
                        if (!CollectionUtils.isEmpty(deviceMessagesList)) {
                            for (DeviceMessage deviceMessage : deviceMessagesList) {
                                deviceMessage.setValue(value);
                                sendMessage(deviceMessage);
                                logger.info("【中万达变电所】采集到{}的值为{}", outParam, value);
                            }
                        }
                    }
                    //遥信点 modbusIp_寄存器地址_bit位
                    else if (split.length == 3){
                        Integer address = Integer.valueOf(split[1]) +1;
                        String value = String.valueOf(readDevInfo(registerTypeId, dataTypeId_yaoxin, address, unitId, quantity_yaoxin));
                        value = String.valueOf(value.charAt(Integer.valueOf(split[2])));
                        List<DeviceMessage> deviceMessagesList = deviceParamListMap.get(outParam);
                        if (!CollectionUtils.isEmpty(deviceMessagesList)) {
                            for (DeviceMessage deviceMessage : deviceMessagesList) {
                                deviceMessage.setValue(value);
                                sendMessage(deviceMessage);
                                logger.info("【中万达变电所】采集到{}的值为{}", outParam, value);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                logger.info("【中万达变电所】采集{}号地址数据失败:{}", outParam, e.getMessage());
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
     *
     * @Param  registerTypeId 寄存器类型
     * @Param  dataTypeId 数据类型
     * @Param  address 寄存器地址
     * @Param  unitId 设备号
     * @Param  quantity 寄存器个数
     */
    public static Object readDevInfo(int  registerTypeId, int  dataTypeId,  int address, int unitId, int quantity) throws Exception {
        address = Math.max(0, address - 1);

        if (registerTypeId == 1) {// 读写线圈
            CompletableFuture<ReadCoilsResponse> future = master
                    .sendRequest(new ReadCoilsRequest(address, Math.max(1, quantity)), unitId);
            ReadCoilsResponse readCoilsResponse = future.get();// 工具类做的同步返回.实际使用推荐结合业务进行异步处理
            if (readCoilsResponse != null) {
                ByteBuf buf = readCoilsResponse.getCoilStatus();
                result = buf.readBoolean();
                // number或boolean
                if(result instanceof Boolean){
                    if ((boolean) result) {
                        result = 1;
                    } else {
                        result = 0;
                    }
                }
                ReferenceCountUtil.release(readCoilsResponse);
            }
        } else if (registerTypeId == 2) {// 读输入点开关量
            CompletableFuture<ReadDiscreteInputsResponse> future = master
                    .sendRequest(new ReadDiscreteInputsRequest(address, Math.max(1, quantity)), unitId);
            ReadDiscreteInputsResponse discreteInputsResponse = future.get();// 工具类做的同步返回.实际使用推荐结合业务进行异步处理
            if (discreteInputsResponse != null) {
                ByteBuf buf = discreteInputsResponse.getInputStatus();
                // number或boolean
                if(result instanceof Boolean){
                    if ((boolean) result) {
                        result = 1;
                    } else {
                        result = 0;
                    }
                }
                ReferenceCountUtil.release(discreteInputsResponse);
            }
        } else if (registerTypeId == 3) {// 读写寄存器(HOLDING REGISTER)
            CompletableFuture<ReadHoldingRegistersResponse> future = master
                    .sendRequest(new ReadHoldingRegistersRequest(address, Math.max(1, quantity)), unitId);
            ReadHoldingRegistersResponse readHoldingRegistersResponse = future.get();// 工具类做的同步返回.实际使用推荐结合业务进行异步处理
            if (readHoldingRegistersResponse != null) {
                ByteBuf buf = readHoldingRegistersResponse.getRegisters();
                result = readDataByType(buf, dataTypeId);
                ReferenceCountUtil.release(readHoldingRegistersResponse);
            }
        } else if (registerTypeId == 4) {// 只读寄存器
            CompletableFuture<ReadInputRegistersResponse> future = master
                    .sendRequest(new ReadInputRegistersRequest(address, Math.max(1, quantity)), unitId);
            ReadInputRegistersResponse readInputRegistersResponse = future.get();// 工具类做的同步返回.实际使用推荐结合业务进行异步处理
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
            case 1: // 二进制
                return ByteUtil.intToBinary(buf.readUnsignedShort());
            case 2: // 整形
                return buf.readShort();
            case 6: // float
                return buf.readShort();
            case 4: // 浮点
                return  buf.readFloat();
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

    public static void main(String[] args) {
        String myString = "01000011011010101011001100110011";
        int intBits = Integer.parseInt(myString, 2);
        System.out.println(intBits);
        float myFloat = Float.intBitsToFloat(intBits);
        System.out.println(myFloat);
        String s = Integer.toBinaryString(
                Float.floatToIntBits(232.600f)
        );
        System.out.println(s);
    }


}
