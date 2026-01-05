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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Assert;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

import javax.servlet.http.Cookie;

public class HttpHeaderParseUtilTest {
    @Test
    public void testNormalizeURINull() {
        String result = HttpHeaderParseUtil.normalizeURI(null);
        Assert.assertEquals("/", result);
    }

    @Test
    public void testNormalizeURIWithSingleSlash() {
        String result = HttpHeaderParseUtil.normalizeURI("/");
        Assert.assertEquals("/", result);
    }

    @Test
    public void testNormalizeURIWithDoubleSlash() {
        String result = HttpHeaderParseUtil.normalizeURI("//");
        Assert.assertEquals("/", result);
    }

    @Test
    public void testNormalizeURIWithTrebleSlash() {
        String result = HttpHeaderParseUtil.normalizeURI("///");
        Assert.assertEquals("/", result);
    }

    @Test
    public void testNormalizeURIWithoutLeadingSlash() {
        String uri = "example/path";
        String expected = "/" + uri;
        String result = HttpHeaderParseUtil.normalizeURI(uri);
        Assert.assertEquals(expected, result);
    }

    @Test
    public void testNormalizeURIWithTrailingSlash() {
        String uri = "/example/path/";
        String expected = "/example/path";
        String result = HttpHeaderParseUtil.normalizeURI(uri);
        Assert.assertEquals(expected, result);
    }

    @Test
    public void testNormalizeURIWithConsecutiveSlashes() {
        String uri = "/example//path//";
        String expected = "/example/path";
        String result = HttpHeaderParseUtil.normalizeURI(uri);
        Assert.assertEquals(expected, result);
    }

    @Test
    public void testNormalizeURIFullPath() {
        String uri = "example/path/";
        String expected = "/example/path";
        String result = HttpHeaderParseUtil.normalizeURI(uri);
        Assert.assertEquals(expected, result);
    }

