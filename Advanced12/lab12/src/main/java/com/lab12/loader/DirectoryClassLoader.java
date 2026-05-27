package com.lab12.loader;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

public class DirectoryClassLoader {

    public static List<Class<?>> loadClasses(File folder) throws Exception {

        List<Class<?>> classes = new ArrayList<>();
        URL url = folder.toURI().toURL();
        URLClassLoader classLoader = new URLClassLoader(new URL[]{url}, null);
        scanDirectory(folder, "", classLoader, classes);
        return classes;
    }

    private static void scanDirectory(
            File directory,
            String packageName,
            URLClassLoader loader,
            List<Class<?>> result) {

        File[] files = directory.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.isDirectory()) {

                String newPackageName = packageName.isEmpty() ? file.getName() : packageName + "." + file.getName();
                scanDirectory(file, newPackageName, loader, result);

            } else if (file.getName().endsWith(".class")) {

                String className = file.getName().replace(".class", "");
                String fullClassName = packageName.isEmpty() ? className : packageName + "." + className;

                try {

                    result.add(loader.loadClass(fullClassName));

                } catch (ClassNotFoundException | NoClassDefFoundError e) {

                    System.err.println("Could not load class: " + fullClassName);
                }
            }
        }
    }
}