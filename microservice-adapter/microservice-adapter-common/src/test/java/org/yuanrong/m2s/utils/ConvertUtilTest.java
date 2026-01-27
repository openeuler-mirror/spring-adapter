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

import com.google.gson.internal.LazilyParsedNumber;
import com.google.gson.reflect.TypeToken;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Map;

/**
 * {@link ConvertUtil} test.
 *
 * @since 2023/5/22
 */
public class ConvertUtilTest {
    @Test
    public void should_return_correct_parse_result() {
        String jsonStr = "{\"test4\":[1,2],\"test5\":\"abc\",\"test2\":456.789,\"test3\":true,\"test1\":123}";
        Map<String, Object> map = ConvertUtil.GSON.fromJson(jsonStr,
            new TypeToken<Map<String, Object>>() { }.getType());
        Assert.assertEquals(123, ((Number) map.get("test1")).intValue());
        Assert.assertEquals(456.789, ((Number) map.get("test2")).doubleValue(), 10);
        Assert.assertEquals(true, map.get("test3"));
        Assert.assertEquals(Arrays.asList(new LazilyParsedNumber("1"), new LazilyParsedNumber("2")), map.get("test4"));
        Assert.assertEquals("abc", map.get("test5"));

        TestObject testObject = ConvertUtil.GSON.fromJson(jsonStr, TestObject.class);
        Assert.assertEquals(123, testObject.getTest1());
        Assert.assertEquals(456.789, testObject.getTest2(), 10);
        Assert.assertTrue(testObject.isTest3());
        Assert.assertEquals(Arrays.asList(1, 2), testObject.getTest4());
        Assert.assertEquals("abc", testObject.getTest5());
    }

    @Test
    public void should_not_throw_exp_when_param_is_null() {
        int int1 = ConvertUtil.parseIntWoExp(null, 5);
        int int2 = ConvertUtil.parseIntWoExp("null", 6);
        long long1 = ConvertUtil.parseLongWoExp(null, 5L);
        long long2 = ConvertUtil.parseLongWoExp("null", 6L);
        Assert.assertEquals(int1, 5);
        Assert.assertEquals(int2, 6);
        Assert.assertEquals(long1, 5);
        Assert.assertEquals(long2, 6);
    }

    @Test
    public void testParseException() {
        Assert.assertEquals(1, ConvertUtil.parseIntWoExp("t", 1));
        Assert.assertEquals(1L, ConvertUtil.parseLongWoExp("t", 1L));
    }
}