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

import org.yuanrong.m2s.model.Headers;

import org.junit.Assert;
import org.junit.Test;

/**
 * Test for DataTransferEntity
 *
 */
public class DataTransferEntityTest {
    @Test
    public void testGetProperties() {
        Headers headers = new Headers();
        DataTransferEntity dataTransferEntity = new DataTransferEntity("requestID", "responseStreamName", headers, 200, "tenantID");
        Assert.assertEquals("requestID", dataTransferEntity.getRequestID());
        Assert.assertEquals("responseStreamName", dataTransferEntity.getResponseStreamName());
        Assert.assertEquals(headers, dataTransferEntity.getResponseHeaders());
        Assert.assertEquals(200, dataTransferEntity.getStatusCode());
        Assert.assertEquals("tenantID", dataTransferEntity.getTenantID());
    }
}
