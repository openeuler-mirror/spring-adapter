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

package com.yuanrong.m2s.core.util;

import static com.yuanrong.m2s.core.util.YrHttpServletConvert.MAX_REQUEST_BODY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yuanrong.m2s.core.servlet.YrHttpServletResponse;
import com.yuanrong.m2s.model.Headers;
import com.yuanrong.m2s.model.YrHttpRequest;
import com.yuanrong.m2s.model.YrHttpRequestType;
import com.yuanrong.m2s.model.YrHttpResponse;

import org.junit.Test;
import org.springframework.http.HttpHeaders;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

/**
 * Test for YrHttpServletUtil
 *
 * @since 2025-08-25
 */
public class YrHttpServletConvertTest {

    @Test
    public void convertHTTPRequestToServletRequest_testReadHTTPRequest() {
        // default is http request
        YrHttpRequest yrReq = new YrHttpRequest();
        yrReq.setHttpMethod("GET");
        yrReq.setPath("/abc");
        yrReq.setBody("{\"name\":\"test\"}");
        Headers headers = new Headers();
        headers.putSingle(HttpHeaders.CONTENT_TYPE, "");
        yrReq.setMultiValueHeaders(headers);

        HttpServletRequest request1 = YrHttpServletConvert.convertHTTPRequestToServletRequest(yrReq);
        assertThat(request1.getHeader(HttpHeaders.CONTENT_TYPE)).isEqualTo("");
        assertThat(request1.getAttribute(YrHttpServletConvert.YR_REQUEST_TYPE)).isEqualTo(YrHttpRequestType.HTTP);
        assertThat(getServletRequestBody(request1)).isEqualTo("{\"name\":\"test\"}");
        assertThat(request1.getServletContext()).isNull();

        headers.putSingle(HttpHeaders.CONTENT_TYPE, "application/json");

        HttpServletRequest request2 = YrHttpServletConvert.convertHTTPRequestToServletRequest(yrReq);
        assertThat(request2.getHeader(HttpHeaders.CONTENT_TYPE)).isEqualTo("application/json; charset=" + YrHttpServletConvert.DEFAULT_CONTENT_CHARSET);
        assertThat(request2.getServletContext()).isNull();

        headers.putSingle(HttpHeaders.CONTENT_TYPE, "text/plain;charset=UTF-16");

        HttpServletRequest request3 = YrHttpServletConvert.convertHTTPRequestToServletRequest(yrReq);
        assertThat(request3.getHeader(HttpHeaders.CONTENT_TYPE)).isEqualTo("text/plain;charset=UTF-16");
        assertThat(request3.getServletContext()).isNull();
    }

    @Test
    public void convertHTTPRequestToServletRequest_testReadHTTPRequestWithCheckFailed() {
        // default is http request
        YrHttpRequest yrReq = new YrHttpRequest();

        // throw by: request.HttpMethod is null
        assertThatThrownBy(() -> YrHttpServletConvert.convertHTTPRequestToServletRequest(yrReq)).isInstanceOf(
            IllegalArgumentException.class).hasMessage("HttpMethod can not be null or empty in REST-Request mode");

        yrReq.setHttpMethod("");

        // throw by: request.HttpMethod is empty
        assertThatThrownBy(() -> YrHttpServletConvert.convertHTTPRequestToServletRequest(yrReq)).isInstanceOf(
            IllegalArgumentException.class).hasMessage("HttpMethod can not be null or empty in REST-Request mode");
    }

    @Test
    public void convertHTTPRequestToServletRequest_testReadFunctionRequest() {
        // default is http request
        YrHttpRequest yrReq = new YrHttpRequest();
        // change to function request
        yrReq.setFunctionRequest(true);
        yrReq.setBody("{\"name\":\"test\"}");

        HttpServletRequest request = YrHttpServletConvert.convertHTTPRequestToServletRequest(yrReq);

        assertThat(request.getAttribute(YrHttpServletConvert.YR_REQUEST_TYPE)).isEqualTo(YrHttpRequestType.FUNCTION);
        assertThat(getServletRequestBody(request)).isEqualTo("{\"name\":\"test\"}");
    }

