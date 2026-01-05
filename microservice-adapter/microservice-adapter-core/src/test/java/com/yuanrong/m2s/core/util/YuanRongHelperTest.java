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

import static org.assertj.core.api.Assertions.assertThat;

import com.yuanrong.m2s.core.servlet.TestContext;
import com.yuanrong.m2s.model.ServerlessContext;
import com.yuanrong.m2s.runtime.api.FunctionContext;

import org.junit.After;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Description:
 *
 * @since 2022-08-09
 */
public class YuanRongHelperTest {
    @After
    public void after() {
        YuanRongHelper.removeContext();
    }

    @Test
    public void testGetCurrentThreadContext() {
        assertThat(YuanRongHelper.getContext()).isNull();
        FunctionContext<?> context = new TestContext();
        YuanRongHelper.saveContext(context);

        assertThat(YuanRongHelper.getContext()).isEqualTo(context);
        assertThat(YuanRongHelper.getOrCreateContext()).isEqualTo(context);
    }

    @Test
    public void testGetParentThreadContext() throws InterruptedException {
        FunctionContext<?> context = new TestContext();

        final AtomicReference<FunctionContext<?>> c1 = new AtomicReference<>();
        Thread t1 = new Thread(() -> c1.set(YuanRongHelper.getContext()));
        t1.start();
        t1.join();
        assertThat(c1.get()).isNull();

        YuanRongHelper.saveContext(context);

        final AtomicReference<FunctionContext<?>> c2 = new AtomicReference<>();
        Thread t2 = new Thread(() -> c2.set(YuanRongHelper.getContext()));
        t2.start();
        t2.join();
        assertThat(c2.get()).isEqualTo(context);
    }

    @Test
    public void testCreateCurrentThreadContext() {
        assertThat(YuanRongHelper.getContext()).isNull();
        FunctionContext<?> context = YuanRongHelper.getOrCreateContext();
        assertThat(context).isNotNull();

        // getOrCreateContext will not save context in thread local storage
        assertThat(YuanRongHelper.getContext()).isNull();

        FunctionContext<?> context2 = YuanRongHelper.getOrCreateContext();
        assertThat(context2).isNotNull();

        // Create context requestID with UUID
        assertThat(context.getTraceID()).isNotEqualTo(context2.getTraceID());
    }

    @Test
    public void testGetOrCreateContext() {
        FunctionContext<?> context = YuanRongHelper.getOrCreateContext();
        assertThat(context).isNotNull();

        assertThat(context.getOrigin()).isNotNull();
        assertThat(context.getUserData("testkey")).isNull();

        assertThat(context.getTraceID()).isEqualTo(context.getInvokeID());
        assertThat(context.getReqStreamName()).isNull();
        assertThat(context.getRespStreamName()).isNull();
        assertThat(context.getFrontendResponseStreamName()).isNull();
        assertThat(context.getRunningTimeInSeconds()).isEqualTo(0);

        ServerlessContext serverlessFunctionContext = (ServerlessContext) context.getOrigin();
        assertThat(serverlessFunctionContext.getUserData("testkey")).isNull();

        assertThat(serverlessFunctionContext.getTraceID()).isEqualTo(context.getInvokeID());
        assertThat(serverlessFunctionContext.getReqStreamName()).isNull();
        assertThat(serverlessFunctionContext.getRespStreamName()).isNull();
        assertThat(serverlessFunctionContext.getFrontendResponseStreamName()).isNull();
        assertThat(serverlessFunctionContext.getRunningTimeInSeconds()).isEqualTo(0);
    }
}
