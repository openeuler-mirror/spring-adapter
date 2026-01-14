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

package org.yuanrong.m2s.springboot2;

import org.yuanrong.m2s.core.State;
import org.yuanrong.m2s.core.constants.HttpHeaderConstant;
import org.yuanrong.m2s.core.servlet.YrWebContext;
import org.yuanrong.m2s.core.util.Constants;
import org.yuanrong.m2s.core.util.YuanRongHelper;
import org.yuanrong.m2s.exception.FunctionRuntimeException;
import org.yuanrong.m2s.model.YrHttpRequest;
import org.yuanrong.m2s.model.YrHttpRequestBuilder;
import org.yuanrong.m2s.model.YrHttpResponse;
import org.yuanrong.m2s.model.mqs.ConsumeStatus;
import org.yuanrong.m2s.model.mqs.Message;
import org.yuanrong.m2s.runtime.api.FunctionContext;
import org.yuanrong.m2s.springboot2.handler.SpringBootHandler;
import org.yuanrong.m2s.springboot2.util.Log4jUtils;
import org.yuanrong.m2s.utils.MediaType;
import org.yuanrong.m2s.utils.SecurityUtils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

import javax.servlet.http.HttpServletResponse;

/**
 * The MicroserviceAdapter is used to adapt serverless functions to microservices.
 *
 * @since 2021-12-21
 */
public class MicroserviceAdapter {
    private static final Logger LOGGER = LoggerFactory.getLogger(MicroserviceAdapter.class);

    private static final String INVOKE_ERROR_MSG_FORMAT = "{\"msg\": \"invoke function error: %s\"}";

    private static final String ENV_HEALTH_CHECK_APPLICATION_CONTEXT_ID = "HEALTH_CHECK_APPLICATION_CONTEXT_ID";

    private static final String ENV_REPORT_CUSTOM_METRICS__APPLICATION_CONTEXT_ID =
            "REPORT_CUSTOM_METRICS_APPLICATION_CONTEXT_ID";

    private static final String SPRING_MVC_SERVLET_LOAD_ON_STARTUP = "spring.mvc.servlet.load-on-startup";

    private static final String GET_HTTP_METHOD = "GET";

    private static final String MANAGEMENT_CONTEXT_ID_SUFFIX = ":management";

    private static volatile SpringBootHandler handler;

    // test mode default sleep time 5000ms
    private static final long DEFAULT_SLEEP_TIME = 5000L;

    private final AtomicReference<State> state = new AtomicReference<>(State.NEW);

    private volatile String message;

    private boolean enableTestMode = false;

    private long testModeSleepTime = 0L;

    private volatile String healthCheckContextID = "";

    private volatile String reportCustomMetricsContextID = "";

    private static final class FunctionInvokerHolder {
        static final MicroserviceAdapter INSTANCE = new MicroserviceAdapter();
    }

    public static MicroserviceAdapter getInstance() {
        return FunctionInvokerHolder.INSTANCE;
    }

    /**
     * Microservice initializer
     *
     * @param context FunctionContext
     * @param isSync  true when initialization is synchronous
     */
    public void initializer(FunctionContext<?> context, boolean isSync) {
        YuanRongHelper.saveContext(context);
        if (isSync) {
            initialize(context);
            YuanRongHelper.removeContext();
            if (state.get() != State.READY) {
                throw new FunctionRuntimeException(this.message);
            }
        } else {
            new Thread(() -> {
                initialize(context);
                YuanRongHelper.removeContext();
            }).start();
        }
    }

    /**
     * Microservice health check. If requestpath is given, invoke it
     *
     * @return HealthCheck result
     */
    public boolean healthCheck() {
        if (state.get() != State.READY) {
            return false;
        }
        String requestPath = System.getProperty(Constants.HEARTBEAT_PATH);
        if (StringUtils.isEmpty(requestPath)) {
            return true;
        }
        if (StringUtils.isEmpty(healthCheckContextID)) {
            healthCheckContextID = getApplicationContextID(ENV_HEALTH_CHECK_APPLICATION_CONTEXT_ID);
        }
        LOGGER.info("Health check APPLICATION_CONTEXT_ID: {}", SecurityUtils.replaceCrlf(healthCheckContextID));
        Map<String, String> headers = new HashMap<>();
        headers.put(Constants.REQUEST_PATH, requestPath);
        if (StringUtils.isNotEmpty(healthCheckContextID)) {
            headers.put(Constants.X_YR_APPLICATION_CONTEXT_ID, healthCheckContextID);
        }
        YrHttpRequest httpRequest = new YrHttpRequestBuilder(requestPath, GET_HTTP_METHOD,
            YuanRongHelper.getContext()).headers(headers).build();
        YrHttpResponse invoke = MicroserviceAdapter.getInstance().invoke(httpRequest, YuanRongHelper.getContext());
        boolean result = invoke.getStatusCode() == HttpServletResponse.SC_OK;
        if (!result) {
            LOGGER.warn("health check not ok, statusCode:{}, detail: {}", invoke.getStatusCode(),
                    SecurityUtils.replaceCrlf(invoke.getRespBody()));
        }
        return result;
    }

