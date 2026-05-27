package com.lab12.inspector;

import com.lab12.mock.MockValues;

import java.lang.annotation.Annotation;
import java.lang.reflect.*;
import java.util.*;

public class ClassInspector {

    public static void inspect(Class<?> clazz, List<Class<?>> identifiedAnnotations) {


        System.out.println("CLASS PROTOTYPE: " + clazz.getName());
        System.out.println("Modifiers: " + Modifier.toString(clazz.getModifiers()));
        if (clazz.getSuperclass() != null) {
            System.out.println("Extends: " + clazz.getSuperclass().getName());
        }
        Class<?>[] interfaces = clazz.getInterfaces();
        if (interfaces.length > 0) {
            System.out.print("Implements: ");
            for (int i = 0; i < interfaces.length; i++) {
                System.out.print(interfaces[i].getSimpleName() + (i < interfaces.length - 1 ? ", " : ""));
            }
            System.out.println();
        }
        System.out.println("\nFields:");
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            System.out.println("  - " + Modifier.toString(field.getModifiers()) + " " + field.getType().getSimpleName() + " " + field.getName());
        }


        System.out.println("\nConstructors:");
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        for (Constructor<?> constructor : constructors) {
            System.out.print("  - " + Modifier.toString(constructor.getModifiers()) + " " + clazz.getSimpleName() + "(");
            Class<?>[] params = constructor.getParameterTypes();
            for (int i = 0; i < params.length; i++) {
                System.out.print(params[i].getSimpleName() + (i < params.length - 1 ? ", " : ""));
            }
            System.out.println(")");
        }

        System.out.println("\nMethods:");
        Method[] methods = clazz.getDeclaredMethods();

        for (Method method : methods) {
            System.out.print("  - " + Modifier.toString(method.getModifiers()) + " " + method.getReturnType().getSimpleName() + " " + method.getName() + "(");

            Class<?>[] params = method.getParameterTypes();

            for (int i = 0; i < params.length; i++) {
                System.out.print(params[i].getSimpleName());
                if (i < params.length - 1) System.out.print(", ");
            }

            System.out.print(")");

            Class<?>[] exceptions = method.getExceptionTypes();
            if (exceptions.length > 0) {
                System.out.print(" throws ");
                for (int i = 0; i < exceptions.length; i++) {
                    System.out.print(exceptions[i].getSimpleName() + (i < exceptions.length - 1 ? ", " : ""));
                }
            }

            System.out.println();
        }System.out.println("\n-Invocation REsults-");


        try {
            Object instance = null;
            try {
                instance = clazz.getDeclaredConstructor().newInstance();
            } catch (NoSuchMethodException e) {
                System.out.println("Warning: No default constructor for " + clazz.getName() + ". Cannot invoke instance methods.");
                return;
            }

            for (Method method : methods) {

               Annotation[] annotations = method.getAnnotations();
                boolean shouldInvoke = false;

                for (Annotation annotation : annotations) {
                    if (identifiedAnnotations.contains(annotation.annotationType())) {
                        shouldInvoke = true;
                        break;
                    }
                }

                if (shouldInvoke) {

                    Class<?>[] params = method.getParameterTypes();

                    if (params.length == 0) {
                        System.out.println("Invoking method: " + method.getName());
                        method.invoke(instance);

                    } else if (params.length == 1 &&
                            (params[0] == int.class || params[0] == Integer.class)) {

                        Object mockVal = MockValues.getMockValue(params[0]);
                        System.out.println("Invoking method: " + method.getName() + " with mock value: " + mockVal);
                        method.invoke(instance, mockVal);
                    }
                }
            }

        } catch (Exception exception) {
            System.out.println("Invocation Error: " + exception.getMessage());
        }
    }
}