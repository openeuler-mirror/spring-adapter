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

package com.yuanrong.m2s.springboot2.handler;

import com.yuanrong.m2s.api.SnapshotResourceRefresher;
import com.yuanrong.m2s.core.handler.HandlersChain;
import com.yuanrong.m2s.core.servlet.FilterChainManager;
import com.yuanrong.m2s.core.servlet.YrHttpServletRequest;
import com.yuanrong.m2s.core.servlet.YrHttpServletResponse;
import com.yuanrong.m2s.core.servlet.YrServletContext;
import com.yuanrong.m2s.core.servlet.YrServletInputStream;
import com.yuanrong.m2s.core.servlet.YrWebContext;
import com.yuanrong.m2s.core.util.Constants;
import com.yuanrong.m2s.core.util.YrHttpServletConvert;
import com.yuanrong.m2s.exception.FunctionRuntimeException;
import com.yuanrong.m2s.model.YrHttpRequest;
import com.yuanrong.m2s.model.YrHttpResponse;
import com.yuanrong.m2s.model.mqs.ConsumeStatus;
import com.yuanrong.m2s.model.mqs.Message;
import com.yuanrong.m2s.runtime.api.FunctionContext;
import com.yuanrong.m2s.springboot2.embedded.NettyWebServerWrapper;
import com.yuanrong.m2s.springboot2.embedded.ServerlessReactiveServletEmbeddedServerFactory;
import com.yuanrong.m2s.springboot2.embedded.ServerlessServletEmbeddedServerFactory;
import com.yuanrong.m2s.springboot2.embedded.YrEmbeddedReactiveWebServer;
import com.yuanrong.m2s.springboot2.handler.mqs.MqsHandler;
import com.yuanrong.m2s.springboot2.inputstream.DataSystemInputStream;
import com.yuanrong.m2s.springboot2.servlet.YrContextHolder;
import com.yuanrong.m2s.springboot2.servlet.YrSpringWebContext;
import com.yuanrong.m2s.springboot2.spring.ServerlessSpringApplicationBuilder;
import com.yuanrong.m2s.utils.SecurityUtils;
import com.yuanrong.m2s.utils.StreamUtil;

import org.yuanrong.datasystem.DataSystemException;
import org.yuanrong.datasystem.stream.StreamClient;
import org.yuanrong.datasystem.stream.SubscriptionType;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.web.reactive.context.AnnotationConfigReactiveWebServerApplicationContext;
import org.springframework.boot.web.server.WebServer;
import org.springframework.boot.web.servlet.context.AnnotationConfigServletWebServerApplicationContext;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.AbstractApplicationContext;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

/**
 * The SpringBootHandler is used to initialize the Spring container, process requests, and respond to servlet requests.
 *
 * @since 2021/12/21
 */
