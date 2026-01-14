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

import org.yuanrong.m2s.core.util.Constants;
import org.yuanrong.m2s.model.mqs.Message;
import org.yuanrong.m2s.runtime.api.FunctionContext;
import org.yuanrong.m2s.testapp.MicroserviceTestCase;
import org.yuanrong.m2s.testapp.TestContext;
import org.yuanrong.m2s.testapp.springboot.Application;
import org.yuanrong.m2s.testapp.springboot.TestListener;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * MicroserviceAdapter test for MQS Request.
 *
 * @since 2023/5/18
 */
@RunWith(Parameterized.class)
public class MicroserviceAdapter4MqsTest {
    MicroserviceTestCase testCase;

    /**
     * FunctionInvokerTest
     *
     * @param testCase testCase
     */
    public MicroserviceAdapter4MqsTest(MicroserviceTestCase testCase) {
        this.testCase = testCase;
        System.setProperty(Constants.SPRING_START_CLASS_KEY, testCase.getSpringStartClass());
    }

    @Parameterized.Parameters
    public static Collection<MicroserviceTestCase> data() {
        List<MicroserviceTestCase> testCases = new ArrayList<>();
        MicroserviceTestCase testCase1 = new MicroserviceTestCase(Application.class, true);
        testCase1.setRequestBody("test");
        testCase1.setExpectRespBody("RECONSUME_LATER");
        testCases.add(testCase1);

        MicroserviceTestCase testCase2 = new MicroserviceTestCase(Application.class, true);
        testCase2.setRequestBody("CONSUME_SUCCESS");
        testCase2.setExpectRespBody("CONSUME_SUCCESS");
        testCases.add(testCase2);
        return testCases;
    }

    @Before
    public void before() throws Exception {
        MicroserviceAdapterTestUtil.reset();
    }

    @Test
    public void test_invoke_mqs_by_bean_name() {
        System.setProperty(Constants.X_YR_MQS_CONSUMER_BEAN_NAME, TestListener.class.getSimpleName());
        invoke_mqs();
    }

    @Test
    public void test_invoke_mqs_by_class_name() {
        System.setProperty(Constants.X_YR_MQS_CONSUMER_CLASS_NAME, TestListener.class.getName());
        invoke_mqs();
    }

    private void invoke_mqs() {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        microserviceAdapter.initialize(null);
        FunctionContext<?> functionContext = new TestContext();
        Message message = new Message();
        message.setBody(testCase.getRequestBody().getBytes(StandardCharsets.UTF_8));
        String response = microserviceAdapter.handleMsg(message, functionContext);
        Assert.assertEquals(testCase.getExpectRespBody(), response);
    }

    @After
    public void reset() throws NoSuchFieldException, IllegalAccessException {
        MicroserviceAdapterTestUtil.reset();
    }
}