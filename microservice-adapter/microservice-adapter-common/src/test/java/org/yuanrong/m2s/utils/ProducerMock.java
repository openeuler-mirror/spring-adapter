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

package org.yuanrong.m2s.utils;

import org.yuanrong.datasystem.DataSystemException;
import org.yuanrong.datasystem.stream.Producer;

import java.nio.ByteBuffer;

public class ProducerMock implements Producer {
    public int invokeCount = 0;
    ProducerMock ProducerMock () {
        return new ProducerMock();
    }

    public int getInvokeCount() {
        return invokeCount;
    }

    @Override
    public void close() {

    }

    @Override
    public void send(ByteBuffer byteBuffer) {
        invokeCount++;
        throw new DataSystemException(6, "error");
    }

    @Override
    public void send(ByteBuffer byteBuffer, int i) {
        invokeCount++;
        throw new DataSystemException(6, "error");
    }
}
