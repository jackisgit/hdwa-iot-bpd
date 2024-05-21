package com.wanda.epc.config;

import org.apache.iotdb.session.pool.SessionPool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;


/**
 * @author: tangz
 * @since: 2023/3/8 11:00
 * @description:
 */
@Configuration
@ConfigurationProperties(prefix = "spring.iotdb")
public class IotdbConfig {

    @Value("${spring.iotdb.username}")
    private String username;

    @Value("${spring.iotdb.password}")
    private String password;

    @Value("${spring.iotdb.ip}")
    private String ip;

    @Value("${spring.iotdb.fetchSize}")
    private int fetchSize;

    @Bean(name = "iotdb")
    public SessionPool getSessionPool() {
        List<String> nodeUrls = Arrays.asList(ip.split(","));
        return new SessionPool(nodeUrls, username, password, fetchSize);
    }


}
