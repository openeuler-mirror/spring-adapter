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

package com.yuanrong.m2s.sdk.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yuanrong.m2s.sdk.exception.SdkException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * JSONUtilsTest
 *
 * @since 2022/11/17
 */
public class JSONUtilsTest {
    private static DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private String dateString = "1999-11-11 06:07:08";
    private Date date = dateFormat.parse(dateString);

    private String userJson = "{\"name\":\"Zhang San\",\"age\":23,\"birthDay\":\"" + dateString + "\"}";

    private User userObject = new User();

    {
        userObject.setName("Zhang San");
        userObject.setAge(23);
        userObject.setBirthDay(date);
    }

    public JSONUtilsTest() throws ParseException {}

    @BeforeClass
    public static void beforeClass() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setDateFormat(dateFormat);
        JSONUtils.registerObjectMapper(mapper);
    }

    @Test
    public void testToJson() {
        assertThat(JSONUtils.toJson(userObject)).isEqualTo(userJson);
    }

    @Test
    public void testFromJson() {
        assertThat(JSONUtils.fromJson(userJson, User.class)).isEqualTo(userObject);
    }

    @Test
    public void testToJsonException() throws JsonProcessingException, NoSuchFieldException, IllegalAccessException {
        // backup mapper
        Field field = JSONUtils.class.getDeclaredField("objectMapper");
        boolean isAccess = field.isAccessible();
        field.setAccessible(true);
        ObjectMapper originMapper = (ObjectMapper) field.get(null);
        field.setAccessible(isAccess);

        // set mock
        ObjectMapper mockMapper = Mockito.mock(ObjectMapper.class);
        Mockito.when(mockMapper.writeValueAsString(Mockito.any()))
                .thenThrow(new JsonProcessingTestException("just throw this for test"));
        JSONUtils.registerObjectMapper(mockMapper);

        // assert
        assertThatThrownBy(() -> JSONUtils.toJson(123)).isInstanceOf(SdkException.class);

        // reset mock
        JSONUtils.registerObjectMapper(originMapper);
    }

    @Test
    public void testFromJsonException() {
        assertThatThrownBy(() -> JSONUtils.fromJson(userJson, String.class)).isInstanceOf(SdkException.class);
    }
}
