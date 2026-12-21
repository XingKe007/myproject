//package com.xdj.myproject.config;
//
//import com.zaxxer.hikari.HikariConfig;
//import com.zaxxer.hikari.HikariDataSource;
//import org.apache.ibatis.session.SqlSessionFactory;
//import org.mybatis.spring.SqlSessionFactoryBean;
//import org.mybatis.spring.SqlSessionTemplate;
//import org.mybatis.spring.annotation.MapperScan;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Primary;
//import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
//import org.springframework.jdbc.datasource.DataSourceTransactionManager;
//import org.springframework.transaction.annotation.EnableTransactionManagement;
//
//import javax.sql.DataSource;
//
///**
// *
// */
//@Configuration
//@EnableTransactionManagement
//@MapperScan(value = {"com.xdj.myproject.mapper"},sqlSessionTemplateRef = "sqlSessionTemplate")
//public class DatabaseConfig {
//
//    @Value("${spring.datasource.url}")
//    private String jdbcUrl;
//
//    @Value("${spring.datasource.username}")
//    private String userName;
//
//    @Value("${spring.datasource.password}")
//    private String pwd;
//
//    @Primary
//    @Bean(name = "myDatasource")
//    public DataSource dataSource() {
//        HikariConfig config = new HikariConfig();
//        config.setJdbcUrl(jdbcUrl);
//        config.setUsername(userName);
//        config.setPassword(pwd);
//        config.addDataSourceProperty("cachePrepStmts", "true");
//        config.addDataSourceProperty("prepStmtCacheSize", "250");
//        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
//        config.addDataSourceProperty("allowMultiQueries", "true");
//        config.addDataSourceProperty("cacheServerConfiguration", "true");
//        config.addDataSourceProperty("alwaysSendSetIsolation", "false");
//        config.addDataSourceProperty("useLocalSessionState", "true");
//        config.addDataSourceProperty("elideSetAutoCommits", "true");
//        config.addDataSourceProperty("maintainTimeStats", "false");
//        HikariDataSource hikariDataSource = new HikariDataSource(config);
//        return hikariDataSource;
//    }
//
////    @Primary
////    @Bean(name = "sqlSessionFactory")
////    public SqlSessionFactory sqlSessionFactory(@Qualifier("myDatasource") DataSource dataSource) throws Exception {
////        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
////        sqlSessionFactoryBean.setDataSource(dataSource);
////        sqlSessionFactoryBean.setMapperLocations(new PathMatchingResourcePatternResolver().getResource("classpath:/mybatis/mapper/*.xml"));
////        return sqlSessionFactoryBean.getObject();
////    }
////
////    @Primary
////    @Bean(name = "sqlSessionTemplate")
////    public SqlSessionTemplate sqlSessionTemplate(@Qualifier("sqlSessionFactory") SqlSessionFactory sessionFactory) {
////        SqlSessionTemplate sqlSessionTemplate = new SqlSessionTemplate(sessionFactory);
////        return sqlSessionTemplate;
////    }
////
////
////    @Primary
////    @Bean(name = "dataSourceTransactionManager")
////    public DataSourceTransactionManager dataSourceTransactionManager(@Qualifier("myDatasource") DataSource dataSource) {
////        DataSourceTransactionManager transactionManager = new DataSourceTransactionManager(dataSource);
////        return transactionManager;
////    }
//
//}
