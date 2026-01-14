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

import org.yuanrong.m2s.core.State;

import org.junit.Assert;
import org.junit.Test;

/**
 * {@link YrSessionCookieConfig} test.
 */
public class YrSessionCookieConfigTest {
    @Test
    public void testContextInitialized() {
        YrServletContext yrServletContext = new YrServletContext();
        yrServletContext.state.set(State.READY);
        YrSessionCookieConfig yrSessionCookieConfig = new YrSessionCookieConfig(yrServletContext);

        Assert.assertThrows(IllegalStateException.class, () -> yrSessionCookieConfig.setComment("test."));
        Assert.assertThrows(IllegalStateException.class, () -> yrSessionCookieConfig.setDomain("test."));
        Assert.assertThrows(IllegalStateException.class, () -> yrSessionCookieConfig.setHttpOnly(true));
        Assert.assertThrows(IllegalStateException.class, () -> yrSessionCookieConfig.setMaxAge(22));
        Assert.assertThrows(IllegalStateException.class, () -> yrSessionCookieConfig.setName("name"));
        Assert.assertThrows(IllegalStateException.class, () -> yrSessionCookieConfig.setPath("path"));
        Assert.assertThrows(IllegalStateException.class, () -> yrSessionCookieConfig.setSecure(true));
    }
}