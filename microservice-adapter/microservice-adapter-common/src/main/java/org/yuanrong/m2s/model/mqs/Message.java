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

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Message.
 *
 * @since 2023/5/17
 */
@Getter
@Setter
public class Message implements Serializable {
    private static final long serialVersionUID = -3828762958364822773L;

    /**
     * Message tags.
     */
    private String tags;

    /**
     * Business id.
     */
    private String businessId;

    /**
     * Message id. UUID is recommended.
     */
    private String messageId;

    /**
     * Message group id. Messages in the same group keep sending order.
     */
    private String messageGroupId;

    /**
     * Message flag.
     */
    private int flag;

    /**
     * Message properties.
     */
    private Map<String, String> properties;

    /**
     * Message body.
     */
    private byte[] body;

    /**
     * Message creation timestamp on client.
     */
    private long bornTimestamp;

    /**
     * Message storage timestamp on server.
     */
    private long storeTimestamp;

    /**
     * Message destination data center.
     */
    private String destinationDc;

    /**
     * Message destination zone.
     */
    private String destinationZone;

    /**
     * Message delay time level that between 1 and 18.
     */
    private int delayTimeLevel;

    /**
     * Message reconsume times.
     */
    private int reconsumeTimes;

    private String receiptHandle;

    /**
     * The fastest time for the first review of transaction messages.
     */
    private int transactionCheckImmunitySeconds = -1;

    private String batchMessageId;

    /**
     * Build mqs message from event.
     *
     * @param event {@link APIGTriggerEvent}.
     * @return {@link Message}.
     */
    public static Message build(APIGTriggerEvent event) {
        String eventBody = event.getBody();
        Message message = new Message();
        message.setBody(eventBody.getBytes(StandardCharsets.UTF_8));
        String propertiesStr = event.getHeaderFirst("properties");
        message.setProperties(ConvertUtil.stringToMap(propertiesStr));
        message.setTags(event.getHeaderFirst("tags"));
        message.setBusinessId(event.getHeaderFirst("businessid"));
        message.setMessageId(event.getHeaderFirst("messageid"));
        message.setMessageGroupId(event.getHeaderFirst("messagegroupid"));
        message.setFlag(ConvertUtil.parseIntWoExp(event.getHeaderFirst("flag"), 0));
        message.setBornTimestamp(ConvertUtil.parseLongWoExp(event.getHeaderFirst("borntimestamp"), 0L));
        message.setStoreTimestamp(ConvertUtil.parseLongWoExp(event.getHeaderFirst("storetimestamp"), 0L));
        message.setDestinationDc(event.getHeaderFirst("destinationdc"));
        message.setDestinationZone(event.getHeaderFirst("destinationzone"));
        message.setDelayTimeLevel(ConvertUtil.parseIntWoExp(event.getHeaderFirst("delaytimelevel"), 0));
        message.setReconsumeTimes(ConvertUtil.parseIntWoExp(event.getHeaderFirst("reconsumetimes"), 0));
        message.setReceiptHandle(event.getHeaderFirst("receipthandle"));
        message.setTransactionCheckImmunitySeconds(
            ConvertUtil.parseIntWoExp(event.getHeaderFirst("transactioncheckimmunityseconds"), 0));
        message.setBatchMessageId(event.getHeaderFirst("batchmessageid"));

        Map<String, List<String>> headers = event.getHeaders();
        if (headers != null) {
            for (String key : headers.keySet()) {
                // Use the "x-yr-" prefix to avoid repetition.
                message.getProperties().putIfAbsent("x-yr-" + key, event.getHeaderFirst(key));
            }
        }
        return message;
    }
}
