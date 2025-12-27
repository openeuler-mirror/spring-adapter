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

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Test object.
 *
 * @since 2023/5/22
 */
@Getter
@Setter
public class TestObject {
    private int test1;

    private float test2;

    private boolean test3;

    private List<Integer> test4;

    private String test5;
}