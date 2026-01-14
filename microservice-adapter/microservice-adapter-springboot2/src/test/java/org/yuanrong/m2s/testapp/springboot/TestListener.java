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

package org.yuanrong.m2s.testapp.springboot;

import org.yuanrong.m2s.model.mqs.ConsumeStatus;
import org.yuanrong.m2s.model.mqs.Message;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Test mqs listener.
 *
 * @since 2023/5/18
 */
@Component("TestListener")
public class TestListener {
    /**
     * Consume method.
     *
     * @param message message.
     * @return consume status.
     */
    public ConsumeStatus consume(Message message) {
        if ("CONSUME_SUCCESS".equals(new String(message.getBody(), StandardCharsets.UTF_8))) {
            return ConsumeStatus.CONSUME_SUCCESS;
        }
        return ConsumeStatus.RECONSUME_LATER;
    }
}