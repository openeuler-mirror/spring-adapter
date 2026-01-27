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

import static org.yuanrong.m2s.core.constants.HttpHeaderConstant.HTTP_PROTOCOL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import org.yuanrong.m2s.core.constants.HttpHeaderConstant;
import org.yuanrong.m2s.core.util.YrHttpServletConvert;
import org.yuanrong.m2s.model.Headers;
import org.yuanrong.m2s.model.YrHttpRequest;

import org.apache.catalina.core.ApplicationPart;
import org.apache.tomcat.util.http.fileupload.FileItem;
import org.apache.tomcat.util.http.fileupload.disk.DiskFileItem;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.*;

import javax.servlet.DispatcherType;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpUpgradeHandler;
import javax.servlet.http.Part;

/**
 * YrProxyHttpServletRequestTest
 *
 * @since 2022/8/11
 */
public class YrHttpServletRequestTest {
    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    private static final String TEST_ENCODING = StandardCharsets.UTF_8.name();

    @Test
    public void should_return_mapping_value() {
        YrHttpRequest yrHttpRequest = new YrHttpRequest();
        yrHttpRequest.setPath("/test");
        YrHttpServletRequest yrHttpServletRequest = new YrHttpServletRequest(yrHttpRequest);
        yrHttpServletRequest.setServletPath("/context");
        yrHttpServletRequest.setRegistration(new YrServletRegistration("test", null, null));
        Assert.assertEquals("test", yrHttpServletRequest.getHttpServletMapping().getMatchValue());
        Assert.assertEquals("/context/*", yrHttpServletRequest.getHttpServletMapping().getPattern());
    }

    @Test
    public void testGetCookies() {
        YrHttpRequest request2 = new YrHttpRequest();
        Headers headers = new Headers();
        headers.add(HttpHeaders.COOKIE, "aaa=111;bbb=222");
        headers.add(HttpHeaders.COOKIE, "ccc=333");
        request2.setMultiValueHeaders(headers);
        YrHttpServletRequest servletRequest2 = new YrHttpServletRequest(request2);
        Cookie[] cookies = servletRequest2.getCookies();

        // only get first cookie
        assertThat(cookies.length).isEqualTo(2);
        assertThat("aaa".equals(cookies[0].getName()) && "111".equals(cookies[0].getValue())).isTrue();
        assertThat("bbb".equals(cookies[1].getName()) && "222".equals(cookies[1].getValue())).isTrue();
    }

    @Test
    public void testGetCookiesEmpty() {
        YrHttpRequest request1 = new YrHttpRequest();
        YrHttpServletRequest servletRequest1 = new YrHttpServletRequest(request1);
        assertThat(servletRequest1.getCookies().length).isEqualTo(0);

        YrHttpRequest request2 = new YrHttpRequest();
        Headers headers = new Headers();
        headers.put(HttpHeaders.COOKIE, null);
        request2.setMultiValueHeaders(headers);
        YrHttpServletRequest servletRequest2 = new YrHttpServletRequest(request2);
        assertThat(servletRequest2.getCookies().length).isEqualTo(0);
    }

