package com.lab12.loader;

public class ClassLoaderUtil {
    public static Class<?> loadClass(String className)
            throws ClassNotFoundException {

        return Class.forName(className);
    }
}
