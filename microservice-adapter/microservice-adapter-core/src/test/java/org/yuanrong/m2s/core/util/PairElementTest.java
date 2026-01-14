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

package org.yuanrong.m2s.core.util;

import org.junit.Assert;
import org.junit.Test;

/**
 * {@link PairElement} test.
 */
public class PairElementTest {
    @Test
    public void testEqualsByName() {
        Object o = new Object();
        PairElement<Object> element1 = new PairElement<>("name", o);
        PairElement<Object> element2 = new PairElement<>("name", new Object());
        PairElement<Object> element3 = new PairElement<>("name1", o);
        Assert.assertEquals(element1, element2);
        Assert.assertEquals(element1.hashCode(), element2.hashCode());
        Assert.assertNotEquals(element1, element3);
    }
}