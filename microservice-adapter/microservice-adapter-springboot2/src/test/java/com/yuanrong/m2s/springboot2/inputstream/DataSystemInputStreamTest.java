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

package com.yuanrong.m2s.springboot2.inputstream;

import org.yuanrong.datasystem.stream.Consumer;
import org.yuanrong.datasystem.stream.Element;
import org.yuanrong.datasystem.stream.Producer;
import org.yuanrong.datasystem.stream.StreamClient;
import com.yuanrong.m2s.runtime.api.FunctionContext;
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
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.doAnswer;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Producer.class, System.class, StreamUtil.class})
@SuppressStaticInitializationFor("org.yuanrong.datasystem.streamStreamClient")
public class DataSystemInputStreamTest {
    @Test
    public void testRead() throws IOException {
        // case1, read()
        Consumer consumer = PowerMockito.mock(Consumer.class);
        StreamClient streamClient = PowerMockito.mock(StreamClient.class);
        FunctionContext<?> context = Mockito.mock(FunctionContext.class);
        Mockito.when(context.getRunningTimeInSeconds()).thenAnswer(invocation -> 5);
        DataSystemInputStream dataSystemInputStream = new DataSystemInputStream(consumer, 1, "111", context);
        doAnswer((Answer<List<Element>>) invocation -> {
            Element element = new Element(0, ByteBuffer.wrap("1".getBytes(StandardCharsets.UTF_8)));
            List<Element> list = new ArrayList<>();
            list.add(element);
            return list;
        }).when(consumer).receive(Mockito.any(long.class), Mockito.any(Integer.class));
        int n = dataSystemInputStream.read();
        Assert.assertEquals(n, 49);

        // case2, read(byte b[], int off, int len)
        dataSystemInputStream = new DataSystemInputStream(consumer, 6, "111", context);
        doAnswer((Answer<List<Element>>) invocation -> {
            Element element = new Element(0, ByteBuffer.wrap("123456".getBytes(StandardCharsets.UTF_8)));
            List<Element> list = new ArrayList<>();
            list.add(element);
            return list;
        }).when(consumer).receive(Mockito.any(long.class), Mockito.any(Integer.class));
        n = dataSystemInputStream.read("123456".getBytes(StandardCharsets.UTF_8), 0, 6);
        Assert.assertEquals(n, 6);

        // case3, read(byte b[])
        dataSystemInputStream = new DataSystemInputStream(consumer, 6, "111", context);
        doAnswer((Answer<List<Element>>) invocation -> {
            Element element = new Element(0, ByteBuffer.wrap("123456".getBytes(StandardCharsets.UTF_8)));
            List<Element> list = new ArrayList<>();
            list.add(element);
            return list;
        }).when(consumer).receive(Mockito.any(long.class), Mockito.any(Integer.class));
        n = dataSystemInputStream.read("123456".getBytes(StandardCharsets.UTF_8));
        Assert.assertEquals(n, 6);
    }
}
