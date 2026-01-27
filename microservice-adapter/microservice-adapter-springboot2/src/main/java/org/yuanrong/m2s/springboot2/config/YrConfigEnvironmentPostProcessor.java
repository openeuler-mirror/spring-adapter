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

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.io.UrlResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * The implementation of {@link EnvironmentPostProcessor} that loads specified directory configuration
 * to Spring's {@link Environment}.
 *
 * @since 2022/12/26
 */
public class YrConfigEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {
    /**
     * The default order for the processor. The order should be bigger than the Spring's
     * {@linkplain org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor#ORDER order}.
     */
    private static final int ORDER = Ordered.HIGHEST_PRECEDENCE + 11;

    /**
     * The configuration directory to load.
     */
    private static final String YR_CONFIG_DIRECTORY = "yr.config.directory";

    private static final Logger LOG = LoggerFactory.getLogger(YrConfigEnvironmentPostProcessor.class);

    private static final String PROPERTY_SOURCE_NAME = "yuanrongconfig";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        try {
            postProcessEnvironment(environment);
        } catch (FileNotFoundException e) {
            LOG.error("Load external configuration failed, file not exist");
            throw new FunctionRuntimeException("Load external configuration failed.");
        } catch (IOException e) {
            throw new FunctionRuntimeException(e.getMessage(), e);
        }
    }

    void postProcessEnvironment(ConfigurableEnvironment environment) throws IOException {
        String directory = environment.getProperty(YR_CONFIG_DIRECTORY);
        if (StringUtils.isBlank(directory)) {
            LOG.info("Yuanrong configuration directory is blank.");
            return;
        }
        File dir = FileUtils.getFile(directory);
        if (!dir.isDirectory() || !dir.canRead()) {
            throw new FunctionRuntimeException("Yuanrong configuration directory is not directory or can not read.");
        }

        Collection<File> files = FileUtils.listFiles(dir, new String[] {"properties"}, true);
        Properties properties = new Properties();
        for (File file : files) {
            URL url = file.toURI().toURL();
            PropertiesLoaderUtils.fillProperties(properties, new UrlResource(url));
        }
        Map<String, Object> newMap = new HashMap<>(properties.size());
        properties.forEach((key, value) -> newMap.put(String.valueOf(key), value));
        MutablePropertySources propertySources = environment.getPropertySources();
        propertySources.addLast(new MapPropertySource(PROPERTY_SOURCE_NAME, newMap));
    }

    @Override
    public int getOrder() {
        return ORDER;
    }
}