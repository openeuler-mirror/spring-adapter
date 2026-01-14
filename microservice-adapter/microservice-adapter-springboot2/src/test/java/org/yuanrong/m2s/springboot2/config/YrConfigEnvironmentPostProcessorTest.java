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

package org.yuanrong.m2s.springboot2.config;

import org.yuanrong.m2s.exception.FunctionRuntimeException;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.web.context.support.StandardServletEnvironment;

import java.io.File;
import java.net.URL;
import java.util.Map;

/**
 * {@link YrConfigEnvironmentPostProcessor} test class.
 *
 * @since 2022/12/26
 */
public class YrConfigEnvironmentPostProcessorTest {
    @Test
    public void should_return_value_when_posted_configuration() throws Exception {
        StandardServletEnvironment environment = new StandardServletEnvironment();
        Map<String, Object> systemProperties = environment.getSystemProperties();
        URL resource = this.getClass().getResource("");
        assert resource != null;
        File file = new File(resource.toURI());
        systemProperties.put("yr.config.directory", file);

        YrConfigEnvironmentPostProcessor processor = new YrConfigEnvironmentPostProcessor();
        processor.postProcessEnvironment(environment, null);
        Assert.assertEquals("value", environment.getProperty("key"));
    }

    @Test(expected = FunctionRuntimeException.class)
    public void should_throw_exception_when_directory_not_found() {
        StandardServletEnvironment environment = new StandardServletEnvironment();
        Map<String, Object> systemProperties = environment.getSystemProperties();
        systemProperties.put("yr.config.directory", "notexist" + File.separator + "directory");

        YrConfigEnvironmentPostProcessor processor = new YrConfigEnvironmentPostProcessor();
        processor.postProcessEnvironment(environment, null);
    }
}