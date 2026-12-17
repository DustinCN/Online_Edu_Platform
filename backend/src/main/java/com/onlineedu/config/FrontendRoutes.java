package com.onlineedu.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnResource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** 打包前端时允许浏览器直接访问 Vue 路由，API 和静态资源仍按原路径处理。 */
@Configuration
@ConditionalOnResource(resources = "classpath:/static/index.html")
public class FrontendRoutes implements WebMvcConfigurer {
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        for (String route : new String[]{"/login", "/register/**", "/courses", "/courses/**",
                "/student", "/student/**", "/teacher", "/teacher/**"}) {
            registry.addViewController(route).setViewName("forward:/index.html");
        }
    }
}
