package com.lab12.app;


import com.lab12.loader.ClassLoaderUtil;
import com.lab12.runner.MethodRunner;

public class Main {
    public static void main(String[] args) {

        String className = "com.lab12.testclasses.TestClass";

        try {

            Class<?> clazz = ClassLoaderUtil.loadClass(className);

            MethodRunner.runMethod(clazz);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}