    /**
     * Report custom metrics result
     *
     * @return custom metrics result
     */
    public String reportCustomMetrics() {
        if (state.get() != State.READY) {
            LOGGER.warn("report custom metrics failed: state is not ready");
            return "";
        }
        String requestPath = System.getProperty(Constants.CUSTOM_METRICS_REPORT_PATH);
        if (StringUtils.isEmpty(requestPath)) {
            LOGGER.warn("report custom metrics failed: requestPath is empty");
            return "";
        }

        Map<String, String> headers = new HashMap<>();
        headers.put(Constants.REQUEST_PATH, requestPath);

        if (StringUtils.isEmpty(reportCustomMetricsContextID)) {
            reportCustomMetricsContextID = getApplicationContextID(ENV_REPORT_CUSTOM_METRICS__APPLICATION_CONTEXT_ID);
        }
        LOGGER.info("Report custom metrics APPLICATION_CONTEXT_ID: {}",
                SecurityUtils.replaceCrlf(reportCustomMetricsContextID));
        if (StringUtils.isNotEmpty(reportCustomMetricsContextID)) {
            headers.put(Constants.X_YR_APPLICATION_CONTEXT_ID, reportCustomMetricsContextID);
        }

        YrHttpRequest httpRequest = new YrHttpRequestBuilder(requestPath, GET_HTTP_METHOD,
                YuanRongHelper.getContext()).headers(headers).build();
        YrHttpResponse invoke = MicroserviceAdapter.getInstance().invoke(httpRequest, YuanRongHelper.getContext());
        if (invoke.getStatusCode() != HttpServletResponse.SC_OK || StringUtils.isEmpty(invoke.getRespBody())) {
            LOGGER.warn("report custom metrics failed, statusCode:{}, detail: {} ", invoke.getStatusCode(),
                    SecurityUtils.replaceCrlf(invoke.getRespBody()));
            return "";
        }
        return invoke.getRespBody();
    }

    /**
     * Microservice startup health check. If requestpath is given, invoke it
     *
     * @return StartupHealthCheck result
     */
    public boolean startupHealthCheck() {
        if (state.get() != State.READY) {
            return false;
        }
        String requestPath = System.getProperty(Constants.STARTUP_HEARTBEAT_PATH);
        if (StringUtils.isEmpty(requestPath)) {
            return true;
        }
        if (StringUtils.isEmpty(healthCheckContextID)) {
            healthCheckContextID = getApplicationContextID(ENV_HEALTH_CHECK_APPLICATION_CONTEXT_ID);
        }
        LOGGER.info("Startup health check APPLICATION_CONTEXT_ID: {}", SecurityUtils.replaceCrlf(healthCheckContextID));
        Map<String, String> headers = new HashMap<>();
        if (StringUtils.isNotEmpty(healthCheckContextID)) {
            headers.put(Constants.X_YR_APPLICATION_CONTEXT_ID, healthCheckContextID);
        }
        headers.put(Constants.REQUEST_PATH, requestPath);
        YrHttpRequest httpRequest = new YrHttpRequestBuilder(requestPath, GET_HTTP_METHOD,
            YuanRongHelper.getContext()).headers(headers).build();
        YrHttpResponse invoke = MicroserviceAdapter.getInstance().invoke(httpRequest, YuanRongHelper.getContext());
        LOGGER.info("startup health check statusCode:{}, detail: {}", invoke.getStatusCode(),
                SecurityUtils.replaceCrlf(invoke.getRespBody()));
        return invoke.getStatusCode() == HttpServletResponse.SC_OK;
    }

