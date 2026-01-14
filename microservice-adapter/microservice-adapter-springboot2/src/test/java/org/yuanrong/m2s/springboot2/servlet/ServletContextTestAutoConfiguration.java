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

package org.yuanrong.m2s.springboot2.servlet;

import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.autoconfigure.web.servlet.ServletWebServerFactoryAutoConfiguration;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * ServletContextTestAutoConfiguration
 *
 * @since 2023-7-17
 */
@AutoConfigureOrder(Integer.MIN_VALUE)
@Configuration
@AutoConfigureAfter({ServletWebServerFactoryAutoConfiguration.class})
public class ServletContextTestAutoConfiguration {
    @Bean
    public ServletRegistrationBean<ForwardOuterServlet> forwardOuterServletBean() {
        ForwardOuterServlet outerServlet = new ForwardOuterServlet();
        ServletRegistrationBean<ForwardOuterServlet> servletRegistrationBean = new ServletRegistrationBean<>();
        servletRegistrationBean.setLoadOnStartup(1);
        servletRegistrationBean.setServlet(outerServlet);
        servletRegistrationBean.addUrlMappings("/forward_outer_servlet");
        return servletRegistrationBean;
    }

    @Bean
    public ServletRegistrationBean<IncludeOuterServlet> includeOuterServletBean() {
        IncludeOuterServlet outerServlet = new IncludeOuterServlet();
        ServletRegistrationBean<IncludeOuterServlet> servletRegistrationBean = new ServletRegistrationBean<>();
        servletRegistrationBean.setLoadOnStartup(1);
        servletRegistrationBean.setServlet(outerServlet);
        servletRegistrationBean.addUrlMappings("/include_outer_servlet");
        return servletRegistrationBean;
    }

    @Bean
    public ServletRegistrationBean<InnerServlet> innerServletBean() {
        InnerServlet innerServlet = new InnerServlet();
        ServletRegistrationBean<InnerServlet> servletRegistrationBean = new ServletRegistrationBean<>();
        servletRegistrationBean.setLoadOnStartup(1);
        servletRegistrationBean.setServlet(innerServlet);
        servletRegistrationBean.addUrlMappings("/innerservlet");
        return servletRegistrationBean;
    }

    @Bean
    public ServletRegistrationBean<ForwardNotFoundOuterServlet> forwardNotFoundOuterServlet() {
        ForwardNotFoundOuterServlet innerServlet = new ForwardNotFoundOuterServlet();
        ServletRegistrationBean<ForwardNotFoundOuterServlet> servletRegistrationBean = new ServletRegistrationBean<>();
        servletRegistrationBean.setLoadOnStartup(1);
        servletRegistrationBean.setServlet(innerServlet);
        servletRegistrationBean.addUrlMappings("/forward_not_found_servlet");
        return servletRegistrationBean;
    }

    @Bean
    public ServletRegistrationBean<MultipartConfigAnnotatedServlet> multipartConfigAnnotatedServletBean() {
        MultipartConfigAnnotatedServlet multipartConfigAnnotatedServlet = new MultipartConfigAnnotatedServlet();
        ServletRegistrationBean<MultipartConfigAnnotatedServlet> servletRegistrationBean = new ServletRegistrationBean<>();
        servletRegistrationBean.setLoadOnStartup(1);
        servletRegistrationBean.setServlet(multipartConfigAnnotatedServlet);
        servletRegistrationBean.addUrlMappings("/multipart-config");
        return servletRegistrationBean;
    }

    @Bean
    public ServletRegistrationBean<AsyncSupportedServlet> asyncSupportedServletServletBean() {
        AsyncSupportedServlet multipartConfigAnnotatedServlet = new AsyncSupportedServlet();
        ServletRegistrationBean<AsyncSupportedServlet> servletRegistrationBean = new ServletRegistrationBean<>();
        servletRegistrationBean.setLoadOnStartup(1);
        servletRegistrationBean.setServlet(multipartConfigAnnotatedServlet);
        servletRegistrationBean.addUrlMappings("/async-supported-servlet");
        servletRegistrationBean.setAsyncSupported(true);
        return servletRegistrationBean;
    }

    static class ForwardOuterServlet extends HttpServlet {
        private static final long serialVersionUID = 1L;

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            resp.setContentType("text/plain");
            resp.setCharacterEncoding("UTF-8");
            PrintWriter pw = resp.getWriter();
            pw.println("Header");
            req.getRequestDispatcher("/innerservlet").forward(req, resp);
            pw.println("Footer");
        }
    }

    static class IncludeOuterServlet extends HttpServlet {
        private static final long serialVersionUID = 1L;

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            resp.setContentType("text/plain");
            resp.setCharacterEncoding("UTF-8");
            PrintWriter pw = resp.getWriter();
            pw.println("Header");
            req.getRequestDispatcher("/innerservlet").include(req, resp);
            pw.println("Footer");
        }
    }

    static class InnerServlet extends HttpServlet {
        private static final long serialVersionUID = 1L;

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.setContentType("text/plain");
            resp.setCharacterEncoding("UTF-8");
            PrintWriter pw = resp.getWriter();
            pw.println("Included");
        }
    }

    static class ForwardNotFoundOuterServlet extends HttpServlet {
        private static final long serialVersionUID = 1L;

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            resp.setContentType("text/plain");
            resp.setCharacterEncoding("UTF-8");
            PrintWriter pw = resp.getWriter();
            pw.println("Header");
            req.getServletContext().getNamedDispatcher("not_existed").forward(req, resp);
            pw.println("Footer");
        }
    }

    @MultipartConfig(location = "/multipart-config", maxFileSize = 1024, maxRequestSize = 512, fileSizeThreshold = 2048)
    static class MultipartConfigAnnotatedServlet extends HttpServlet {
        private static final long serialVersionUID = 1L;

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.setContentType("text/plain");
            resp.setCharacterEncoding("UTF-8");
            PrintWriter pw = resp.getWriter();
            pw.println("MultipartConfigAnnotatedServlet");
        }
    }

    static class AsyncSupportedServlet extends HttpServlet {
        private static final long serialVersionUID = 1L;

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.setContentType("text/plain");
            resp.setCharacterEncoding("UTF-8");
            PrintWriter pw = resp.getWriter();
            pw.println("AsyncSupportedServlet");
        }
    }
}