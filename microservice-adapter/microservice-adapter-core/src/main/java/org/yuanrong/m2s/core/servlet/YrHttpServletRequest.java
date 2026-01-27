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

import org.yuanrong.m2s.core.constants.HttpHeaderConstant;
import org.yuanrong.m2s.core.servlet.upload.YrServletFileUpload;
import org.yuanrong.m2s.core.util.AutoCloseableUtil;
import org.yuanrong.m2s.core.util.Constants;
import org.yuanrong.m2s.core.util.HttpHeaderParseUtil;
import org.yuanrong.m2s.core.util.YrHttpServletConvert;
import org.yuanrong.m2s.model.Headers;
import org.yuanrong.m2s.model.HttpHeader;
import org.yuanrong.m2s.model.YrHttpRequest;
import org.yuanrong.m2s.utils.SecurityUtils;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileItemFactory;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.servlet.AsyncContext;
import javax.servlet.DispatcherType;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletInputStream;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletMapping;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpUpgradeHandler;
import javax.servlet.http.MappingMatch;
import javax.servlet.http.Part;

/**
 * Implementation of HttpServletRequest
 *
 * @since 2025-09-01
 */
public class YrHttpServletRequest implements HttpServletRequest {
    static final String DISPATCHER_TYPE_ATTRIBUTE = "org.yuanrong.dispatchertype";

    static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.RFC_1123_DATE_TIME;

    private static final Logger LOGGER = LoggerFactory.getLogger(YrHttpServletRequest.class);

    private static final String TMP_DIR = "/tmp/";

    private static final int FORM_FIELD_VALUE_LIMIT = 1024 * 1024;

    private YrHttpRequest request;

    private Map<String, Part> namePartMap = new HashMap<>();

    private final Map<String, Object> attributes = new ConcurrentHashMap<>();

    private ServletInputStream inputStream;

    private Map<String, String> formFieldParams;

    private Collection<Part> parts = null;

    private ServletContext servletContext;

    private String servletPath = "";

    private BufferedReader bufferedReader;

    private boolean useStream = false;

    private boolean useReader = false;

    private YrHttpSession session;

    private AtomicBoolean asyncStarted = new AtomicBoolean(false);

    private String userCharacterEncoding;

    private AsyncContext asyncContext;

    private YrHttpServletResponse response;

    private YrApplicationMapping yrApplicationMapping;

    private YrServletRegistration registration;

    public YrHttpServletRequest(YrHttpRequest request) {
        this.request = request;
        this.attributes.put(DISPATCHER_TYPE_ATTRIBUTE, DispatcherType.REQUEST);
    }

    @Override
    public HttpServletMapping getHttpServletMapping() {
        if (this.yrApplicationMapping == null) {
            String pathInfo = getPathInfo();
            this.yrApplicationMapping = new YrApplicationMapping(
                new YrMappingData().requestPath(getServletPath() + pathInfo)
                    .wrapperPath(getServletPath())
                    .pathInfo(pathInfo)
                    .redirectPath(null)
                    .matchType(MappingMatch.PATH)
                    .servletName(getRegistration().getName()));
        }
        return this.yrApplicationMapping.getHttpServletMapping();
    }

    public void setServletContext(ServletContext context) {
        servletContext = context;
    }

    public void setServletPath(String servletPath) {
        this.servletPath = servletPath;
    }

    @Override
    public String getAuthType() {
        return null;
    }