    private String getApplicationContextID(String applicationContextIDName) {
        String applicationContextId = System.getProperty(applicationContextIDName);
        if (!StringUtils.isEmpty(applicationContextId)) {
            return applicationContextId;
        }
        LOGGER.info("ENV_APPLICATION_CONTEXT_ID is empty, use ApplicationContext");
        Map<String, YrWebContext> idMap = SpringBootHandler.getInstance().getYrContextHolder().getYrWebContextMap();
        if (idMap == null) {
            LOGGER.warn("YrWebContextMap is empty");
            return "";
        }
        for (String keyOrigin : idMap.keySet()) {
            if (!StringUtils.isEmpty(keyOrigin)) {
                String trimmedKey = keyOrigin.trim();
                if (trimmedKey.endsWith(MANAGEMENT_CONTEXT_ID_SUFFIX)) {
                    LOGGER.info("find context id ends with {}, use it as health check or report custaom"
                            + "metrics contextID, id: {}", MANAGEMENT_CONTEXT_ID_SUFFIX, keyOrigin);
                    return keyOrigin;
                }
            }
        }
        return "";
    }

    /**
     * Initialize microservices internally. If the configuration initialization entry
     * is provided for the user, use: {@link MicroserviceAdapter#initializer(FunctionContext, boolean)}，
     *
     * @param context FunctionContext
     */
    void initialize(FunctionContext<?> context) {
        String startClassName;
        if (context != null) {
            startClassName = context.getUserData(Constants.SPRING_START_CLASS_KEY);
            if (StringUtils.isBlank(startClassName)) {
                startClassName = System.getProperty(Constants.MAIN_CLASS);
            }
        } else {
            startClassName = System.getProperty(Constants.SPRING_START_CLASS_KEY);
            if (StringUtils.isBlank(startClassName)) {
                startClassName = System.getProperty(Constants.MAIN_CLASS);
            }
        }
        LOGGER.info("Starting application initialization, spring_start_class: {}.",
                SecurityUtils.replaceCrlf(startClassName));
        try {
            if (state.compareAndSet(State.NEW, State.INITIALIZING)) {
                long start = System.currentTimeMillis();
                setRuntimeUserProperties();
                setSpringBootProperties();
                testModeConfig();
                Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
                Log4jUtils.loadConfigForMicroservice();
                initHandlerIfNeeded(startClassName, context);
                long end = System.currentTimeMillis();
                state.set(State.READY);
                LOGGER.info("Application is ready, initialization total cost {} ms", Math.subtractExact(end, start));
            } else {
                LOGGER.info("Application skip initialization, current state is: {}",
                        SecurityUtils.replaceCrlf(state.get().toString()));
            }
        } catch (Exception e) {
            this.state.set(State.FAILED);
            this.message = SecurityUtils.replaceCrlf(e.getMessage());
            LOGGER.error("Application initialization catch an exception: " + SecurityUtils.replaceCrlf(e.getMessage()),
                    e);
            if (this.enableTestMode) {
                try {
                    Thread.sleep(this.testModeSleepTime);
                } catch (InterruptedException ex) {
                    LOGGER.warn("Thread sleep exception: ", ex);
                }
            }
        }
    }

    /**
     * Synchronizing environment variables configured by users to system property
     */
    private void setRuntimeUserProperties() {
        JsonObject userData = new Gson().fromJson(System.getenv("RUNTIME_USERDATA"), JsonObject.class);
        if (userData != null) {
            for (String key : userData.keySet()) {
                System.setProperty(key, userData.get(key).getAsString());
            }
        }
    }

    private void setSpringBootProperties() {
        if (StringUtils.isBlank(System.getProperty(SPRING_MVC_SERVLET_LOAD_ON_STARTUP))) {
            System.setProperty(SPRING_MVC_SERVLET_LOAD_ON_STARTUP, "1");
        }
    }


    private static void initHandlerIfNeeded(String startClassName, FunctionContext<?> context)
            throws ClassNotFoundException {
        if (handler == null) {
            synchronized (MicroserviceAdapter.class) {
                if (handler == null) {
                    SpringBootHandler springHandler = new SpringBootHandler(Class.forName(startClassName));
                    handler = springHandler;
                    springHandler.initialize(context);
                }
            }
        }
    }

