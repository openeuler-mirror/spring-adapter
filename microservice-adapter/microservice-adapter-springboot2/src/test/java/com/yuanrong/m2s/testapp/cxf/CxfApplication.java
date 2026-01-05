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

package com.yuanrong.m2s.testapp.cxf;

import com.yuanrong.m2s.testapp.ResourceOneRefresher;
import com.yuanrong.m2s.testapp.ResourceThreeRefresher;
import com.yuanrong.m2s.testapp.ResourceTwoRefresher;

import com.fasterxml.jackson.jaxrs.json.JacksonJsonProvider;

import org.apache.cxf.Bus;
import org.apache.cxf.endpoint.Server;
import org.apache.cxf.jaxrs.JAXRSServerFactoryBean;
import org.apache.cxf.transport.servlet.CXFServlet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;

import java.util.Arrays;

/**
 * TestApplication
 *
 * @since 2022/8/4
 */
@SpringBootApplication
public class CxfApplication {
    @Autowired
    private Bus bus;

    /**
     * 模拟Jalor进行自定义cxfServlet注册
     *
     * @return ServletRegistrationBean
     */
    @Bean
    public ServletRegistrationBean<CXFServlet> registerCXFServlet2() {
        ServletRegistrationBean<CXFServlet> registration = new ServletRegistrationBean<>(new CXFServlet());
        registration.setName("cxfServlet");
        registration.addUrlMappings("/services/*");
        registration.setLoadOnStartup(1);
        return registration;
    }

    /**
     * CXF Server注册
     *
     * @return Server
     */
    @Bean
    public Server rsServer() {
        JAXRSServerFactoryBean endpoint = new JAXRSServerFactoryBean();
        endpoint.setBus(bus);
        endpoint.setAddress("/cxf");
        endpoint.setProvider(new JacksonJsonProvider());
        endpoint.setServiceBeans(Arrays.asList(new PersonService()));
        return endpoint.create();
    }

    @Bean
    public ResourceOneRefresher resourceOneRefresher1() {
        return new ResourceOneRefresher();
    }

    @Bean
    public ResourceTwoRefresher resourceTwoRefresher1() {
        return new ResourceTwoRefresher();
    }

    @Bean
    public ResourceThreeRefresher resourceThreeRefresher1() {
        return new ResourceThreeRefresher();
    }
}
