package com.wanda.epc;

import com.wanda.epc.device.BaseDevice;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanInitializationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import javax.annotation.PostConstruct;
import java.util.Map;

/**
 * @program: iot_epc
 * @description: 变压器采集
 * @author: liuruishuo
 * @create: 2022-11-08 17:07
 **/
@Slf4j
@Configuration
@EnableScheduling
public class CommonTask {

    private BaseDevice baseDevice;

    @Value("${beanName}")
    private String beanName;

    @Autowired
    private ApplicationContext applicationContext;

    @PostConstruct
    public void init() {
        Map<String, BaseDevice> beansOfType = applicationContext.getBeansOfType(BaseDevice.class);
        baseDevice = beansOfType.get(beanName);
        if (baseDevice == null) {
            throw new BeanInitializationException("beanName: [" + beanName + "]不存在，请检查配置");
        }
        log.info("beanName: [" + beanName + "]初始化成功！");
    }

    @Scheduled(cron = "${epc.cron}")
    public boolean processData() throws Exception {
        return baseDevice.processData();
    }

}