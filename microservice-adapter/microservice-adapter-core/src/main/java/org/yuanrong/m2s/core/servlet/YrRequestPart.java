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

package org.yuanrong.m2s.core.servlet;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.ParameterParser;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;

import javax.servlet.http.Part;

/**
 * multipart/form-data data type
 *
 * @since 2024/7/01
 */
public class YrRequestPart implements Part {
    private static final Logger LOGGER = LoggerFactory.getLogger(YrRequestPart.class);
    private FileItem fileItem;
    private String name;
    private String location = "/tmp/";
    private String contentPos = "Content-Disposition";
    private String formData = "form-data";
    private String attachment = "attachment";
    private String fileNameKey = "filename";

    public YrRequestPart(FileItem fileItem) {
        this.fileItem = fileItem;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        if (fileItem == null) {
            return null;
        }
        return fileItem.getInputStream();
    }

    @Override
    public String getContentType() {
        if (fileItem == null) {
            return null;
        }
        return fileItem.getContentType();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getSubmittedFileName() {
        String fileName = null;
        String contentDisposition = this.getHeader(contentPos);
        if (contentDisposition != null) {
            String cdl = contentDisposition.toLowerCase(Locale.ENGLISH);
            if (cdl.startsWith(formData) || cdl.startsWith(attachment)) {
                ParameterParser paramParser = new ParameterParser();
                paramParser.setLowerCaseNames(true);
                Map<String, String> params = paramParser.parse(contentDisposition, ';');
                fileName = params.get(fileNameKey);
                if (fileName != null) {
                    if (fileName.indexOf('\\') > -1) {
                        fileName = unquote(fileName.trim());
                    } else {
                        fileName = fileName.trim();
                    }
                } else {
                    fileName = "";
                }
            }
        }
        return fileName;
    }

    @Override
    public long getSize() {
        if (fileItem == null) {
            return 0L;
        }
        return this.fileItem.getSize();
    }

    @Override
    public void write(String fileName) throws IOException {
        File file = new File(FilenameUtils.getName(fileName));
        if (!file.isAbsolute()) {
            file = new File(this.location, FilenameUtils.getName(fileName));
        } else {
            LOGGER.error("write part to /tmp directory error, permission denied");
            throw new IOException("file directory is not allowed");
        }
        try {
            this.fileItem.write(file);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @Override
    public void delete() throws IOException {
        if (fileItem == null) {
            return;
        }
        fileItem.delete();
    }

    @Override
    public String getHeader(String s) {
        if (fileItem instanceof DiskFileItem) {
            return fileItem.getHeaders().getHeader(s);
        }
        return null;
    }

    @Override
    public Collection<String> getHeaders(String s) {
        if (fileItem instanceof DiskFileItem) {
            LinkedHashSet<String> headers = new LinkedHashSet<>();
            Iterator<String> iter = fileItem.getHeaders().getHeaders(s);
            while (iter.hasNext()) {
                headers.add(iter.next());
            }
            return headers;
        }
        return Collections.emptyList();
    }

    @Override
    public Collection<String> getHeaderNames() {
        if (fileItem instanceof DiskFileItem) {
            LinkedHashSet<String> names = new LinkedHashSet<>();
            Iterator<String> iter = fileItem.getHeaders().getHeaderNames();
            while (iter.hasNext()) {
                names.add(iter.next());
            }
            return names;
        }
        return Collections.emptyList();
    }

    /**
     * remove escape character and quotes
     *
     * @param input input string
     * @return result string
     */
    public static String unquote(String input) {
        if (input == null || input.length() < 2) {
            return input;
        }

        int start;
        int end;

        if (input.charAt(0) == '"') {
            start = 1;
            end = input.length() - 1;
        } else {
            start = 0;
            end = input.length();
        }

        StringBuilder result = new StringBuilder();
        for (int i = start; i < end; i++) {
            char c = input.charAt(i);
            if (input.charAt(i) == '\\') {
                i++;
                if (i == end) {
                    return "";
                }
                result.append(input.charAt(i));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}
