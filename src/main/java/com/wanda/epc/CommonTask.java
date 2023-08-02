package com.wanda.epc;

import com.wanda.epc.device.BHBpdDevice;
import com.wanda.epc.device.DWDBpdDevice;
import com.wanda.epc.device.XWDBpdDevice;
import com.wanda.epc.device.ZWDBpdDevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * @program: iot_epc
 * @description: 变配电采集
 * @author: liuruishuo
 * @create: 2023-08-01 17:07
 **/
@Configuration
@EnableScheduling
public class CommonTask {

    @Autowired
    private BHBpdDevice bhBpdDevice;

    @Autowired
    private DWDBpdDevice dwdBpdDevice;

    @Autowired
    private XWDBpdDevice xwdBpdDevice;

    @Autowired
    private ZWDBpdDevice zwdBpdDevice;

    @Scheduled(cron = "0/60 * * * * ?")
    public boolean processDataBh() {
        return bhBpdDevice.processData();
    }

    @Scheduled(cron = "0/60 * * * * ?")
    public boolean processDataDwd() {
        return dwdBpdDevice.processData();
    }

    @Scheduled(cron = "0/60 * * * * ?")
    public boolean processDataXwd() {
        return xwdBpdDevice.processData();
    }

    @Scheduled(cron = "0/60 * * * * ?")
    public boolean processDataZwd() {
        return zwdBpdDevice.processData();
    }

}
