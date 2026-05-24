package com.lab12.loader;

import javassist.*;
import javassist.bytecode.AnnotationsAttribute;

import java.io.File;
import java.util.ArrayList;
import java.util.List;



public class BytecodeEngine {


    public static void instrument(File inputDir) throws Exception {
        ClassPool pool = ClassPool.getDefault();

        pool.insertClassPath(inputDir.getAbsolutePath());
        List<String> annotationClassNames = new ArrayList<>();
        collectAnnotationNames(inputDir, "", pool, annotationClassNames);

        if (annotationClassNames.isEmpty()) {
            System.out.println("[BytecodeEngine] No custom annotations found in input directory.");
        } else {
            System.out.println("[BytecodeEngine] Discovered annotation types:");
            annotationClassNames.forEach(a -> System.out.println("  -> " + a));
        }

        instrumentClasses(inputDir, "", pool, annotationClassNames, inputDir.getAbsolutePath());
    }

    private static void collectAnnotationNames(File dir, String packageName, ClassPool pool, List<String> annotationNames) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.isDirectory()) {
                String subPackage = packageName.isEmpty()
                        ? file.getName()
                        : packageName + "." + file.getName();
                collectAnnotationNames(file, subPackage, pool, annotationNames);
            } else if (file.getName().endsWith(".class")) {
                String simpleName = file.getName().replace(".class", "");
                String fullName = packageName.isEmpty() ? simpleName : packageName + "." + simpleName;
                try {
                    CtClass ctClass = pool.get(fullName);
                    if (ctClass.isAnnotation()) {
                        annotationNames.add(fullName);
                    }
                    ctClass.detach();
                } catch (NotFoundException e) {
                    System.out.println("[BytecodeEngine] Could not inspect: " + fullName);
                }
            }
        }
    }
    private static void instrumentClasses(File dir, String packageName,
                                          ClassPool pool,
                                          List<String> annotationClassNames,
                                          String outputDir) {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                String subPackage = packageName.isEmpty()
                        ? file.getName()
                        : packageName + "." + file.getName();
                instrumentClasses(file, subPackage, pool, annotationClassNames, outputDir);
            } else if (file.getName().endsWith(".class")) {
                String simpleName = file.getName().replace(".class", "");
                String fullName = packageName.isEmpty() ? simpleName : packageName + "." + simpleName;
                try {
                    CtClass ctClass = pool.get(fullName);

                    if (ctClass.isAnnotation() || ctClass.isInterface()) {
                        ctClass.detach();
                        continue;
                    }

                    boolean modified = false;

                    for (CtMethod method : ctClass.getDeclaredMethods()) {
                        if (isAnnotatedWith(method, annotationClassNames)) {
                            String logMsg = "[LOG] Executing method: " + method.getName() + " in class: " + ctClass.getName();
                            method.insertBefore("System.out.println(\"" + logMsg + "\");");
                            System.out.println("[BytecodeEngine] Instrumented: " + ctClass.getName() + "#" + method.getName());
                            modified = true;
                        }}
                    if (modified) {
                        ctClass.writeFile(outputDir);
                    }

                    ctClass.detach();

                } catch (Exception e) {
                    System.out.println("[BytecodeEngine] Could not instrument: " + fullName + " - " + e.getMessage());
                }
            }
        }
    }


    private static boolean isAnnotatedWith(CtMethod method, List<String> annotationClassNames) {
        AnnotationsAttribute attr = (AnnotationsAttribute) method.getMethodInfo().getAttribute(AnnotationsAttribute.visibleTag);
        if (attr == null) return false;

        for (javassist.bytecode.annotation.Annotation ann : attr.getAnnotations()) {
            if (annotationClassNames.contains(ann.getTypeName())) {
                return true;
            }
        }
        return false;
    }
}
