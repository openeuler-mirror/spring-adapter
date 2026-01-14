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

package org.yuanrong.m2s.function;

import org.yuanrong.services.runtime.Context;
import org.yuanrong.m2s.model.YrHttpResponse;
import org.yuanrong.m2s.runtime.api.runtime.yuanrong.CanonicalHttpTriggerEvent;
import org.yuanrong.m2s.springboot2.MicroserviceAdapter;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * {@link Handler} test.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest( {MicroserviceAdapter.class, Handler.class})
public class HandlerTest {
    @Test
    public void testHandler() {
        PowerMockito.mockStatic(MicroserviceAdapter.class);
        MicroserviceAdapter mockAdapter = Mockito.mock(MicroserviceAdapter.class);
        Mockito.when(MicroserviceAdapter.getInstance()).thenReturn(mockAdapter);
        YrHttpResponse yrHttpResponse = new YrHttpResponse();
        PowerMockito.when(mockAdapter.invoke(Mockito.any(), Mockito.any())).thenReturn(yrHttpResponse);

        CanonicalHttpTriggerEvent event = new CanonicalHttpTriggerEvent();
        event.setPath("/test");
        Context context = Mockito.mock(Context.class);
        Assert.assertNotNull(new Handler().handleRestRequest(event, context));
    }
}