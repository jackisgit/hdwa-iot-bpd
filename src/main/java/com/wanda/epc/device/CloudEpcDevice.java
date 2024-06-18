package com.wanda.epc.device;

import com.alibaba.fastjson.JSON;
import com.wanda.epc.param.DeviceMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 * @program: iot_epc
 * @description: 变压器数据采集
 * @author: abao
 * @create: 2024-06-17
 **/
@Slf4j
@Service
public class CloudEpcDevice extends BaseDevice {


    @Autowired
    CommonDevice commonDevice;


    @Autowired
    private JdbcTemplate sqlServerJdbcTemple;

    @Override
    public void sendMessage(DeviceMessage dm) {
        //如果数据变化则，发送emqx
        if (dm != null) {
            commonDevice.sendMessage(dm);
        }
    }

    @Override
    public boolean processData() {
        log.info("=====================开始进行数据采集=====================");
        String ycSql = "select * from dbo.td_yc";
        List<Map<String, Object>> ycMaps = sqlServerJdbcTemple.queryForList(ycSql);
        String yxSql = "select * from dbo.td_yx";
        List<Map<String, Object>> yxMaps = sqlServerJdbcTemple.queryForList(yxSql);

        ycMaps.forEach(stringObjectMap -> {
            log.info("yc数据：{}", JSON.toJSONString(stringObjectMap));
        });

        yxMaps.forEach(stringObjectMap -> {
            log.info("yx数据：{}", JSON.toJSONString(stringObjectMap));
        });

        deviceParamListMap.forEach((s, deviceMessages) -> {
            log.info("绑点：" + s + "====" + deviceMessages.get(0).toString());
        });

     /*   for (ElectricDataVo electricData : electricDataVos) {
            String funcid = electricData.getFuncid();
            String sign = electricData.getSign();
            List<DeviceMessage> deviceMessage = deviceParamListMap.get(sign + "_" + funcid);
            if (!CollectionUtils.isEmpty(deviceMessage)) {
                deviceMessage.forEach(device -> {
                    if (Objects.nonNull(device)) {
                        device.setValue(String.format("%.2f", electricData.getData()));
                        log.info("采集到{}变压器的值：{}", sign + "_" + funcid, electricData.getData());
                        sendMessage(device);
                    }
                });
            }
        }*/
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