    @Test
    public void convertHTTPRequestToServletRequest_testReadFunctionRequestWithCheckFailed() {
        // default is http request
        YrHttpRequest yrReq = new YrHttpRequest();
        // change to function request
        yrReq.setFunctionRequest(true);

        // throw by: request.Body is null
        assertThatThrownBy(() -> YrHttpServletConvert.convertHTTPRequestToServletRequest(yrReq)).isInstanceOf(
            IllegalArgumentException.class).hasMessage("Request body can not be empty in Function-Request mode");

        yrReq.setBody("");

        // throw by: request.Body is empty
        assertThatThrownBy(() -> YrHttpServletConvert.convertHTTPRequestToServletRequest(yrReq)).isInstanceOf(
            IllegalArgumentException.class).hasMessage("Request body can not be empty in Function-Request mode");

        char[] chars = new char[MAX_REQUEST_BODY];
        Arrays.fill(chars, 'a'); // 将数组的所有元素填充为 'a'
        yrReq.setBody(Arrays.toString(chars));

        // throw by: request.Body size larger than MAX_REQUEST_BODY
        assertThatThrownBy(() -> YrHttpServletConvert.convertHTTPRequestToServletRequest(yrReq)).isInstanceOf(
            IllegalArgumentException.class).hasMessage(String.format(Locale.ROOT, "Request body can not be larger than %d bytes.", MAX_REQUEST_BODY));
    }

    @Test
    public void convertServletResponseToHttpResponse_testWriteResponse() {
        YrHttpServletResponse response = new YrHttpServletResponse(null, null);
        response.setHeader(HttpHeaders.CONTENT_TYPE, "application/octet-stream");
        response.setBody("test");
        response.setStatus(200);
        YrHttpResponse yrHttpResponse = YrHttpServletConvert.convertServletResponseToHttpResponse(response);
        assertThat(yrHttpResponse.isBase64Encoded()).isEqualTo(true);
    }

    @Test
    public void convertServletResponseToHttpResponse_testWriteResponseAddCookie() {
        YrHttpServletResponse response = new YrHttpServletResponse(null, null);
        Cookie cookie1 = new Cookie("test", "abc");
        cookie1.setPath("path");
        cookie1.setSecure(true);
        cookie1.setHttpOnly(true);
        cookie1.setDomain("test");
        cookie1.setMaxAge(1000);
        response.addCookie(cookie1);
        response.setHeader(HttpHeaders.CONTENT_TYPE, "application/octet-stream");
        response.setBody("test");
        response.setStatus(200);
        YrHttpResponse yrHttpResponse = YrHttpServletConvert.convertServletResponseToHttpResponse(response);
        assertThat(yrHttpResponse.isBase64Encoded()).isEqualTo(true);
        assertThat(yrHttpResponse.getHeaders().get(HttpHeaders.SET_COOKIE).contains("test=abc; Path=path; Secure; HttpOnly; Domain=test; Max-Age=1000;")).isEqualTo(true);

        Cookie cookie2 = new Cookie("test2", "abc2");
        cookie2.setPath("path2");
        cookie2.setSecure(true);
        cookie2.setHttpOnly(true);
        cookie2.setDomain("test2");
        cookie2.setMaxAge(2000);
        response.addCookie(cookie2);

        yrHttpResponse = YrHttpServletConvert.convertServletResponseToHttpResponse(response);
        assertThat(yrHttpResponse.getHeaders().get(HttpHeaders.SET_COOKIE)).isNull();
        assertThat(yrHttpResponse.getHeaders().get("x-cff-Set-Cookie-01").contains("test=abc; Path=path; Secure; HttpOnly; Domain=test; Max-Age=1000;")).isEqualTo(true);
        assertThat(yrHttpResponse.getHeaders().get("x-cff-Set-Cookie-02").contains("test2=abc2; Path=path2; Secure; HttpOnly; Domain=test2; Max-Age=2000;")).isEqualTo(true);
    }
    private String getServletRequestBody(HttpServletRequest request) {
        try (BufferedReader br = request.getReader()) {
            return br.lines().collect(Collectors.joining());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}