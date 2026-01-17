package com.innowise.minispring.context;

import com.innowise.minispring.annotation.Autowired;
import com.innowise.minispring.annotation.Component;
import com.innowise.minispring.annotation.Scope;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class MiniApplicationContext {

    private final Map<Class<?>, Object> singletonBeans = new HashMap<>();
    private final Map<Class<?>, String> beanScopes = new HashMap<>();
    private final Set<Class<?>> components = new HashSet<>();
    private final Set<Class<?>> creating = new HashSet<>();

    public MiniApplicationContext(String basePackage) {
        Set<Class<?>> classes = scanPackage(basePackage);

        for (Class<?> clazz : classes) {
            if (clazz.isAnnotationPresent(Component.class)) {
                components.add(clazz);
                beanScopes.put(clazz, readScope(clazz));
            }
        }

        for (Class<?> clazz : components) {
            if (!isPrototype(clazz)) {
                getBean(clazz);
            }
        }
    }

    public <T> T getBean(Class<T> type) {
        if (!components.contains(type)) {
            throw new IllegalStateException("No @Component found for type: " + type.getName());
        }

        if (isPrototype(type)) {
            return type.cast(createWithCycleCheck(type));
        }

        Object existing = singletonBeans.get(type);
        if (existing != null) {
            return type.cast(existing);
        }

        Object created = createWithCycleCheck(type);
        singletonBeans.put(type, created);
        return type.cast(created);
    }

    private Object createWithCycleCheck(Class<?> type) {
        if (creating.contains(type)) {
            throw new IllegalStateException("Circular dependency detected: " + type.getName());
        }

        creating.add(type);
        try {
            return createBean(type);
        } finally {
            creating.remove(type);
        }
    }

    private Object createBean(Class<?> type) {
        Object bean = instantiate(type);
        injectDependencies(bean);
        invokeInitCallback(bean);
        return bean;
    }

    private Object instantiate(Class<?> type) {
        try {
            Constructor<?> ctor = type.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot instantiate bean: " + type.getName(), e);
        }
    }

    private void injectDependencies(Object bean) {
        for (Field field : bean.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(Autowired.class)) {
                continue;
            }

            Object dependency = getBean(field.getType());

            try {
                field.setAccessible(true);
                field.set(bean, dependency);
            } catch (Exception e) {
                throw new IllegalStateException(
                        "Cannot inject field: " + field.getName() + " into " + bean.getClass().getName(),
                        e
                );
            }
        }
    }

    private void invokeInitCallback(Object bean) {
        if (bean instanceof InitializingBean) {
            ((InitializingBean) bean).afterPropertiesSet();
        }
    }

    private boolean isPrototype(Class<?> type) {
        String scope = beanScopes.getOrDefault(type, "singleton");
        return "prototype".equalsIgnoreCase(scope);
    }

    private String readScope(Class<?> type) {
        Scope scope = type.getAnnotation(Scope.class);
        if (scope == null) {
            return "singleton";
        }

        String value = scope.value();
        if (value == null || value.isBlank()) {
            return "singleton";
        }

        return value.trim();
    }

    private Set<Class<?>> scanPackage(String basePackage) {
        try {
            String path = basePackage.replace('.', '/');
            URL url = Thread.currentThread().getContextClassLoader().getResource(path);
            if (url == null) {
                return Set.of();
            }

            String decodedPath = URLDecoder.decode(url.getFile(), StandardCharsets.UTF_8);
            File directory = new File(decodedPath);

            Set<Class<?>> result = new HashSet<>();
            scanDirectory(basePackage, directory, result);
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("Cannot scan package: " + basePackage, e);
        }
    }

    private void scanDirectory(String packageName, File directory, Set<Class<?>> result) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(packageName + "." + file.getName(), file, result);
                continue;
            }

            if (!file.getName().endsWith(".class")) {
                continue;
            }

            String className = file.getName().substring(0, file.getName().length() - 6);
            try {
                result.add(Class.forName(packageName + "." + className));
            } catch (Exception ignored) {
            }
        }
    }
}
