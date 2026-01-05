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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import org.apache.commons.fileupload.FileItemHeaders;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;

public class YrRequestPartTest {

    @Test
    public void testGetSubmittedFileName() {
        YrRequestPart requestPart = new YrRequestPart(null);
        YrRequestPart yrRequestPart = spy(requestPart);

        Mockito.when(yrRequestPart.getHeader("Content-Disposition")).thenReturn(null);
        String result = yrRequestPart.getSubmittedFileName();
        assertNull(result);

        Mockito.when(yrRequestPart.getHeader("Content-Disposition")).thenReturn("form-data");
        result = yrRequestPart.getSubmittedFileName();
        assertEquals("", result);

        Mockito.when(yrRequestPart.getHeader("Content-Disposition")).thenReturn("form-data; filename=test.txt");
        result = yrRequestPart.getSubmittedFileName();
        assertEquals("test.txt", result);

        Mockito.when(yrRequestPart.getHeader("Content-Disposition")).thenReturn("form-data; filename=");
        result = yrRequestPart.getSubmittedFileName();
        assertEquals(result, "");
    }


    @Test
    public void testUnquote() {
        assertNull(YrRequestPart.unquote(null));
        assertEquals("", YrRequestPart.unquote(""));
        assertEquals("a", YrRequestPart.unquote("a"));
        assertEquals("abc", YrRequestPart.unquote("abc"));
        assertEquals("abc", YrRequestPart.unquote("\"abc\""));
        assertEquals("a\\b", YrRequestPart.unquote("\"a\\\\b\""));
        assertEquals("", YrRequestPart.unquote("test\\"));
    }

    @Test
    public void testGetHeaders() {
        DiskFileItem fileItem = mock(DiskFileItem.class);
        FileItemHeaders headers = mock(FileItemHeaders.class);
        YrRequestPart yrRequestPart = new YrRequestPart(fileItem);
        HashSet<String> set = new HashSet<>();
        set.add("header1");
        set.add("header2");
        Iterator<String> ite = set.iterator();
        when(fileItem.getHeaders()).thenReturn(headers);
        when(headers.getHeaders("key")).thenReturn(ite);

        Collection<String> actualHeaders = yrRequestPart.getHeaders("key");
        assertEquals(set.size(), actualHeaders.size());
        for (String header : set) {
            assertTrue(actualHeaders.contains(header));
        }
    }

    @Test
    public void testGetHeader() {
        DiskFileItem diskFileItem = mock(DiskFileItem.class);
        FileItemHeaders headers = mock(FileItemHeaders.class);
        when(diskFileItem.getHeaders()).thenReturn(headers);
        when(headers.getHeader("key")).thenReturn("header1");

        YrRequestPart yrRequestPart = new YrRequestPart(diskFileItem);
        String actual = yrRequestPart.getHeader("key");
        assertEquals("header1", actual);

        yrRequestPart = new YrRequestPart(null);
        String actual1 = yrRequestPart.getHeader("key");
        assertNull(actual1);
    }

    @Test
    public void testGetContentType() {
        DiskFileItem diskFileItem = mock(DiskFileItem.class);
        when(diskFileItem.getContentType()).thenReturn("multipart/form-data");
        YrRequestPart part = new YrRequestPart(null);
        String res = part.getContentType();
        assertNull(res);
        part = new YrRequestPart(diskFileItem);
        res = part.getContentType();
        assertEquals("multipart/form-data", res);
    }

}
