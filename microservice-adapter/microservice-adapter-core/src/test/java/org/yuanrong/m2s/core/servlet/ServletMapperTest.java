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

package org.yuanrong.m2s.core.servlet;

import org.yuanrong.m2s.model.YrHttpRequest;

import org.apache.cxf.transport.servlet.CXFServlet;
import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;

import javax.servlet.Servlet;
import javax.servlet.ServletRegistration;

/**
 * {@link ServletMapper} test class.
 *
 * @since 2022/12/26
 */
public class ServletMapperTest {

    @Test
    public void should_return_prefix_matched_servlet() throws NoSuchFieldException, IllegalAccessException {
        YrServletContext yrServletContext = new YrServletContext();
        Servlet servlet1 = new CXFServlet();
        Servlet servlet2 = new CXFServlet();
        Servlet servlet3 = new CXFServlet();
        Servlet servlet4 = new CXFServlet();
        Servlet servlet5 = new CXFServlet();

        ServletRegistration.Dynamic reg1 = yrServletContext.addServlet("/", servlet1);
        ServletRegistration.Dynamic reg2 = yrServletContext.addServlet("/services/", servlet2);
        ServletRegistration.Dynamic reg3 = yrServletContext.addServlet("/servlet/changeRole/", servlet3);
        ServletRegistration.Dynamic reg4 = yrServletContext.addServlet("/publicservices/", servlet4);
        ServletRegistration.Dynamic reg5 = yrServletContext.addServlet("/servlet/upload/", servlet5);

        reg1.addMapping("/");
        reg2.addMapping("/services/");
        reg3.addMapping("/servlet/changeRole/");
        reg4.addMapping("/publicservices/");
        reg5.addMapping("/servlet/upload/");

        Field mapperField = YrServletContext.class.getDeclaredField("servletMapper");
        mapperField.setAccessible(true);
        ServletMapper servletMapper = (ServletMapper) mapperField.get(yrServletContext);

        YrHttpRequest request1 = new YrHttpRequest();
        request1.setPath("/test");
        Assert.assertEquals(servlet1, servletMapper.map(request1).get().getServlet());

        YrHttpRequest request2 = new YrHttpRequest();
        request2.setPath("/services/wq");
        Assert.assertEquals(servlet2, servletMapper.map(request2).get().getServlet());

        YrHttpRequest request3 = new YrHttpRequest();
        request3.setPath("/servlet/changeRole/eu");
        Assert.assertEquals(servlet3, servletMapper.map(request3).get().getServlet());

        YrHttpRequest request4 = new YrHttpRequest();
        request4.setPath("/publicservices/nm");
        Assert.assertEquals(servlet4, servletMapper.map(request4).get().getServlet());

        YrHttpRequest request5 = new YrHttpRequest();
        request5.setPath("/servlet/upload/er");
        Assert.assertEquals(servlet5, servletMapper.map(request5).get().getServlet());
    }

    @Test
    public void should_return_matched_servlet_when_has_wildcard() throws NoSuchFieldException, IllegalAccessException {
        YrServletContext yrServletContext = new YrServletContext();
        Arrays.asList("/", "//servlet/cache/", "//servlet/proxy/", "//servlet/rebuildSession/", "//servlet/role/",
            "//servlet/switchLanguage/", "//servlet/userCacheClean/", "/internalservices/*", "/never_use_for_yuanrong",
            "/publicservices/*", "/services/*", "/services/cxf/*", "/servlet/*").forEach(path -> {
            yrServletContext.addServlet(path, new CXFServlet()).addMapping(path);
        });

        Field mapperField = YrServletContext.class.getDeclaredField("servletMapper");
        mapperField.setAccessible(true);
        ServletMapper servletMapper = (ServletMapper) mapperField.get(yrServletContext);

        YrHttpRequest request1 = new YrHttpRequest();
        request1.setPath("/services/test");
        Assert.assertEquals("/services/*", servletMapper.map(request1).get().getMappings().toArray()[0]);

        YrHttpRequest request2 = new YrHttpRequest();
        request2.setPath("/test");
        Assert.assertEquals("/", servletMapper.map(request2).get().getMappings().toArray()[0]);

        YrHttpRequest request3 = new YrHttpRequest();
        request3.setPath("/publicservices/t");
        Assert.assertEquals("/publicservices/*", servletMapper.map(request3).get().getMappings().toArray()[0]);

        YrHttpRequest request4 = new YrHttpRequest();
        request4.setPath("/services/cxf/cxf");
        Assert.assertEquals("/services/cxf/*", servletMapper.map(request4).get().getMappings().toArray()[0]);

        YrHttpRequest request5 = new YrHttpRequest();
        request5.setPath("/servlet/servlet");
        Assert.assertEquals("/servlet/*", servletMapper.map(request5).get().getMappings().toArray()[0]);

        YrHttpRequest request6 = new YrHttpRequest();
        request6.setPath("//servlet/role/role");
        Assert.assertEquals("//servlet/role/", servletMapper.map(request6).get().getMappings().toArray()[0]);
    }
}