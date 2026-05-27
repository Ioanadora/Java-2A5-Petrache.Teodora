package com.lab12.testclasses;

public class TestClass {

    @TestAnnotation
    public void run() {
        System.out.println("TestClass run() executed!");
    }

    @TestAnnotation
    public void runWithInt(int x) {
        System.out.println("TestClass runWithInt() executed with value: " + x);
    }

    public void hiddenMethod() {
        System.out.println("Should not be executed!");
    }
}
