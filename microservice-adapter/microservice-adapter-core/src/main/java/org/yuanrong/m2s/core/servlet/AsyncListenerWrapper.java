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

package org.yuanrong.m2s.core.servlet;

import lombok.Getter;
import lombok.Setter;

import java.io.IOException;

import javax.servlet.AsyncContext;
import javax.servlet.AsyncEvent;
import javax.servlet.AsyncListener;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

/**
 * Wrapper of AsyncListener
 *
 * @since 2025-03-29
 */
public class AsyncListenerWrapper {
    @Setter
    @Getter
    private AsyncListener listener;

    @Setter
    private ServletRequest servletRequest;

    @Setter
    private ServletResponse servletResponse;

    /**
     * Creates an AsyncEvent based on the provided exception and context.
     *
     * @param asyncContext YrAsyncContext
     * @param throwable The exception (Throwable), can be null.
     * If non-null, the AsyncEvent will include this exception.
     * @return An AsyncEvent instance
     */
    private AsyncEvent createAsyncEvent(AsyncContext asyncContext, Throwable throwable) {
        if (servletRequest == null || servletResponse == null) {
            return new AsyncEvent(asyncContext);
        }
        return throwable == null
            ? new AsyncEvent(asyncContext, servletRequest, servletResponse)
            : new AsyncEvent(asyncContext, servletRequest, servletResponse, throwable);
    }

    /**
     * Creates an AsyncEvent based on the context.
     *
     * @param asyncContext YrAsyncContext
     * @return An AsyncEvent instance
     */
    private AsyncEvent createAsyncEvent(AsyncContext asyncContext) {
        return createAsyncEvent(asyncContext, null);
    }

    /**
     * onStartAsync
     *
     * @param asyncContext YrAsyncContext
     * @throws IOException if an I/O related error has occurred during the processing of the given AsyncEvent
     * @see javax.servlet.AsyncListener#onStartAsync(javax.servlet.AsyncEvent)
     */
    public void onStartAsync(AsyncContext asyncContext) throws IOException {
        listener.onStartAsync(createAsyncEvent(asyncContext));
    }

    /**
     * onComplete
     *
     * @param asyncContext YrAsyncContext
     * @throws IOException if an I/O related error has occurred during the processing of the given AsyncEvent
     * @see javax.servlet.AsyncListener#onComplete(javax.servlet.AsyncEvent)
     */
    public void onComplete(AsyncContext asyncContext) throws IOException {
        listener.onComplete(createAsyncEvent(asyncContext));
    }

    /**
     * onError
     *
     * @param asyncContext YrAsyncContext
     * @param throwable any throwable
     * @throws IOException if an I/O related error has occurred during the processing of the given AsyncEvent
     * @see javax.servlet.AsyncListener#onError(javax.servlet.AsyncEvent)
     */
    public void onError(AsyncContext asyncContext, Throwable throwable) throws IOException {
        listener.onError(createAsyncEvent(asyncContext, throwable));
    }
}
