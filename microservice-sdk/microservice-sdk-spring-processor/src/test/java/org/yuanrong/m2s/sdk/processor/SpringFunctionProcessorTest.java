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

package org.yuanrong.m2s.sdk.processor;

import org.yuanrong.m2s.sdk.api.ConfigResource;
import org.yuanrong.m2s.sdk.api.FunctionHandler;

import org.assertj.core.util.Sets;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.Writer;
import java.util.Set;

import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.RoundEnvironment;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.Name;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import javax.tools.JavaFileObject;

/**
 * {@link SpringFunctionProcessor} test.
 */
public class SpringFunctionProcessorTest {
    /**
     * {@link SpringFunctionProcessor#process(Set, RoundEnvironment)} test use annotation.
     *
     * @throws Exception {@link Exception}.
     */
    @Test
    public void processAnnotation() throws Exception {
        RoundEnvironment mockEnv = Mockito.mock(RoundEnvironment.class);
        TypeElement mockElement = Mockito.mock(TypeElement.class);
        TypeMirror mockTypeMirror = Mockito.mock(TypeMirror.class);
        Name mockName = Mockito.mock(Name.class);

        PowerMockito.doReturn(ElementKind.CLASS).when(mockElement).getKind();
        PowerMockito.doReturn(mockTypeMirror).when(mockElement).asType();
        PowerMockito.doReturn("ConfigClassName").when(mockTypeMirror).toString();
        PowerMockito.doReturn(mockName).when(mockElement).getSimpleName();
        PowerMockito.doReturn(Sets.set(mockElement)).when(mockEnv).getElementsAnnotatedWith(Configuration.class);
        PowerMockito.doReturn(Sets.set(mockElement)).when(mockEnv).getElementsAnnotatedWith(FunctionHandler.class);

        SpringFunctionProcessor processor = stubInitializedProcessor();
        Assert.assertTrue(processor.process(null, mockEnv));
    }

    /**
     * {@link SpringFunctionProcessor#process(Set, RoundEnvironment)} test use xml.
     *
     * @throws Exception {@link Exception}.
     */
    @Test
    public void processXml() throws Exception {
        RoundEnvironment mockEnv = stubXmlEnv();

        SpringFunctionProcessor processor = stubInitializedProcessor();
        Assert.assertTrue(processor.process(null, mockEnv));
    }

    /**
     * {@link SpringFunctionProcessor#process(Set, RoundEnvironment)} test do not throw exception.
     *
     * @throws Exception {@link Exception}.
     */
    @Test
    public void processException() throws Exception {
        SpringFunctionProcessor processor = new SpringFunctionProcessor();
        ProcessingEnvironment mockProcessEnv = Mockito.mock(ProcessingEnvironment.class);
        Filer mockFiler = Mockito.mock(Filer.class);
        JavaFileObject mockJavaFile = Mockito.mock(JavaFileObject.class);
        Writer mockWriter = Mockito.mock(Writer.class);
        Messager mockMessager = Mockito.mock(Messager.class);

        PowerMockito.doReturn(mockFiler).when(mockProcessEnv).getFiler();
        PowerMockito.doReturn(mockJavaFile).when(mockFiler).createSourceFile(Mockito.anyString());
        PowerMockito.doReturn(mockWriter).when(mockJavaFile).openWriter();
        PowerMockito.doThrow(new IOException()).when(mockWriter).write(Mockito.anyString());
        PowerMockito.doReturn(mockMessager).when(mockProcessEnv).getMessager();
        PowerMockito.doNothing().when(mockMessager).printMessage(Mockito.any(), Mockito.anyString());

        processor.init(mockProcessEnv);
        Assert.assertTrue(processor.process(null, stubXmlEnv()));
    }

    private static RoundEnvironment stubXmlEnv() {
        Class<ConfigResource> clazz = ConfigResource.class;
        RoundEnvironment mockEnv = Mockito.mock(RoundEnvironment.class);
        TypeElement mockElement = Mockito.mock(TypeElement.class);
        ConfigResource mockConfigResource = Mockito.mock(ConfigResource.class);
        Name mockName = Mockito.mock(Name.class);

        PowerMockito.doReturn(ElementKind.CLASS).when(mockElement).getKind();
        PowerMockito.doReturn(mockConfigResource).when(mockElement).getAnnotation(clazz);
        PowerMockito.doReturn(mockName).when(mockElement).getSimpleName();
        PowerMockito.when(mockConfigResource.value()).thenReturn(new String[] {"applicationContext.xml"});
        PowerMockito.doReturn(Sets.set(mockElement)).when(mockEnv).getElementsAnnotatedWith(clazz);
        PowerMockito.doReturn(Sets.set(mockElement)).when(mockEnv).getElementsAnnotatedWith(FunctionHandler.class);
        return mockEnv;
    }

    private SpringFunctionProcessor stubInitializedProcessor() throws Exception {
        SpringFunctionProcessor processor = new SpringFunctionProcessor();
        ProcessingEnvironment mockProcessEnv = Mockito.mock(ProcessingEnvironment.class);
        Filer mockFiler = Mockito.mock(Filer.class);
        JavaFileObject mockJavaFile = Mockito.mock(JavaFileObject.class);
        Writer mockWriter = Mockito.mock(Writer.class);
        Messager mockMessager = Mockito.mock(Messager.class);

        PowerMockito.doReturn(mockFiler).when(mockProcessEnv).getFiler();
        PowerMockito.doReturn(mockJavaFile).when(mockFiler).createSourceFile(Mockito.anyString());
        PowerMockito.doReturn(mockWriter).when(mockJavaFile).openWriter();
        PowerMockito.doNothing().when(mockWriter).write(Mockito.anyString());
        PowerMockito.doReturn(mockMessager).when(mockProcessEnv).getMessager();
        PowerMockito.doNothing().when(mockMessager).printMessage(Mockito.any(), Mockito.anyString());

        processor.init(mockProcessEnv);
        return processor;
    }
}