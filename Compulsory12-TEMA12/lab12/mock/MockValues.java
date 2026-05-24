package com.lab12.mock;

public class MockValues {

    public static Object getMockValue(Class<?> type) {

        if (type == int.class || type == Integer.class) {
            return 42;
        }

        return null;
    }
}