package com.lab12.app;

import com.lab12.compiler.SourceCompiler;
import com.lab12.inspector.ClassInspector;
import com.lab12.loader.BytecodeEngine;
import com.lab12.loader.DirectoryClassLoader;
import com.lab12.scanner.ClassScanner;

import java.io.File;
import java.util.List;

public class MainTema {

    public static void main(String[] args) {

        try {

            String path = args.length > 0 ? args[0] : "input-classes";
            File folder = new File(path);

            System.out.println("Looking for classes in: " + folder.getAbsolutePath());

            if (!folder.exists() || !folder.isDirectory()) {
                System.out.println("Error: Folder " + folder.getAbsolutePath() + " does not exist or is not a directory.");
                return;
            }

            System.out.println("\n1 Source Compilation ");
            SourceCompiler.compile(folder);

            System.out.println("\n2 Bytecode Instrumentation (Javassist)");
            BytecodeEngine.instrument(folder);

            System.out.println("\n3Class Loading & Reflection ");
            System.out.println("Folder found! Loading classes");

            List<Class<?>> classes = DirectoryClassLoader.loadClasses(folder);

            List<Class<?>> annotations = ClassScanner.findAnnotations(classes);

            System.out.println("ANNOTATIONS:");
            annotations.forEach(aClass -> System.out.println(aClass.getName()));

            List<Class<?>> publicClasses = ClassScanner.findPublicClasses(classes);

            System.out.println("\nPUBLIC CLASSES:");

            for (Class<?> clazz : publicClasses) {
                ClassInspector.inspect(clazz, annotations);
            }

        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }
}