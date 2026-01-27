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

package org.yuanrong.m2s.model;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Test for HttpHeader
 *
 * @since 2025-09-09
 */
public class HttpHeaderTest {
    @Test
    public void testConstructorEmptyValue() {
        String headerValue = "";
        String separator = ",";
        HttpHeader header = new HttpHeader(headerValue, separator);
        assertEquals("", header.getOriginalValue());
        assertNull(header.getHeaderKey());
        assertNull(header.getHeaderValue());
        assertTrue(header.getAttributes().isEmpty());
    }

    @Test
    public void testConstructorOnlyValue() {
        String headerValue = "value1,value2";
        String separator = ",";
        HttpHeader header = new HttpHeader(headerValue, separator);
        assertNull(header.getHeaderKey());
        assertEquals("value1", header.getHeaderValue());
        assertFalse(header.getAttributes().containsKey("value2"));
    }

    @Test
    public void testConstructorOnlyKey() {
        String headerValue = "key1=";
        String separator = ",";
        HttpHeader header = new HttpHeader(headerValue, separator);
        assertEquals("key1", header.getHeaderKey());
        assertNull(header.getHeaderValue());
    }

    @Test
    public void testConstructorKeyValueForm() {
        String headerValue = "key1=value1,key2=value2";
        String separator = ",";
        HttpHeader header = new HttpHeader(headerValue, separator);
        assertEquals("key1", header.getHeaderKey());
        assertEquals("value1", header.getHeaderValue());
        assertEquals("value2", header.getAttributes().get("key2"));
    }

    @Test
    public void testConstructorWithSpacesAndEmptyValues() {
        String headerValue = " key1 = value1 , , key2 = value2 ";
        String separator = ",";
        HttpHeader header = new HttpHeader(headerValue, separator);
        assertEquals("key1", header.getHeaderKey());
        assertEquals("value1", header.getHeaderValue());
        assertEquals("value2", header.getAttributes().get("key2"));
    }

    @Test
    public void testConstructorWithPriority() {
        String headerValue = "key1=value1,q=0.5";
        String separator = ",";
        HttpHeader header = new HttpHeader(headerValue, separator);
        assertEquals("key1", header.getHeaderKey());
        assertEquals("value1", header.getHeaderValue());
        assertEquals(0.5f, header.getPriority(), 0.001);
    }

    @Test
    public void testConstructorWithSpecialSeparator() {
        String headerValue = "key1=value1;key2=value2";
        String separator = ";";
        HttpHeader header = new HttpHeader(headerValue, separator);
        assertEquals("key1", header.getHeaderKey());
        assertEquals("value1", header.getHeaderValue());
        assertEquals("value2", header.getAttributes().get("key2"));
    }

    @Test
    public void testConstructorWithAttributeOnlyKey() {
        String headerValue = "key1=value1,invalidkey";
        String separator = ",";
        HttpHeader header = new HttpHeader(headerValue, separator);
        assertEquals("key1", header.getHeaderKey());
        assertEquals("value1", header.getHeaderValue());
        assertFalse(header.getAttributes().containsKey("invalidkey"));
    }
}