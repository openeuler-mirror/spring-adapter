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

package com.yuanrong.m2s.core.servlet;

import com.yuanrong.m2s.core.State;
import com.yuanrong.m2s.core.util.Constants;
import com.yuanrong.m2s.core.util.RequestUtil;
import com.yuanrong.m2s.exception.FunctionRuntimeException;
import com.yuanrong.m2s.model.YrHttpRequest;
import com.yuanrong.m2s.utils.SecurityUtils;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Enumeration;
import java.util.EventListener;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

import javax.activation.MimetypesFileTypeMap;
import javax.servlet.Filter;
import javax.servlet.FilterRegistration;
import javax.servlet.MultipartConfigElement;
import javax.servlet.RequestDispatcher;
import javax.servlet.Servlet;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextAttributeEvent;
import javax.servlet.ServletContextAttributeListener;
import javax.servlet.ServletContextListener;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration;
import javax.servlet.ServletRequestAttributeListener;
import javax.servlet.ServletRequestListener;
import javax.servlet.SessionCookieConfig;
import javax.servlet.SessionTrackingMode;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.descriptor.JspConfigDescriptor;
import javax.servlet.http.HttpSessionAttributeListener;
import javax.servlet.http.HttpSessionIdListener;
import javax.servlet.http.HttpSessionListener;

/**
 * The YrServletContext is an only implementation of a ServletContext in serverless case.
 *
 * @since 2021/12/21
 */
public class YrServletContext implements ServletContext {
    /**
     * The major version servlet api
     */
    public static final int SERVLET_API_MAJOR_VERSION = 4;

    /**
     * The minor version servlet api
     */
    public static final int SERVLET_API_MINOR_VERSION = 0;

    /**
     * The server info, which value is used to {@link ServletContext#getServerInfo()}
     */
    public static final String SERVER_INFO = "yuanrong" + "/" + SERVLET_API_MAJOR_VERSION + "."
        + SERVLET_API_MINOR_VERSION;

    private static final String VIRTUAL_SERVER_NAME = "yuanrong/serverless";

    private static final Logger LOGGER = LoggerFactory.getLogger(YrServletContext.class);

    private static final String TEMP_WEB_DIR_PREFIX = "yrContext.";

    private static final List<Class<? extends EventListener>> SUPPORTED_EVENT_LISTENER;

    private static final List<Class<? extends EventListener>> SUPPORTED_LISTENER;

    static {
        SUPPORTED_EVENT_LISTENER = Collections.unmodifiableList(
            Arrays.asList(ServletContextAttributeListener.class, ServletRequestListener.class,
                ServletRequestAttributeListener.class, HttpSessionIdListener.class,
                HttpSessionAttributeListener.class));
        List<Class<? extends EventListener>> supportedListener = new ArrayList<>(SUPPORTED_EVENT_LISTENER);
        supportedListener.add(ServletContextListener.class);
        supportedListener.add(HttpSessionListener.class);
        SUPPORTED_LISTENER = Collections.unmodifiableList(supportedListener);
    }

    /**
     * The state of YrServletContext, some properties can be changed only at NEW or INITIALIZING state
     */
    public final AtomicReference<State> state = new AtomicReference<>(State.NEW);

    private Map<String, Object> attributes;

    private Map<String, String> initParameters;

    private MimetypesFileTypeMap mimeTypes;

    private String tempWebDir;

    private ServletMapper servletMapper;

    private String contextPath = "";

    private String displayName;

    private String requestEncoding;

    private String responseEncoding;

    private int sessionTimeout = 30; // unit in minute

    private final SessionCookieConfig sessionCookieConfig;

    private Set<SessionTrackingMode> sessionTrackingModes;

    private Set<SessionTrackingMode> defaultSessionTrackingModes;

    private Set<SessionTrackingMode> supportedSessionTrackingModes;

    private boolean isNewServletContextListenerAllowed = true;

    private final List<Object> applicationEventListenersList = new CopyOnWriteArrayList<>();

    private final List<Object> applicationLifecycleListenersList = new CopyOnWriteArrayList<>();

    private boolean isSupportCookies = true;

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    private YrWebContext yrWebContext;

