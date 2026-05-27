package com.lab12.scanner;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.*;

public class ClassScanner {

    public static List<Class<?>> findAnnotations(List<Class<?>> classes) {

        List<Class<?>> annotations = new ArrayList<>();

        for (Class<?> clazz : classes) {

            if (clazz.isAnnotation()) {
                annotations.add(clazz);
            }
        }

        return annotations;
    }

    public static List<Class<?>> findPublicClasses(List<Class<?>> classes) {

        List<Class<?>> result = new ArrayList<>();

        for (Class<?> clazz : classes) {

            if (!clazz.isAnnotation() && Modifier.isPublic(clazz.getModifiers())) {

                result.add(clazz);
            }
        }

        return result;
    }
}