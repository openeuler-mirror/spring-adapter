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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import javax.servlet.AsyncContext;
import javax.servlet.AsyncListener;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

/**
 * This is used to support reactive embedded servers
 *
 * @since 2025-03-25
 */
public class YrAsyncContext implements AsyncContext {
    private static final Logger LOGGER = LoggerFactory.getLogger(YrAsyncContext.class);

    private ServletRequest req;

    private YrHttpServletResponse resp;

    private List<AsyncListenerWrapper> listeners = new ArrayList<>();

    // default value, ServletHttpHandlerAdapter.service will set -1
    private long timeout = 3000L;

    private final AtomicInteger state = new AtomicInteger(Status.IDLE.ordinal());

    /**
     * The constructor of YrServletContext
     *
     * @param request YrHttpServletRequest
     * @param response YrHttpServletResponse
     */
    public YrAsyncContext(ServletRequest request, YrHttpServletResponse response) {
        req = request;
        resp = response;
    }

    @Override
    public ServletRequest getRequest() {
        return this.req;
    }

    @Override
    public ServletResponse getResponse() {
        return this.resp;
    }

    @Override
    public boolean hasOriginalRequestAndResponse() {
        return true;
    }

    @Override
    public void dispatch() {
        // serverless只有一个servlet，异步请求首次dispatch不处理，等待FiltersServiceRequestHandler.doHandle再次分发
        // 只允许IDLE->DISPATCHING->DISPATCHED，其他状态转换均非法
        try {
            // 首次dispatch，只允许IDLE->DISPATCHING，只做状态设置，具体操作等待第二次dispatch请求
            if (!isDispatchStarted()) {
                if (!state.compareAndSet(Status.IDLE.ordinal(), Status.DISPATCHING.ordinal())) {
                    throw new IllegalStateException(
                        String.format("AsyncContext already completed or dispatched, state %s", state));
                }
                return;
            }
            // 非首次dispatch，只允许DISPATCHING->DISPATCHED
            if (!state.compareAndSet(Status.DISPATCHING.ordinal(), Status.DISPATCHED.ordinal())) {
                throw new IllegalStateException(
                    String.format("AsyncContext already completed or dispatched, state %s", state));
            }
            notifyListeners(EventType.START_ASYNC, null);
        } catch (Exception ex) {
            LOGGER.error("dispatch error", ex);
            notifyListeners(EventType.ERROR, ex);
        }
    }

    @Override
    public void dispatch(String s) {
        dispatch();
    }

    @Override
    public void dispatch(ServletContext servletContext, String s) {
        dispatch(s);
    }

    @Override
    public void complete() {
        try {
            if (!state.compareAndSet(Status.IDLE.ordinal(), Status.COMPLETED.ordinal())) {
                throw new IllegalStateException(
                    String.format("AsyncContext already completed or dispatched, state %s", state));
            }
            notifyListeners(EventType.COMPLETE, null);
            resp.flushBuffer();
        } catch (IOException ex) {
            LOGGER.error("flushBuffer error", ex);
            notifyListeners(EventType.ERROR, ex);
        } catch (IllegalStateException ex) {
            LOGGER.error("IllegalStateException error", ex);
            notifyListeners(EventType.ERROR, ex);
        }
    }

    @Override
    public void start(Runnable runnable) {
        throw new UnsupportedOperationException("YrAsyncContext not support method start");
    }

    @Override
    public void addListener(AsyncListener asyncListener) {
        AsyncListenerWrapper wrapper = new AsyncListenerWrapper();
        wrapper.setListener(asyncListener);
        listeners.add(wrapper);
    }

    @Override
    public void addListener(AsyncListener asyncListener, ServletRequest servletRequest,
        ServletResponse servletResponse) {
        AsyncListenerWrapper wrapper = new AsyncListenerWrapper();
        wrapper.setServletRequest(servletRequest);
        wrapper.setServletResponse(servletResponse);
        wrapper.setListener(asyncListener);
        listeners.add(wrapper);
    }

    @Override
    public <T extends AsyncListener> T createListener(Class<T> listenerClass) throws ServletException {
        try {
            return listenerClass.newInstance();
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    public void setTimeout(long timeout) {
        this.timeout = timeout;
    }

    @Override
    public long getTimeout() {
        return this.timeout;
    }

    /**
     * Checks if the task has been dispatched. Only for UT
     *
     * @return true if the task has been dispatched; otherwise, false
     */
    public boolean isDispatched() {
        return state.get() == Status.DISPATCHED.ordinal();
    }

    /**
     * Checks if the task has been completed. Only for UT
     *
     * @return true if the task has been completed; otherwise, false
     */
    public boolean isCompleted() {
        return state.get() == Status.COMPLETED.ordinal();
    }

    /**
     * Check whether the request be dispatched for the first time
     *
     * @return true if the request be dispatched the first time; otherwise, false
     */
    public boolean isDispatchStarted() {
        return state.get() == Status.DISPATCHING.ordinal();
    }

    private void notifyListeners(EventType type, Throwable t) {
        listeners.forEach((listenerWrapper) -> {
            LOGGER.debug("notifyListeners, listener {}, eventType {}, throwable {}", listenerWrapper.getListener(),
                type, t);
            try {
                switch (type) {
                    case START_ASYNC:
                        listenerWrapper.onStartAsync(this);
                        break;
                    case COMPLETE:
                        listenerWrapper.onComplete(this);
                        break;
                    case ERROR:
                        listenerWrapper.onError(this, t);
                        break;
                }
            } catch (Exception e) {
                LOGGER.error("notifyListeners error, eventType {}", type, e);
                if (type != EventType.ERROR) {
                    notifyListeners(EventType.ERROR, e);
                }
            }
        });
    }

    private enum EventType {
        START_ASYNC,
        COMPLETE,
        ERROR
    }

    private enum Status {
        IDLE,
        DISPATCHING,
        DISPATCHED,
        COMPLETED,
    }
}
