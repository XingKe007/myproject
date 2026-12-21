//package com.xdj.myproject.interepter;
//
//import lombok.extern.slf4j.Slf4j;
//import org.apache.ibatis.executor.Executor;
//import org.apache.ibatis.executor.statement.RoutingStatementHandler;
//import org.apache.ibatis.executor.statement.StatementHandler;
//import org.apache.ibatis.mapping.BoundSql;
//import org.apache.ibatis.mapping.MappedStatement;
//import org.apache.ibatis.mapping.ParameterMapping;
//import org.apache.ibatis.mapping.SqlSource;
//import org.apache.ibatis.plugin.*;
//import org.apache.ibatis.session.ResultContext;
//import org.apache.ibatis.session.ResultHandler;
//import org.apache.ibatis.session.RowBounds;
//import org.redisson.cache.CacheKey;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Component;
//
//import java.lang.reflect.Method;
//import java.sql.Connection;
//import java.util.Objects;
//import java.util.Properties;
//import java.util.logging.Logger;
//
//@Slf4j
//@Component
//@Intercepts(
//        {
//                @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
//                @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class, CacheKey.class, BoundSql.class}),
//        })
//public class MyBatisInterceptor implements Interceptor {
//
//
//    @Override
//    public Object intercept(Invocation invocation) throws Throwable {
//        // TODO Auto-generated method stub
//        Object[] args = invocation.getArgs();
//        MappedStatement ms = (MappedStatement) args[0];
//        Object parameter = args[1];
//        RowBounds rowBounds = (RowBounds) args[2];
//        ResultHandler resultHandler = (ResultHandler) args[3];
//        Executor executor = (Executor) invocation.getTarget();
//        org.apache.ibatis.cache.CacheKey cacheKey;
//        BoundSql boundSql;
//        //由于逻辑关系，只会进入一次
//        if (args.length == 4) {
//            //4 个参数时
//            boundSql = ms.getBoundSql(parameter);
//            cacheKey = executor.createCacheKey(ms, parameter, rowBounds, boundSql);
//        } else {
//            //6 个参数时
//            cacheKey = (org.apache.ibatis.cache.CacheKey) args[4];
//            boundSql = (BoundSql) args[5];
//        }
//        DataScope dataScope = getDataScope(ms);
//        if (Objects.nonNull(dataScope)) {
//            String origSql = boundSql.getSql();
//            log.info("origSql : {}", origSql);
//            // 组装新的 sql
//            // todo you weaving business
//            String newSql = origSql + " limit 1";
//
//            // 重新new一个查询语句对象
//            BoundSql newBoundSql = new BoundSql(ms.getConfiguration(), newSql,
//                    boundSql.getParameterMappings(), boundSql.getParameterObject());
//
//            // 把新的查询放到statement里
//            MappedStatement newMs = newMappedStatement(ms, new BoundSqlSource(newBoundSql));
//            for (ParameterMapping mapping : boundSql.getParameterMappings()) {
//                String prop = mapping.getProperty();
//                if (boundSql.hasAdditionalParameter(prop)) {
//                    newBoundSql.setAdditionalParameter(prop, boundSql.getAdditionalParameter(prop));
//                }
//            }
//
//            args[0] = newMs;
//            if (args.length == 6) {
//                args[5] = newMs.getBoundSql(parameter);
//            }
//        }
//        log.info("mybatis intercept sql:{},Mapper方法是：{}", boundSql.getSql(), ms.getId());
//
//
//        return invocation.proceed();
//    }
//
//    private MappedStatement newMappedStatement(MappedStatement ms, SqlSource newSqlSource) {
//        MappedStatement.Builder builder = new
//                MappedStatement.Builder(ms.getConfiguration(), ms.getId(), newSqlSource, ms.getSqlCommandType());
//        builder.resource(ms.getResource());
//        builder.fetchSize(ms.getFetchSize());
//        builder.statementType(ms.getStatementType());
//        builder.keyGenerator(ms.getKeyGenerator());
//        if (ms.getKeyProperties() != null && ms.getKeyProperties().length > 0) {
//            builder.keyProperty(ms.getKeyProperties()[0]);
//        }
//        builder.timeout(ms.getTimeout());
//        builder.parameterMap(ms.getParameterMap());
//        builder.resultMaps(ms.getResultMaps());
//        builder.resultSetType(ms.getResultSetType());
//        builder.cache(ms.getCache());
//        builder.flushCacheRequired(ms.isFlushCacheRequired());
//        builder.useCache(ms.isUseCache());
//        return builder.build();
//    }
//
//
//    private DataScope getDataScope(MappedStatement mappedStatement) {
//        String id = mappedStatement.getId();
//        // 获取 Class Method
//        String clazzName = id.substring(0, id.lastIndexOf('.'));
//        String mapperMethod = id.substring(id.lastIndexOf('.') + 1);
//
//        Class<?> clazz;
//        try {
//            clazz = Class.forName(clazzName);
//        } catch (ClassNotFoundException e) {
//            return null;
//        }
//        Method[] methods = clazz.getMethods();
//
//        DataScope dataScope = null;
//        for (Method method : methods) {
//            if (method.getName().equals(mapperMethod)) {
//                dataScope = method.getAnnotation(DataScope.class);
//                break;
//            }
//        }
//        return dataScope;
//    }
//
//    @Override
//    public Object plugin(Object target) {
//        // TODO Auto-generated method stub
//        log.info("MysqlInterCeptor plugin>>>>>>>{}", target);
//        return Plugin.wrap(target, this);
//    }
//
//    @Override
//    public void setProperties(Properties properties) {
//        // TODO Auto-generated method stub
//        String dialect = properties.getProperty("dialect");
//        log.info("mybatis intercept dialect:>>>>>>>{}", dialect);
//    }
//
//    /**
//     * 定义一个内部辅助类，作用是包装 SQL
//     */
//    class BoundSqlSource implements SqlSource {
//        private BoundSql boundSql;
//
//        public BoundSqlSource(BoundSql boundSql) {
//            this.boundSql = boundSql;
//        }
//
//        public BoundSql getBoundSql(Object parameterObject) {
//            return boundSql;
//        }
//
//    }
//
//}