    @Override
    public Cookie[] getCookies() {
        String cookieVal = getHeader(HttpHeaderConstant.COOKIE);
        if (cookieVal == null) {
            return new Cookie[0];
        }
        String[] valueArr = cookieVal.split(HttpHeaderConstant.HEADER_SEPARATOR_SEMICOLON);
        List<HttpHeader> headerList = new ArrayList<>(valueArr.length);
        for (String value : valueArr) {
            headerList.add(new HttpHeader(value, HttpHeaderConstant.HEADER_SEPARATOR_COMMA));
        }
        return headerList.stream()
            .filter(e -> e.getHeaderKey() != null
                && e.getHeaderValue() != null) // null cookie value is not allowed for Jalor sso
            .map(e -> {
                try {
                    return new Cookie(SecurityUtils.removeCrlf(e.getHeaderKey()),
                        SecurityUtils.removeCrlf(e.getHeaderValue()));
                } catch (IllegalArgumentException ex) {
                    LOGGER.warn("cookie-name is invalid, {}", SecurityUtils.replaceCrlf(ex.getMessage()));
                    return null;
                }
            })
            .filter(Objects::nonNull)
            .toArray(Cookie[]::new);
    }

    @Override
    public long getDateHeader(String name) {
        String dateString = getHeader(name);
        if (StringUtils.isBlank(dateString)) {
            return -1L;
        }
        try {
            return Instant.from(ZonedDateTime.parse(dateString, DATE_FORMATTER)).toEpochMilli();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(dateString, e);
        }
    }

    @Override
    public String getHeader(String name) {
        if (request == null || request.getMultiValueHeaders() == null) {
            return null;
        }
        List<String> v = request.getMultiValueHeaders().get(name);
        return (v == null || v.isEmpty()) ? null : v.get(0);
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
        if (request == null || request.getMultiValueHeaders() == null) {
            return Collections.emptyEnumeration();
        }
        List<String> v = request.getMultiValueHeaders().get(name);
        return (v == null || v.isEmpty()) ? Collections.emptyEnumeration() : Collections.enumeration(v);
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        if (request == null) {
            return Collections.emptyEnumeration();
        }
        Headers headers = request.getMultiValueHeaders();
        if (headers == null || headers.isEmpty()) {
            return Collections.emptyEnumeration();
        }
        return Collections.enumeration(headers.keySet());
    }

    @Override
    public int getIntHeader(String name) {
        String value = getHeader(name);
        if (StringUtils.isBlank(value)) {
            return -1;
        }
        return Integer.parseInt(value);
    }

    @Override
    public String getMethod() {
        return request.getHttpMethod();
    }

    @Override
    public String getPathInfo() {
        return decode(HttpHeaderParseUtil.normalizeURI(request.getPath()));
    }

    @Override
    public String getPathTranslated() {
        String pathInfo = request.getPath();
        if (StringUtils.isBlank(pathInfo)) {
            return null;
        }

        ServletContext tempServletContext = getServletContext();
        if (tempServletContext == null) {
            return new YrServletContext().getRealPath(pathInfo);
        }
        return tempServletContext.getRealPath(pathInfo);
    }

    @Override
    public String getContextPath() {
        return servletContext.getContextPath();
    }

    @Override
    public String getQueryString() {
        String queryString = request.getQueryString();
        // Remove first char '?' if present
        if (queryString.startsWith("?")) {
            return queryString.substring(1);
        }
        return queryString;
    }

    @Override
    public String getRemoteUser() {
        return null;
    }

    @Override
    public boolean isUserInRole(String role) {
        return false;
    }

    @Override
    public Principal getUserPrincipal() {
        return null;
    }

    @Override
    public String getRequestedSessionId() {
        return null;
    }

    @Override
    public String getRequestURI() {
        String contextPathTmp = HttpHeaderParseUtil.normalizeURI(this.getContextPath());
        String servletPathTmp = HttpHeaderParseUtil.normalizeURI(this.getServletPath());
        String requestPathTmp = HttpHeaderParseUtil.normalizeURI(request.getPath());
        return String.format("%s%s%s", contextPathTmp, servletPathTmp, requestPathTmp);
    }

    @Override
    public StringBuffer getRequestURL() {
        String scheme = this.getScheme();
        String host = getHeader(HttpHeaderConstant.HOST_HEADER_NAME);
        StringBuffer url = new StringBuffer();
        url.append(scheme);
        url.append("://");
        url.append(SecurityUtils.removeCrlf(host));
        url.append(getRequestURI());
        return url;
    }

