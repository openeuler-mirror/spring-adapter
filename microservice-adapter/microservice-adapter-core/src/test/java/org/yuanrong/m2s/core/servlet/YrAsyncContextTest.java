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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;

import javax.servlet.AsyncEvent;
import javax.servlet.AsyncListener;
import javax.servlet.ServletException;

/**
 * YrAsyncContext单元测试类
 */
public class YrAsyncContextTest {

    private YrAsyncContext asyncContext;

    @Mock
    private YrHttpServletRequest mockRequest;

    @Mock
    private YrHttpServletResponse mockResponse;

    private AsyncListenerImpl asyncListener = new AsyncListenerImpl();

    @Before
    public void setUp() {
        // 初始化 Mockito 模拟对象
        MockitoAnnotations.initMocks(this);
        // 创建测试对象
        asyncContext = new YrAsyncContext(mockRequest, mockResponse);
        asyncContext.addListener(asyncListener);
    }

    /**
     * 测试构造函数是否正确初始化请求和响应对象
     */
    @Test
    public void testConstructor() {
        assertNotNull(asyncContext.getRequest());
        assertNotNull(asyncContext.getResponse());
        assertEquals(mockRequest, asyncContext.getRequest());
        assertEquals(mockResponse, asyncContext.getResponse());
    }

    @Test
    public void test_hasOriginalRequestAndResponse() {
        assertTrue(asyncContext.hasOriginalRequestAndResponse());
    }

    /**
     * 测试dispatch方法是否正确设置状态并通知监听器
     */
    @Test
    public void testDispatch() {
        // 初始化状态
        assertFalse(asyncContext.isDispatchStarted());
        asyncListener.setCount(0);
        // 调用dispatch方法
        asyncContext.dispatch();

        // 验证状态变化
        assertTrue(asyncContext.isDispatchStarted());

        // 第二次调用dispatch方法，设置dispatched=true
        asyncContext.dispatch();

        assertTrue(asyncContext.isDispatched());
        assertEquals(2, asyncListener.getCount());

        // 第三次调用dispatch方法，预期onError
        asyncContext.dispatch();
        assertEquals(5, asyncListener.getCount());
    }

    /**
     * 测试complete方法是否正确完成任务并通知监听器
     */
    @Test
    public void testComplete() {
        // 初始化状态
        assertFalse(asyncContext.isCompleted());
        asyncListener.setCount(0);

        // 调用complete方法
        asyncContext.complete();

        // 验证状态变化
        assertTrue(asyncContext.isCompleted());
        assertEquals(1, asyncListener.getCount());

        // 重复调用complete方法，预期抛出异常
        asyncContext.complete();
        assertTrue(asyncContext.isCompleted());
        // complete + 1, error +3
        assertEquals(4, asyncListener.getCount());
    }

    /**
     * 测试setTimeout和getTimeout方法是否正确设置和获取超时时间
     */
    @Test
    public void testTimeoutMethods() {
        // 设置超时时间
        long timeout = 5000L;
        asyncContext.setTimeout(timeout);

        // 获取超时时间
        assertEquals(timeout, asyncContext.getTimeout());
    }


    /**
     * 测试start方法未处理Runnable任务
     */
    @Test
    public void testStart() {
        // 创建测试Runnable
        Runnable mockRunnable = mock(Runnable.class);

        // 验证抛出异常
        Assert.assertThrows(UnsupportedOperationException.class, () -> asyncContext.start(mockRunnable));
    }

    /**
     * 测试createListener方法是否正确创建监听器实例
     */
    @Test
    public void testCreateListener() throws ServletException {
        // 创建测试监听器类
        Class<AsyncListenerImpl> listenerClass = AsyncListenerImpl.class;

        // 调用createListener方法
        AsyncListener listener = asyncContext.createListener(listenerClass);

        // 验证监听器实例是否被正确创建
        assertNotNull(listener);
    }

    public static class AsyncListenerImpl implements AsyncListener {
        private int count = 0;

        public AsyncListenerImpl() {
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        @Override
        public void onComplete(AsyncEvent asyncEvent) throws IOException {
            count += 1;
        }

        @Override
        public void onTimeout(AsyncEvent asyncEvent) throws IOException {

        }

        @Override
        public void onError(AsyncEvent asyncEvent) throws IOException {
            count += 3;
        }

        @Override
        public void onStartAsync(AsyncEvent asyncEvent) throws IOException {
            count += 2;
        }
    }
}
