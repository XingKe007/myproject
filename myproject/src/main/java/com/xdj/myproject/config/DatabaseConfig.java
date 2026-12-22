package com.xdj.myproject.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * 动态数据源配置：master 使用 ShardingSphere 数据源，slave 使用独立数据源。
 */
@Configuration
public class DatabaseConfig {

    public static final String MASTER = "master";
    public static final String SLAVE = "slave";

    @Bean(name = "slaveDataSource")
    @ConfigurationProperties(prefix = "dynamic.datasource.slave")
    public DruidDataSource slaveDataSource() {
        return new DruidDataSource();
    }

    @Primary
    @Bean(name = "dynamicDataSource")
    public DataSource dynamicDataSource(@Lazy @Qualifier("shardingSphereDataSource") DataSource shardingSphereDataSource,
                                        @Lazy @Qualifier("slaveDataSource") DataSource slaveDataSource) {
        Map<Object, Object> targetDataSources = new HashMap<>();
        targetDataSources.put(MASTER, shardingSphereDataSource);
        targetDataSources.put(SLAVE, slaveDataSource);

        DynamicDataSource dynamicDataSource = new DynamicDataSource();
        dynamicDataSource.setTargetDataSources(targetDataSources);
        dynamicDataSource.setDefaultTargetDataSource(shardingSphereDataSource);
        return dynamicDataSource;
    }
}