    private final Map<String, FilterWrapper> filters = new ConcurrentHashMap<>();

    /**
     * The constructor of YrServletContext
     */
    public YrServletContext() {
        this.attributes = new ConcurrentHashMap<>();
        this.initParameters = new ConcurrentHashMap<>();
        this.servletMapper = new ServletMapper();
        this.sessionCookieConfig = new YrSessionCookieConfig(this);
        populateSessionTrackingModes();
    }

    public void setYrWebContext(YrWebContext yrWebContext) {
        this.yrWebContext = yrWebContext;
    }

    public YrWebContext getYrWebContext() {
        return yrWebContext;
    }

    Map<String, FilterWrapper> getFilters() {
        return filters;
    }

    @Override
    public String getContextPath() {
        return this.contextPath;
    }

    /**
     * Set context path.
     *
     * @param contextPath {@linkplain String context path}.
     */
    public void setContextPath(String contextPath) {
        this.contextPath = contextPath;
    }

    @Override
    public ServletContext getContext(String uriPath) {
        return this;
    }

    @Override
    public int getMajorVersion() {
        return SERVLET_API_MAJOR_VERSION;
    }

    @Override
    public int getMinorVersion() {
        return SERVLET_API_MINOR_VERSION;
    }

    @Override
    public int getEffectiveMajorVersion() {
        return SERVLET_API_MAJOR_VERSION;
    }

    @Override
    public int getEffectiveMinorVersion() {
        return SERVLET_API_MINOR_VERSION;
    }

    @Override
    public String getMimeType(String file) {
        if (file == null || !file.contains(".")) {
            return null;
        }
        if (mimeTypes == null) {
            mimeTypes = new MimetypesFileTypeMap();
        }
        return mimeTypes.getContentType(file);
    }

    @Override
    public Set<String> getResourcePaths(String path) {
        Optional<String> pathOpt = getNormalizedPath(path);
        if (!pathOpt.isPresent()) {
            return null;
        }
        String normalizedPath = pathOpt.get();
        Optional<File> baseDir = getBaseDir(normalizedPath);
        if (!baseDir.isPresent()) {
            return null;
        }

        File[] files = baseDir.get().listFiles();
        if (files == null) {
            return null;
        }
        Set<String> result = new HashSet<>(files.length);
        for (File file : files) {
            StringBuilder sb = new StringBuilder(normalizedPath);
            if (normalizedPath.charAt(normalizedPath.length() - 1) != Constants.FORWARD_SLASH) {
                sb.append(Constants.FORWARD_SLASH);
            }
            sb.append(file.getName());
            if (file.isDirectory()) {
                sb.append(Constants.FORWARD_SLASH);
            }
            result.add(sb.toString());
        }
        return result;
    }

    private static Optional<String> getNormalizedPath(String path) {
        if (path == null) {
            return Optional.empty();
        }

        if (!path.startsWith("/")) {
            throw new IllegalArgumentException(SecurityUtils.replaceCrlf(
                String.format(Locale.ROOT, "Path [%s] does not start with a \"%c\" character", path,
                    Constants.FORWARD_SLASH)));
        }

        Optional<String> pathOpt = RequestUtil.normalize(path, File.separatorChar == Constants.BACKSLASH);
        if (!pathOpt.isPresent() || !pathOpt.get().startsWith("/")) {
            throw new IllegalArgumentException(
                String.format(Locale.ROOT, "The resource path [%s] has been normalized to [%s] which is not valid",
                    path, pathOpt.orElse("null")));
        }
        return pathOpt;
    }

    private static Optional<File> getBaseDir(String pathParam) {
        String path = pathParam;
        if ("/".equals(path)) {
            path = "";
        }
        String codeRoot = System.getProperty(Constants.RUNTIME_CODE_ROOT, Constants.DEFAULT_RUNTIME_CODE_ROOT);

        File baseFile = null;
        try {
            Optional<String> pathOpt = RequestUtil.normalize(codeRoot, File.separatorChar == Constants.BACKSLASH);
            if (!pathOpt.isPresent()) {
                return Optional.empty();
            }
            baseFile = FileUtils.getFile(pathOpt.get(), path).getCanonicalFile();
        } catch (FileNotFoundException ex) {
            LOGGER.error("Invalid resource directory.");
            return Optional.empty();
        } catch (IOException ex) {
            LOGGER.error("Invalid resource directory, exception message is {}.",
                SecurityUtils.replaceCrlf(ex.getMessage()));
            return Optional.empty();
        }
        if (path.endsWith("/") && baseFile.isFile()) {
            return Optional.empty();
        }
        if (!baseFile.canRead()) {
            return Optional.empty();
        }
        return Optional.of(baseFile);
    }

