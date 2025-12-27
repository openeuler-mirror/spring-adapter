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

package com.yuanrong.m2s.springboot2;

import com.yuanrong.m2s.core.State;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

/**
 * MicroserviceAdapterTestUtil
 *
 * @since 2023/4/13
 */
public class MicroserviceAdapterTestUtil {
    /**
     * Reset init state
     *
     * @throws NoSuchFieldException NoSuchFieldException
     * @throws IllegalAccessException IllegalAccessException
     */
    public static void reset() throws NoSuchFieldException, IllegalAccessException {
        // reset state
        Field field = MicroserviceAdapter.class.getDeclaredField("state");
        boolean accessible = field.isAccessible();
        field.setAccessible(true);
        AtomicReference<State> state
            = (AtomicReference<State>) field.get(MicroserviceAdapter.getInstance());
        state.set(State.NEW);
        field.setAccessible(accessible);

        // reset handler
        Whitebox.setInternalState(MicroserviceAdapter.class, "handler", (Object) null);
    }


    public static State getState() throws Exception {
        Field field = MicroserviceAdapter.class.getDeclaredField("state");
        boolean accessible = field.isAccessible();
        field.setAccessible(true);
        AtomicReference<State> state = (AtomicReference<State>) field.get(
                MicroserviceAdapter.getInstance());
         State stateVal = state.get();
        field.setAccessible(accessible);
        return stateVal;
    }
}
