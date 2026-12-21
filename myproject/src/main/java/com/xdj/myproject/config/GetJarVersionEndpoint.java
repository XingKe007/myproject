//package com.xdj.myproject.config;
//
//import com.google.common.cache.Cache;
//import com.google.common.cache.CacheBuilder;
//import org.springframework.boot.actuate.;
//import lombok.SneakyThrows;
//import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
//import org.springframework.boot.actuate.endpoint.web.annotation.WebEndpoint;
//import org.springframework.core.io.Resource;
//import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
//import org.springframework.core.io.support.ResourcePatternResolver;
//import org.springframework.data.spel.ExpressionDependencies;
//import org.springframework.stereotype.Component;
//import org.springframework.util.FileCopyUtils;
//
//import javax.annotation.PostConstruct;
//import java.nio.charset.Charset;
//import java.util.Arrays;
//import java.util.LinkedHashSet;
//import java.util.List;
//import java.util.Set;
//
//@WebEndpoint(id = "getJarVersion")
//@Component
//public class GetJarVersionEndpoint {
//
//    private static final Cache<String, Set<ExpressionDependencies.ExpressionDependency>> dependencyCache = CacheBuilder.newBuilder().build();
//
//    private static final String DEPENDENCY_KEY = "dependencies";
//
//    @ReadOperation
//    public Set<ExpressionDependencies.ExpressionDependency> list() {
//        return dependencyCache.getIfPresent(DEPENDENCY_KEY);
//    }
//
//    @SneakyThrows
//    @PostConstruct
//    private void initDependency() {
//        Set<Dependenc> dependencies = new LinkedHashSet<>();
//        PathMatchingResourcePatternResolver pathMatchingResourcePatternResolver = new PathMatchingResourcePatternResolver();
//        Resource[] resources_1 = pathMatchingResourcePatternResolver.getResources(ResourcePatternResolver.CLASSPATH_ALL_URL_PREFIX + "**/META-INF/**/pom.properties");
//        for (Resource resource : resources_1) {
//            Dependency dependency = new Dependency();
//            byte[] data = FileCopyUtils.copyToByteArray(resource.getInputStream());
//            String[] content = new String(data, Charset.forName("utf-8")).split("\n");
//            List<String> list = Arrays.asList(content);
//            for (String string : list) {
//                if (string.startsWith("version=") || string.startsWith("groupId=") || string.startsWith("artifactId=")) {
//                    if (string.startsWith("version=")) {
//                        dependency.setVersion(string.replace("version=", ""));
//                    }
//                    if (string.startsWith("groupId=")) {
//                        dependency.setGroupId(string.replace("groupId=", ""));
//                    }
//                    if (string.startsWith("artifactId=")) {
//                        dependency.setArtifactId(string.replace("artifactId=", ""));
//                    }
//                }
//            }
//            dependencies.add(dependency);
//        }
//        dependencyCache.put(DEPENDENCY_KEY, dependencies);
//    }
//
//    private static Resource[] concat(Resource[] a, Resource[] b) {
//        if (a == null) {
//            a = new Resource[0];
//        }
//        if (b == null) {
//            b = new Resource[0];
//        }
//        Resource[] c = new Resource[a.length + b.length];
//        System.arraycopy(a, 0, c, 0, a.length);
//        System.arraycopy(b, 0, c, a.length, b.length);
//        return c;
//    }
//}