    @Override
    public URL getResource(String path) {
        return this.getClass().getResource(path);
    }

    @Override
    public InputStream getResourceAsStream(String path) {
        return this.getClass().getResourceAsStream(path);
    }

    @Override
    public RequestDispatcher getRequestDispatcher(String path) {
        Optional<YrServletRegistration> servlet = servletMapper.findServletRegByPath(path);
        if (!servlet.isPresent()) {
            LOGGER.error("Can't find the matched servlet for path:{}", SecurityUtils.replaceCrlf(path));
            return null;
        }
        return new YrRequestDispatcher(this, servlet.get().getServlet());
    }

    @Override
    public RequestDispatcher getNamedDispatcher(String name) {
        Optional<YrServletRegistration> servlet = servletMapper.findServletRegByName(name);
        if (!servlet.isPresent()) {
            LOGGER.error("Can't find the matched servlet for name:{}", SecurityUtils.replaceCrlf(name));
            return null;
        }
        return new YrRequestDispatcher(this, servlet.get().getServlet());
    }

    @Override
    @Deprecated
    public Servlet getServlet(String name) throws ServletException {
        return null;
    }

    /**
     * Get servlet for given request
     *
     * @param request YrHttpRequest
     * @return servlet
     */
    public Optional<YrServletRegistration> getServletRegByRequest(YrHttpRequest request) {
        return this.servletMapper.map(request);
    }

    /**
     * Get {@link YrServletRegistration} by servlet path
     *
     * @param path servlet path
     * @return The YrServletRegistration of servlet
     */
    public Optional<YrServletRegistration> getServletRegByPath(String path) {
        return this.servletMapper.findServletRegByPath(path);
    }

    /**
     * Get {@link YrServletRegistration} by servlet name
     *
     * @param name servlet name
     * @return The YrServletRegistration of servlet
     */
    public Optional<YrServletRegistration> getServletRegByName(String name) {
        return this.servletMapper.findServletRegByName(name);
    }

    @Override
    @Deprecated
    public Enumeration<Servlet> getServlets() {
        return Collections.enumeration(Collections.emptyList());
    }

    @Override
    @Deprecated
    public Enumeration<String> getServletNames() {
        return Collections.enumeration(Collections.emptyList());
    }

    @Override
    public void log(String message) {
        LOGGER.info(SecurityUtils.replaceCrlf(message));
    }

    @Override
    public void log(Exception exception, String message) {
        LOGGER.error(SecurityUtils.replaceCrlf(message), exception);
    }

    @Override
    public void log(String message, Throwable throwable) {
        LOGGER.error(SecurityUtils.replaceCrlf(message), throwable);
    }

    @Override
    public String getRealPath(String path) {
        String absPath = null;
        URL fileUrl = ClassLoader.getSystemResource(path);
        if (fileUrl != null) {
            try {
                absPath = new File(fileUrl.toURI()).getCanonicalPath();
            } catch (URISyntaxException | IOException e) {
                LOGGER.error("Failed to get real path {}:{}", SecurityUtils.replaceCrlf(path),
                    SecurityUtils.replaceCrlf(e.getMessage()));
            }
        }
        // TODO: a temp web dir as simple implement for getRealPath, we'll reconstruct it later
        if (absPath == null) {
            try {
                absPath = getTempWebDir() + File.separator + path;
            } catch (IOException | ServletException e) {
                LOGGER.error("IOException occurs in getTempWebDir: {}", SecurityUtils.replaceCrlf(e.getMessage()));
            }
        }
        return absPath;
    }

