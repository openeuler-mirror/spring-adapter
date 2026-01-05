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

package com.yuanrong.m2s.springboot2.servlet;

import com.yuanrong.m2s.springboot2.ServiceMethodInvoker;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Objects;

import javax.servlet.GenericServlet;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

/**
 * The FunctionServlet is used to invoke target methods through services and methods.
 *
 * @since 2022/11/28
 */
public class FunctionServlet extends GenericServlet {
    private final ServiceMethodInvoker methodInvoker;

    private final ObjectMapper objectMapper;

    public FunctionServlet(ServiceMethodInvoker methodInvoker, ObjectMapper objectMapper) {
        this.methodInvoker = Objects.requireNonNull(methodInvoker, "ServiceMethodInvoker can not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "ObjectMapper can not be null");
    }

    @Override
    public void service(ServletRequest req, ServletResponse res) throws IOException {
        FunctionInvokePayload payload = buildInvokePayload(req);
        String result = methodInvoker.invokeForJson(payload.getService(), payload.getMethod(), payload.getArgs());
        output(res, result);
    }

    private static void output(ServletResponse res, String result) throws IOException {
        // Set default contentType to json
        if (res instanceof HttpServletResponse) {
            HttpServletResponse response = (HttpServletResponse) res;
            String contentType = response.getHeader(HttpHeaders.CONTENT_TYPE);
            if (contentType == null || contentType.isEmpty()) {
                response.setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8");
            }
        }
        // Write data
        try (PrintWriter writer = res.getWriter()) {
            writer.write(result);
        }
    }

    private FunctionInvokePayload buildInvokePayload(ServletRequest req) throws IOException {
        return objectMapper.readValue(getRequestBody(req), FunctionInvokePayload.class);
    }

    private static String getRequestBody(ServletRequest req) throws IOException {
        StringBuilder buf = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                buf.append(line);
            }
        }
        return buf.toString();
    }
}
