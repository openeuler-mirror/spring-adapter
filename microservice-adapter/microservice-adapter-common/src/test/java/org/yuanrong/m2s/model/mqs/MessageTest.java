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

package org.yuanrong.m2s.model.mqs;

import org.yuanrong.m2s.runtime.api.runtime.APIGTriggerEvent;
import org.yuanrong.m2s.utils.ConvertUtil;

import org.junit.Assert;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * {@link Message} test.
 *
 * @since 2023/5/18
 */
public class MessageTest {
    /**
     * {@link Message#build(APIGTriggerEvent)} test.
     *
     * @throws Exception {@link Exception}.
     */
    @Test
    public void should_parse_and_build_correct_message() throws Exception {
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(
            MessageTest.class.getClassLoader().getResourceAsStream("mqs/mqs_request_test1.txt"))))) {
            String requestStr = bufferedReader.lines().collect(Collectors.joining());
            APIGTriggerEvent event = ConvertUtil.GSON.fromJson(requestStr, APIGTriggerEvent.class);
            Message message = Message.build(event);
            Assert.assertEquals("x-real-ip", message.getTags());
            Assert.assertEquals("1080454591617155072", message.getBusinessId());
            Assert.assertEquals("4ddbeb7be3474278a08fad0186adc504", message.getMessageId());
            Assert.assertEquals("", message.getMessageGroupId());
            Assert.assertEquals(0, message.getFlag());
            Assert.assertEquals(1683717469266L, message.getBornTimestamp());
            Assert.assertEquals(0, message.getReconsumeTimes());
            Assert.assertEquals("app_id", message.getProperties().get("app_id"));
            Assert.assertEquals("1683717469257", message.getProperties().get("msg_born_time"));
            Assert.assertNotNull(message.getBody());
            Assert.assertEquals(1683717469267L, message.getStoreTimestamp());
            Assert.assertEquals("", message.getDestinationDc());
            Assert.assertEquals("", message.getDestinationZone());
            Assert.assertEquals(0, message.getDelayTimeLevel());
            Assert.assertEquals("", message.getReceiptHandle());
            Assert.assertEquals("", message.getBatchMessageId());
        }
    }
}