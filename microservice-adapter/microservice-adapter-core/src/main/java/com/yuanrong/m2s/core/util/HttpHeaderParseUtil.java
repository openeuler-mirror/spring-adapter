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

import static com.yuanrong.m2s.core.constants.HttpHeaderConstant.PATH_PART_SEPARATOR;

import com.yuanrong.m2s.core.constants.HttpHeaderConstant;

import org.apache.commons.lang3.StringUtils;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.Cookie;

/**
 * HttpHeaderParseUtil
 *
 * @since 2025-08-29
 */
public class HttpHeaderParseUtil {
    private static final String DOUBLE_QUOTE = "\"";

    private static final String SINGLE_QUOTE = "'";

    private static final String SUFFIX_WITH_SEMICOLON = "; charset=";

    private static final String SUFFIX_WITHOUT_SEMICOLON = " charset=";

    private static final Pattern CHARSET_PATTERN = Pattern.compile("\\bcharset\\b");

    private static final DateTimeFormatter HTTP_DATE = DateTimeFormatter.ofPattern(
        HttpHeaderConstant.DATE_PATTERN_HEADER, Locale.US).withZone(ZoneId.of("GMT"));

    /**
     * Appends a new character encoding to the current content type string.
     * If the current content type already contains a charset, it is replaced with the new encoding;
     * otherwise, the new encoding is directly appended.
     *
     * @param currentContentType The current content type string, which may include a charset
     * @param newEncoding The new character encoding to append
     * @return An Optional containing the updated content type, or an empty Optional if the input is null or empty
     */
    public static Optional<String> appendCharacterEncoding(String currentContentType, String newEncoding) {
        if (currentContentType == null || currentContentType.trim().isEmpty()) {
            return Optional.empty();
        }

        String trimmed = currentContentType.trim();
        int charsetIdx = getCharsetIdx(trimmed);
        // 判断存在分号，说明content-type是application/json;charset=xx形式，此时替换；
        if (charsetIdx >= 0 && currentContentType.contains(HttpHeaderConstant.HEADER_SEPARATOR_SEMICOLON)) {
            return Optional.of(reformatContentTypeWithEncoding(currentContentType, newEncoding));
        }
        // 不存在charset,或者只存在charset，直接拼接
        String suffix = trimmed.endsWith(HttpHeaderConstant.HEADER_SEPARATOR_SEMICOLON)
            ? SUFFIX_WITHOUT_SEMICOLON
            : SUFFIX_WITH_SEMICOLON;
        return Optional.of(trimmed + suffix + newEncoding);
    }

    private static String reformatContentTypeWithEncoding(String currentContentType, String newEncoding) {
        String[] contentTypes = currentContentType.split(HttpHeaderConstant.HEADER_SEPARATOR_SEMICOLON);
        // 兼容老逻辑，第一个分号前的不替换，如application/json;charset=xx形式；或者charset=16;charset=8
        StringBuilder builder = new StringBuilder(contentTypes[0]);
        for (int i = 1; i < contentTypes.length; i++) {
            builder.append("; ");
            if (contentTypes[i].trim().startsWith(HttpHeaderConstant.CHARSET_CONSTANT)) {
                builder.append(HttpHeaderConstant.CHARSET_CONSTANT);
                builder.append('=');
                builder.append(newEncoding);
            } else {
                builder.append(contentTypes[i]);
            }
        }
        return builder.toString();
    }

    /**
     * Extracts the charset from the given content type header.
     * If the charset is specified, it is returned; otherwise, an empty Optional is returned.
     *
     * @param contentTypeHeader The content type header string
     * @return An Optional containing the charset, or an empty Optional if not found or invalid
     */
    public static Optional<String> getCharsetOfContentType(String contentTypeHeader) {
        if (StringUtils.isBlank(contentTypeHeader)) {
            return Optional.empty();
        }

        // 对每一个contentType里的key=value进行解析，直到找到第一个合法的charset
        String[] contentTypeValues = contentTypeHeader.split(";");
        for (String contentTypeValue : contentTypeValues) {
            int charsetIdx = getCharsetIdx(contentTypeValue);
            if (charsetIdx < 0) {
                continue;
            }
            int equalIdx = contentTypeValue.indexOf('=',
                charsetIdx + HttpHeaderConstant.CHARSET_CONSTANT.length());
            if (equalIdx < 0) {
                continue;
            }
            String charset = contentTypeValue.substring(equalIdx + 1).trim();
            if (charset.isEmpty()) {
                continue;
            }
            // 去掉可能存在的引号
            if ((charset.startsWith(DOUBLE_QUOTE) && charset.endsWith(DOUBLE_QUOTE))
                || (charset.startsWith(SINGLE_QUOTE)
                && charset.endsWith(SINGLE_QUOTE))) {
                charset = charset.substring(1, charset.length() - 1);
            }
            return Optional.of(charset);
        }
        return Optional.empty();
    }

    /**
     * Get the index of the character set.
     *
     * @param value The input string.
     * @return The index of the character set.
     */
    public static int getCharsetIdx(String value) {
        String lower = value.toLowerCase((Locale.ENGLISH));
        Matcher matcher = CHARSET_PATTERN.matcher(lower);
        return matcher.find() ? matcher.start() : -1;
    }

    /**
     * Normalizes a URI string.
     *
     * @param uri The URI string to be normalized.
     * @return The normalized URI string. If the input is null, returns the root path "/".
     */
    public static String normalizeURI(final String uri) {
        // 如果URI为null，则设置为根路径"/"
        if (uri == null) {
            return PATH_PART_SEPARATOR;
        }
        String urlTemp = uri;
        // 使用正则表达式将连续斜杠替换为单个斜杠
        urlTemp = urlTemp.replaceAll("/+", PATH_PART_SEPARATOR);
        // 如果URI只是一个斜杠，则直接返回
        if (PATH_PART_SEPARATOR.equals(urlTemp)) {
            return urlTemp;
        }
        // 确保URI以单个斜杠开头
        if (!urlTemp.startsWith(PATH_PART_SEPARATOR)) {
            urlTemp = PATH_PART_SEPARATOR + urlTemp;
        }
        // 确保URI不以斜杠结尾
        if (urlTemp.endsWith(PATH_PART_SEPARATOR)) {
            urlTemp = urlTemp.substring(0, urlTemp.length() - 1);
        }
        return urlTemp;
    }


    /**
     * Builds a header cookie value from the given Cookie object.
     *
     * @param c The Cookie object containing cookie information.
     * @return A String representing the cookie value for the HTTP header.
     */
    public static String buildHeaderCookieValue(Cookie c) {
        StringBuilder sb = new StringBuilder();
        sb.append(c.getName()).append('=').append(c.getValue());

        if (c.getPath() != null) {
            sb.append("; Path=").append(c.getPath());
        }
        if (c.getSecure()) {
            sb.append("; Secure");
        }
        if (c.isHttpOnly()) {
            sb.append("; HttpOnly");
        }
        if (c.getDomain() != null) {
            sb.append("; Domain=").append(c.getDomain());
        }
        if (c.getMaxAge() >= 0) {
            sb.append("; Max-Age=").append(c.getMaxAge());
            // 老浏览器兼容：把 Max-Age 再写一次 Expires
            sb.append("; Expires=").append(HTTP_DATE.format(Instant.now().plusSeconds(c.getMaxAge())));
        }
        return sb.toString();
    }
}
