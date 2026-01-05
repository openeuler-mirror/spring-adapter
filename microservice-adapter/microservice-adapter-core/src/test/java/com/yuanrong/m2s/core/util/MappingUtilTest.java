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

package com.yuanrong.m2s.core.util;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * {@link MappingUtil} test class.
 *
 * @since 2022/12/26
 */
public class MappingUtilTest {
    private PairElement<String>[] pairElements;

    @Before
    public void init() {
        this.pairElements = new PairElement[6];
        this.pairElements[0] = new PairElement<String>("/", "/");
        this.pairElements[1] = new PairElement<String>("/publicservices/", "/publicservices/*");
        this.pairElements[2] = new PairElement<String>("/services/", "/services/*");
        this.pairElements[3] = new PairElement<String>("/servlet/cache/", "//servlet/cache/");
        this.pairElements[4] = new PairElement<String>("/servlet/changeRole/", "//servlet/changeRole/");
        this.pairElements[5] = new PairElement<String>("/servlet/upload/", "//servlet/upload/");
    }

    @Test
    public void should_return_closest_item_index() {
        Assert.assertEquals(2, MappingUtil.find(this.pairElements, "/services/wg"));
        Assert.assertEquals(1, MappingUtil.find(this.pairElements, "/publicservices/td"));
        Assert.assertEquals(3, MappingUtil.find(this.pairElements, "/servlet/cache/sq"));
        Assert.assertEquals(4, MappingUtil.find(this.pairElements, "/servlet/changeRole/bf"));
        Assert.assertEquals(5, MappingUtil.find(this.pairElements, "/servlet/upload/nb"));
    }
}