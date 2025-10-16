package exceptionsMetric;


import java.io.*;
import java.nio.file.Files;
import java.util.*;
import java.lang.reflect.Modifier;

import java.lang.reflect.*;

public class ClassAccessibilityChecker {

	static File targetFile = Exceptionscounter.file;
	static ArrayList<String> classList = ExceptionClasses.getClassNames();
	
    // Get classes from classList that are accessible from targetFile
    public static ArrayList<String> getAccessibleClasses() {
    	
        String targetPackage = getPackageName(targetFile);
        ArrayList<String> result = new ArrayList<>();

        for (String fullClassName : classList) {
            try {
                Class<?> clazz = Class.forName(fullClassName);
                String classPackage = (clazz.getPackage() != null) ? clazz.getPackage().getName() : "";
                int mods = clazz.getModifiers();

                boolean isPublic = Modifier.isPublic(mods);
                boolean samePackage = classPackage.equals(targetPackage);
                boolean notPrivate = !Modifier.isPrivate(mods);

                if (isPublic || (samePackage && notPrivate)) {
                    result.add(fullClassName);
                }

            } catch (ClassNotFoundException e) {
                // skip if the class can't be loaded
            }
        }

        return result;
    }

    // Extracts package name from a .java file
    public static String getPackageName(File javaFile) {
        try {
            List<String> lines = Files.readAllLines(javaFile.toPath());
            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("package ")) {
                    return line.substring(8, line.indexOf(';')).trim();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ""; // default package
    }
    
   
        // Returns only the classes that are Exceptions (either directly or indirectly)
        public static Set<String> getAccessibleExceptionClasses() {
        ArrayList<String> accessibleClasses = getAccessibleClasses();
        Set<String> exceptionClasses = new HashSet<>();

        for (String className : accessibleClasses) {
            try {
                Class<?> clazz = Class.forName(className);

                if (Exception.class.isAssignableFrom(clazz)) {
                    exceptionClasses.add(className);
                }

            } catch (ClassNotFoundException e) {
                // skip
            }
        }

        return exceptionClasses;
    }
    
    
}