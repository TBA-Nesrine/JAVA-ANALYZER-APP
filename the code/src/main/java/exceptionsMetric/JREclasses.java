package exceptionsMetric;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// this class get all the classes names in the classlist file 


public class JREclasses {
    public static void main(String[] args) {
        // Try to find the default classlist file in JDK installation
        Path defaultClassList = Paths.get(System.getProperty("java.home"))
                .resolve("../lib/classlist").normalize();
    	
        System.out.println(defaultClassList.toString());
        
        // Use the default path if exists, otherwise use a fallback path
        String classListPath = Files.exists(defaultClassList) 
                ? defaultClassList.toString() 
                : "D:\\java_jdk23\\lib/classlist";
        
        List<String> classNames = parseClassList(classListPath);
        
        System.out.println("Reading classes from: " + classListPath);
        System.out.println("Found " + classNames.size() + " classes:");
        
        // Print first 20 classes as example
      //  classNames.stream().limit(1707).forEach(System.out::println);
        classNames.forEach(System.out::println);
        
        // Get as array if needed
        String[] classArray = classNames.toArray(new String[0]);
    }

    public static List<String> parseClassList(String filePath) {
        try (Stream<String> lines = Files.lines(Paths.get(filePath))) {
            return lines
                .filter(line -> !line.startsWith("#"))  // Skip comment lines
                .filter(line -> !line.trim().isEmpty()) // Skip empty lines
                .map(JREclasses::convertToClassName)
                .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Error reading classlist file: " + e.getMessage());
            return List.of(); // Return empty list on error
        }
    }

    private static String convertToClassName(String path) {
        // Remove .class if present and convert path to package format
        return path.replace(".class", "")
                  .replace('/', '.');
    }
}