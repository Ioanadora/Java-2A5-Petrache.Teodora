package com.lab12.compiler;

import javax.tools.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class SourceCompiler {


    public static void compile(File inputDir) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();

        if (compiler == null) {
            System.out.println("[SourceCompiler] No Java compiler available. " + "JDK (not just JRE).");
            return;
        }

        List<File> javaFiles = new ArrayList<>();
        collectJavaFiles(inputDir, javaFiles);

        if (javaFiles.isEmpty()) {
            System.out.println("[SourceCompiler] No .java source files found in: " + inputDir.getAbsolutePath());
            return;
        }
        System.out.println("[SourceCompiler] Found " + javaFiles.size() + " .java file(s) to compile:");
        javaFiles.forEach(f -> System.out.println("  -> " + f.getAbsolutePath()));
        List<String> options = new ArrayList<>();
        options.add("--release");
        options.add("17");
        options.add("-d");
        options.add(inputDir.getAbsolutePath());
        options.add("-classpath");
        options.add(System.getProperty("java.class.path"));
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager fileManager =
                     compiler.getStandardFileManager(diagnostics, null, null)) {

            Iterable<? extends JavaFileObject> compilationUnits =
                    fileManager.getJavaFileObjectsFromFiles(javaFiles);

            JavaCompiler.CompilationTask task = compiler.getTask(
                    null, fileManager, diagnostics, options, null, compilationUnits);

            boolean success = task.call();

            if (success) {
                System.out.println("[SourceCompiler] Compilation successful.");
            } else {
                System.out.println("[SourceCompiler] Compilation FAILED:");
                for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
                    if (d.getKind() == Diagnostic.Kind.ERROR) {
                        System.out.println("  ERROR: " + d.getMessage(null));
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("[SourceCompiler] Error closing file manager: " + e.getMessage());
        }}
    private static void collectJavaFiles(File dir, List<File> result) {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                collectJavaFiles(file, result);
            } else if (file.getName().endsWith(".java")) {
                result.add(file);
            }
        }
    }
}
