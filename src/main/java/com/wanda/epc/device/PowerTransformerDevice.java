package com.wanda.epc.device;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.wanda.epc.param.DeviceMessage;
import com.wanda.epc.util.ConvertUtil;
import com.wanda.epc.util.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class PowerTransformerDevice extends BaseDevice {

    @Value("${power.url:http://10.1.106.21:8888/EMS_WDPD/webservice/restful/test/json}")
    private String serviceUrl;

    @Value("${epc.gatewayId}")
    private String gatewayId;

    @Autowired
    CommonDevice commonDevice;

    @Override
    public void sendMessage(DeviceMessage dm) {
        //如果数据变化则，发送emqx
        if (dm != null) {
            commonDevice.sendMessage(dm);
        }
    }

    @Override
    public boolean processData() throws Exception {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Length", "675");
        headers.put("Content-Type", "application/json");
        String param = "{\"version\":\"0.1\",\"type\":\"powerview\",\"powerview\":{\"mark\":\"powerview\",\"collection\":\"transformerLoadRateList\"},\"criteria\":{\"buildingSign\":\"1101050001\"}}";
        String result = HttpClientUtil.postJson(serviceUrl, null, headers, param);
        List<JSONObject> powerTransformerVos = (List) JSONPath.eval(result, "$.content");
        for (JSONObject power : powerTransformerVos) {
            DeviceMessage deviceMessage = new DeviceMessage();
            String value = "";
            if (power.getString("sign").equals("100000250")) {
                value = String.valueOf(power.getString("value"));
                deviceMessage = deviceParamMap.get("fuzai1");
            } else if (power.getString("sign").equals("100000251")) {
                value = String.valueOf(power.getString("value"));
                deviceMessage = deviceParamMap.get("fuzai2");
            } else if (power.getString("sign").equals("100000252")) {
                value = String.valueOf(power.getString("value"));
                deviceMessage = deviceParamMap.get("fuzai3");
            } else if (power.getString("sign").equals("100000253")) {
                value = String.valueOf(power.getString("value"));
                deviceMessage = deviceParamMap.get("fuzai4");
            } else if (power.getString("sign").equals("100000248")) {
                value = String.valueOf(power.getString("value"));
                deviceMessage = deviceParamMap.get("fuzai5");
            } else if (power.getString("sign").equals("100000249")) {
                value = String.valueOf(power.getString("value"));
                deviceMessage = deviceParamMap.get("fuzai6");
            }
            if (deviceMessage != null) {
                deviceMessage.setValue(value);
                deviceMessage.setUpdateTime(ConvertUtil.getNowDateTime("yyyyMMddHHmmss"));
                sendMessage(deviceMessage);
            }
            log.info("北京CBD万达广场变配电负载率结果集：{}", power.getString("sign") + "的值" + value);
        }
        return true;
    }

    @Override
    public void dispatchCommand(String meter, Integer funcid, String value, String message) throws Exception {

    }

    @Override
    public boolean processData(String... obj) throws Exception {
        return false;
    }

}