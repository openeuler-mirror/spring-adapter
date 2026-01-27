/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.yuanrong.m2s.springboot2.config;

import org.yuanrong.m2s.springboot2.ServiceMethodInvoker;
import org.yuanrong.m2s.springboot2.servlet.FunctionServlet;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.autoconfigure.web.servlet.ServletWebServerFactoryAutoConfiguration;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * FunctionServletAutoConfiguration
 *
 * @since 2022/11/30
 */
@AutoConfigureOrder(Integer.MIN_VALUE)
@Configuration
@AutoConfigureAfter({ServletWebServerFactoryAutoConfiguration.class})
public class FunctionServletAutoConfiguration {
    /**
     * Expected not to match any path, so matched a path that was not intended to be used
     */
    private static final String NEVER_USE_FOR_YUANRONG = "/never_use_for_yuanrong";

    /**
     * Register FunctionServlet
     *
     * @param invoker ServiceMethodInvoker
     * @param objectMapper ObjectMapper
     * @return ServletRegistrationBean
     */
    @Bean
    public ServletRegistrationBean<FunctionServlet> functionServletServletRegistrationBean(ServiceMethodInvoker invoker,
        ObjectMapper objectMapper) {
        FunctionServlet functionServlet = new FunctionServlet(invoker, objectMapper);
        ServletRegistrationBean<FunctionServlet> servletRegistrationBean = new ServletRegistrationBean<>();
        servletRegistrationBean.setLoadOnStartup(1);
        servletRegistrationBean.setServlet(functionServlet);
        servletRegistrationBean.addUrlMappings(NEVER_USE_FOR_YUANRONG);
        return servletRegistrationBean;
    }
}