    /**
     * Invoke microservice
     *
     * @param httpRequest YrHttpRequest
     * @param context     FunctionContext
     * @return YrHttpResponse
     */
    public YrHttpResponse invoke(YrHttpRequest httpRequest, FunctionContext<?> context) {
        return doInvoke(context, (state) -> {
            YrHttpResponse response;
            switch (state) {
                case INITIALIZING: // when initializing, stop subsequent executions until initialization is complete
                    response = buildResponse(HttpStatus.NOT_ACCEPTABLE, Constants.INITIALIZING_MSG);
                    LOGGER.warn("Application is being started, user requests cannot be processed temporarily");
                    break;
                case READY: // when ready, do invoke.
                    try {
                        response = handler.handleRequest(httpRequest, context);
                    } catch (Exception e) {
                        LOGGER.error("invoke function error: " + SecurityUtils.replaceCrlf(e.getMessage()), e);
                        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                                String.format(Locale.ROOT, INVOKE_ERROR_MSG_FORMAT, e.getMessage()));
                    }
                    break;
                case FAILED:
                    LOGGER.error("Failed to start the application, for details, see the first request log");
                    // fall through：otherwise, it's internal server error
                default:
                    response = buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, this.message);
                    break;
            }
            return response;
        });
    }

    /**
     * Invoke mqs.
     *
     * @param msg     {@link Message}.
     * @param context {@link FunctionContext}.
     * @return {@link String}, content is {@link ConsumeStatus}.
     */
    public String handleMsg(Message msg, FunctionContext<?> context) {
        return doInvoke(context, (state) -> {
            if (state != State.READY) {
                throw new FunctionRuntimeException(
                        String.format(Locale.ROOT, "Application state is %s, cannot handle message.", state.name()));
            }
            return SpringBootHandler.getInstance().handleMsg(msg).name();
        });
    }

    /**
     * Invoke microservice
     *
     * @param context      {@link FunctionContext}.
     * @param invokeMethod {@link Function}.
     * @param <R>          {@link R}
     * @return {@link R}, content is invokeMethod resposne
     */
    protected <R> R doInvoke(FunctionContext<?> context, Function<State, R> invokeMethod) {
        long beginTimeMills = System.currentTimeMillis();
        YuanRongHelper.saveContext(context);

        // if not initialize, do initialize first. Then continue with the next steps
        if (state.get() == State.NEW) {
            this.initialize(context);
        }

        R response = invokeMethod.apply(state.get());
        YuanRongHelper.removeContext();
        String traceID = "";
        if (context != null) {
            traceID = context.getTraceID();
        }
        LOGGER.info("[{}] Finish handle request, duration: {} ms",
            SecurityUtils.removeCrlf(traceID), System.currentTimeMillis() - beginTimeMills);
        return response;
    }

    private YrHttpResponse buildResponse(HttpStatus status, String body) {
        YrHttpResponse response = new YrHttpResponse();
        response.setStatusCode(status.value());
        response.setHeaders(new HashMap<>());
        response.getHeaders().put(HttpHeaderConstant.CONTENT_TYPE, MediaType.APPLICATION_JSON);
        response.setRespBody(body);
        return response;
    }

    /**
     * Handle hook for snapshots cold start.
     *
     * @param isRestore True when is restore, otherwise is checkpoint
     */
    public void handleSnapshotHook(boolean isRestore) {
        SpringBootHandler.getInstance().handleSnapshotHook(isRestore);
    }

    /**
     * test mode config
     */
    private void testModeConfig() {
        String testMode = System.getProperty(Constants.TEST_MODE_ENABLE);
        if ("true".equalsIgnoreCase(testMode)) {
            this.enableTestMode = true;
        }
        String sleepTime = System.getProperty(Constants.TEST_MODE_SLEEP_TIME);
        if (!StringUtils.isBlank(sleepTime)) {
            try {
                this.testModeSleepTime = Long.parseLong(sleepTime) * 1000L;
            } catch (NumberFormatException e) {
                LOGGER.warn("Test mode sleep time parameter convert exception, parameter: {}",
                    SecurityUtils.replaceCrlf(sleepTime));
                this.testModeSleepTime = DEFAULT_SLEEP_TIME;
            }
        } else {
            this.testModeSleepTime = DEFAULT_SLEEP_TIME;
        }

        LOGGER.info("Test mode config parameter, testMode: {}, testSleepTime: {}ms",
                this.enableTestMode, this.testModeSleepTime);
    }
}
