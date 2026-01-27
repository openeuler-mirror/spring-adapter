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

package org.yuanrong.m2s.testapp.springboot;

import org.yuanrong.m2s.testapp.ResourceOneRefresher;
import org.yuanrong.m2s.testapp.ResourceThreeRefresher;
import org.yuanrong.m2s.testapp.ResourceTwoRefresher;

import org.apache.cxf.spring.boot.autoconfigure.CxfAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * TestApplication
 *
 * @since 2022/8/4
 */
@SpringBootApplication(exclude = {
    CxfAutoConfiguration.class
})
public class Application {
    @Bean
    public ResourceOneRefresher resourceOneRefresher2() {
        return new ResourceOneRefresher();
    }

    @Bean
    public ResourceTwoRefresher resourceTwoRefresher2() {
        return new ResourceTwoRefresher();
    }

    @Bean
    public ResourceThreeRefresher resourceThreeRefresher2() {
        return new ResourceThreeRefresher();
    }
}
