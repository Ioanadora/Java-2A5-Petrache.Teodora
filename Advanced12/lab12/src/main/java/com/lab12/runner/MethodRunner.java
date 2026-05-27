package com.lab12.runner;

import java.lang.reflect.Method;

public class MethodRunner {
    public static void runMethod(Class<?> aClass) {

        try {

            Method method = aClass.getMethod("run");

            if (method.getParameterCount() == 0) {
                Object instance = aClass.getDeclaredConstructor().newInstance();
                method.invoke(instance);

            } else {
                System.out.println("Method run() has parameters.");
            }

        } catch (NoSuchMethodException exception) {
            System.out.println("No run() method found.");

        } catch (Exception exception) {
            System.out.println("Error invoking method: " + exception.getMessage());
        }
    }
}
