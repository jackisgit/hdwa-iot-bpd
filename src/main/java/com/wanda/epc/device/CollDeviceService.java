package com.wanda.epc.device;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.wanda.epc.param.DeviceMessage;
import com.wanda.epc.service.QueryDataService;
import com.wanda.epc.util.ConvertUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 数据采集服务
 *
 * @author abao
 * @since 2024/4/23
 */
@Slf4j
@Service
public class CollDeviceService extends BaseDevice {

    @Autowired
    CommonDevice commonDevice;

    @Autowired
    private QueryDataService queryDataService;

    @Value("${epc.buildingId}")
    private String buildingId;

    @Value("${epc.gcId}")
    private String gcId;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @Override
    public void sendMessage(DeviceMessage dm) {
        if (dm != null) {
            commonDevice.sendMessage(dm);
        }
    }

    @Override
    public boolean processData() {
        log.info("=====================开始进行数据采集=====================");
        // 上一个小时
        LocalDateTime previousHourWithZeroMinSec = LocalDateTime.now().minusHours(1).withMinute(0).withSecond(0);
        String startTime = previousHourWithZeroMinSec.format(formatter);
        // 当前小时
        LocalDateTime currentHourWithZeroMinSec = LocalDateTime.now().withMinute(0).withSecond(0);
        String endTime = currentHourWithZeroMinSec.format(formatter);

        for (String key : deviceParamListMap.keySet()) {
            String[] param = key.split("_");
            if (param.length < 2) {
                log.error("采集器或子系统地址配置有误, key: {}, value: {}", key, JSONUtil.toJsonStr(deviceParamListMap.get(key)));
                continue;
            }
            String sign = param[0];
            String funcId = param[1];
            String point = param[2];
            List<DeviceMessage> deviceMessageList = deviceParamListMap.get(key);
            if (CollectionUtil.isNotEmpty(deviceMessageList)) {
                for (DeviceMessage deviceMessage : deviceMessageList) {
                    Double data;
                    try {
                        String paramName = deviceMessage.getParamName();
                        // 上一小时能耗
                        if (Objects.equals(paramName, "wD_shangyixiaoshinenghao")) {
                            data = (Double) queryDataService.getEnergyConsumptionInTheLastHour(sign + "_" + funcId, point, startTime, endTime);
                        } else {
                            data = (Double) queryDataService.getParamValue(sign + "_" + funcId, point);
                        }
                        deviceMessage.setValue(Objects.isNull(data) ? null : String.format("%.2f", data));
                        deviceMessage.setUpdateTime(ConvertUtil.getNowDateTime("yyyyMMddHHmmss"));
                        sendMessage(deviceMessage);
                        log.info("采集到点位{}的值：{}", key, deviceMessage.getValue());
                    } catch (Exception e) {
                        log.error("采集点位[" + key + "]失败", e);
                    }
                }
            }
        }
        log.info("=====================数据采集完成=====================");
        return true;
    }

    @Override
    public void dispatchCommand(String meter, Integer funcid, String value, String message) {
    }

    @Override
    public boolean processData(String... obj) throws Exception {
        return false;
    }
}
