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

package com.yuanrong.m2s.core.servlet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yuanrong.m2s.exception.FunctionRuntimeException;

import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Enumeration;

import javax.servlet.ServletContext;

/**
 * YrHttpSessionTest
 *
 * @since 2022/8/2
 */
public class YrHttpSessionTest {
    @Test
    public void testYrHttpSession() {
        YrHttpSession session = new YrHttpSession("id", Mockito.mock(ServletContext.class));
        assertThat(session.getId()).isEqualTo("id");
        assertThat(session.getCreationTime()).isLessThanOrEqualTo(Instant.now().getEpochSecond());
        assertThat(session.getMaxInactiveInterval()).isEqualTo(60 * 30);
        assertThat(session.getLastAccessedTime()).isEqualTo(session.getCreationTime());
        assertThat(session.isValid()).isTrue();
        assertThat(session.isNew()).isTrue();
    }

    @Test
    public void testYrHttpSessionWithNullId() {
        assertThatThrownBy(() -> new YrHttpSession(null, Mockito.mock(ServletContext.class))).isInstanceOf(
            FunctionRuntimeException.class).hasMessage("Http sessionID cannot be null");
    }

    @Test
    public void testInvokeUnsupportedMethod() {
        YrHttpSession session = new YrHttpSession("id", Mockito.mock(ServletContext.class));
        assertThatThrownBy(() -> session.getSessionContext()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    public void testValueOperation() {
        // put value.
        YrHttpSession session = new YrHttpSession("id", Mockito.mock(ServletContext.class));
        session.putValue("key1", "value1");
        session.putValue("key2", "value2");
        session.putValue("key3", "value3");
        assertThat(session.getValueNames().length == 3).isTrue();

        // remove value.
        session.removeValue("key3");
        assertThat(session.getValueNames().length == 2).isTrue();

        // update value.
        session.putValue("key2", "value2_new");
        assertThat(session.getValueNames().length == 2).isTrue();
        assertThat(session.getValue("key2")).isEqualTo("value2_new");
    }

    @Test
    public void testAttributeOperation() {
        // put attribute
        YrHttpSession session = new YrHttpSession("id", Mockito.mock(ServletContext.class));
        session.setAttribute("key1", "value1");
        session.setAttribute("key2", "value2");
        session.setAttribute("key3", "value3");
        assertThat(getAttributeSize(session) == 3).isTrue();

        // remove attribute
        session.removeAttribute("key3");
        assertThat(getAttributeSize(session) == 2).isTrue();

        // update attribute
        session.setAttribute("key2", "value2_new");
        assertThat(getAttributeSize(session) == 2).isTrue();
        assertThat(session.getAttribute("key2")).isEqualTo("value2_new");
    }

    @Test
    public void testInvalidate() {
        YrHttpSession session = new YrHttpSession("id", Mockito.mock(ServletContext.class));
        session.setAttribute("key1", "value1");
        session.setAttribute("key2", "value2");
        session.setAttribute("key3", "value3");
        assertThat(session.isValid()).isTrue();
        session.invalidate();
        assertThat(session.isValid()).isFalse();
        assertThat(session.getAttributeNames().hasMoreElements()).isFalse();
    }

    @Test
    public void testLastAccessedTimeAndInValidAutomaticity() throws InterruptedException {
        YrHttpSession session = new YrHttpSession("id", Mockito.mock(ServletContext.class));
        assertThat(session.isValid()).isTrue();
        session.setMaxInactiveInterval(1); // 1 second
        long startTime = System.currentTimeMillis();
        while (true) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - startTime >= 1000L) { // sleep at least 1 second
                break;
            }
        }
        session.getAttribute("name"); // Any behavior that update LastAccessedTime
        assertThat(session.isValid()).isFalse();
        assertThat(session.getLastAccessedTime()).isGreaterThan(session.getCreationTime());
    }

    private int getAttributeSize(YrHttpSession session) {
        int size = 0;
        Enumeration<String> attributeNames = session.getAttributeNames();
        while (attributeNames.hasMoreElements()) {
            attributeNames.nextElement();
            size++;
        }
        return size;
    }
}