package com.wanda.epc;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.wanda.epc.device.BaseDevice;
import com.wanda.epc.device.CommonDevice;
import com.wanda.epc.mapper.electric.ElectricDataMapper;
import com.wanda.epc.mapper.service.ServiceDataMapper;
import com.wanda.epc.param.DeviceMessage;
import com.wanda.epc.vo.ElectricDataVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * @program: iot_epc
 * @description: 博锐尚格 变压器数据采集
 * @author: liurs
 * @create: 2022-11-08 10:09
 **/
@Slf4j
@Service
public class ElectricEpcDevice extends BaseDevice {

    @Resource
    private ElectricDataMapper electricDataMapper;

    @Resource
    private ServiceDataMapper serviceDataMapper;

    @Autowired
    CommonDevice commonDevice;

    @Value("${epc.buildingId}")
    private String buildingId;

    @Override
    public void sendMessage(DeviceMessage dm) {
        if (dm != null) {
            commonDevice.sendMessage(dm);
        }
    }

    @Override
    public boolean processData() {
        for (String key : deviceParamListMap.keySet()) {
            String[] param = key.split("_");
            try{
                if (param.length < 2) {
                    log.error("采集器或子系统地址配置有误, key: {}, value: {}", key, JSONUtil.toJsonStr(deviceParamListMap.get(key)));
                    continue;
                }
                String sign = param[0];
                String funcId = param[1];
                ElectricDataVo electricDataVo;
                if (Objects.equals(funcId, "0")) {
                    String tableTime = DateUtil.format(new Date(), "yyyyMM");
                    String serviceTableName = tableTime + "_servicedata_" + buildingId + "_t1";
                    electricDataVo = serviceDataMapper.queryElectricData(serviceTableName, sign, funcId);
                } else {
                    electricDataVo = getElectricDataVo(sign, funcId);
                }
                if (Objects.nonNull(electricDataVo)) {
                    List<DeviceMessage> deviceMessageList = deviceParamListMap.get(key);
                    for (DeviceMessage deviceMessage : deviceMessageList) {
                        String data = electricDataVo.getData();
                        if (data != null) {
                            data = data.replace("-", "");
                        }
                        deviceMessage.setValue(data);
                        sendMessage(deviceMessage);
                        log.info("采集到{}电流的值：{}", sign + "_" + funcId, deviceMessage.getValue());
                    }
                } else {
                    log.error("点位在数据库中无法查到对应值，请查证sign{}，funcid{}", sign, funcId);
                }
            } catch (Exception e) {
                log.error("采集点位[" + key + "]失败", e);
            }
        }
        return true;
    }

    private ElectricDataVo getElectricDataVo(String sign, String funcId) {
        String month = DateUtil.format(new Date(), "yyyyMM");
        String tableName = "electriccurrentdata_" + buildingId;
        ElectricDataVo electricDataVo = electricDataMapper.queryElectricData(tableName, sign, funcId);
        if (null != electricDataVo) {
            return electricDataVo;
        }
        String monthTableName = month + "_monthdata_" + buildingId;
        electricDataVo = electricDataMapper.queryMonthData(monthTableName, sign, funcId);
        if (null != electricDataVo) {
            return electricDataVo;
        }
        String serviceTableName = month + "_servicedata_" + buildingId + "_t1";
        electricDataVo = serviceDataMapper.queryElectricData(serviceTableName, sign, funcId);
        if (null != electricDataVo) {
            return electricDataVo;
        }
        tableName = "discretedata_" + buildingId;
        electricDataVo = electricDataMapper.queryDiscretedata(tableName, sign, funcId);
        if (null != electricDataVo) {
            return electricDataVo;
        }
        return null;
    }

    @Override
    public void dispatchCommand(String meter, Integer funcid, String value, String message) {
    }

    @Override
    public boolean processData(String... obj) throws Exception {
        return false;
    }

}