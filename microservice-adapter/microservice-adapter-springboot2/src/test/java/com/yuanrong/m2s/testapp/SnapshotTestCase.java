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

package com.yuanrong.m2s.testapp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SnapshotTestCase {
    /**
     * CXF or SpringBoot only
     */
    private final boolean isCXF;

    /**
     * spring start class
     */
    private final String springStartClass;

    private final boolean isRestore;

    /**
     * footprints record
     */
    private final static List<Class<?>> FOOTPRINTS = new ArrayList<>();

    /**
     * expect Footprints
     */
    private List<Class<?>> expectFootprints;

    public SnapshotTestCase(Class<?> startClass, boolean isCXF, boolean isRestore) {
        this.isCXF = isCXF;
        this.springStartClass = startClass.getName();
        this.isRestore = isRestore;
    }

    public boolean isCXF() {
        return isCXF;
    }

    public String getSpringStartClass() {
        return springStartClass;
    }

    public boolean isRestore() {
        return isRestore;
    }

    public static void recordStep(Class<?> stepClazz) {
        FOOTPRINTS.add(stepClazz);
    }

    public static void resetStep() {
        FOOTPRINTS.clear();
    }

    public List<Class<?>> getFootprints() {
        // readonly to avoid modify
        return Collections.unmodifiableList(FOOTPRINTS);
    }

    public List<Class<?>> getExpectFootprints() {
        return expectFootprints;
    }

    public void setExpectFootprints(List<Class<?>> expectFootprints) {
        this.expectFootprints = expectFootprints;
    }
}
