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

package com.yuanrong.m2s.springboot2.handler;

import org.yuanrong.datasystem.DataSystemException;
import org.yuanrong.datasystem.stream.Consumer;
import org.yuanrong.datasystem.stream.Element;

import java.util.List;

public class ExceptionConsumerMock implements Consumer {
    public static ExceptionConsumerMock getExceptionMockConsumer() {
        return new ExceptionConsumerMock();
    }
    @Override
    public void ack(long l) {

    }

    @Override
    public void close() {

    }

    @Override
    public void getStatisticsMessage(StatisticsMessage statisticsMessage) {

    }

    @Override
    public List<Element> receive(int i) throws DataSystemException {
        throw new DataSystemException(6, "out of memory exception");
    }

    @Override
    public List<Element> receive(long l, int i) {
        return null;
    }
}
