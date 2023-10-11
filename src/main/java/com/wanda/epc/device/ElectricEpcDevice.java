package com.wanda.epc.device;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.wanda.epc.mapper.electric.ElectricDataMapper;
import com.wanda.epc.mapper.service.ServiceDataMapper;
import com.wanda.epc.param.DeviceMessage;
import com.wanda.epc.vo.ElectricDataVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Calendar;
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

    @Value("${epc.gcId}")
    private String gcId;

    @Value("${not-calculate.projectId}")
    private List<String> notCalculateProjectList;

    @Value("${not-defaultValue.projectId}")
    private List<String> notDefaultValueProjectList;

    private boolean skipCalc;

    private boolean isDefaultValue;

    @PostConstruct
    public void init() {
        skipCalc = notCalculateProjectList.contains(gcId);
        isDefaultValue = !notDefaultValueProjectList.contains(gcId);
    }

    @Override
    public void sendMessage(DeviceMessage dm) {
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
            String month = DateUtil.format(new Date(), "yyyyMM");
            List<DeviceMessage> deviceMessageList = deviceParamListMap.get(key);
            if (CollectionUtil.isNotEmpty(deviceMessageList)) {
                for (DeviceMessage deviceMessage : deviceMessageList) {
//                    if (Objects.equals(deviceMessage.getParamName(), "breakerStatus")) {
//                        deviceMessage.setValue("1");
//                        sendMessage(deviceMessage);
//                        log.info("采集到点位{}的值：{}", key, deviceMessage.getValue());
//                        continue;
//                    }
                    Double data = null;
                    try {
                        if (Objects.equals(funcId, "0")) {
                            String paramName = deviceMessage.getParamName();
                            if (skipCalc || Objects.equals(paramName, "wD_shangyixiaoshinenghao")) {
                                // 上一小时能耗
                                String tableName = month + "_servicedata_" + buildingId + "_t1";
                                ElectricDataVo electricDataVo = serviceDataMapper.queryElectricData(tableName, sign, funcId);
                                if (Objects.nonNull(electricDataVo)) {
                                    data = electricDataVo.getData();
                                }
                            } else {
                                // 上一小时累计电能
                                String tableName = month.concat("_monthdata_").concat(buildingId);
                                Calendar calendar = Calendar.getInstance();
                                // 将 Calendar 时间减去一小时
                                calendar.add(Calendar.HOUR_OF_DAY, -1);
                                Date modifiedDate = calendar.getTime();
                                String queryTimeStart = DateUtil.format(modifiedDate, "yyyy-MM-dd HH:mm");
                                String queryTimeEnd = DateUtil.format(new Date(), "yyyy-MM-dd HH:mm");
                                List<ElectricDataVo> electricDataVoList = electricDataMapper.queryElectricData1(tableName, queryTimeStart, queryTimeEnd, sign, funcId);
                                if (CollectionUtil.isNotEmpty(electricDataVoList)) {
                                    if (electricDataVoList.size() > 1) {
                                        data = electricDataVoList.get(0).getData() - electricDataVoList.get(electricDataVoList.size() - 1).getData();
                                    } else {
                                        data = electricDataVoList.get(0).getData();
                                        log.info("未计算上一小时电能，数据缺失");
                                    }
                                }
                            }
                        } else {
                            data = getElectricData(sign, funcId);
                        }
                        if (Objects.isNull(data)) {
                            log.error("点位在数据库中无法查到对应值，请查证sign: [{}]，funcid: [{}]", sign, funcId);
                            if (isDefaultValue) {
                                // 默认值0
                                data = 0.0;
                            }
                        }
                        deviceMessage.setValue(Objects.isNull(data) ? null : String.format("%.2f", data));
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

    private String formatData(String data) {
        if (StringUtils.isBlank(data)) {
            return data;
        }
        int i = data.indexOf(".");
        if (i != -1) {
            String s = data.substring(i + 1);
            if (s.length() > 2) {
                data = data.substring(0, i + 1) + s.substring(0, 2);
            }
        }
        return data.replace("-", "");
    }

    private Double getElectricData(String sign, String funcId) {
        String month = DateUtil.format(new Date(), "yyyyMM");
        String tableName;
        ElectricDataVo electricDataVo;
        try {
            tableName = "electriccurrentdata_" + buildingId;
            electricDataVo = electricDataMapper.queryElectricData(tableName, sign, funcId);
            if (null != electricDataVo) {
                return electricDataVo.getData();
            }
        } catch (Exception e) {
//            e.printStackTrace();
            log.error(e.getMessage(), e);
        }
        try {
            tableName = month + "_monthdata_" + buildingId;
            electricDataVo = electricDataMapper.queryMonthData(tableName, sign, funcId);
            if (null != electricDataVo) {
                return electricDataVo.getData();
            }
        } catch (Exception e) {
//            e.printStackTrace();
            log.error(e.getMessage(), e);
        }
        try {
            tableName = month + "_servicedata_" + buildingId + "_t1";
            electricDataVo = serviceDataMapper.queryElectricData(tableName, sign, funcId);
            if (null != electricDataVo) {
                return electricDataVo.getData();
            }
        } catch (Exception e) {
//            e.printStackTrace();
            log.error(e.getMessage(), e);
        }
        try {
            tableName = "discretedata_" + buildingId;
            electricDataVo = electricDataMapper.queryDiscretedata(tableName, sign, funcId);
            if (null != electricDataVo) {
                return electricDataVo.getData();
            }
        } catch (Exception e) {
//            e.printStackTrace();
            log.error(e.getMessage(), e);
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