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

import org.yuanrong.m2s.utils.SecurityUtils;

import org.apache.logging.log4j.util.PropertiesUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.ClassUtils;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Log4jUtils
 *
 * @since 2022/12/21
 */
public class Log4jUtils {
    private static final Logger LOGGER = LoggerFactory.getLogger(Log4jUtils.class);

    private static final String LOG4J_CONFIGURATION_FILE_PROPERTY = "log4j2.configurationFile";

    private static final String SPRING_LOG4J_CONFIGURATION_FILE_PROPERTY = "logging.config";

    private static final String FG_RUNTIME_LOG4J_LEVEL_PROPERTY = "RUNTIME_LOG_LEVEL";

    private static final String FG_ADAPTER_CONTEXT_CLASS = "org.yuanrong.m2s.runtime.fg.FunctionGraphContext";

    /**
     * On FunctionGraph, log4j uses the vm parameter log4j2.configurationFile
     * to specify the log configuration, This will overwrite the default log
     * configuration of the microservice. Therefore, some configuration
     * adaptation is required.
     *
     * @see org.apache.logging.log4j.core.config.ConfigurationFactory.Factory#getConfiguration(
     * org.apache.logging.log4j.core.LoggerContext,
     * String, java.net.URI)
     */
    public static void loadConfigForMicroservice() {
        if (!ClassUtils.isPresent(FG_ADAPTER_CONTEXT_CLASS, Log4jUtils.class.getClassLoader())) {
            LOGGER.info("Not on FunctionGraph, nothing to do");
            return;
        }
        // Preferentially use the log4j configuration file in the class path
        if (isExistClasspathFiles("log4j2.xml", "log4j2.properties")) {
            LOGGER.info("Class path log4j config found, use it.");
            System.clearProperty(LOG4J_CONFIGURATION_FILE_PROPERTY);
        } else {
            // No class path config, use java runtime config
            LOGGER.info("No classpath log4j config found, use runtime config.");
            String javaRuntimeLogConfig = System.getProperty(LOG4J_CONFIGURATION_FILE_PROPERTY);
            System.setProperty(SPRING_LOG4J_CONFIGURATION_FILE_PROPERTY, javaRuntimeLogConfig);
            // LogLevel from env is missing, set it to INFO
            String envLevel = System.getenv().get(FG_RUNTIME_LOG4J_LEVEL_PROPERTY);
            if (envLevel == null || envLevel.isEmpty()) {
                setSystemEnv(FG_RUNTIME_LOG4J_LEVEL_PROPERTY, "INFO");
            }
        }
        // Reload log4j properties
        PropertiesUtil.getProperties().reload();
    }

    /**
     * Check whether the file exists in the class path.
     *
     * @param filenames filenames
     * @return true if exists, else false
     */
    public static boolean isExistClasspathFiles(String... filenames) {
        if (filenames != null) {
            for (String filename : filenames) {
                ClassPathResource resource = new ClassPathResource(filename, Log4jUtils.class.getClassLoader());
                if (resource.exists()) {
                    return true;
                }
            }
        }
        return false;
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
                    LOGGER.error("Get environment object is not map");
                    break;
                }
                field.setAccessible(false);
                break;
            }
        } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
            LOGGER.warn("Reset environment variable catch an exception: {}", SecurityUtils.replaceCrlf(e.getMessage()));
        }
    }
}
