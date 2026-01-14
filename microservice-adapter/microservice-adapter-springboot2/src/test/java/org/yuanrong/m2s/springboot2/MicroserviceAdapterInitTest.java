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

import static org.assertj.core.api.Assertions.assertThat;

import org.yuanrong.m2s.core.State;
import org.yuanrong.m2s.core.util.Constants;
import org.yuanrong.m2s.testapp.cxf.CxfApplication;

import org.junit.After;
import org.junit.Test;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

/**
 * MicroserviceAdapter test for init
 *
 * @since 2022/8/4
 */
public class MicroserviceAdapterInitTest {
    @Test
    public void testInitWithDefaultCxfFlag() throws Exception {
        System.setProperty(Constants.SPRING_START_CLASS_KEY, CxfApplication.class.getName());

        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        microserviceAdapter.initialize(null);

        assertThat(MicroserviceAdapterTestUtil.getState()).isEqualTo(State.READY);
    }

    @Test
    public void testInitWithNotFoundClass() throws Exception {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        microserviceAdapter.initialize(null);

        assertThat(MicroserviceAdapterTestUtil.getState()).isEqualTo(State.FAILED);
    }

    @After
    public void reset() throws NoSuchFieldException, IllegalAccessException {
        // reset state
        Field field = MicroserviceAdapter.class.getDeclaredField("state");
        boolean accessible = field.isAccessible();
        field.setAccessible(true);
        AtomicReference<State> state = (AtomicReference<State>) field.get(
            MicroserviceAdapter.getInstance());
        state.set(State.NEW);
        field.setAccessible(accessible);

        // reset handler
        Whitebox.setInternalState(MicroserviceAdapter.class, "handler", (Object) null);

        // reset property
        System.setProperty(Constants.SPRING_START_CLASS_KEY, "");
    }
}