    @Test
    public void testCookiesHasInvalidName() {
        YrHttpRequest request1 = new YrHttpRequest();
        Headers h = new Headers();
        h.add(HttpHeaders.COOKIE, "priority=High;#/gui-offiine_x00867123=1");
        request1.setMultiValueHeaders(h);
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request1);
        assertThat(servletRequest.getCookies().length).isEqualTo(1);
    }

    @Test
    public void testGetDateHeader() {
        ZonedDateTime now = ZonedDateTime.now();
        String dateStr = YrHttpServletRequest.DATE_FORMATTER.format(now);
        long mills = Instant.from(YrHttpServletRequest.DATE_FORMATTER.parse(dateStr)).toEpochMilli();

        YrHttpRequest request = new YrHttpRequest();
        Headers headers = new Headers();
        headers.add("date_header", dateStr);
        request.setMultiValueHeaders(headers);
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);
        assertThat(servletRequest.getDateHeader("date_header")).isEqualTo(mills);
    }

    @Test
    public void testGetDateHeaderFail() {
        YrHttpRequest request = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);

        request.setMultiValueHeaders(null);
        assertThat(servletRequest.getDateHeader("date_header")).isEqualTo(-1);

        Headers headers = new Headers();
        headers.add("date_header", null);
        request.setMultiValueHeaders(headers);
        assertThat(servletRequest.getDateHeader("date_header")).isEqualTo(-1);

        // bad format
        headers.add("bad_data_header", "1234");
        assertThatThrownBy(() -> servletRequest.getDateHeader("bad_data_header")).isInstanceOf(
            IllegalArgumentException.class);
    }

    @Test
    public void testGetIntHeader() {
        YrHttpRequest request = new YrHttpRequest();
        Headers headers = new Headers();
        headers.add("num_header1", "123");
        headers.add("num_header2", "-123");
        headers.add("bad_num_header", "bad_num");
        request.setMultiValueHeaders(headers);
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);

        // positive number
        assertThat(servletRequest.getIntHeader("num_header1")).isEqualTo(123);
        // negative number
        assertThat(servletRequest.getIntHeader("num_header2")).isEqualTo(-123);
        // no set, default value
        assertThat(servletRequest.getIntHeader("no_set_header")).isEqualTo(-1);
        // bad format
        assertThatThrownBy(() -> servletRequest.getIntHeader("bad_num_header")).isInstanceOf(
                NumberFormatException.class);
    }

    @Test
    public void testGetContentLengthLong() {
        YrHttpRequest request = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);
        assertThat(servletRequest.getContentLengthLong()).isEqualTo(-1L); // default

        Headers headers = new Headers();
        headers.add(HttpHeaders.CONTENT_LENGTH, "123");
        request.setMultiValueHeaders(headers);
        assertThat(servletRequest.getContentLengthLong()).isEqualTo(123L);
    }

    @Test
    public void testGetParameterMap() {
        YrHttpRequest request = new YrHttpRequest();
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("aaa", "111");
        params.add("bbb", "222");
        params.add("ccc", "333");
        request.setQueryStringParameters(params);
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);

        for (String key : params.keySet()) {
            assertThat(servletRequest.getParameterMap().get(key).length).isEqualTo(1);
            assertThat(servletRequest.getParameterMap().get(key)[0]).isEqualTo(params.getFirst(key));
        }

        Map<String, String> formParams = new HashMap<>();
        formParams.put("formFiled", "formValue");
        formParams.put("key", "value1");
        servletRequest.setFormFieldParams(formParams);
        assertThat(servletRequest.getParameterMap().size()).isEqualTo(5);
    }

    @Test
    public void testGetRemoteHost() {
        YrHttpRequest request = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);

        String configRemoteHost = System.getProperty("x-yr-remote-host", "localhost");
        assertThat(servletRequest.getRemoteHost()).isEqualTo(configRemoteHost);

        request.setMultiValueHeaders(null);
        assertThat(servletRequest.getRemoteHost()).isEqualTo(configRemoteHost);

        Headers params = new Headers();
        params.add(HttpHeaderConstant.REMOTE_HOST_HEADER_NAME, "https");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.getRemoteHost()).isEqualTo(configRemoteHost);

        params = new Headers();
        params.add(HttpHeaderConstant.REMOTE_HOST_HEADER_NAME, "https://www.apache.org");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.getRemoteHost()).isEqualTo("www.apache.org");

        params = new Headers();
        params.add(HttpHeaderConstant.REMOTE_HOST_HEADER_NAME, "https://www.apache.org:8080");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.getRemoteHost()).isEqualTo("www.apache.org");
    }

    @Test
    public void testGetRemoteAddr() {
        YrHttpRequest request = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);

        String configRemoteAddr = System.getProperty("x-yr-remote-address", "127.0.0.1");
        assertThat(servletRequest.getRemoteAddr()).isEqualTo(configRemoteAddr);

        request.setMultiValueHeaders(null);
        assertThat(servletRequest.getRemoteAddr()).isEqualTo(configRemoteAddr);

        Headers params = new Headers();
        params.add(HttpHeaderConstant.REMOTE_ADDR_HEADER_NAME, "10.34.256.32");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.getRemoteAddr()).isEqualTo("10.34.256.32");

        params = new Headers();
        params.add(HttpHeaderConstant.REMOTE_ADDR_HEADER_NAME, "10.34.256.32:8080");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.getRemoteAddr()).isEqualTo("10.34.256.32");
    }

    @Test
    public void testGetScheme() {
        YrHttpRequest request = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);

        String configScheme = System.getProperty("x-yr-scheme", "http");
        assertThat(servletRequest.getScheme()).isEqualTo(configScheme);

        request.setMultiValueHeaders(null);
        assertThat(servletRequest.getScheme()).isEqualTo(configScheme);

        Headers params = new Headers();
        params.add(HttpHeaderConstant.PROTOCOL_HEADER_NAME, "https");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.getScheme()).isEqualTo("https");
    }

    @Test
    public void testIsSecure() {
        YrHttpRequest request = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);

        assertThat(servletRequest.isSecure()).isEqualTo(false);

        request.setMultiValueHeaders(null);
        assertThat(servletRequest.isSecure()).isEqualTo(false);

        Headers params = new Headers();
        params.add(HttpHeaderConstant.PROTOCOL_HEADER_NAME, "https");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.isSecure()).isEqualTo(true);

        params = new Headers();
        params.add(HttpHeaderConstant.PROTOCOL_HEADER_NAME, "http");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.isSecure()).isEqualTo(false);
    }

    @Test
    public void testGetHeadersAndHeaderNames() {
        YrHttpRequest req1 = new YrHttpRequest();
        Headers headers = new Headers();
        headers.add("key", "value");
        req1.setMultiValueHeaders(headers);
        YrHttpServletRequest servletRequest1 = new YrHttpServletRequest(req1);
        Assert.assertEquals("value", servletRequest1.getHeaders("key").nextElement());
        Assert.assertEquals("key", servletRequest1.getHeaderNames().nextElement());

        YrHttpRequest req2 = new YrHttpRequest();
        YrHttpServletRequest servletRequest2 = new YrHttpServletRequest(req2);
        Assert.assertFalse(servletRequest2.getHeaders("key").hasMoreElements());
        Assert.assertFalse(servletRequest2.getHeaderNames().hasMoreElements());
    }

    @Test
    public void testQueryString() {
        YrHttpRequest req = mock(YrHttpRequest.class);
        Mockito.doReturn("?key=value").when(req).getQueryString();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(req);
        Assert.assertEquals("key=value", servletRequest.getQueryString());

        Mockito.doReturn("key=value").when(req).getQueryString();
        Assert.assertEquals("key=value", servletRequest.getQueryString());
    }

    @Test
    public void testSetAndGetCharacterEncoding() {
        YrHttpRequest yrHttpRequest = new YrHttpRequest();
        YrHttpServletRequest yrHttpServletRequest = new YrHttpServletRequest(yrHttpRequest);
        Assert.assertEquals("UTF-8", yrHttpServletRequest.getCharacterEncoding());

        Headers headers = new Headers();
        headers.putSingle("Content-Type2", "application/json;charset=UTF-8");
        yrHttpRequest.setMultiValueHeaders(headers);
        yrHttpServletRequest.setCharacterEncoding(StandardCharsets.US_ASCII.name());
        Assert.assertEquals("US-ASCII", yrHttpServletRequest.getCharacterEncoding());

        headers.putSingle(HttpHeaders.CONTENT_TYPE, "application/json;charset=UTF-8");
        yrHttpRequest.setMultiValueHeaders(headers);
        Assert.assertEquals("UTF-8", yrHttpServletRequest.getCharacterEncoding());

        yrHttpServletRequest.setCharacterEncoding(StandardCharsets.UTF_16.name());
        Assert.assertEquals("UTF-16", yrHttpServletRequest.getCharacterEncoding());

        // only charset, character will not change
        headers.putSingle(HttpHeaders.CONTENT_TYPE, "charset=UTF-8");
        yrHttpServletRequest.setCharacterEncoding(StandardCharsets.UTF_16.name());
        Assert.assertEquals("UTF-8", yrHttpServletRequest.getCharacterEncoding());

        // set again
        yrHttpServletRequest.setCharacterEncoding(StandardCharsets.US_ASCII.name());
        Assert.assertEquals("UTF-8", yrHttpServletRequest.getCharacterEncoding());

    }

    @Test
    public void testGetContentLength() {
        YrHttpRequest req = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(req);
        Assert.assertEquals(-1, servletRequest.getContentLength());

        Headers headers = new Headers();
        headers.putSingle(HttpHeaders.CONTENT_LENGTH, "1");
        req.setMultiValueHeaders(headers);
        Assert.assertEquals(1, servletRequest.getContentLength());
    }

    @Test
    public void testGetContentType() {
        YrHttpRequest req = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(req);
        Assert.assertNull(servletRequest.getContentType());

        Headers headers = new Headers();
        headers.putSingle(HttpHeaders.CONTENT_TYPE, "application/json;charset=UTF-8");
        req.setMultiValueHeaders(headers);
        Assert.assertEquals("application/json;charset=UTF-8", servletRequest.getContentType());
    }

    @Test
    public void testGetParameters() {
        YrHttpRequest req = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(req);
        Assert.assertNull(servletRequest.getParameter("key"));
        Assert.assertFalse(servletRequest.getParameterNames().hasMoreElements());
        Assert.assertNull(servletRequest.getParameterValues("key"));

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("key", "value");
        req.setQueryStringParameters(params);
        Assert.assertEquals("value", servletRequest.getParameter("key"));
        Assert.assertTrue(servletRequest.getParameterNames().hasMoreElements());
        Assert.assertEquals("value", servletRequest.getParameterValues("key")[0]);

        Map<String, String> formParams = new HashMap<>();
        formParams.put("formFiled", "formValue");
        formParams.put("key", "value1");
        servletRequest.setFormFieldParams(formParams);
        Assert.assertEquals("formValue", servletRequest.getParameter("formFiled"));
        Assert.assertTrue(servletRequest.getParameterNames().hasMoreElements());
        Assert.assertEquals("formValue", servletRequest.getParameterValues("formFiled")[0]);
        Assert.assertEquals(2, getEnumerationSize(servletRequest.getParameterNames()));
        Assert.assertEquals(2, servletRequest.getParameterValues("key").length);
    }

    private int getEnumerationSize(Enumeration<String> enumeration) {
        int count = 0;
        while (enumeration.hasMoreElements()) {
            enumeration.nextElement();
            count++;
        }
        return count;
    }

    @Test
    public void testGetInputStream() throws IOException {
        YrHttpRequest req = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(req);
        req.setBody("test.");
        req.setBase64Encoded(false);
        byte[] bytes = new byte[5];
        servletRequest.getInputStream().read(bytes);
        Assert.assertEquals("test.", new String(bytes));
    }

    @Test
    public void testGetInputStreamAfterGetReader() throws IOException {
        YrHttpRequest req = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(req);
        req.setBody("test.");
        req.setBase64Encoded(false);
        servletRequest.getReader();

        assertThatThrownBy(() -> servletRequest.getInputStream()).isInstanceOf(IllegalStateException.class);
    }

    @Test
    public void testGetLocale() {
        YrHttpRequest req = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(req);
        Headers headers = new Headers();
        headers.add(HttpHeaders.ACCEPT_LANGUAGE, "en;zh");
        req.setMultiValueHeaders(headers);
        Assert.assertEquals("en", servletRequest.getLocale().getLanguage());
    }

    @Test
    public void testGetPathTranslated() {
        YrHttpRequest request = new YrHttpRequest();
        request.setPath("test-path");
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);
        servletRequest.setServletContext(new YrServletContext());

        assertThat(servletRequest.getPathTranslated().endsWith("test-path")).isTrue();
    }

    @Test
    public void testGetRealPath() {
        YrHttpRequest request = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);
        servletRequest.setServletContext(new YrServletContext());

        assertThat(servletRequest.getRealPath("test-path").endsWith("test-path")).isTrue();
    }

    @Test
    public void testGetProtocol() {
        YrHttpRequest request = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);

        String configProtocol = System.getProperty("x-yr-protocol", HTTP_PROTOCOL);
        assertThat(servletRequest.getProtocol()).isEqualTo(configProtocol);
    }

    @Test
    public void testGetServerName() {
        YrHttpRequest request = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);

        String configServerName = System.getProperty("x-yr-server-name", "example.com");
        assertThat(servletRequest.getServerName()).isEqualTo(configServerName);

        request.setMultiValueHeaders(null);
        assertThat(servletRequest.getServerName()).isEqualTo(configServerName);

        Headers params = new Headers();
        params.add(HttpHeaderConstant.HOST_HEADER_NAME, "www.apache.org");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.getServerName()).isEqualTo("www.apache.org");

        params = new Headers();
        params.add(HttpHeaderConstant.HOST_HEADER_NAME, "www.apache.org:8080");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.getServerName()).isEqualTo("www.apache.org");
    }

    @Test
    public void testGetServerPort() {
        YrHttpRequest request = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);
        int configPort = Integer.parseInt(System.getProperty("x-yr-server-port", "80"));
        assertThat(servletRequest.getServerPort()).isEqualTo(configPort); // default

        request.setMultiValueHeaders(null);
        assertThat(servletRequest.getServerPort()).isEqualTo(configPort); // default

        Headers params = new Headers();
        params.add(HttpHeaderConstant.PORT_HEADER_NAME, "8088");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.getServerPort()).isEqualTo(8088); // set

        params = new Headers();
        params.add(HttpHeaderConstant.PORT_HEADER_NAME, "1234|8088");
        request.setMultiValueHeaders(params);
        assertThat(servletRequest.getServerPort()).isEqualTo(8088);
    }

    @Test
    public void testGetLocales() {
        YrHttpRequest request = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);
        assertThat(servletRequest.getLocales().nextElement()).isEqualTo(Locale.getDefault()); // default

        Headers headers = new Headers();
        headers.add(HttpHeaders.ACCEPT_LANGUAGE, Locale.ITALY.getLanguage());
        request.setMultiValueHeaders(headers);

        Enumeration<Locale> locales = servletRequest.getLocales();
        int size = 0;
        while (locales.hasMoreElements()) {
            Locale next = locales.nextElement();
            assertThat(next.getLanguage()).isEqualTo(Locale.ITALY.getLanguage()); // set one
            size++;
        }
        assertThat(size).isEqualTo(1);
    }

    /**
     * 测试空实现方法，后边若实现了方法可再修改此处用例
     */
    @Test
    public void testEmptyImplMethod() {
        YrHttpServletRequest request = new YrHttpServletRequest(null);

        assertThatThrownBy(() -> request.getAsyncContext()).isInstanceOf(
            IllegalStateException.class);
        assertThat(request.getAuthType()).isNull();
        assertThat(request.getRemoteUser()).isNull();
        assertThat(request.getUserPrincipal()).isNull();

        assertThat(request.isUserInRole("any")).isFalse();
        assertThat(request.getRemotePort()).isEqualTo(0);
        assertThat(request.isAsyncSupported()).isTrue();
        assertThat(request.isAsyncStarted()).isFalse();
        assertThat(request.isSecure()).isFalse();

        // from parent
        assertThat(request.isRequestedSessionIdValid()).isEqualTo(false);
        assertThat(request.isRequestedSessionIdFromCookie()).isEqualTo(false);
        assertThat(request.isRequestedSessionIdFromURL()).isEqualTo(false);
        assertThat(request.isRequestedSessionIdFromUrl()).isEqualTo(false);
        assertThat(request.getLocalAddr()).isEqualTo("127.0.0.1");
        assertThat(request.getLocalPort()).isEqualTo(80);
        assertThat(request.getServletPath()).isEqualTo("");

        assertThatThrownBy(() -> request.authenticate(new YrHttpServletResponse(null, null))).isInstanceOf(
                UnsupportedOperationException.class);
        assertThatThrownBy(() -> request.login("user", "pass")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> request.logout()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> request.upgrade(HttpUpgradeHandler.class)).isInstanceOf(
                UnsupportedOperationException.class);
        assertThatThrownBy(() -> request.startAsync(new YrHttpServletRequest(null),
                new YrHttpServletResponse(null, null))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    public void testChangeSessionId() throws IOException {
        YrHttpServletRequest request = prepareRequest();
        assertThatThrownBy(() -> request.changeSessionId()).isInstanceOf(IllegalStateException.class);

        HttpSession session = request.getSession(true);
        // 除了id其他相同
        assertThat(request.changeSessionId()).isNotEqualTo(session.getId());
        assertThat(request.getSession(false).getCreationTime()).isEqualTo(session.getCreationTime());
    }

    @Test
    public void should_return_443_when_443_is_the_forward_port() {
        YrHttpRequest request = new YrHttpRequest();
        Headers headers = new Headers();
        headers.add("X-Forwarded-Port", "80,443");
        request.setMultiValueHeaders(headers);
        YrHttpServletRequest yrHttpServletRequest = new YrHttpServletRequest(request);
        Assert.assertEquals(443, yrHttpServletRequest.getServerPort());
    }

    @Test
    public void should_be_ready_before_recycle() throws Exception {
        YrHttpServletRequest request = prepareRequest();
        assertThat(request.getReader().ready()).isEqualTo(true);
        request.recycle();
    }

    @Test(expected = IOException.class)
    public void should_throw_exception_after_recycle() throws Exception {
        YrHttpServletRequest request = prepareRequest();
        assertThat(request.getReader().ready()).isEqualTo(true);
        request.recycle();
        request.getReader().ready();
    }

    @Test(expected = IllegalStateException.class)
    public void should_throw_exception_after_getInputStream() throws Exception {
        YrHttpRequest req = new YrHttpRequest();
        YrHttpServletRequest servletRequest = new YrHttpServletRequest(req);
        req.setBody("test.");
        req.setBase64Encoded(false);
        byte[] bytes = new byte[5];
        servletRequest.getInputStream().read(bytes);

        servletRequest.getReader();
    }

    private static YrHttpServletRequest prepareRequest() throws IOException {
        YrHttpRequest yrHttpRequest = new YrHttpRequest();
        yrHttpRequest.setBody("Mock Body.");
        YrHttpServletRequest request = new YrHttpServletRequest(yrHttpRequest);
        request.getReader();
        return request;
    }

    @Test
    public void testGetPart() {
        YrHttpServletRequest request = spy(new YrHttpServletRequest(new YrHttpRequest()));
        FileItem fileItem = new DiskFileItem("file","MultipartForm",
                true, "123", 1, new File(""));
        Part part = new ApplicationPart(fileItem, new File(""));
        Collection<Part> parts = new ArrayList<>(1);
        parts.add(part);
        when(request.getMultipartFormParts()).thenReturn(parts);
        Assert.assertEquals(part, request.getPart("file"));
    }

    @Test
    public void testGetParts() throws Exception {
        YrHttpServletRequest request = spy(new YrHttpServletRequest(new YrHttpRequest()));
        Part part1 = mock(Part.class);
        Part part2 = mock(Part.class);
        Collection<Part> parts = new ArrayList<>(1);
        parts.add(part1);
        parts.add(part2);
        when(request.getMultipartFormParts()).thenReturn(parts);
        Collection<Part> res = request.getParts();
        Assert.assertEquals(parts.size(), res.size());

        for (Part part : res) {
            Assert.assertTrue(parts.contains(part));
        }
    }

    @Test
    public void testGetSuffix() throws Exception {
        YrHttpServletRequest request = spy(new YrHttpServletRequest(new YrHttpRequest()));
        String s1 = request.getSuffix("test.txt");
        String s2 = request.getSuffix("test");
        String s3 = request.getSuffix("");
        String s4 = request.getSuffix("/test/aa/a.mp4");
        String s5 = request.getSuffix("a.b.zip");
        String s6 = request.getSuffix("../../../a.txt");

        Assert.assertEquals(".txt", s1);
        Assert.assertEquals("", s2);
        Assert.assertEquals("", s3);
        Assert.assertEquals(".mp4", s4);
        Assert.assertEquals(".zip", s5);
        Assert.assertEquals(".txt", s6);
    }

    @Test
    public void testDecodeRequestPath() throws UnsupportedEncodingException {
        // success
        String requestPath = "Hello%20World";
        String expected = URLDecoder.decode(requestPath, TEST_ENCODING);
        YrHttpServletRequest request = spy(new YrHttpServletRequest(new YrHttpRequest()));
        String actual = request.decode(requestPath);
        Assert.assertEquals(expected, actual);

        requestPath = "";
        actual = request.decode(requestPath);
        Assert.assertEquals(requestPath, actual);
    }

    @Test
    public void testRequestProperties() {
        YrHttpServletResponse response = Mockito.mock(YrHttpServletResponse.class);
        YrHttpServletRequest request = new YrHttpServletRequest(new YrHttpRequest());
        request.setResponse(response);
        Assert.assertEquals(response, request.getResponse());

        Assert.assertNull(request.getRequestedSessionId());

        Assert.assertTrue(request.getAttributeNames().hasMoreElements());

        Assert.assertEquals("example.com", request.getServerName());

        Assert.assertEquals(80, request.getServerPort());

        Assert.assertEquals("example.com", request.getLocalName());

        Assert.assertEquals(DispatcherType.REQUEST, request.getDispatcherType());

        request.setAttribute(YrHttpServletConvert.YR_REQUEST_ID, "123456789");
        HttpSession session = request.getSession();
        Assert.assertEquals("123456789", session.getId());
    }
}