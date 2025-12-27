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

package com.yuanrong.m2s.testapp.cxf;

import com.yuanrong.m2s.annotation.FunctionHandler;
import com.yuanrong.m2s.annotation.FunctionService;
import com.yuanrong.m2s.testapp.Person;

import org.springframework.stereotype.Service;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;

/**
 * Comments
 *
 * @since 2022/8/5
 */
@Path("/person")
@FunctionService
@Service
public class PersonService {
    /**
     * method return "cxf get ${name}" for test
     *
     * @param name name
     * @return "cxf get ${name}"
     */
    @GET
    @Path("/get")
    @Produces("application/json;charset=UTF-8")
    @FunctionHandler
    public String get(@QueryParam("name") String name) {
        return "cxf get " + name;
    }

    /**
     * method return "cxf post ${name}" for test
     *
     * @param person request body
     * @return "cxf post ${name}"
     */
    @POST
    @Path("/post")
    @Produces("application/json;charset=UTF-8")
    @Consumes("application/json")
    @FunctionHandler
    public String post(Person person) {
        return "cxf post " + person.getName();
    }

    /**
     * method throw UnsupportedOperationException for test
     *
     * @return nothing
     */
    @GET
    @Path("/runtime-exception")
    @FunctionHandler
    public String exception() {
        throw new UnsupportedOperationException("test runtime exception for cxf");
    }

    @GET
    @Path("/variable/{name}")
    @Produces("application/json;charset=UTF-8")
    public String pathVariable(@PathParam("name") String name) {
        return "cxf var " + name;
    }

    /**
     * Private method for test
     *
     * @return nothing
     */
    @FunctionHandler
    private String privateFunc() {
        throw new IllegalStateException("Never invoke this");
    }
}
