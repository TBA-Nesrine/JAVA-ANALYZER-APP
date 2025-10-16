package exceptionsMetric;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.StaticJavaParser;

import java.io.File;
import java.util.*;

public class ClassifyExceptionClasses {
	public static void main(String[] args) throws Exception {
	// Set the path to the target file
    File targetFile = new File("C:\\Users\\Lilia\\Desktop\\TP_POO_s4\\tp4\\src\\tp4\\Octet.java");
    Exceptionscounter.file = targetFile;

    // Parse the file
    CompilationUnit cu = StaticJavaParser.parse(targetFile);

    // Step 1: Get all exception names from the class (throw, catch, throws)
  //  Set<String> exceptionNames = Exceptionscounter.ExceptionsMergedSet(cu);

    // Step 2: Get accessible custom exception classes (fully qualified names)
    Set<String> accessibleCustomExceptions = ClassAccessibilityChecker.getAccessibleExceptionClasses();

    // Step 3: Initialize metrics
    int deja = 0;   // built-in or inaccessible
    int ndeja = 0;  // custom and accessible

 //   for (String ex : exceptionNames) {
//        boolean isCustom = accessibleCustomExceptions.stream().anyMatch(
  //          fqn -> fqn.endsWith("." + ex) || fqn.equals(ex)
//        );

  //      if (isCustom) {
            ndeja++;
   //     } else {
            deja++;
   //     }
  //  }

    // Step 4: Display results
    System.out.println("📄 File: " + targetFile.getName());
    System.out.println("✅ Built-in (deja): " + deja);
    System.out.println("🛠️  Custom (ndeja): " + ndeja);
	//Reflections reflections = new Reflections("java"); // scans java.*
	//Set<Class<? extends Throwable>> allExceptions =
	 //   reflections.getSubTypesOf(Throwable.class);

	
}
}


/// just a  test


