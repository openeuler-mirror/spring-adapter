#!/bin/bash
# Copyright (c) Huawei Technologies Co., Ltd. 2025. All rights reserved.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
# http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
set -e

version=$1

install_group=com.yuanrong.m2s

mvn install:install-file -Dfile=microservice-parent.xml -DgroupId=${install_group} -DartifactId=microservice -Dversion=${version} -Dpackaging=pom -N
mvn install:install-file -Dfile=microservice-adapter.xml -DgroupId=${install_group} -DartifactId=microservice-adapter -Dversion=${version} -Dpackaging=pom -N
mvn install:install-file -Dfile=microservice-runtime.xml -DgroupId=${install_group} -DartifactId=microservice-runtime -Dversion=${version} -Dpackaging=pom -N
mvn install:install-file -Dfile=microservice-function.xml -DgroupId=${install_group} -DartifactId=microservice-function -Dversion=${version} -Dpackaging=pom -N

mvn install:install-file -Dfile=microservice-adapter-common-${version}.jar  -DgroupId=${install_group} -DartifactId=microservice-adapter-common -Dversion=${version} -Dpackaging=jar  -DpomFile=microservice-adapter-common.xml
mvn install:install-file -Dfile=microservice-adapter-core-${version}.jar -DgroupId=${install_group} -DartifactId=microservice-adapter-core -Dversion=${version} -Dpackaging=jar -DpomFile=microservice-adapter-core.xml
mvn install:install-file -Dfile=microservice-adapter-springboot2-${version}.jar -DgroupId=${install_group} -DartifactId=microservice-adapter-springboot2 -Dversion=${version} -Dpackaging=jar -DpomFile=microservice-adapter-springboot2.xml
mvn install:install-file -Dfile=microservice-runtime-api-${version}.jar -DgroupId=${install_group} -DartifactId=microservice-runtime-api -Dversion=${version} -Dpackaging=jar -DpomFile=microservice-runtime-api.xml
mvn install:install-file -Dfile=microservice-refresh-${version}.jar -DgroupId=${install_group} -DartifactId=microservice-refresh -Dversion=${version} -Dpackaging=jar -DpomFile=microservice-refresh.xml


mvn install:install-file -Dfile=microservice-sdk.xml -DgroupId=${install_group} -DartifactId=microservice-sdk -Dversion=${version} -Dpackaging=pom -N
mvn install:install-file -Dfile=microservice-runtime-yuanrong-${version}.jar -DgroupId=${install_group} -DartifactId=microservice-runtime-yuanrong -Dversion=${version} -Dpackaging=jar -DpomFile=microservice-runtime-yuanrong.xml
mvn install:install-file -Dfile=microservice-function-yuanrong-${version}.jar -DgroupId=${install_group} -DartifactId=microservice-function-yuanrong -Dversion=${version} -Dpackaging=jar -DpomFile=microservice-function-yuanrong.xml
mvn install:install-file -Dfile=microservice-sdk-functionclient-${version}.jar -DgroupId=${install_group} -DartifactId=microservice-sdk-functionclient -Dversion=${version} -Dpackaging=jar -DpomFile=microservice-sdk-functionclient.xml
mvn install:install-file -Dfile=microservice-sdk-functionclient-starter-${version}.jar -DgroupId=${install_group} -DartifactId=microservice-sdk-functionclient-starter -Dversion=${version} -Dpackaging=jar -DpomFile=microservice-sdk-functionclient-starter.xml
mvn install:install-file -Dfile=microservice-sdk-spring-processor-${version}.jar -DgroupId=${install_group} -DartifactId=microservice-sdk-spring-processor -Dversion=${version} -Dpackaging=jar -DpomFile=microservice-sdk-spring-processor.xml

