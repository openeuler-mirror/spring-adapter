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

package com.yuanrong.m2s.springboot2;

import com.yuanrong.m2s.core.util.Constants;
import com.yuanrong.m2s.testapp.ResourceOneRefresher;
import com.yuanrong.m2s.testapp.ResourceThreeRefresher;
import com.yuanrong.m2s.testapp.ResourceTwoRefresher;
import com.yuanrong.m2s.testapp.SnapshotTestCase;
import com.yuanrong.m2s.testapp.cxf.CxfApplication;
import com.yuanrong.m2s.testapp.springboot.Application;

import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@RunWith(Parameterized.class)
public class MicroserviceAdapter4SnapshotTest {
    SnapshotTestCase testCase;

    public MicroserviceAdapter4SnapshotTest(SnapshotTestCase testCase) {
        this.testCase = testCase;
        System.setProperty(Constants.SPRING_START_CLASS_KEY, testCase.getSpringStartClass());
    }

    @Parameterized.Parameters
    public static Collection<SnapshotTestCase> data() {
        List<SnapshotTestCase> testCases = new ArrayList<>();
        // springboot only and cxf
        List<Class<?>> cxfCases = Arrays.asList(CxfApplication.class, Application.class);
        List<Boolean> isRestoreFlags = Arrays.asList(true, false);
        for (Class<?> clazz : cxfCases) {
            boolean isCXF = clazz == CxfApplication.class;

            // restore case
            SnapshotTestCase testCase1 = new SnapshotTestCase(clazz, isCXF, true);
            testCase1.setExpectFootprints(
                Arrays.asList(ResourceThreeRefresher.class, ResourceTwoRefresher.class, ResourceOneRefresher.class));
            testCases.add(testCase1);

            // checkpoint case
            SnapshotTestCase testCase2 = new SnapshotTestCase(clazz, isCXF, false);
            testCase2.setExpectFootprints(
                Arrays.asList(ResourceOneRefresher.class, ResourceTwoRefresher.class, ResourceThreeRefresher.class));
            testCases.add(testCase2);
        }
        return testCases;
    }

    @Test
    public void testHandler() {
        MicroserviceAdapter microserviceAdapter = MicroserviceAdapter.getInstance();
        microserviceAdapter.initialize(null);

        microserviceAdapter.handleSnapshotHook(testCase.isRestore());

        // assert execute step
        Assertions.assertThat(testCase.getFootprints()).isEqualTo(testCase.getExpectFootprints());
    }

    @After
    public void reset() throws NoSuchFieldException, IllegalAccessException {
        MicroserviceAdapterTestUtil.reset();
        SnapshotTestCase.resetStep();
    }
}
