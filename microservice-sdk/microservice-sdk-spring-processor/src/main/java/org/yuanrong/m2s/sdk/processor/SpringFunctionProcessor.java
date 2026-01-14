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
import org.yuanrong.m2s.sdk.api.Handler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Writer;
import java.lang.annotation.Annotation;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import javax.tools.Diagnostic;
import javax.tools.JavaFileObject;

/**
 * Generate java source file.
 * <p>Function entry class is 'org.yuanrong.m2s.function.Handler'.
 * <p>If an exception occurs, logs are recorded instead of being thrown.
 *
 * @since 2023/6/20
 */
@SupportedAnnotationTypes("*")
@SupportedSourceVersion(SourceVersion.RELEASE_8)
public class SpringFunctionProcessor extends AbstractProcessor {
    private Messager messager;

    private Filer filer;

    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        this.messager = processingEnv.getMessager();
        this.filer = processingEnv.getFiler();
        super.init(processingEnv);
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment env) {
        try {
            List<Element> functionHandlerList = findFunctionHandler(env);
            for (Element element : functionHandlerList) {
                String classText = buildClassText(env, element);
                if (Objects.equals(classText, "")) {
                    return true;
                }
                writeFile(classText, getFuncEntryName(element));
            }
        } catch (IOException e) {
            this.messager.printMessage(Diagnostic.Kind.WARNING, e.getMessage());
        }
        return true;
    }

    private String buildClassText(RoundEnvironment env, Element element) {
        String classText = buildXmlClassText(env, element);
        if (Objects.equals(classText, "")) {
            classText = buildAnnotationClassText(env, element);
        }
        return classText;
    }

    private List<Element> findFunctionHandler(RoundEnvironment env) {
        return env.getElementsAnnotatedWith(FunctionHandler.class)
            .stream()
            .filter(element -> element.getKind() == ElementKind.CLASS)
            .collect(Collectors.toList());
    }

    private String buildXmlClassText(RoundEnvironment env, Element element) {
        List<String> configResources = proceedXml(env);
        if (configResources.isEmpty()) {
            return "";
        }
        String xmlText = "";
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
            Objects.requireNonNull(Handler.class.getClassLoader().getResourceAsStream("xml.template")),
            StandardCharsets.UTF_8))) {
            xmlText = reader.lines().map(originText -> {
                if (originText.contains("${FunctionHandlerName}")) {
                    return buildClassNameLine(originText, getFuncEntryName(element));
                }
                if (originText.contains("${FunctionHandlerClassName}")) {
                    return buildGetFunctionBeanLine(originText, getBeanName(element));
                }
                if (originText.contains("${LoadConfigResources}")) {
                    return buildLines(configResources, replaceText -> getLoadResourceLine(originText, replaceText));
                }
                return originText;
            }).collect(Collectors.joining(System.lineSeparator()));
        } catch (IOException e) {
            this.messager.printMessage(Diagnostic.Kind.WARNING, e.getMessage());
        }
        return xmlText;
    }

    private String getBeanName(Element element) {
        FunctionHandler annotation = element.getAnnotation(FunctionHandler.class);
        if (annotation == null || annotation.value().isEmpty()) {
            return firstToLowerCase(element.getSimpleName().toString());
        }
        return annotation.value();
    }

    private String getFuncEntryName(Element element) {
        FunctionHandler annotation = element.getAnnotation(FunctionHandler.class);
        if (annotation == null || annotation.value().isEmpty()) {
            return element.getSimpleName().toString() + "Handler";
        }
        return annotation.value() + "Handler";
    }

    private String buildGetFunctionBeanLine(String originText, String className) {
        return originText.replace("${FunctionHandlerClassName}", className);
    }

    private String buildClassNameLine(String originText, String customClassName) {
        return originText.replace("${FunctionHandlerName}", customClassName);
    }

    private void writeFile(String annotationText, String handlerName) throws IOException {
        JavaFileObject filerSourceFile = this.filer.createSourceFile("org.yuanrong.m2s.function." + handlerName);
        try (Writer writer = filerSourceFile.openWriter()) {
            writer.write(annotationText);
        } catch (Exception e) {
            try {
                filerSourceFile.delete();
            } catch (Exception ex) {
                this.messager.printMessage(Diagnostic.Kind.WARNING, ex.getMessage());
            }
            this.messager.printMessage(Diagnostic.Kind.WARNING, e.getMessage());
        }
    }

    private String buildAnnotationClassText(RoundEnvironment env, Element element) {
        List<String> configClasses = proceedConfig(env);
        if (configClasses.isEmpty()) {
            return "";
        }
        String annotationText = "";
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
            Objects.requireNonNull(Handler.class.getClassLoader().getResourceAsStream("annotation.template")),
            StandardCharsets.UTF_8))) {
            annotationText = reader.lines().map(originText -> {
                if (originText.contains("${ImportClasses}")) {
                    return buildLines(configClasses, replaceText -> getImportLine(originText, replaceText));
                }
                if (originText.contains("${RegisterConfigs}")) {
                    return buildLines(configClasses, replaceText -> getRegisterConfigLine(originText, replaceText));
                }
                if (originText.contains("${FunctionHandlerName}")) {
                    return buildClassNameLine(originText, getFuncEntryName(element));
                }
                if (originText.contains("${FunctionHandlerClassName}")) {
                    return buildGetFunctionBeanLine(originText, getBeanName(element));
                }
                return originText;
            }).collect(Collectors.joining(System.lineSeparator()));
        } catch (IOException e) {
            this.messager.printMessage(Diagnostic.Kind.WARNING, e.getMessage());
        }
        return annotationText;
    }

    private String firstToLowerCase(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        char[] charArray = str.toCharArray();
        charArray[0] = Character.toLowerCase(charArray[0]);
        return String.valueOf(charArray);
    }

    private String buildLines(Collection<String> replaceTextList, Function<String, String> function) {
        return replaceTextList.stream().map(function).collect(Collectors.joining(System.lineSeparator()));
    }

    private String getLoadResourceLine(String originText, String replaceText) {
        return originText.replace("${LoadConfigResources}", "ctx.load(\"" + replaceText + "\");");
    }

    private String getRegisterConfigLine(String originText, String replaceText) {
        return originText.replace("${RegisterConfigs}", "ctx.register(" + replaceText + ".class);");
    }

    private String getImportLine(String originText, String replaceText) {
        return originText.replace("${ImportClasses}", "import " + replaceText + ";");
    }

    private List<String> proceedConfig(RoundEnvironment env) {
        Class<? extends Annotation> clazz = null;
        try {
            clazz = (Class<? extends Annotation>) Class.forName("org.springframework.context.annotation.Configuration");
        } catch (ClassNotFoundException e) {
            this.messager.printMessage(Diagnostic.Kind.WARNING, "Can not find 'Configuration' annotation.");
            return Collections.emptyList();
        }
        Set<? extends Element> configurations = env.getElementsAnnotatedWith(clazz);
        return configurations.stream()
            .filter(element -> element.getKind() == ElementKind.CLASS)
            .map(Element::asType)
            .map(TypeMirror::toString)
            .collect(Collectors.toList());
    }

    private List<String> proceedXml(RoundEnvironment env) {
        Set<? extends Element> configurations = env.getElementsAnnotatedWith(ConfigResource.class);
        return configurations.stream()
            .filter(element -> element.getKind() == ElementKind.CLASS)
            .map(element -> element.getAnnotation(ConfigResource.class))
            .flatMap(configResource -> Arrays.stream(configResource.value()))
            .collect(Collectors.toList());
    }
}