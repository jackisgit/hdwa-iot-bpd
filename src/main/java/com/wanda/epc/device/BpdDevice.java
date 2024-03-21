package com.wanda.epc.device;

import com.serotonin.modbus4j.ModbusMaster;
import com.serotonin.modbus4j.msg.ReadCoilsRequest;
import com.serotonin.modbus4j.msg.ReadCoilsResponse;
import com.serotonin.modbus4j.msg.ReadHoldingRegistersRequest;
import com.serotonin.modbus4j.msg.ReadHoldingRegistersResponse;
import com.wanda.epc.param.DeviceMessage;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import javax.annotation.PostConstruct;
import java.util.*;

/**
 * @description: 上海松江变配电采集器
 * @author LiuRS
 * @date: 2023/9/26 10:18
 */
@Slf4j
@Service
public class BpdDevice extends BaseDevice {

    private final static Logger logger = LoggerFactory.getLogger(BpdDevice.class);

    @Autowired
    private CommonDevice commonDevice;

    private static ModbusMaster master;

    private Map<String, String> closingMap;

    @Autowired
    ModbusConfig modbusConfig;

    @PostConstruct
    public void init() {

        try {
            log.info("初始化开始---------------");
            master = ModbusUtils.getSerialPortRtuMaster(modbusConfig.getPortName(), modbusConfig.baudRate,
                    modbusConfig.dataBits, modbusConfig.stopBits, modbusConfig.getParity());
        } catch (Exception e) {
            log.error("读寄存器内容异常：", e);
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
        try {
            ReadHoldingRegistersRequest request = new ReadHoldingRegistersRequest(1, 0, 120);
            ReadHoldingRegistersResponse response = (ReadHoldingRegistersResponse)master.send(request);
            if (! response.isException()) {
                short[] shortData = response.getShortData();
                log.info("查询出地址：01，功能码：03的数据为{}", Arrays.toString(response.getShortData()));
                closingMap = new HashMap<>();
                for (int i =0; i <120; i++){
                    String value = String.valueOf(shortData[i]);
                    List<DeviceMessage> deviceMessagesList = deviceParamListMap.get("1_"+i);
                    if (!CollectionUtils.isEmpty(deviceMessagesList)){
                        for (DeviceMessage deviceMessage : deviceMessagesList) {
                            deviceMessage.setValue(value);
                            sendMessage(deviceMessage);
                            logger.info("采集到{}【{}】的值为{}", deviceMessage.getEqId(), deviceMessage.getParamName(), value);
                            closingMap.put(String.valueOf(i), value);
                        }
                    }
                }
            } else {
                logger.error("读地址：01，功能码：03内容异常:{}", response.getExceptionMessage());
            }
        } catch (Exception e) {
            logger.error("读取地址：01，功能码：03异常",e);
        }

        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

        try {
            ReadHoldingRegistersRequest request = new ReadHoldingRegistersRequest(2, 0, 120);
            ReadHoldingRegistersResponse response = (ReadHoldingRegistersResponse)master.send(request);
            if (! response.isException()) {
                short[] shortData = response.getShortData();
                log.info("查询出地址：02，功能码：03的数据为{}", Arrays.toString(response.getShortData()));
                for (int i =0; i <40; i++){
                    String value = String.valueOf(shortData[i]);
                    List<DeviceMessage> deviceMessagesList = deviceParamListMap.get("2_"+i);
                    if (!CollectionUtils.isEmpty(deviceMessagesList)){
                        for (DeviceMessage deviceMessage : deviceMessagesList) {
                            deviceMessage.setValue(value);
                            sendMessage(deviceMessage);
                            logger.info("采集到{}【{}】的值为{}", deviceMessage.getEqId(), deviceMessage.getParamName(), value);
                        }
                    }
                }
            } else {
                logger.info("读地址：02，功能码：03内容异常:{}", response.getExceptionMessage());
            }
        } catch (Exception e) {
            logger.error("读取地址：02，功能码：03异常",e);
        }

        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

        try {
            ReadHoldingRegistersRequest request = new ReadHoldingRegistersRequest(4, 0, 120);
            ReadHoldingRegistersResponse response = (ReadHoldingRegistersResponse)master.send(request);
            if (! response.isException()) {
                short[] shortData = response.getShortData();
                log.info("查询出地址：04，功能码：03的数据为{}", Arrays.toString(response.getShortData()));
                for (int i =0; i <57; i++){
                    String value = String.valueOf(shortData[i]);
                    List<DeviceMessage> deviceMessagesList = deviceParamListMap.get("4_"+i);
                    if (!CollectionUtils.isEmpty(deviceMessagesList)){
                        for (DeviceMessage deviceMessage : deviceMessagesList) {
                            deviceMessage.setValue(value);
                            sendMessage(deviceMessage);
                            logger.info("采集到{}【{}】的值为{}", deviceMessage.getEqId(), deviceMessage.getParamName(), value);
                        }
                    }
                }
            } else {
                logger.info("读取地址：04，功能码：03内容异常:{}", response.getExceptionMessage());
            }
        } catch (Exception e) {
            logger.error("读取地址：04，功能码：03异常",e);
        }

        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

        try {
            ReadCoilsRequest request = new ReadCoilsRequest(3, 0, 120);
            ReadCoilsResponse response = (ReadCoilsResponse)master.send(request);
            if (! response.isException()) {
                boolean[] booleanData = response.getBooleanData();
                log.info("查询出地址：03，功能码：01的数据为{}", Arrays.toString(booleanData));
                for (int i =0; i < 120; i++){
                    String value = String.valueOf(booleanData[i]);
                    List<DeviceMessage> deviceMessagesList = deviceParamListMap.get("3_"+i);
                    if (!CollectionUtils.isEmpty(deviceMessagesList)){
                        for (DeviceMessage deviceMessage : deviceMessagesList) {
                            deviceMessage.setValue(value);
                            sendMessage(deviceMessage);
                            logger.info("采集到{}【{}】的值为{}", deviceMessage.getEqId(), deviceMessage.getParamName(), value);
                        }
                    }
                }
            } else {
                logger.info("读取地址：03，功能码：01内容异常:{}", response.getExceptionMessage());
            }
        } catch (Exception e) {
            logger.error("读取地址：03，功能码：01异常:",e);
        }
        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

        try {
            ReadCoilsRequest request = new ReadCoilsRequest(5, 0, 120);
            ReadCoilsResponse response = (ReadCoilsResponse)master.send(request);
            if (! response.isException()) {
                boolean[] booleanData = response.getBooleanData();
                log.info("查询出地址：05，功能码：01的数据为{}", Arrays.toString(booleanData));
                for (int i =0; i <16; i++){
                    String value = String.valueOf(booleanData[i]).equals("true") ? "1" : "0";
                    List<DeviceMessage> deviceMessagesList = deviceParamListMap.get("5_"+i);
                    if (!CollectionUtils.isEmpty(deviceMessagesList)){
                        for (DeviceMessage deviceMessage : deviceMessagesList) {
                            deviceMessage.setValue(value);
                            sendMessage(deviceMessage);
                            logger.info("采集到{}【{}】的值为{}", deviceMessage.getEqId(), deviceMessage.getParamName(), value);
                        }
                    }
                }
            } else {
                logger.info("读取地址：05，功能码：01内容异常:{}", response.getExceptionMessage());
            }
        } catch (Exception e) {
            logger.error("读取地址：05，功能码：01异常:",e);
        }
        closingStatus();
        return false;
    }

    /***
     * 合闸状态判断
     */
    private void closingStatus(){
        Set<String> outParamIdSet = deviceParamListMap.keySet();
        for (String  outParam :outParamIdSet){
            String[] split = outParam.split("_");
            if (split.length == 3){
                String uab = split[0];
                String ubc = split[1];
                String uca = split[2];
                String uabValue = closingMap.get(uab);
                String ubcValue = closingMap.get(ubc);
                String ucaValue = closingMap.get(uca);
                String value = "";
                if (uabValue.equals("0") && ubcValue.equals("0") && ucaValue.equals("0")){
                    value = "0";
                }else {
                    value = "1";
                }
                List<DeviceMessage> deviceMessagesList = deviceParamListMap.get(outParam);
                if (!CollectionUtils.isEmpty(deviceMessagesList)){
                    for (DeviceMessage deviceMessage : deviceMessagesList) {
                        deviceMessage.setValue(value);
                        sendMessage(deviceMessage);
                        logger.info("采集分合闸状态{}的值为{}", deviceMessage.getEqId(), value);
                    }
                }
            }
        }
        closingMap.clear();
    }

    @Override
    public void dispatchCommand(String meter, Integer funcid, String value, String message) throws Exception {
    }

    @Override
    public boolean processData(String... obj)  {
        return false;
    }


}