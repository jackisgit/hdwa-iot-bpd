package com.wanda.epc.device;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wanda.epc.param.DeviceMessage;
import com.wanda.epc.util.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Slf4j
@Service
public class PowerTransformerDevice extends BaseDevice {

    @Value("${power.url:http://10.141.160.131:8088/side/point_value/query}")
    private String serviceUrl;

    @Autowired
    CommonDevice commonDevice;

    private Map<String,Set<String>> addressParam = new HashMap<>();

    @Override
    public void sendMessage(DeviceMessage dm) {
        //如果数据变化则，发送emqx
        if (dm != null) {
            commonDevice.sendMessage(dm);
        }
    }

    @Override
    public boolean processData() throws JsonProcessingException {
        if (addressParam.size()==0){
            loadAddressList();
        }
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonString = objectMapper.writeValueAsString(addressParam);
        String result = HttpClientUtil.postJson(serviceUrl, null,null, jsonString);
        List<JSONObject> powerTransformer = (List) JSONPath.eval(result, "$.data");
        if (!CollectionUtils.isEmpty(powerTransformer)){
            for (JSONObject power : powerTransformer) {
                String point = power.getString("point");
                String value = power.getString("value");
                String time = power.getString("time");
                List<DeviceMessage> deviceMessagesList = deviceParamListMap.get(point);
                if (!CollectionUtils.isEmpty(deviceMessagesList)){
                    for (DeviceMessage deviceMessage : deviceMessagesList){
                        deviceMessage.setValue(value);
                        sendMessage(deviceMessage);
                        log.info("{}设备 点位:{} 时间：{} 值:{} ", deviceMessage.getEqId(), point, time, value);
                    }
                }

            }
        }
        return true;
    }

    @Override
    public void dispatchCommand(String meter, Integer funcid, String value, String message) {

    }

    @Override
    public boolean processData(String... obj){
        return false;
    }

    /**
     * @Description 记载子系统地址到addressList
     */
    private void loadAddressList(){
        Set<String> address = new HashSet<>();
        for (String outParamId :deviceParamListMap.keySet()){
            address.add(outParamId);
        }
        addressParam.put("points",address);
    }

}