    @Override
    public String getServletPath() {
        return this.servletPath;
    }

    @Override
    public HttpSession getSession(boolean create) {
        if (this.session != null || !create) {
            return this.session;
        }
        Object requestIDObj = getAttribute(YrHttpServletConvert.YR_REQUEST_ID);
        String requestID = "";
        if (requestIDObj instanceof String) {
            requestID = (String) requestIDObj;
        }
        if (StringUtils.isBlank(requestID)) {
            requestID = request.getRequestID();
            LOGGER.debug("new requestID {} for session", requestID);
        }
        this.session = new YrHttpSession(requestID, servletContext);
        return this.session;
    }

    @Override
    public HttpSession getSession() {
        if (this.session == null) {
            return getSession(true);
        }
        return this.session;
    }

    @Override
    public String changeSessionId() {
        HttpSession originSession = this.getSession(false);
        if (originSession == null || !(originSession instanceof YrHttpSession)) {
            throw new IllegalStateException("there is no session associated with the request");
        }
        String newID = UUID.randomUUID().toString();
        LOGGER.debug("changeSessionId from {} to {}", originSession.getId(), newID);
        this.session = new YrHttpSession(newID, (YrHttpSession) originSession);
        return newID;
    }

    @Override
    public boolean isRequestedSessionIdValid() {
        return false;
    }

    @Override
    public boolean isRequestedSessionIdFromCookie() {
        return false;
    }

    @Override
    public boolean isRequestedSessionIdFromURL() {
        return false;
    }

    @Override
    public boolean isRequestedSessionIdFromUrl() {
        return false;
    }

    @Override
    public boolean authenticate(HttpServletResponse response) throws IOException, ServletException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void login(String username, String password) throws ServletException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void logout() throws ServletException {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<Part> getParts() throws IOException, ServletException {
        return getMultipartFormParts();
    }

    @Override
    public Part getPart(String name) {
        for (Part part : getMultipartFormParts()) {
            if (name.equals(part.getName())) {
                return part;
            }
        }
        return null;
    }

    /**
     * Get multipartFormParts, not private for UT
     *
     * @return /multiPart data type map
     */
    Collection<Part> getMultipartFormParts() {
        if (parts != null) {
            return parts;
        }

        if (!YrServletFileUpload.isMultipartContent(this.request)) {
            parts = new ArrayList<>(1);
            return parts;
        }

        parts = new ArrayList<>(1);
        formFieldParams = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        parseParts();

        return parts;
    }

    /**
     * get parts from inputStream
     */
    private void parseParts() {
        try {
            FileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);
            List<FileItem> fileItems = upload.parseRequest(this);
            if (fileItems == null || fileItems.isEmpty()) {
                LOGGER.info("parse request inputStream get empty fileItem");
                return;
            }
            for (FileItem item : fileItems) {
                YrRequestPart part = new YrRequestPart(item);
                part.setName(item.getFieldName());
                if (item.isFormField()) {
                    String fromFieldValue = getFormFieldValue(item);
                    formFieldParams.put(part.getName(), fromFieldValue);
                }
                parts.add(part);
                savePart(part);
            }
        } catch (IOException | FileUploadException e) {
            LOGGER.error("parse parts exception: ", e);
        }
    }

    private String getFormFieldValue(FileItem item) throws IOException {
        StringBuilder stringBuilder = new StringBuilder();
        try (InputStream input = item.getInputStream();
            BufferedReader buffer = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            int size = 0;
            while ((line = buffer.readLine()) != null && size < FORM_FIELD_VALUE_LIMIT) {
                size += line.length();
                stringBuilder.append(line);
            }
        }
        return stringBuilder.toString();
    }

