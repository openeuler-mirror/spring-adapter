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

import org.yuanrong.m2s.annotation.FunctionHandler;
import org.yuanrong.m2s.annotation.FunctionService;
import org.yuanrong.m2s.testapp.Person;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * PersonController
 *
 * @since 2022/8/4
 */
@RestController
@RequestMapping("/person")
@FunctionService
public class PersonController {
    /**
     * method return "hello get ${name}" for test
     *
     * @param  name name
     * @return "hello"
     */
    @GetMapping("/get")
    @FunctionHandler
    public String get(String name) {
        return "dispatcher get " + name;
    }

    /**
     * method return "hello post ${name}" for test
     *
     * @param person request body
     * @return "hello"
     */
    @PostMapping("/post")
    @FunctionHandler
    public String post(@RequestBody Person person) {
        return "dispatcher post " + person.getName();
    }

    /**
     * method throw UnsupportedOperationException for test
     *
     * @return nothing
     */
    @GetMapping("/runtime-exception")
    @FunctionHandler
    public String exception() {
        throw new UnsupportedOperationException("test runtime exception for dispatcher");
    }

    @GetMapping("/variable/{name}")
    public String pathVariable(@PathVariable("name") String name) {
        return "dispatcher var " + name;
    }

    /**
     * Private Method for test
     *
     * @return nothing
     */
    @FunctionHandler
    private String privateFunc() {
        throw new IllegalStateException("Never invoke this");
    }
}
