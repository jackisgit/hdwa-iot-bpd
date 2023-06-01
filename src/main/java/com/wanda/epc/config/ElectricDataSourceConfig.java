package com.wanda.epc.config;

import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * ElectricData数据库数据源配置 (博锐尚格能源子系统采集变压器配置)
 *
 * @Author liurs
 * @Date 11:17 2022/11/08
 **/
@Configuration
@EnableTransactionManagement
@MapperScan(basePackages = "com.wanda.epc.mapper.electric", sqlSessionTemplateRef = "electricSqlSessionTemplate")
public class ElectricDataSourceConfig {


    @Bean(name = "electricDataSource")
    @ConfigurationProperties(prefix = "db.electric")
    public DataSource electricDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "electricSqlSessionFactory")
    public SqlSessionFactory electricSqlSessionFactory(@Qualifier("electricDataSource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setTypeAliasesPackage("com.side.collect.entity.electric");
        sqlSessionFactoryBean.setPlugins(new Interceptor[]{mybatisSqlInterceptor()});
        sqlSessionFactoryBean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/electric/*.xml"));
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "electricTransactionManager")
    public DataSourceTransactionManager electricTransactionManager(@Qualifier("electricDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean(name = "electricSqlSessionTemplate")
    public SqlSessionTemplate electricSqlSessionTemplate(@Qualifier("electricSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean(name = "electricSqlInterceptor")
    public MybatisSqlInterceptor mybatisSqlInterceptor() {
        MybatisSqlInterceptor mybatisSqlInterceptor = new MybatisSqlInterceptor();
        Properties properties = new Properties();
        mybatisSqlInterceptor.setProperties(properties);
        return mybatisSqlInterceptor;
    }
}
