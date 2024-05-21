package com.wanda.epc.device;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.wanda.epc.param.DeviceMessage;
import com.wanda.epc.service.QueryDataService;
import com.wanda.epc.util.ConvertUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class PowerTransformerDevice extends BaseDevice {

    @Autowired
    private CommonDevice commonDevice;

    @Autowired
    private QueryDataService queryDataService;

    private Map<String, Set<String>> addressParam = new HashMap<>();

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
                    try {
                        Double data = (Double) queryDataService.getParamValue(sign + "_" + funcId, point);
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

    /*@Override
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
    }*/

    @Override
    public void dispatchCommand(String meter, Integer funcid, String value, String message) {

    }

    @Override
    public boolean processData(String... obj) {
        return false;
    }

    /**
     * @Description 记载子系统地址到addressList
     */
    private void loadAddressList() {
        Set<String> address = new HashSet<>();
        for (String outParamId : deviceParamListMap.keySet()) {
            address.add(outParamId);
        }
        addressParam.put("points", address);
    }

}