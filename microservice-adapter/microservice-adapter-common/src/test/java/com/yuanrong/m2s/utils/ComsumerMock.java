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

package com.yuanrong.m2s.utils;

import org.yuanrong.datasystem.DataSystemException;
import org.yuanrong.datasystem.stream.Consumer;
import org.yuanrong.datasystem.stream.Element;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class ComsumerMock implements Consumer {
    public static ComsumerMock getMockConsumer() {
        return new ComsumerMock();
    }

    @Override
    public void ack(long l) {
        throw new DataSystemException("error");
    }

    @Override
    public void close() {

    }

    @Override
    public void getStatisticsMessage(StatisticsMessage statisticsMessage) {

    }

    @Override
    public List<Element> receive(int i) {
        List<Element> elements = new ArrayList<>();
        byte[] byteArray = "123456".getBytes();
        ByteBuffer buffer = ByteBuffer.allocate(byteArray.length);
        buffer.put(byteArray);
        buffer.flip();
        Element element = new Element(0, buffer);
        elements.add(element);
        return elements;
    }

    @Override
    public List<Element> receive(long l, int i) {
        List<Element> elements = new ArrayList<>();
        byte[] byteArray = "123456".getBytes();
        ByteBuffer buffer = ByteBuffer.allocate(byteArray.length);
        buffer.put(byteArray);
        buffer.flip();
        Element element = new Element(0, buffer);
        elements.add(element);
        return elements;
    }
}
