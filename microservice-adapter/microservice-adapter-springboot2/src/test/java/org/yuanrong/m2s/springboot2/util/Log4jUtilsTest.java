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

package org.yuanrong.m2s.springboot2.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ClassUtils;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Log4jUtilsTest
 *
 * @since 2022/12/21
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest( {Log4jUtils.class, ClassUtils.class})
public class Log4jUtilsTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(Log4jUtilsTest.class);

    private static final String SPRING_LOG4J_CONFIGURATION_FILE_PROPERTY = "logging.config";

    private static final String LOG4J_CONFIGURATION_FILE_PROPERTY = "log4j2.configurationFile";

    private static final String FG_RUNTIME_LOG4J_LEVEL_PROPERTY = "RUNTIME_LOG_LEVEL";

    @Test
    public void testLoadWithClasspathConfig() {
        System.setProperty(LOG4J_CONFIGURATION_FILE_PROPERTY, "/home/snuser/config/log4j2.xml");

        // mock in FunctionGraph env
        mockInFunctionGraph();
        // mock exist classpath config
        PowerMockito.spy(Log4jUtils.class);
        Mockito.when(Log4jUtils.isExistClasspathFiles(Mockito.any())).thenReturn(true);

        Log4jUtils.loadConfigForMicroservice();

        assertThat(System.getProperty(LOG4J_CONFIGURATION_FILE_PROPERTY)).isNull();
    }

    @Test
    public void testLoadWithMissClasspathConfig() {
        System.setProperty(LOG4J_CONFIGURATION_FILE_PROPERTY, "/home/snuser/config/log4j2.xml");

        // mock in FunctionGraph env
        mockInFunctionGraph();

        setSystemEnv(FG_RUNTIME_LOG4J_LEVEL_PROPERTY, "DEBUG");
        Log4jUtils.loadConfigForMicroservice();

        assertThat(System.getProperty(LOG4J_CONFIGURATION_FILE_PROPERTY)).isNotNull();
        assertThat(System.getenv().get(FG_RUNTIME_LOG4J_LEVEL_PROPERTY)).isEqualTo("DEBUG");
    }

    @Test
    public void testLoadWithMissClasspathConfigAndEnvLevel() {
        System.setProperty(LOG4J_CONFIGURATION_FILE_PROPERTY, "/home/snuser/config/log4j2.xml");

        // mock in FunctionGraph env
        mockInFunctionGraph();

        Log4jUtils.loadConfigForMicroservice();

        assertThat(System.getProperty(LOG4J_CONFIGURATION_FILE_PROPERTY)).isNotNull();
        assertThat(System.getenv().get(FG_RUNTIME_LOG4J_LEVEL_PROPERTY)).isEqualTo("INFO");
    }

    @Test
    public void testLoadWithNotInFG() {
        System.setProperty(LOG4J_CONFIGURATION_FILE_PROPERTY, "/home/snuser/config/log4j2.xml");
        Log4jUtils.loadConfigForMicroservice();
        assertThat(System.getProperty(LOG4J_CONFIGURATION_FILE_PROPERTY)).isNotNull();
    }

    @Test
    public void testIsExistClasspathFiles() {
        assertThat(Log4jUtils.isExistClasspathFiles("helloworld.txt")).isTrue();
        assertThat(Log4jUtils.isExistClasspathFiles("helloworld.txt111")).isFalse();
        assertThat(Log4jUtils.isExistClasspathFiles()).isFalse();
    }

    private static void mockInFunctionGraph() {
        PowerMockito.mockStatic(ClassUtils.class);
        Mockito.when(ClassUtils.isPresent(Mockito.anyString(), Mockito.any(ClassLoader.class))).thenReturn(true);
    }

    @After
    public void reset() {
        System.clearProperty(SPRING_LOG4J_CONFIGURATION_FILE_PROPERTY);
        System.clearProperty(LOG4J_CONFIGURATION_FILE_PROPERTY);
        setSystemEnv(FG_RUNTIME_LOG4J_LEVEL_PROPERTY, "");
    }

    private static void setSystemEnv(String key, String value) {
        try {
            Class<?>[] classes = Collections.class.getDeclaredClasses();
            Map<String, String> env = System.getenv();
            for (Class<?> cl : classes) {
                if (!("java.util.Collections$UnmodifiableMap".equals(cl.getName()))) {
                    continue;
                }
                Field field = cl.getDeclaredField("m");
                field.setAccessible(true);
                Object obj = field.get(env);
                if (obj instanceof Map) {
                    ((Map<String, String>) obj).put(key, value);
                } else {
                    LOGGER.error("get environment object is not map");
                    break;
                }
                field.setAccessible(false);
                break;
            }
        } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
            LOGGER.warn("reset environment variable catch an exception:" + e.getMessage());
        }
    }
}