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

package org.yuanrong.m2s.core.util;

import org.yuanrong.m2s.core.constants.HttpHeaderConstant;
import org.yuanrong.m2s.core.servlet.YrHttpServletRequest;
import org.yuanrong.m2s.core.servlet.YrHttpServletResponse;
import org.yuanrong.m2s.model.Headers;
import org.yuanrong.m2s.model.YrHttpRequest;
import org.yuanrong.m2s.model.YrHttpRequestType;
import org.yuanrong.m2s.model.YrHttpResponse;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * convert YrHttpRequest to HttpServletRequest.
 * convert HttpServletResponse to YrHttpResponse
 *
 * @since 2025-08-25
 */
public class YrHttpServletConvert {
    /**
     * YR_REQUEST_TYPE constant key
     */
    public static final String YR_REQUEST_TYPE = "org.yuanrong.request.type";

    /**
     * YR_REQUEST_ID constant key
     */
    public static final String YR_REQUEST_ID = "org.yuanrong.request.id";

    /**
     * DEFAULT_CONTENT_CHARSET UTF-8
     */
    public static final String DEFAULT_CONTENT_CHARSET = "UTF-8";

    static final int MAX_REQUEST_BODY = 6 * 1024 * 1024;

    private static final String X_CFF_SET_COOKIE = "x-cff-Set-Cookie-0%d";

    private static final String SPACE = " ";

    private static final HashSet<String> binaryContentTypes = new HashSet<>(
        Arrays.asList("application/octet-stream", "image/jpeg", "image/png", "image/gif"));

    /**
     * Construct YrHttpServletRequest with YrHttpRequest、FunctionContext
     *
     * @param request YrHttpRequest(APIGTriggerEvent)
     * @return YrHttpServletRequest servlet request implement
     */
    public static YrHttpServletRequest convertHTTPRequestToServletRequest(YrHttpRequest request) {
        checkRequest(request);

        if (request.getMultiValueHeaders() != null
            && request.getMultiValueHeaders().getFirst(HttpHeaderConstant.CONTENT_TYPE) != null) {
            Headers headers = request.getMultiValueHeaders();
            String contentType = headers.getFirst(HttpHeaderConstant.CONTENT_TYPE);
            // put single as we always expect to have one and only one content type in a
            // request.
            headers.putSingle(HttpHeaderConstant.CONTENT_TYPE, getContentTypeWithCharset(contentType));
        }

        YrHttpServletRequest servletRequest = new YrHttpServletRequest(request);
        servletRequest.setAttribute(YR_REQUEST_ID, request.getRequestID());
        servletRequest.setAttribute(YR_REQUEST_TYPE,
            request.isFunctionRequest() ? YrHttpRequestType.FUNCTION : YrHttpRequestType.HTTP);

        return servletRequest;
    }

    /**
     * Construct YrHttpResponse with YrHttpServletResponse
     *
     * @param containerResponse YrHttpServletResponse
     * @return YrHttpResponse YrHttpResponse
     */
    public static YrHttpResponse convertServletResponseToHttpResponse(YrHttpServletResponse containerResponse) {
        YrHttpResponse response = new YrHttpResponse();
        if (containerResponse.getBody() != null) {
            String responseString;

            if (!isBinary(containerResponse.getContentType(),
                containerResponse.getHeader(HttpHeaderConstant.CONTENT_ENCODING))) {
                responseString = containerResponse.getBody();
            } else {
                responseString = Base64.getEncoder().encodeToString(containerResponse.getResponseBodyBytes());
                response.setBase64Encoded(true);
            }
            response.setRespBody(responseString);
        }
        response.setHeaders(toSingleValueHeaders(containerResponse.getResponseHeaders()));
        response.setStatusCode(containerResponse.getStatus());
        return response;
    }

    private static String getContentTypeWithCharset(String headerVal) {
        if (headerVal == null || "".equals(headerVal.trim())) {
            return headerVal;
        }
        if (headerVal.contains(HttpHeaderConstant.CHARSET_CONSTANT + HttpHeaderConstant.HEADER_KEY_VALUE_SEPARATOR)) {
            return headerVal;
        }
        String newValue = headerVal;
        if (!headerVal.trim().endsWith(HttpHeaderConstant.HEADER_SEPARATOR_SEMICOLON)) {
            newValue += HttpHeaderConstant.HEADER_SEPARATOR_SEMICOLON;
            newValue += SPACE;
        }
        // append charset=utf-8
        return newValue + String.format("%s=%s", HttpHeaderConstant.CHARSET_CONSTANT, DEFAULT_CONTENT_CHARSET);
    }
    private static void checkRequest(YrHttpRequest request) {
        if (request.isFunctionRequest()) {
            String body = request.getBody();
            if (body == null || body.isEmpty()) {
                throw new IllegalArgumentException("Request body can not be empty in Function-Request mode");
            }
            // Request body can not be larger than 6 MB.
            if (body.getBytes(StandardCharsets.UTF_8).length > MAX_REQUEST_BODY) {
                throw new IllegalArgumentException(
                    String.format(Locale.ROOT, "Request body can not be larger than %d bytes.", MAX_REQUEST_BODY));
            }
        } else {
            String httpMethod = request.getHttpMethod();
            if (httpMethod == null || httpMethod.isEmpty()) {
                throw new IllegalArgumentException("HttpMethod can not be null or empty in REST-Request mode");
            }
        }
    }

    private static Map<String, String> toSingleValueHeaders(Headers headers) {
        if (headers == null || headers.isEmpty()) {
            return new HashMap<>();
        }
        Map<String, String> out = new HashMap<>(headers.size());
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            String key = entry.getKey();
            if (HttpHeaderConstant.SET_COOKIE.equals(key)) {
                putCookiesToHeaderMap(entry.getValue(), out);
            } else {
                out.put(key, headers.getFirst(key));
            }
        }
        return out;
    }

    private static void putCookiesToHeaderMap(List<String> cookies, Map<String, String> out) {
        if (cookies == null) {
            return;
        }
        if (cookies.size() == 1) {
            out.put(HttpHeaderConstant.SET_COOKIE, cookies.get(0));
            return;
        }
        Integer cookieCount = 0;
        for (String cookie : cookies) {
            cookieCount++;
            out.put(String.format(Locale.ROOT, X_CFF_SET_COOKIE, cookieCount), cookie);
        }
    }

    private static boolean isBinary(String contentType, String contentEncoding) {
        boolean contentTypeBinary = false;
        if (contentType != null) {
            int semIdx = contentType.indexOf(';');
            if (semIdx >= 0) {
                contentTypeBinary = isBinaryContentType(contentType.substring(0, semIdx));
            } else {
                contentTypeBinary = isBinaryContentType(contentType.trim());
            }
        }

        boolean contentEncodingBinary = false;
        if (contentEncoding != null && !"identity".equals(contentEncoding)) {
            contentEncodingBinary = true;
        }

        return contentTypeBinary || contentEncodingBinary;
    }

    private static boolean isBinaryContentType(String contentType) {
        return contentType != null && binaryContentTypes.contains(contentType.trim().toLowerCase(Locale.ENGLISH));
    }
}