    private synchronized String getTempWebDir() throws IOException, ServletException {
        if (tempWebDir == null) {
            tempWebDir = createTempWebDir().getCanonicalPath();
        }
        return tempWebDir;
    }

    private File createTempWebDir() throws IOException, ServletException {
        File tempDir = File.createTempFile(TEMP_WEB_DIR_PREFIX, null);
        if (tempDir.exists()) {
            if (!tempDir.delete()) {
                throw new ServletException(String.format(Locale.ROOT, "Failed to delete exist file, %s.",
                    SecurityUtils.replaceCrlf(tempDir.toString())));
            }
        }
        if (!tempDir.mkdir()) {
            throw new ServletException(String.format(Locale.ROOT, "Failed to make directory, %s.",
                SecurityUtils.replaceCrlf(tempDir.toString())));
        }
        tempDir.deleteOnExit();
        return tempDir;
    }

    @Override
    public String getServerInfo() {
        return System.getProperty("x-yr-server-info", SERVER_INFO);
    }

    @Override
    public String getInitParameter(String name) {
        return initParameters.get(name);
    }

    @Override
    public Enumeration<String> getInitParameterNames() {
        return Collections.enumeration(initParameters.keySet());
    }

    @Override
    public boolean setInitParameter(String name, String value) {
        initParameters.put(name, value);
        return true;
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
    public void setAttribute(String name, Object value) {
        if (name == null) {
            throw new NullPointerException("attribute name is null, don't set attribute");
        }
        if (value == null) {
            removeAttribute(name);
            return;
        }
        Object oldValue = attributes.put(name, value);
        Optional.ofNullable(getApplicationEventListeners()).orElse(Collections.emptyList()).stream()
            .filter(ServletContextAttributeListener.class::isInstance).map(ServletContextAttributeListener.class::cast)
            .forEach(listener -> fireEvent(listener, name, oldValue, value));
    }

    private void fireEvent(ServletContextAttributeListener listener, String name, Object oldValue, Object newValue) {
        boolean replaced = oldValue != null;
        Object payload = replaced ? oldValue : newValue;
        ServletContextAttributeEvent event = new ServletContextAttributeEvent(this, name, payload);
        try {
            if (replaced) {
                listener.attributeReplaced(event);
            } else {
                listener.attributeAdded(event);
            }
        } catch (Exception e) {
            String action = replaced ? "replaced" : "added";
            LOGGER.error("fire listener({}) attribute {} failed:{}", listener.getClass().getName(), action,
                SecurityUtils.replaceCrlf(e.getMessage()));
        }
    }

    @Override
    public void removeAttribute(String name) {
        Object value = attributes.remove(name);
        if (value == null) {
            return;
        }
        List<Object> eventListeners = getApplicationEventListeners();
        if (eventListeners == null || eventListeners.isEmpty()) {
            return;
        }
        ServletContextAttributeEvent event = new ServletContextAttributeEvent(this, name, value);
        for (Object obj : eventListeners) {
            if (!(obj instanceof ServletContextAttributeListener)) {
                continue;
            }
            ServletContextAttributeListener listener = (ServletContextAttributeListener) obj;
            try {
                listener.attributeRemoved(event);
            } catch (Exception e) {
                LOGGER.error("fire listener({}) attribute removed failed:{}", listener.getClass().getName(),
                    SecurityUtils.replaceCrlf(e.getMessage()));
            }
        }
    }

    @Override
    public String getServletContextName() {
        return displayName;
    }

    /**
     * Add a {@link PropertyChangeListener} to listen property change event
     *
     * @param listener property change listener
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * Set servlet context display name
     *
     * @param displayName servlet context display name
     */
    public void setServletContextName(String displayName) {
        String oldDisplayName = this.displayName;
        this.displayName = displayName;
        support.firePropertyChange(PropertyChangeConstants.PROP_DISPLAY_NAME_CHANGE_KEY, oldDisplayName,
            this.displayName);
    }

    @Override
    public ServletRegistration.Dynamic addServlet(String servletName, String className) {
        try {
            ClassLoader classLoader = Objects.requireNonNull(getClassLoader(), "classloader get failed");
            Class<? extends Servlet> servletClass = (Class<? extends Servlet>) classLoader.loadClass(className);
            Servlet servlet = createServlet(servletClass);
            YrServletRegistration sr = new YrServletRegistration(servletName, servlet, this);
            parseServletMultipartConfig(sr, servlet);
            servletMapper.addMapping(servletName, sr);
            return sr;
        } catch (ServletException | ClassNotFoundException e) {
            throw new FunctionRuntimeException(e);
        }
    }

    @Override
    public ServletRegistration.Dynamic addServlet(String servletName, Servlet servlet) {
        YrServletRegistration sr = new YrServletRegistration(servletName, servlet, this);
        parseServletMultipartConfig(sr, servlet);
        servletMapper.addMapping(servletName, sr);
        return sr;
    }

    @Override
    public ServletRegistration.Dynamic addServlet(String servletName, Class<? extends Servlet> aClass) {
        try {
            Servlet servlet = createServlet(aClass);
            YrServletRegistration sr = new YrServletRegistration(servletName, servlet, this);
            parseServletMultipartConfig(sr, servlet);
            servletMapper.addMapping(servletName, sr);
            return sr;
        } catch (ServletException e) {
            throw new FunctionRuntimeException(e);
        }
    }

    private void parseServletMultipartConfig(YrServletRegistration sr, Servlet servlet) {
        if (sr == null || servlet == null) {
            return;
        }
        MultipartConfig annotation = servlet.getClass().getAnnotation(MultipartConfig.class);
        if (annotation != null) {
            sr.setMultipartConfig(new MultipartConfigElement(annotation));
        }
    }

    @Override
    public ServletRegistration.Dynamic addJspFile(String servletName, String jspFile) {
        return null;
    }

    @Override
    public <T extends Servlet> T createServlet(Class<T> clazz) throws ServletException {
        try {
            return clazz.newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            throw new ServletException((e));
        }
    }

    @Override
    public YrServletRegistration getServletRegistration(String servletName) {
        return servletMapper.getServletRegistrations().get(servletName);
    }

    @Override
    public Map<String, YrServletRegistration> getServletRegistrations() {
        return servletMapper.getServletRegistrations();
    }

    @Override
    public FilterRegistration.Dynamic addFilter(String filterName, String className) {
        try {
            ClassLoader classLoader = Objects.requireNonNull(getClassLoader(), "classloader get failed");
            Class<?> newFilterClass = classLoader.loadClass(className);
            if (!Filter.class.isAssignableFrom(newFilterClass)) {
                throw new IllegalArgumentException(className + " is not assignable from filter");
            }
            Class<? extends Filter> filterClass = (Class<? extends Filter>) newFilterClass;
            return addFilter(filterName, filterClass);
        } catch (ClassNotFoundException e) {
            LOGGER.error("cloud not find filter class", e);
            throw new IllegalStateException("Filter class " + className + " not found", e);
        }
    }

    @Override
    public FilterRegistration.Dynamic addFilter(String filterName, Filter filter) {
        if (filterName == null || "".equals(filterName.trim())) {
            throw new IllegalArgumentException("filter name " + filterName + " illegal");
        }
        if (filters.containsKey(filterName)) {
            return null;
        }

        LOGGER.debug("Add filter {}:{}", SecurityUtils.replaceCrlf(filterName),
            SecurityUtils.replaceCrlf(filter.toString()));

        filters.put(filterName, new FilterWrapper(this, filterName, filter));
        return filters.get(filterName).getFilterRegistration();
    }

    @Override
    public FilterRegistration.Dynamic addFilter(String filterName, Class<? extends Filter> aClass) {
        try {
            LOGGER.debug("Add filter {}:{}", SecurityUtils.replaceCrlf(filterName), aClass.getName());
            Filter newFilter = createFilter(aClass);
            return addFilter(filterName, newFilter);
        } catch (ServletException e) {
            LOGGER.error("Register filter failed:", e);
        }
        return null;
    }

    @Override
    public <T extends Filter> T createFilter(Class<T> aClass) throws ServletException {
        try {
            return aClass.newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            LOGGER.error("Create instance with class failed:" + aClass.getName(), e);
            throw new ServletException(e);
        }
    }

    @Override
    public FilterRegistration getFilterRegistration(String filterName) {
        FilterWrapper filterWrapper = filters.get(filterName);
        if (filterWrapper != null) {
            return filterWrapper.getFilterRegistration();
        }
        return null;
    }

    @Override
    public Map<String, ? extends FilterRegistration> getFilterRegistrations() {
        Map<String, YrFilterRegistration> result = new HashMap<>();
        filters.forEach((key, value) -> {
            result.put(key, value.getFilterRegistration());
        });
        return result;
    }

    @Override
    public SessionCookieConfig getSessionCookieConfig() {
        return sessionCookieConfig;
    }

    @Override
    public void setSessionTrackingModes(Set<SessionTrackingMode> sessionTrackingModes) {
        if (isStatusWrong()) {
            throw new IllegalStateException(
                String.format(Locale.ROOT, "servlet context status wrong[%s], can't set SessionTrackingModes",
                    state.get()));
        }
        if (sessionTrackingModes == null || sessionTrackingModes.isEmpty()) {
            throw new IllegalArgumentException(
                String.format(Locale.ROOT, "set session tracking modes failed, sessionTrackingModes is %s",
                    sessionTrackingModes));
        }
        for (SessionTrackingMode sessionTrackingMode : sessionTrackingModes) {
            if (!supportedSessionTrackingModes.contains(sessionTrackingMode)) {
                throw new IllegalArgumentException("session tracking mode " + sessionTrackingMode + " is unsupported");
            }
        }
        if (sessionTrackingModes.contains(SessionTrackingMode.SSL)) {
            if (sessionTrackingModes.size() > 1) {
                throw new IllegalArgumentException("SSL session tracking mode can't configured with other mode");
            }
        }
        this.sessionTrackingModes = sessionTrackingModes;
    }

    @Override
    public Set<SessionTrackingMode> getDefaultSessionTrackingModes() {
        return defaultSessionTrackingModes;
    }

    @Override
    public Set<SessionTrackingMode> getEffectiveSessionTrackingModes() {
        if (sessionTrackingModes != null) {
            return sessionTrackingModes;
        }
        return defaultSessionTrackingModes;
    }

    private void populateSessionTrackingModes() {
        defaultSessionTrackingModes = EnumSet.of(SessionTrackingMode.URL);
        supportedSessionTrackingModes = EnumSet.of(SessionTrackingMode.URL);
        if (isSupportCookies) {
            defaultSessionTrackingModes.add(SessionTrackingMode.COOKIE);
            supportedSessionTrackingModes.add(SessionTrackingMode.COOKIE);
        }
        // Need to judge whether support ssl.
        supportedSessionTrackingModes.add(SessionTrackingMode.SSL);
    }

    /**
     * Set the "use cookies for session ids" flag.
     *
     * @param isSupportCookies The new flag
     */
    public void setSupportCookies(boolean isSupportCookies) {
        boolean isSupportCookiesOld = this.isSupportCookies;
        this.isSupportCookies = isSupportCookies;
        support.firePropertyChange(PropertyChangeConstants.PROP_COOKIES_CHANGE_KEY, isSupportCookiesOld,
            this.isSupportCookies);
    }

    @Override
    public void addListener(String className) {
        try {
            Class<?> listenClass = Class.forName(className);
            Object obj = listenClass.newInstance();
            if (!(obj instanceof EventListener)) {
                throw new IllegalArgumentException(className + " doesn't implement EventListener");
            }
            EventListener listener = (EventListener) obj;
            addListener(listener);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("can't create instance with " + className, e);
        }
    }

    @Override
    public <T extends EventListener> void addListener(T listener) {
        if (isStatusWrong()) {
            throw new IllegalStateException(
                String.format(Locale.ROOT, "servlet context status wrong[%s], can't add Listener", state.get()));
        }
        boolean isMatched = false;
        if (isSupportedEventListener(listener)) {
            applicationEventListenersList.add(listener);
            isMatched = true;
        }
        if (listener instanceof HttpSessionListener || (listener instanceof ServletContextListener
            && isNewServletContextListenerAllowed)) {
            applicationLifecycleListenersList.add(listener);
            isMatched = true;
        }
        if (isMatched) {
            return;
        }
        if (listener instanceof ServletContextListener) {
            throw new IllegalArgumentException(
                "add ServletContextListener is not allowed, isNewServletContextListenerAllowed is false");
        } else {
            throw new IllegalArgumentException(listener.getClass().getName() + " is an unsupported EventListener type");
        }
    }

    public void setNewServletContextListenerAllowed(boolean isNewServletContextListenerAllowed) {
        this.isNewServletContextListenerAllowed = isNewServletContextListenerAllowed;
    }

    @Override
    public void addListener(Class<? extends EventListener> listenerClass) {
        EventListener listener;
        try {
            listener = createListener(listenerClass);
        } catch (ServletException e) {
            throw new IllegalArgumentException("can't create listener with " + listenerClass.getName(), e);
        }
        addListener(listener);
    }

    @Override
    public <T extends EventListener> T createListener(Class<T> listenerClass) throws ServletException {
        try {
            T listener = listenerClass.newInstance();
            if (isSupportedListener(listener)) {
                return listener;
            }
            throw new IllegalArgumentException(listenerClass.getName() + " is an unsupported EventListener type");
        } catch (ReflectiveOperationException e) {
            throw new ServletException(e);
        }
    }

    private <T extends EventListener> boolean isSupportedListener(T listener) {
        if (listener == null) {
            return false;
        }
        for (Class<? extends EventListener> listenerClass : SUPPORTED_LISTENER) {
            if (listenerClass.isInstance(listener)) {
                return true;
            }
        }
        return false;
    }

    private <T extends EventListener> boolean isSupportedEventListener(T listener) {
        if (listener == null) {
            return false;
        }
        for (Class<? extends EventListener> eventListenerClass : SUPPORTED_EVENT_LISTENER) {
            if (eventListenerClass.isInstance(listener)) {
                return true;
            }
        }
        return false;
    }

    public List<Object> getApplicationEventListeners() {
        return applicationEventListenersList;
    }

    public List<Object> getApplicationLifecycleListeners() {
        return applicationLifecycleListenersList;
    }

    @Override
    public JspConfigDescriptor getJspConfigDescriptor() {
        return null;
    }

    @Override
    public ClassLoader getClassLoader() {
        return ClassLoader.getSystemClassLoader();
    }

    @Override
    public void declareRoles(String... strings) {
    }

    @Override
    public String getVirtualServerName() {
        return VIRTUAL_SERVER_NAME;
    }

    @Override
    public int getSessionTimeout() {
        return this.sessionTimeout;
    }

    @Override
    public void setSessionTimeout(int sessionTimeout) {
        if (isStatusWrong()) {
            throw new IllegalStateException(
                String.format(Locale.ROOT, "servlet context status wrong[%s], can't set SessionTimeout", state.get()));
        }
        int oldValue = this.sessionTimeout;
        this.sessionTimeout = (sessionTimeout <= 0) ? -1 : sessionTimeout;
        support.firePropertyChange(PropertyChangeConstants.PROP_SESSION_TIMEOUT_CHANGE_KEY, oldValue, sessionTimeout);
    }

    @Override
    public String getRequestCharacterEncoding() {
        return requestEncoding;
    }

    @Override
    public void setRequestCharacterEncoding(String encoding) {
        if (isStatusWrong()) {
            throw new IllegalStateException(
                String.format(Locale.ROOT, "servlet context status wrong[%s], can't set RequestCharacterEncoding",
                    state.get()));
        }
        this.requestEncoding = encoding;
    }

    @Override
    public String getResponseCharacterEncoding() {
        return responseEncoding;
    }

    @Override
    public void setResponseCharacterEncoding(String encoding) {
        if (isStatusWrong()) {
            throw new IllegalStateException(
                String.format(Locale.ROOT, "servlet context status wrong[%s], can't set ResponseCharacterEncoding",
                    state.get()));
        }
        this.responseEncoding = encoding;
    }

    /**
     * Check the state of YrServletContext, some properties can only be changed at NEW or INITIALIZING state
     *
     * @return Whether the property can be changed
     */
    public boolean isStatusWrong() {
        return state.get() != State.NEW && state.get() != State.INITIALIZING;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
