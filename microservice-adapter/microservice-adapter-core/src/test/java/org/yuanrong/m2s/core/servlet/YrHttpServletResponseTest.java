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

import static org.assertj.core.api.Assertions.assertThat;

import org.yuanrong.datasystem.stream.StreamClient;
import org.yuanrong.m2s.model.YrHttpRequest;

import org.yuanrong.m2s.runtime.api.FunctionContext;
import org.yuanrong.m2s.utils.StreamUtil;
import lombok.SneakyThrows;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

import javax.servlet.DispatcherType;
import javax.servlet.ServletOutputStream;
import javax.servlet.WriteListener;
import javax.servlet.http.Cookie;

/**
 * Description:
 *
 * @since 2022-08-11
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({System.class, StreamUtil.class})
@SuppressStaticInitializationFor("org.yuanrong.datasystem.stream.StreamClient")
public class YrHttpServletResponseTest {
    private static class MyWriteListener implements WriteListener {
        @Override
        public void onWritePossible() throws IOException {
        }

        @SneakyThrows
        @Override
        public void onError(Throwable throwable) {
        }
    }

    @Test
    public void testHttpServletResponseSetHeader() {
        YrHttpServletRequest request = new YrHttpServletRequest(new YrHttpRequest());
        YrHttpServletResponse servletResponse = new YrHttpServletResponse(request, null);
        servletResponse.addIntHeader("X-Number", 1);
        servletResponse.addIntHeader("X-Number", 2);
        assertThat(servletResponse.getHeader("X-Number")).isEqualTo("1");
        assertThat(servletResponse.getHeaders("X-Number").size()).isEqualTo(2);
        servletResponse.setIntHeader("X-Number", 3);
        assertThat(servletResponse.getHeader("X-Number")).isEqualTo("3");
        assertThat(servletResponse.getHeaders("X-Number").size()).isEqualTo(1);
        servletResponse.reset();
        assertThat(servletResponse.getHeaders("X-Number").size()).isEqualTo(0);
        servletResponse.setContentType("text/plain");
        servletResponse.setCharacterEncoding("UTF-8");
        assertThat(servletResponse.getCharacterEncoding()).isEqualTo("UTF-8");
        long date1 = System.currentTimeMillis();
        servletResponse.addDateHeader("X-Date", date1);
        assertThat(servletResponse.getHeader("X-Date")).isNotNull();
        long date2 = System.currentTimeMillis();
        servletResponse.setDateHeader("X-Date-A", date2);
        assertThat(servletResponse.getHeader("X-Date-A")).isNotNull();
        Cookie cookie1 = new Cookie("test", "abc");
        cookie1.setPath("path");
        cookie1.setSecure(true);
        cookie1.setHttpOnly(true);
        cookie1.setDomain("test");
        cookie1.setMaxAge(1000);
        servletResponse.addCookie(cookie1);
        assertThat(servletResponse.getHeader(HttpHeaders.SET_COOKIE))
                .contains("test=abc; Path=path; Secure; HttpOnly; Domain=test; Max-Age=1000;");
        assertThat(servletResponse.getResponseHeaders().size()).isGreaterThan(0);
        assertThat(servletResponse.getHeaderNames().size()).isGreaterThan(0);
        servletResponse.setLocale(Locale.ENGLISH);
        assertThat(servletResponse.getLocale()).isEqualTo(Locale.ENGLISH);
    }

    @Test
    public void testHttpServletResponseCharset() {
        YrHttpServletRequest request = new YrHttpServletRequest(new YrHttpRequest());
        YrHttpServletResponse servletResponse = new YrHttpServletResponse(request, null);
        // default
        assertThat(servletResponse.getCharacterEncoding()).isEqualTo(StandardCharsets.UTF_8.name());

        servletResponse.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        // without charset, use default
        assertThat(servletResponse.getCharacterEncoding()).isEqualTo(StandardCharsets.UTF_8.name());

        servletResponse.setContentType(String.format("%s; charset=%s", MediaType.APPLICATION_OCTET_STREAM_VALUE, StandardCharsets.US_ASCII));
        // with charset, use it
        assertThat(servletResponse.getCharacterEncoding()).isEqualTo(StandardCharsets.US_ASCII.name());

        // add param after charset
        servletResponse.setContentType(String.format("%s; charset=%s; aa=bb", MediaType.APPLICATION_OCTET_STREAM_VALUE, StandardCharsets.ISO_8859_1));
        // no effect of charset
        assertThat(servletResponse.getCharacterEncoding()).isEqualTo(StandardCharsets.ISO_8859_1.name());

        // add param after charset, no space
        servletResponse.setContentType(String.format("%s; charset=%s;aa=bb", MediaType.APPLICATION_OCTET_STREAM_VALUE, StandardCharsets.UTF_16BE));
        // no effect of charset
        assertThat(servletResponse.getCharacterEncoding()).isEqualTo(StandardCharsets.UTF_16BE.name());
    }

    @Test
    public void testOutputResponse() throws IOException {
        CountDownLatch latch = new CountDownLatch(1);
        YrHttpServletRequest request = new YrHttpServletRequest(new YrHttpRequest());
        YrHttpServletResponse servletResponse = new YrHttpServletResponse(request, latch);
      //  assertThat(servletResponse.getWriter()).isNotNull();
        assertThat(servletResponse.isCommitted()).isEqualTo(false);
        servletResponse.setBufferSize(1024);
        ServletOutputStream outputStream = servletResponse.getOutputStream();
        assertThat(outputStream.isReady()).isEqualTo(true);
        outputStream.setWriteListener(new MyWriteListener());
        outputStream.write(10);
        assertThat(servletResponse.getBufferSize()).isEqualTo(1);
        assertThat(servletResponse.getResponseBodyBytes().length).isEqualTo(1);
        servletResponse.resetBuffer();
        assertThat(servletResponse.getBufferSize()).isEqualTo(0);
        servletResponse.setBody("abc");
        assertThat(servletResponse.getBody()).isEqualTo("abc");
        servletResponse.setContentLength(10);
        assertThat(servletResponse.getHeader(HttpHeaders.CONTENT_LENGTH)).isEqualTo("10");
        servletResponse.setContentLengthLong(20L);
        assertThat(servletResponse.getHeader(HttpHeaders.CONTENT_LENGTH)).isEqualTo("20");
        outputStream.close();
    }

    @Test
    public void testSetStatusAndUrl() throws IOException {
        CountDownLatch latch = new CountDownLatch(1);
        YrHttpServletRequest request = new YrHttpServletRequest(new YrHttpRequest());
        YrHttpServletResponse servletResponse = new YrHttpServletResponse(request, latch);
        assertThat(servletResponse.encodeRedirectUrl("abc")).isEqualTo("abc");
        assertThat(servletResponse.encodeUrl("abc")).isEqualTo("abc");
        servletResponse.sendError(501);
        assertThat(servletResponse.getStatus()).isEqualTo(501);
        servletResponse.sendError(502, "error");
        assertThat(servletResponse.getStatus()).isEqualTo(502);
        assertThat(servletResponse.getStatusMsg()).isEqualTo("error");
        servletResponse.sendRedirect("test");
        assertThat(servletResponse.getHeader(HttpHeaders.LOCATION)).isEqualTo("test");
    }

    @Test
    public void testCannotSetHeader() {
        CountDownLatch latch = new CountDownLatch(1);
        YrHttpServletRequest request = new YrHttpServletRequest(new YrHttpRequest());
        request.setAttribute(YrHttpServletRequest.DISPATCHER_TYPE_ATTRIBUTE, DispatcherType.INCLUDE);
        YrHttpServletResponse servletResponse = new YrHttpServletResponse(request, latch);
        servletResponse.setDateHeader("X-Date", System.currentTimeMillis());
        assertThat(servletResponse.getHeader("X-Date")).isNull();
        servletResponse.addDateHeader("X-Date", System.currentTimeMillis());
        assertThat(servletResponse.getHeader("X-Date")).isNull();
        servletResponse.setIntHeader("X-INT", 1);
        servletResponse.addIntHeader("X-INT", 1);
        assertThat(servletResponse.getHeader("X-INT")).isNull();
        servletResponse.setStatus(100);
        servletResponse.setStatus(200, "test");
        assertThat(servletResponse.getStatus()).isEqualTo(200);
        servletResponse.setCharacterEncoding("UTF-8");
        assertThat(servletResponse.getHeader(HttpHeaders.CONTENT_TYPE)).isNull();
        servletResponse.setContentType("application/json");
        assertThat(servletResponse.getHeader(HttpHeaders.CONTENT_TYPE)).isNull();
        servletResponse.setContentLength(1);
        servletResponse.setContentLengthLong(1L);
        assertThat(servletResponse.getHeader(HttpHeaders.CONTENT_LENGTH)).isNull();
        servletResponse.setLocale(Locale.ENGLISH);
        assertThat(servletResponse.getHeader(HttpHeaders.CONTENT_LANGUAGE)).isNull();
        servletResponse.setHeader("X-HEADER", "a");
        servletResponse.addHeader("X-HEADER", "a");
        assertThat(servletResponse.getHeader("X-HEADER")).isNull();
        Cookie cookie = new Cookie("test", "abc");
        servletResponse.addCookie(cookie);
        assertThat(servletResponse.getHeader(HttpHeaders.SET_COOKIE)).isNull();
    }

    @Test
    public void testHandleStreamWhenResponse() throws Exception {
        // case1, env STREAM_CONTENT_TYPE_WHITELIST is empty
        CountDownLatch latch = new CountDownLatch(1);
        FunctionContext<?> context = Mockito.mock(FunctionContext.class);
        PowerMockito.when(context.getRespStreamName()).thenReturn("");
        YrHttpServletRequest request = new YrHttpServletRequest(new YrHttpRequest());
        YrHttpServletResponse servletResponse = new YrHttpServletResponse(request, latch, context);
        StreamClient streamClientMock = Mockito.mock(StreamClient.class);
        PowerMockito.mockStatic(StreamUtil.class);
        PowerMockito.when(StreamUtil.getStreamClient()).thenReturn(streamClientMock);
        Method method = YrHttpServletResponse.class.getDeclaredMethod("handleStreamWhenResponse");
        method.setAccessible(true);
        InvocationTargetException exception = Assert.assertThrows(java.lang.reflect.InvocationTargetException.class, () -> method.invoke(servletResponse));
        Assert.assertNotNull(exception);
        method.setAccessible(false);
        Field producer1 = YrHttpServletResponse.class.getDeclaredField("producer");
        producer1.setAccessible(true);
        Object value = producer1.get(servletResponse);
        producer1.setAccessible(false);
        Assert.assertNull(value);
    }

    @Test
    public void testOutputResponseStream() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        YrHttpServletRequest request = new YrHttpServletRequest(new YrHttpRequest());
        YrHttpServletResponse servletResponse = new YrHttpServletResponse(request, latch);
        DataSystemOutputStream dataSystemOutputStreamMock = PowerMockito.mock(DataSystemOutputStream.class);
        PowerMockito.field(YrHttpServletResponse.class,
                "dataSystemOutputStream").set(servletResponse, dataSystemOutputStreamMock);
        ServletOutputStream outputStream = servletResponse.getOutputStream();
        outputStream.write(10);
        Mockito.verify(dataSystemOutputStreamMock).write(10);
        byte[] byteArray = new byte[]{1, 2, 3, 4, 5};
        outputStream.write(byteArray);
        Mockito.verify(dataSystemOutputStreamMock).write(byteArray);
        outputStream.write(byteArray,0,6);
        Mockito.verify(dataSystemOutputStreamMock).write(byteArray,0,6);
        outputStream.close();
    }
}