public class SpringBootHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(SpringBootHandler.class);

    private static SpringBootHandler instance;

    private final YrContextHolder yrContextHolder;

    private final Class<?> springBootInitializer;

    private boolean isApplicationTypeReactive = false;

    /**
     * Init SpringBootHandler.
     *
     * @param springBootInitializer SpringBoot initializer class
     */
    public SpringBootHandler(Class<?> springBootInitializer) {
        this.springBootInitializer = springBootInitializer;
        this.yrContextHolder = new YrContextHolder(new YrWebContext(), new HashMap<>());
        SpringBootHandler.setInstance(this);
    }

    public static SpringBootHandler getInstance() {
        if (instance == null) {
            throw new FunctionRuntimeException("SpringBootHandler fetch failed because it was not initialized");
        }
        return instance;
    }

    private static void setInstance(SpringBootHandler springBootHandler) {
        SpringBootHandler.instance = springBootHandler;
    }

    /**
     * Call mqs handler to handle message.
     *
     * @param msg {@link Message}.
     * @return {@link ConsumeStatus}.
     */
    public ConsumeStatus handleMsg(Message msg) {
        try {
            return new MqsHandler().handle(msg, getYrContextHolder());
        } catch (Exception e) {
            throw new FunctionRuntimeException(e);
        }
    }

    /**
     * Handle YuanRong function stream requests.
     *
     * @param context FunctionContext context
     * @param request YuanRong request
     * @throws DataSystemException DataSystemException
     * @throws FunctionRuntimeException FunctionRuntimeException
     */
    public void handleStream(FunctionContext<?> context, YrHttpServletRequest request)
            throws DataSystemException, FunctionRuntimeException {
        String contentLength = request.getHeader(Constants.CONTENT_LENGTH);
        if (StringUtils.isEmpty(contentLength)) {
            throw new FunctionRuntimeException("request Content-Length header is empty");
        }

        String streamName = context.getReqStreamName();
        String subName = UUID.randomUUID().toString();
        context.getLogger().debug(String.format(Locale.ROOT, "start to create streamClient, streamID is %s",
                streamName));
        StreamClient streamClient = StreamUtil.getStreamClient();
        context.getLogger().debug(String.format(Locale.ROOT, "end to create streamClient, streamID is %s",
                streamName));

        context.getLogger().debug(String.format(Locale.ROOT, "start to subscribe stream, streamID is %s",
                streamName));
        org.yuanrong.datasystem.stream.Consumer consumer = streamClient.subscribe(streamName, subName,
                SubscriptionType.STREAM);
        context.getLogger().debug(String.format(Locale.ROOT, "end to subscribe stream, streamID is %s",
                streamName));

        DataSystemInputStream dataSystemInputStream = new DataSystemInputStream(consumer,
                Integer.parseInt(contentLength), streamName, context);
        setRequestInputStream(request, dataSystemInputStream);
    }

    /**
     * Handle YuanRong function requests.
     *
     * @param request YuanRong request
     * @param dataSystemInputStream dataSystemInputStream
     */
    public void setRequestInputStream(YrHttpServletRequest request, DataSystemInputStream dataSystemInputStream) {
        request.setInputStream(new YrServletInputStream(dataSystemInputStream));
    }

    /**
     * Handle YuanRong function requests.
     *
     * @param request YuanRong request
     * @param context FunctionContext context
     * @return YuanRong Response
     * @throws FunctionRuntimeException FunctionRuntimeException
     */
    public YrHttpResponse handleRequest(YrHttpRequest request, FunctionContext<?> context) {
        YrHttpServletRequest yrHttpServletRequest = null;
        YrHttpServletResponse yrHttpServletResponse = null;
        CountDownLatch latch = new CountDownLatch(1);
        try {
            yrHttpServletRequest = YrHttpServletConvert.convertHTTPRequestToServletRequest(request);
            if (context != null && StringUtils.isNotEmpty(context.getReqStreamName())) {
                handleStreamWhenRequest(context, yrHttpServletRequest);
            }
            YrWebContext yrWebContext = getExecutionContext(yrHttpServletRequest, yrContextHolder);
            yrHttpServletRequest.setServletContext(yrWebContext.getServletContext());

            yrHttpServletResponse = new YrHttpServletResponse(yrHttpServletRequest, latch, context);

            String appCxtId = yrHttpServletRequest.getHeader(Constants.X_YR_APPLICATION_CONTEXT_ID);
            LOGGER.info("[{}] Start to handle request, path is {}, application context id is [{}].",
                    SecurityUtils.replaceCrlf(context != null ? context.getTraceID() : ""),
                    SecurityUtils.replaceCrlf(request.getPath()), SecurityUtils.replaceCrlf(appCxtId));
            this.yrContextHolder.getHandlersChain().handle(yrHttpServletRequest, yrHttpServletResponse, yrWebContext);
            latch.await();
            return YrHttpServletConvert.convertServletResponseToHttpResponse(yrHttpServletResponse);
        } catch (Exception e) {
            LOGGER.error("Exception occurs: ", e);
            if (e instanceof DataSystemException) {
                throw new FunctionRuntimeException("failed to process stream request", e);
            } else {
                throw new FunctionRuntimeException(e.getMessage(), e);
            }
        } finally {
            recycle(yrHttpServletRequest, yrHttpServletResponse);
            latch.countDown();
        }
    }

    /**
     * Handle stream request
     *
     * @param context function context
     * @param request request
     * @throws DataSystemException dataSystemException
     * @throws FunctionRuntimeException functionRuntimeException
     */
    private void handleStreamWhenRequest(FunctionContext<?> context, YrHttpServletRequest request)
            throws DataSystemException, FunctionRuntimeException {
        handleStream(context, request);
    }

    private YrWebContext getExecutionContext(YrHttpServletRequest request, YrContextHolder yrContextHolder) {
        String appCxtId = request.getHeader(Constants.X_YR_APPLICATION_CONTEXT_ID);
        return yrContextHolder.getYrWebContextMap().getOrDefault(appCxtId, yrContextHolder.getRootYrWebContext());
    }

    private static void recycle(YrHttpServletRequest containerRequest, YrHttpServletResponse containerResponse) {
        if (containerRequest != null) {
            containerRequest.recycle();
        }
        if (containerResponse != null) {
            containerResponse.recycle();
        }
    }

    /**
     * Initialize web container.
     *
     * @param context FunctionContext
     */
    public void initialize(FunctionContext<?> context) {
        executeApplicationMethod(context, Constants.BEFORE_METHOD);
        long startInitialTime = System.currentTimeMillis();
        WebApplicationType type = WebApplicationType.SERVLET;
        String applicationType = getUserEnvironment(context, Constants.SPRING_APPLICATION_TYPE);
        if (StringUtils.equalsIgnoreCase("REACTIVE", applicationType)) {
            isApplicationTypeReactive = true;
            type = WebApplicationType.REACTIVE;
        }

        ConfigurableApplicationContext configurableApplicationContext = new ServerlessSpringApplicationBuilder(
            getEmbeddedContainerClasses()).web(type).run();

        AbstractApplicationContext applicationContext = getApplicationContext(configurableApplicationContext);

        LOGGER.info("Current applicationContext: [type: {}, id: {}, name: {}, parent: {}]",
            SecurityUtils.replaceCrlf(applicationType),
            SecurityUtils.replaceCrlf(applicationContext.getId()),
            SecurityUtils.replaceCrlf(applicationContext.getDisplayName()), applicationContext.getParent() == null
                ? "null"
                : SecurityUtils.replaceCrlf(applicationContext.getParent().toString()));

        setRootContext(applicationContext);

        long springStartTime = System.currentTimeMillis();
        LOGGER.info("Spring start cost {} ms", Math.subtractExact(springStartTime, startInitialTime));

        this.yrContextHolder.initServlets();
        long servletInitializeTime = System.currentTimeMillis();
        LOGGER.info("Servlet initialize start cost {} ms", Math.subtractExact(servletInitializeTime, springStartTime));
        executeApplicationMethod(context, Constants.AFTER_METHOD);
    }

    private static AbstractApplicationContext getApplicationContext(
        ConfigurableApplicationContext configurableApplicationContext) {
        AbstractApplicationContext applicationContext;
        if (configurableApplicationContext instanceof AnnotationConfigServletWebServerApplicationContext) {
            // Build with servlet web type,
            // so the application context is 'AnnotationConfigServletWebServerApplicationContext'.
            applicationContext = (AnnotationConfigServletWebServerApplicationContext) configurableApplicationContext;
        } else if (configurableApplicationContext instanceof AnnotationConfigReactiveWebServerApplicationContext) {
            // Build with REACTIVE web type
            // so the application context is 'AnnotationConfigReactiveWebServerApplicationContext'.
            applicationContext = (AnnotationConfigReactiveWebServerApplicationContext) configurableApplicationContext;
        } else {
            throw new FunctionRuntimeException("Create application context error, "
                + "we need context type AnnotationConfigServletWebServerApplicationContext "
                + "or AnnotationConfigReactiveWebServerApplicationContext, "
                + "but application context type:"
                + configurableApplicationContext.getClass().getName());
        }
        return applicationContext;
    }

    private void setRootContext(AbstractApplicationContext rootContext) {
        YrServletContext servletContext = null;
        if (rootContext instanceof AnnotationConfigServletWebServerApplicationContext) {
            AnnotationConfigServletWebServerApplicationContext applicationContext =
                (AnnotationConfigServletWebServerApplicationContext) rootContext;
            servletContext = (YrServletContext) applicationContext.getServletContext();
            this.yrContextHolder.setApplicationContext(applicationContext);
        } else if (rootContext instanceof AnnotationConfigReactiveWebServerApplicationContext) {
            AnnotationConfigReactiveWebServerApplicationContext applicationContext =
                (AnnotationConfigReactiveWebServerApplicationContext) rootContext;
            WebServer webserver = applicationContext.getWebServer();
            if (ServerlessReactiveServletEmbeddedServerFactory.isEnableWebsocket()
                && webserver instanceof NettyWebServerWrapper) {
                servletContext = ((NettyWebServerWrapper) webserver).getServletContext();
            } else if (webserver instanceof YrEmbeddedReactiveWebServer) {
                servletContext = ((YrEmbeddedReactiveWebServer) webserver).getServletContext();
            } else {
                String errorMsg = String.format("failed to set rootContext, illegal type of webserver: %s, "
                        + "isEnableWebsocket %b", webserver.getClass().getName(),
                    ServerlessReactiveServletEmbeddedServerFactory.isEnableWebsocket());
                throw new FunctionRuntimeException(errorMsg);
            }
            this.yrContextHolder.setApplicationContext(applicationContext);
        } else {
            throw new FunctionRuntimeException("failed to set rootContext,"
                + "we need context type AnnotationConfigServletWebServerApplicationContext "
                + "or AnnotationConfigReactiveWebServerApplicationContext, "
                + "but application context type:"
                + rootContext.getClass().getName());
        }
        YrWebContext rootYrWebContext = new YrSpringWebContext(rootContext.getEnvironment()).setServletContext(
            servletContext).setFilterChainManager(new FilterChainManager(servletContext));

        rootYrWebContext.setContextPath(this.getYrContextHolder().getContextPath());
        this.yrContextHolder.setRootYrWebContext(rootYrWebContext);
        this.yrContextHolder.getYrWebContextMap().put(rootContext.getId(), rootYrWebContext);
        this.yrContextHolder.setHandlersChain(new HandlersChain());
    }

    private void executeApplicationMethod(FunctionContext<?> context, String methodKey) {
        String methodName = getUserEnvironment(context, methodKey);
        if (methodName == null) {
            return;
        }
        String name = methodName.trim();
        if (!name.isEmpty()) {
            // additional methods that need to be executed in the initialization phase
            try {
                Method exeMethod = springBootInitializer.getMethod(name, (Class<?>[]) null);
                exeMethod.invoke(null);
            } catch (NoSuchMethodException | SecurityException | IllegalAccessException
                | InvocationTargetException exp) {
                LOGGER.error("execute method {}, error: {}", SecurityUtils.replaceCrlf(methodKey),
                    SecurityUtils.replaceCrlf(exp.getMessage()));
            }
        }
    }

    private Class<?>[] getEmbeddedContainerClasses() {
        Class<?>[] classes = new Class[2];
        if (isApplicationTypeReactive) {
            classes[0] = ServerlessReactiveServletEmbeddedServerFactory.class;
        } else {
            classes[0] = ServerlessServletEmbeddedServerFactory.class;
        }
        classes[1] = springBootInitializer;
        return classes;
    }

    private String getUserEnvironment(FunctionContext<?> context, String key) {
        String value = null;
        if (context != null) {
            value = context.getUserData(key);
        }
        if (value == null || value.isEmpty()) {
            value = System.getProperty(key);
        }
        return value;
    }

    public YrContextHolder getYrContextHolder() {
        return this.yrContextHolder;
    }

    /**
     * Handle hook for snapshots cold start.
     *
     * @param isRestore True when is restore, otherwise is checkpoint
     */
    public void handleSnapshotHook(boolean isRestore) {
        LOGGER.info("Start to handle snapshot hook, isRestore: {}", isRestore);
        ToIntFunction<? super SnapshotResourceRefresher> hookOrder;
        Consumer<? super SnapshotResourceRefresher> hookAction;
        if (isRestore) {
            hookOrder = SnapshotResourceRefresher::getRestartOrder;
            hookAction = SnapshotResourceRefresher::restart;
        } else {
            hookOrder = SnapshotResourceRefresher::getDestroyOrder;
            hookAction = SnapshotResourceRefresher::destroy;
        }
        executeSnapshotHook(hookOrder, hookAction);
        LOGGER.info("End to handle snapshot hook, isRestore: {}", isRestore);
    }

    private void executeSnapshotHook(ToIntFunction<? super SnapshotResourceRefresher> hookOrder,
        Consumer<? super SnapshotResourceRefresher> hookAction) {
        ApplicationContext context = this.yrContextHolder.getApplicationContext();
        context.getBeansOfType(SnapshotResourceRefresher.class)
            .values()
            .stream()
            .sorted(Comparator.comparingInt(hookOrder))
            .forEach(hookAction);
    }
}
