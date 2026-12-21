package com.xdj.myproject.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * 说明：Swagger 接口API生成
 * 作者：FH Admin Q313596790
 * from：fhadmin.cn
 */
@Configuration
@EnableSwagger2
@ComponentScan(basePackages = {"com.xdj.myproject.controller"})
public class SwaggerConfig  {
    /**
     * 创建
     * 应⽤
     * <p>
     * API
     * 增加
     * 相关信息
     * apiInfo()
     * API
     * 通过
     * 函数返回⼀个
     * 实例
     * ⽤来控制哪些接⼝暴露给
     * 来展现，
     * <p>
     * select()
     * ApiSelectorBuilder
     * ,
     * Swagger
     * 本例采⽤指定扫描的包路径来定义指定要建⽴
     * 的⽬录。
     * <p>
     * API
     * 多⼈开发可以设置多个
     * <p>
     * Docket
     *
     * @return
     */
    @Bean
    public Docket createRestApi(Environment environment) {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(this.apiInfo())
                .groupName("⼩组管理系统")
//      false  则不能在浏览器访问，true为默认。

                .enable(true)
                .select()
//        配置扫描接⼝的⽅式，基于包去扫描
                .apis(RequestHandlerSelectors.withMethodAnnotation(GetMapping.class))
//       paths() 过滤什么路径
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 创建该
     * 的基本信息（这些基本信息会展现在⽂档页⾯中）
     * <p>
     * API
     * 访问地址：
     * 项⽬实际地址
     * <p>
     * http://
     * /swagger-ui.html
     *
     * @return
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder().title("springboot利⽤swagger构建api⽂档")
                .description("基于⼩组管理的学⽣管理员系统")
                .termsOfServiceUrl("https://XXXX/XXXXX/group-manager/tree/develop/")
                .version("1.0")
                .build();
    }
}