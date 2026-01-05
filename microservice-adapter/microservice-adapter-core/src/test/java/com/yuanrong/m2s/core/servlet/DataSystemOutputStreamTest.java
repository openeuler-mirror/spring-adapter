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

package com.yuanrong.m2s.core.servlet;

import org.yuanrong.datasystem.DataSystemException;
import org.yuanrong.datasystem.stream.Producer;
import com.yuanrong.m2s.utils.StreamUtil;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Producer.class, System.class, StreamUtil.class})
@SuppressStaticInitializationFor("org.yuanrong.datasystem.stream.StreamClient")
public class DataSystemOutputStreamTest {
    @Test
    public void testWrite() throws IOException {
        // case1, write(int b)
        Producer producer = PowerMockito.mock(Producer.class);
        DataSystemOutputStream dataSystemOutputStream = new DataSystemOutputStream(producer, "111");
        doAnswer((Answer<Void>) invocation -> {
            Object arg0 = invocation.getArgument(0);
            Assert.assertTrue(arg0 instanceof ByteBuffer);
            ByteBuffer buffer = (ByteBuffer) arg0;
            Assert.assertEquals(1, buffer.get(0)); // 检查 ByteBuffer 中的值
            return null;
        }).when(producer).send(Mockito.any(ByteBuffer.class));
        dataSystemOutputStream.write(1);

        // case2, write(byte b[], int off, int len)
        Mockito.doAnswer((Answer<Void>) invocation -> {
            ByteBuffer buffer = invocation.getArgument(0);
            byte[] resultArray = new byte[buffer.remaining()];
            buffer.get(resultArray);
            Assert.assertArrayEquals("123456".getBytes(StandardCharsets.UTF_8), resultArray); // 检查 ByteBuffer 中的值
            return null;
        }).when(producer).send(Mockito.any(ByteBuffer.class));
        dataSystemOutputStream.write("123456".getBytes(StandardCharsets.UTF_8), 0, 6);

        // case3, write(byte b[])
        Mockito.doAnswer((Answer<Void>) invocation -> {
            ByteBuffer buffer = invocation.getArgument(0);
            byte[] resultArray = new byte[buffer.remaining()];
            buffer.get(resultArray);
            Assert.assertArrayEquals("123456".getBytes(StandardCharsets.UTF_8), resultArray); // 检查 ByteBuffer 中的值
            return null;
        }).when(producer).send(Mockito.any(ByteBuffer.class));
        dataSystemOutputStream.write("123456".getBytes(StandardCharsets.UTF_8));

        // case4, write(byte b[]), byte[] array size is 4M
        byte[] byteArray = new byte[4 * 1024 * 1024];
        byte fillValue = (byte) 'a';
        Arrays.fill(byteArray, fillValue);
        Mockito.doAnswer((Answer<Void>) invocation -> {
            ByteBuffer buffer = invocation.getArgument(0);
            byte[] resultArray = new byte[buffer.remaining()];
            buffer.get(resultArray);
            Assert.assertArrayEquals(byteArray, resultArray); // 检查 ByteBuffer 中的值
            return null;
        }).when(producer).send(Mockito.any(ByteBuffer.class));
        dataSystemOutputStream.write(byteArray);
        Arrays.fill(byteArray, (byte) 0);
    }

    @Test
    public void testClose() throws IOException, NoSuchFieldException, IllegalAccessException {
        Producer producer = PowerMockito.mock(Producer.class);
        DataSystemOutputStream dataSystemOutputStream = new DataSystemOutputStream(producer, "111");
        PowerMockito.mockStatic(StreamUtil.class);
        dataSystemOutputStream.close();

        Field field = DataSystemOutputStream.class.getDeclaredField("isClosed");
        field.setAccessible(true);
        boolean isClosed = field.getBoolean(dataSystemOutputStream);
        Assert.assertTrue(isClosed);
    }

    @Test
    public void testIsReady() {
        Producer producer = PowerMockito.mock(Producer.class);
        DataSystemOutputStream dataSystemOutputStream = new DataSystemOutputStream(producer, "111");
        Assert.assertFalse(dataSystemOutputStream.isReady());
    }

    @Test
    public void testWriteWithDataSystemEx() throws Exception {
        Producer producer = PowerMockito.mock(Producer.class);
        DataSystemOutputStream dataSystemOutputStream = new DataSystemOutputStream(producer, "111");
        PowerMockito.mockStatic(StreamUtil.class);

        PowerMockito.doThrow(new DataSystemException("TEST ERROR")).when(StreamUtil.class, "sendWithRetry", any(), any(), any());
        Assert.assertThrows(DataSystemException.class, () -> dataSystemOutputStream.write(1));

        Assert.assertThrows(DataSystemException.class, () -> dataSystemOutputStream.write("123456".getBytes(StandardCharsets.UTF_8), 0, 1));
    }
}