    private void savePart(Part part) {
        String suffix = getSuffix(FilenameUtils.getName(part.getSubmittedFileName()));
        String newFileName = UUID.randomUUID() + suffix;
        Path path = Paths.get(TMP_DIR + newFileName);
        namePartMap.put(TMP_DIR + newFileName, part);
        try (InputStream input = part.getInputStream(); OutputStream output = Files.newOutputStream(path)) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            LOGGER.error("save part exception: ", e);
        }
    }

    /**
     * get suffix of a file, not private for UT
     *
     * @param name filename
     * @return suffix
     */
    String getSuffix(String name) {
        if (StringUtils.isEmpty(name)) {
            return "";
        }
        int index = name.lastIndexOf('.');
        if (index == -1) {
            return "";
        }
        return name.substring(index);
    }

    /**
     * delete upload file
     */
    private void deleteTmpFile() {
        for (Map.Entry<String, Part> entry : namePartMap.entrySet()) {
            String name = entry.getKey();
            File file = new File(name);
            boolean deleted = true;
            if (file.exists()) {
                deleted = file.delete();
            }
            if (!deleted) {
                LOGGER.error("failed to delete file {}", SecurityUtils.replaceCrlf(name));
            }
        }
    }

    @Override
    public <T extends HttpUpgradeHandler> T upgrade(Class<T> handlerClass) throws IOException, ServletException {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object getAttribute(String name) {
        return attributes.get(name);
    }

    @Override
    public Enumeration<String> getAttributeNames() {
        return Collections.enumeration(attributes.keySet());
    }

    @Override
    public String getCharacterEncoding() {
        String contextType = getHeader(HttpHeaderConstant.CONTENT_TYPE);
        String result = "";
        if (StringUtils.isBlank(contextType) && StringUtils.isNotBlank(userCharacterEncoding)) {
            result = userCharacterEncoding;
        } else {
            result = HttpHeaderParseUtil.getCharsetOfContentType(contextType)
                .orElse(YrHttpServletConvert.DEFAULT_CONTENT_CHARSET);
        }
        return result;
    }

    @Override
    public void setCharacterEncoding(String env) {
        String currentContentType = getHeader(HttpHeaderConstant.CONTENT_TYPE);
        if (StringUtils.isBlank(currentContentType)) {
            LOGGER.debug("Called set character encoding to {} on a request without a content type. "
                + "Character encoding will not be set", SecurityUtils.replaceCrlf(env));
            this.userCharacterEncoding = env;
            return;
        }
        Optional<String> optional = HttpHeaderParseUtil.appendCharacterEncoding(currentContentType, env);
        if (optional.isPresent()) {
            request.getMultiValueHeaders().putSingle(HttpHeaderConstant.CONTENT_TYPE, optional.get());
        }
    }

    @Override
    public int getContentLength() {
        String headerVal = getHeader(HttpHeaderConstant.CONTENT_LENGTH);
        if (headerVal == null) {
            return -1;
        }
        Long length = Long.parseLong(headerVal);
        if (length <= Integer.MAX_VALUE) {
            return length.intValue();
        }
        return -1;
    }

    @Override
    public long getContentLengthLong() {
        String headerVal = getHeader(HttpHeaderConstant.CONTENT_LENGTH);
        if (headerVal == null) {
            return -1;
        }
        return Long.parseLong(headerVal);
    }

    @Override
    public String getContentType() {
        String contentType = this.getHeader(HttpHeaderConstant.CONTENT_TYPE);
        return StringUtils.isBlank(contentType) ? null : contentType;
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        if (useReader) {
            throw new IllegalStateException("getReader already called");
        }
        useStream = true;
        if (inputStream == null) {
            this.inputStream = new YrServletInputStream(request.getBody(), request.isBase64Encoded(),
                this.getCharacterEncoding());
        }
        return inputStream;
    }

    @Override
    public String getParameter(String name) {
        List<String> v = request.getQueryStringParameters().get(name);
        if (v != null && !v.isEmpty()) {
            return v.get(0);
        }
        if (formFieldParams != null && formFieldParams.get(name) != null) {
            return formFieldParams.get(name);
        }
        return null;
    }

    @Override
    public Enumeration<String> getParameterNames() {
        Set<String> params = request.getQueryStringParameters().keySet();
        if (formFieldParams == null || formFieldParams.isEmpty()) {
            return Collections.enumeration(params);
        }
        Set<String> formParam = formFieldParams.keySet();
        Set<String> result = new TreeSet<>();
        result.addAll(params);
        result.addAll(formParam);
        return Collections.enumeration(result);
    }

    @Override
    public String[] getParameterValues(String name) {
        List<String> parameterValueList = request.getQueryStringParameters().get(name);
        List<String> formParamList = null;
        if (formFieldParams != null && formFieldParams.get(name) != null) {
            formParamList = Collections.singletonList(formFieldParams.get(name));
        }

        if (parameterValueList == null && formParamList == null) {
            return null;
        }

        List<String> result = new ArrayList<>();
        if (parameterValueList != null) {
            result.addAll(parameterValueList);
        }
        if (formParamList != null) {
            result.addAll(formParamList);
        }

        return result.toArray(new String[0]);
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, List<String>> params = request.getQueryStringParameters();
        Map<String, String[]> parameterMap = new HashMap<>(params.size());
        for (Map.Entry<String, List<String>> entry : params.entrySet()) {
            parameterMap.put(entry.getKey(), entry.getValue().toArray(new String[0]));
        }
        if (formFieldParams != null) {
            for (Map.Entry<String, String> entry : formFieldParams.entrySet()) {
                parameterMap.put(entry.getKey(), new String[] {entry.getValue()});
            }
        }
        return parameterMap;
    }

    @Override
    public String getProtocol() {
        return System.getProperty(Constants.X_YR_PROTOCOL, HttpHeaderConstant.HTTP_PROTOCOL);
    }

    @Override
    public String getScheme() {
        String configScheme = System.getProperty(Constants.X_YR_SCHEMA, Constants.HTTP_CONSTANT);
        String scheme = this.getHeader(HttpHeaderConstant.PROTOCOL_HEADER_NAME);
        if (StringUtils.isBlank(scheme)) {
            return configScheme;
        }
        String[] schemeArray = scheme.split(HttpHeaderConstant.HEADER_SEPARATOR_COMMA);
        return schemeArray[schemeArray.length - 1];
    }

    @Override
    public String getServerName() {
        String configServerName = System.getProperty(Constants.X_YR_SERVER_NAME, Constants.YR_DOMAIN_NAME);
        String serverName = this.getHeader(HttpHeaderConstant.HOST_HEADER_NAME);
        if (StringUtils.isBlank(serverName)) {
            return configServerName;
        }
        String[] serverNames = StringUtils.split(serverName, Constants.SEPARATOR_COLON);
        return serverNames[0];
    }

    @Override
    public int getServerPort() {
        String configPort = System.getProperty(Constants.X_YR_SERVER_PORT);
        int defaultPort = 80;
        if (!StringUtils.isBlank(configPort)) {
            defaultPort = Integer.parseInt(configPort);
        }
        String serverPort = this.getHeader(HttpHeaderConstant.PORT_HEADER_NAME);
        if (StringUtils.isBlank(serverPort)) {
            return defaultPort;
        }
        // Choose the first port.
        String[] ports = StringUtils.split(serverPort.replaceAll("\\D+", HttpHeaderConstant.HEADER_SEPARATOR_COMMA),
            HttpHeaderConstant.HEADER_SEPARATOR_COMMA);
        if (ports.length == 0 || !StringUtils.isNumeric(ports[ports.length - 1])) {
            return defaultPort;
        }
        return Integer.parseInt(ports[ports.length - 1]);
    }

    @Override
    public BufferedReader getReader() throws IOException {
        if (useStream) {
            throw new IllegalStateException("getInputStream already called");
        }
        useReader = true;
        if (this.bufferedReader == null) {
            String encoding = getCharacterEncoding();
            if (StringUtils.isBlank(encoding)) {
                encoding = StandardCharsets.UTF_8.name();
            }
            YrServletInputStream servletInputStream = new YrServletInputStream(request.getBody(),
                request.isBase64Encoded(), encoding);
            this.bufferedReader = new BufferedReader(
                new InputStreamReader(servletInputStream.getBodyStream(), encoding));
        }
        return this.bufferedReader;
    }

    @Override
    public String getRemoteAddr() {
        String configRemoteAddr = System.getProperty(Constants.X_YR_REMOTE_ADDRESS, "127.0.0.1");
        String remoteAddrInfo = this.getHeader(HttpHeaderConstant.REMOTE_ADDR_HEADER_NAME);
        if (StringUtils.isBlank(remoteAddrInfo)) {
            return configRemoteAddr;
        }
        String[] remoteAddrInfos = StringUtils.split(remoteAddrInfo, Constants.SEPARATOR_COLON);
        return remoteAddrInfos[0];
    }

    @Override
    public String getRemoteHost() {
        String configRemoteHost = System.getProperty(Constants.X_YR_REMOTE_HOST, "localhost");
        String remoteHostInfo = this.getHeader(HttpHeaderConstant.REMOTE_HOST_HEADER_NAME);
        if (StringUtils.isBlank(remoteHostInfo)) {
            return configRemoteHost;
        }
        // divide scheme、host and port
        String[] remoteHostInfos = StringUtils.split(remoteHostInfo.replace("//", ""), Constants.SEPARATOR_COLON);
        if (remoteHostInfos.length < 2 || StringUtils.isBlank(remoteHostInfos[1])) {
            return configRemoteHost;
        }

        return remoteHostInfos[1];
    }

    @Override
    public void setAttribute(String name, Object o) {
        if (o == null) {
            // If the object passed in is null,
            // the effect is the same as calling removeAttribute.
            attributes.remove(name);
        } else {
            attributes.put(name, o);
        }
    }

    @Override
    public void removeAttribute(String name) {
        attributes.remove(name);
    }

    @Override
    public Locale getLocale() {
        Enumeration<Locale> locales = getLocales();
        if (locales.hasMoreElements()) {
            return locales.nextElement();
        } else {
            return Locale.getDefault();
        }
    }

    @Override
    public Enumeration<Locale> getLocales() {
        List<Locale> locales = new ArrayList<>();
        List<HttpHeader> headerList = new ArrayList<>();

        String localesValue = getHeader(HttpHeaderConstant.ACCEPT_LANGUAGE);
        if (StringUtils.isBlank(localesValue)) {
            locales.add(Locale.getDefault());
            return Collections.enumeration(locales);
        } else {
            String[] valueArr = localesValue.split(HttpHeaderConstant.HEADER_SEPARATOR_COMMA);
            for (String value : valueArr) {
                headerList.add(new HttpHeader(value, HttpHeaderConstant.HEADER_SEPARATOR_SEMICOLON));
            }
        }
        if (headerList.isEmpty()) {
            locales.add(Locale.getDefault());
        } else {
            headerList.sort(
                (o1, o2) -> BigDecimal.valueOf(o2.getPriority()).compareTo(BigDecimal.valueOf(o1.getPriority())));
            for (HttpHeader localeHeader : headerList) {
                locales.add(new Locale(localeHeader.getHeaderValue()));
            }
        }

        return Collections.enumeration(locales);
    }

    @Override
    public boolean isSecure() {
        return Constants.HTTPS_CONSTANT.equals(this.getScheme());
    }

    @Override
    public RequestDispatcher getRequestDispatcher(String path) {
        if (this.getServletContext() == null) {
            LOGGER.error("Error occurred when getRequestDispatcher, servletContext null");
            return null;
        }
        return this.getServletContext().getRequestDispatcher(path);
    }

    @Override
    @Deprecated
    public String getRealPath(String path) {
        if (this.getServletContext() == null) {
            LOGGER.error("Error occurred when getRealPath, servletContext null");
            return null;
        }
        try {
            return this.getServletContext().getRealPath(path);
        } catch (IllegalArgumentException e) {
            LOGGER.error("Error occurred when get Real Path.", e);
            return null;
        }
    }

    @Override
    public int getRemotePort() {
        return Integer.parseInt(System.getProperty(Constants.X_YR_REMOTE_PORT, "0"));
    }

    @Override
    public String getLocalName() {
        return System.getProperty(Constants.X_YR_LOCAL_NAME, Constants.YR_DOMAIN_NAME);
    }

    @Override
    public String getLocalAddr() {
        return System.getProperty(Constants.X_YR_LOCAL_ADDRESS, "127.0.0.1");
    }

    @Override
    public int getLocalPort() {
        return Integer.parseInt(System.getProperty(Constants.X_YR_LOCAL_PORT, "80"));
    }

    @Override
    public ServletContext getServletContext() {
        return this.servletContext;
    }

    @Override
    public AsyncContext startAsync() throws IllegalStateException {
        if (asyncStarted.getAndSet(true)) {
            throw new IllegalStateException("Async already started");
        }
        this.asyncContext = new YrAsyncContext(this, response);
        setAttribute(DISPATCHER_TYPE_ATTRIBUTE, DispatcherType.ASYNC);
        return asyncContext;
    }

    @Override
    public AsyncContext startAsync(ServletRequest servletRequest, ServletResponse servletResponse)
        throws IllegalStateException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isAsyncStarted() {
        return asyncStarted.get();
    }

    @Override
    public boolean isAsyncSupported() {
        return true;
    }

    @Override
    public AsyncContext getAsyncContext() {
        if (!asyncStarted.get()) {
            throw new IllegalStateException("Async not started");
        }
        return asyncContext;
    }

    @Override
    public DispatcherType getDispatcherType() {
        Object type = getAttribute(DISPATCHER_TYPE_ATTRIBUTE);
        if (type == null) {
            return null;
        }
        if (type instanceof DispatcherType) {
            return (DispatcherType) type;
        }
        return DispatcherType.REQUEST;
    }

    @Override
    public String toString() {
        return "YrHttpServletRequest{" + "request=" + request + '}';
    }

    /**
     * Get this request related {@link YrServletRegistration}.
     *
     * @return {@link YrServletRegistration}.
     */
    public YrServletRegistration getRegistration() {
        return this.registration;
    }

    /**
     * Set this request related {@link YrServletRegistration}.
     *
     * @param registration {@link YrServletRegistration}.
     */
    public void setRegistration(YrServletRegistration registration) {
        this.registration = registration;
    }

    public void setResponse(YrHttpServletResponse response) {
        this.response = response;
    }

    public YrHttpServletResponse getResponse() {
        return this.response;
    }

    /**
     * Set this request formFieldParams
     *
     * @param formFieldParams formFieldParams
     */
    public void setFormFieldParams(Map<String, String> formFieldParams) {
        this.formFieldParams = formFieldParams;
    }

    /**
     * recycle resources by closing streams and deleting temporary files.
     */
    public void recycle() {
        deleteTmpFile();
        List<AutoCloseable> closeableList = new ArrayList<>();
        if (this.inputStream instanceof YrServletInputStream) {
            YrServletInputStream yrServletInputStream = (YrServletInputStream) this.inputStream;
            closeableList.add(yrServletInputStream.getBodyStream());
        }
        closeableList.add(this.inputStream);
        closeableList.add(this.bufferedReader);
        AutoCloseableUtil.close(closeableList);
    }

    // not private for UT
    String decode(String str) {
        try {
            return URLDecoder.decode(str, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException ex) {
            LOGGER.error("[{}]Could not decode {}", request.getFunctionContext().getTraceID(),
                SecurityUtils.replaceCrlf(str));
            return str;
        }
    }

    public void setInputStream(ServletInputStream inputStream) {
        this.inputStream = inputStream;
    }

    public YrHttpRequest getYrHttpRequest() {
        return this.request;
    }
}