    @Test
    public void testGetCharsetOfContentTypeBlankHeader() {
        Optional<String> result = HttpHeaderParseUtil.getCharsetOfContentType(" ");
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetCharsetOfContentTypeNoCharset() {
        Optional<String> result = HttpHeaderParseUtil.getCharsetOfContentType("text/html");
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetCharsetOfContentTypeCharsetWithoutEqualSign() {
        Optional<String> result = HttpHeaderParseUtil.getCharsetOfContentType("text/html; charset");
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetCharsetOfContentTypeEmptyCharset() {
        Optional<String> result = HttpHeaderParseUtil.getCharsetOfContentType("text/html; charset=");
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetCharsetOfContentTypeValidCharset() {
        Optional<String> result = HttpHeaderParseUtil.getCharsetOfContentType("text/html; charset=UTF-8");
        assertTrue(result.isPresent());
        assertEquals("UTF-8", result.get());
    }

    @Test
    public void testGetCharsetOfContentTypeCharsetWithQuotes() {
        Optional<String> result = HttpHeaderParseUtil.getCharsetOfContentType("text/html; charset=\"UTF-8\"");
        assertTrue(result.isPresent());
        assertEquals("UTF-8", result.get());
    }

    @Test
    public void testGetCharsetOfContentTypeCharsetWithSingleQuotes() {
        Optional<String> result = HttpHeaderParseUtil.getCharsetOfContentType("text/html; charset='UTF-8'");
        assertTrue(result.isPresent());
        assertEquals("UTF-8", result.get());
    }

    @Test
    public void testGetCharsetOfContentTypeCharsetWithOtherParam() {
        Optional<String> result = HttpHeaderParseUtil.getCharsetOfContentType("text/html; charset='UTF-8'; aa=bb");
        assertTrue(result.isPresent());
        assertEquals("UTF-8", result.get());
    }

    @Test
    public void testGetCharsetOfContentTypeCharsetWithMultiCharset() {
        Optional<String> result = HttpHeaderParseUtil.getCharsetOfContentType("text/html; charset='UTF-32'; charset=UTF-8");
        assertTrue(result.isPresent());
        assertEquals("UTF-32", result.get());
    }

    @Test
    public void testAppendCharacterEncodingNullContentType() {
        Optional<String> result = HttpHeaderParseUtil.appendCharacterEncoding(null, "UTF-8");
        assertFalse(result.isPresent());
    }

    @Test
    public void testAppendCharacterEncodingEmptyContentType() {
        Optional<String> result = HttpHeaderParseUtil.appendCharacterEncoding("   ", "UTF-8");
        assertFalse(result.isPresent());
        result = HttpHeaderParseUtil.appendCharacterEncoding("", "UTF-8");
        assertFalse(result.isPresent());
    }

    @Test
    public void testAppendCharacterEncodingExistingCharsetReplace() {
        Optional<String> result = HttpHeaderParseUtil.appendCharacterEncoding("text/html; charset=ISO-8859-1", "UTF-8");
        assertTrue(result.isPresent());
        assertEquals("text/html; charset=UTF-8", result.get());
    }

    @Test
    public void testAppendCharacterEncodingExistingCharsetWithWhitespace() {
        Optional<String> result = HttpHeaderParseUtil.appendCharacterEncoding("text/html; charset = ISO-8859-1;",
            "UTF-8");
        assertTrue(result.isPresent());
        assertEquals("text/html; charset=UTF-8", result.get());
    }

    @Test
    public void testAppendCharacterEncodingNoCharsetAppendWithSemicolon() {
        Optional<String> result = HttpHeaderParseUtil.appendCharacterEncoding("text/html", "UTF-8");
        assertTrue(result.isPresent());
        assertEquals("text/html; charset=UTF-8", result.get());
    }

    @Test
    public void testAppendCharacterEncodingNoCharsetAppendWithoutSemicolon() {
        Optional<String> result = HttpHeaderParseUtil.appendCharacterEncoding("text/html; ", "UTF-8");
        assertTrue(result.isPresent());
        assertEquals("text/html; charset=UTF-8", result.get());
    }

    @Test
    public void testAppendCharacterEncodingCharsetWithQuotes() {
        Optional<String> result = HttpHeaderParseUtil.appendCharacterEncoding("text/html; charset=\"ISO-8859-1\"",
            "\"UTF-8\"");
        assertTrue(result.isPresent());
        assertEquals("text/html; charset=\"UTF-8\"", result.get());
    }

    @Test
    public void testAppendCharacterEncodingWithNotCharset() {
        Assert.assertEquals("aaa; boundary=123; charset=UTF-8",
            HttpHeaderParseUtil.appendCharacterEncoding("aaa; boundary=123", "UTF-8").get());
        Assert.assertEquals("aaa; boundary=123; charset=UTF-8",
            HttpHeaderParseUtil.appendCharacterEncoding("aaa; boundary=123;", "UTF-8").get());
        Assert.assertEquals("aaa;  boundary =123; charset=UTF-8",
            HttpHeaderParseUtil.appendCharacterEncoding("aaa;  boundary =123;", "UTF-8").get());
    }

    @Test
    public void testGetCharsetIdx() {
        Assert.assertEquals(-1, HttpHeaderParseUtil.getCharsetIdx("abc"));
        Assert.assertEquals(0, HttpHeaderParseUtil.getCharsetIdx("charset=abc"));
        Assert.assertEquals(10, HttpHeaderParseUtil.getCharsetIdx("text/html;charset=abc"));
    }

    @Test
    public void testBuildHeaderCookieValueFullCookie() {
        Cookie cookie = new Cookie("name", "value");
        cookie.setPath("/path");
        cookie.setSecure(true);
        cookie.setHttpOnly(true);
        cookie.setDomain("example.com");
        cookie.setMaxAge(3600);

        String expected = "name=value; Path=/path; Secure; HttpOnly; Domain=example.com; Max-Age=3600; Expires="
            + DateTimeFormatter.ofPattern("EEE, d MMM yyyy HH:mm:ss z", Locale.US).format(ZonedDateTime.ofInstant(Instant.now().plusSeconds(3600), ZoneId.of("GMT")));

        String result = HttpHeaderParseUtil.buildHeaderCookieValue(cookie);
        assertTrue(result.contains(expected.split(";")[0]));
        assertTrue(result.contains(expected.split(";")[1]));
        assertTrue(result.contains(expected.split(";")[2]));
        assertTrue(result.contains(expected.split(";")[3]));
        assertTrue(result.contains(expected.split(";")[4]));
        assertTrue(result.contains(expected.split(";")[5]));
        assertTrue(result.contains(expected.split(";")[6]));
    }

    @Test
    public void testBuildHeaderCookieValue_MinimalCookie() {
        Cookie cookie = new Cookie("session", "12345");

        String expected = "session=12345";

        assertEquals(expected, HttpHeaderParseUtil.buildHeaderCookieValue(cookie));
    }

    @Test
    public void testBuildHeaderCookieValueWithMaxAgeOnly() {
        Cookie cookie = new Cookie("session", "12345");
        cookie.setMaxAge(1800);



        String result = HttpHeaderParseUtil.buildHeaderCookieValue(cookie);

        String expected = "session=12345; Max-Age=1800; Expires=" + DateTimeFormatter.ofPattern(
            "EEE, d MMM yyyy HH:mm:ss z", Locale.US).format(ZonedDateTime.ofInstant(Instant.now().plusSeconds(1800), ZoneId.of("GMT")));
        assertTrue(result.contains(expected.split(";")[0]));
        assertTrue(result.contains(expected.split(";")[1]));
        assertTrue(result.contains(expected.split(";")[2]));
    }

    @Test
    public void testBuildHeaderCookieValueWithDomainOnly() {
        Cookie cookie = new Cookie("session", "12345");
        cookie.setDomain("example.com");

        String expected = "session=12345; Domain=example.com";

        assertEquals(expected, HttpHeaderParseUtil.buildHeaderCookieValue(cookie));
    }
}