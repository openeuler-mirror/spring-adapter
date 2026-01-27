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

package org.yuanrong.m2s.core.constants;

/**
 * Constant of http header key or value
 *
 * @since 2025-08-30
 */
public interface HttpHeaderConstant {
    /** Define the charset constant */
    String CHARSET_CONSTANT = "charset";

    /** Define the host header name */
    String HOST_HEADER_NAME = "Host";

    /** Define the remote host header name */
    String REMOTE_HOST_HEADER_NAME = "origin";

    /** Define the remote address header name */
    String REMOTE_ADDR_HEADER_NAME = "X-CLIENT-IP";

    /** Define the port header name */
    String PORT_HEADER_NAME = "X-Forwarded-Port";

    /** Define the protocol header name */
    String PROTOCOL_HEADER_NAME = "X-Forwarded-Proto";

    /** Define the HTTP protocol version */
    String HTTP_PROTOCOL = "HTTP/1.1";

    /**
     * The HTTP {@code Cookie} header field name.
     */
    String COOKIE = "Cookie";

    /**
     * The HTTP {@code Set-Cookie} header field name.
     */
    String SET_COOKIE = "Set-Cookie";

    /**
     * The HTTP {@code Location} header field name.
     */
    String LOCATION = "Location";

    /** Define the accept language header name */
    String ACCEPT_LANGUAGE = "Accept-Language";

    /**
     * The HTTP {@code Content-Encoding} header field name.
     */
    String CONTENT_ENCODING = "Content-Encoding";

    /**
     * The HTTP {@code Content-Language} header field name.
     */
    String CONTENT_LANGUAGE = "Content-Language";

    /**
     * The HTTP {@code Content-Length} header field name.
     */
    String CONTENT_LENGTH = "Content-Length";

    /**
     * The HTTP {@code Content-Type} header field name.
     */
    String CONTENT_TYPE = "Content-Type";

    /** Define header separator using a comma */
    String HEADER_SEPARATOR_COMMA = ",";

    /** Define key-value separator in headers using an equal sign */
    String HEADER_KEY_VALUE_SEPARATOR = "=";

    /** Define header separator using a semicolon */
    String HEADER_SEPARATOR_SEMICOLON = ";";

    /** Define path part separator using a forward slash */
    String PATH_PART_SEPARATOR = "/";

    /**
     * Define Date format
     */
    String DATE_PATTERN_HEADER = "EEE, d MMM yyyy HH:mm:ss z";
}
