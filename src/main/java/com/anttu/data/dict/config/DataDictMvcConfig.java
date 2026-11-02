package com.anttu.data.dict.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 描述
 *
 * @ClassName：DataDictMvcConfig
 * @Description：拦截器注册 bean
 * @author：Anttu
 * @Date：24/11/2022 21:25
 */
@Configuration
public class DataDictMvcConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("index");
        registry.addViewController("/index.html").setViewName("index");
    }

    /**
     * 注册自定义的 DataDictLocaleResolver
     * @return
     */
    @Bean
    public LocaleResolver localeResolver () {
        return new DataDictLocaleResolver();
    }
}
