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

/**
 * Adapter constants
 *
 * @since 2022-07-29
 */
public interface Constants {
    /**
     * initializing message
     */
    String INITIALIZING_MSG = "{\"msg\": \"application is initializing, please wait\"}";

    /**
     * After initialization method
     */
    String AFTER_METHOD = "after_method";

    /**
     * Before initialization method
     */
    String BEFORE_METHOD = "before_method";

    /**
     * Spring Start Class key
     */
    String SPRING_START_CLASS_KEY = "spring_start_class";

    /**
     * Main Class.
     */
    String MAIN_CLASS = "x_yr_main_class";

    /**
     * Health check path
     */
    String HEARTBEAT_PATH = "RUNTIME_HEARTBEAT_PATH";

    /**
     * report custom Metrics path
     */
    String CUSTOM_METRICS_REPORT_PATH = "RUNTIME_CUSTOM_REPORT_METRICS_PATH";

    /**
     * Startup health check path
     */
    String STARTUP_HEARTBEAT_PATH = "RUNTIME_STARTUP_HEARTBEAT_PATH";

    /**
     * Mqs consumer bean name.
     */
    String X_YR_MQS_CONSUMER_BEAN_NAME = "x-yr-mqs-consumer-bean-name";

    /**
     * Mqs consumer fully qualified class name.
     */
    String X_YR_MQS_CONSUMER_CLASS_NAME = "x-yr-mqs-consumer-class-name";

    /**
     * application context id.
     */
    String X_YR_APPLICATION_CONTEXT_ID = "x-yr-application-context-id";

    /**
     * Health check path key
     */
    String REQUEST_PATH = "requestpath";

    /**
     * Runtime code root directory.
     */
    String RUNTIME_CODE_ROOT = "RUNTIME_CODE_ROOT";

    /**
     * Default runtime code root directory.
     */
    String DEFAULT_RUNTIME_CODE_ROOT = "/opt/function/code";

    /**
     * Forward slash.
     */
    char FORWARD_SLASH = '/';

    /**
     * Backslash.
     */
    char BACKSLASH = '\\';

    /**
     * test mode
     */
    String TEST_MODE_ENABLE = "test_mode_enable";

    /**
     * test mode sleep time
     */
    String TEST_MODE_SLEEP_TIME = "test_mode_sleep_time";

    /**
     * stream content type whitelist
     */
    String STREAM_CONTENT_TYPE_WHITELIST = "STREAM_CONTENT_TYPE_WHITELIST";

    /**
     * The HTTP {@code Content-Length} header field name.
     */
    String CONTENT_LENGTH = "Content-Length";

    /**
     * REACTIVE/SERVLET...
     */
    String SPRING_APPLICATION_TYPE = "spring_application_type";

    /**
     * Identifier for local port
     */
    String X_YR_LOCAL_PORT = "x-yr-local-port";

    /**
     * Identifier for local address
     */
    String X_YR_LOCAL_ADDRESS = "x-yr-local-address";

    /**
     * Identifier for local name
     */
    String X_YR_LOCAL_NAME = "x-yr-local-name";

    /**
     * Identifier for remote port
     */
    String X_YR_REMOTE_PORT = "x-yr-remote-port";

    /**
     * Identifier for remote host
     */
    String X_YR_REMOTE_HOST = "x-yr-remote-host";

    /**
     * Domain name set to "example.com"
     */
    String YR_DOMAIN_NAME = "example.com";

    /**
     * Identifier for server port
     */
    String X_YR_SERVER_PORT = "x-yr-server-port";

    /**
     * Identifier for remote address
     */
    String X_YR_REMOTE_ADDRESS = "x-yr-remote-address";

    /**
     * Identifier for server name
     */
    String X_YR_SERVER_NAME = "x-yr-server-name";

    /**
     * Identifier for protocol
     */
    String X_YR_PROTOCOL = "x-yr-protocol";

    /**
     * Constant for HTTP
     */
    String HTTP_CONSTANT = "http";

    /**
     * Constant for HTTPS
     */
    String HTTPS_CONSTANT = "https";

    /**
     * Identifier for scheme
     */
    String X_YR_SCHEMA = "x-yr-scheme";

    /**
     * Separator defined as colon
     */
    String SEPARATOR_COLON = ":";
}