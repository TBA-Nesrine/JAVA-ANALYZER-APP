package javalyzerx;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;

public class AbstractAndSubclassCounter {
	
	
	public static int countNestedClasses(CompilationUnit cu){
		int innerClassCount = 0;

	    List<ClassOrInterfaceDeclaration> classes = cu.findAll(ClassOrInterfaceDeclaration.class);
	    for(ClassOrInterfaceDeclaration cls : classes) {
	        // Check if it's NOT a top-level class (i.e., it's declared inside another type)
	    	if (cls.getParentNode().isPresent() && cls.getParentNode().get() instanceof ClassOrInterfaceDeclaration) {
	    		innerClassCount++;
    		}
	    }

	    return innerClassCount;
	}
	
	
	
	

    public static void main(String[] args) {
        /*if (args.length == 0) {
            System.out.println("Usage: java AbstractAndSubclassCounter <source-directory>");
            return;
        }*/
        
        //Path sourcePath = Paths.get(args[0]);

        String path = "C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop\\eclipse-workspace\\TPInterfaceGraphic\\src\\EX2\\CalculatriceGrid.java";   
        Path sourcePath = Paths.get(path);
        
        int totalAbstractClasses = 0;
        int totalAbstractMethods = 0;
        int totalSubclasses = 0;

        Pattern abstractClassPattern = Pattern.compile("\\babstract\\s+class\\s+");
        Pattern abstractMethodPattern = Pattern.compile("\\babstract\\s+\\w+\\s+\\w+\\s*\\(.*\\)\\s*;");
        Pattern subclassPattern = Pattern.compile("\\bclass\\s+\\w+\\s+extends\\s+\\w+");

        try (Stream<Path> paths = Files.walk(sourcePath)) {
            List<Path> javaFiles = paths
                .filter(p -> p.toString().endsWith(".java"))
                .toList();

            for (Path file : javaFiles) {
                List<String> lines = Files.readAllLines(file);

                for (String line : lines) {
                    line = line.trim();

                    if (abstractClassPattern.matcher(line).find()) {
                        totalAbstractClasses++;
                    }
                    if (abstractMethodPattern.matcher(line).find()) {
                        totalAbstractMethods++;
                    }
                    if (subclassPattern.matcher(line).find()) {
                        totalSubclasses++;
                    }
                }
            }

            System.out.println("=== Résultat de l'analyse ===");
            System.out.println("Nombre de classes abstraites    : " + totalAbstractClasses);
            System.out.println("Nombre de méthodes abstraites   : " + totalAbstractMethods);
            System.out.println("Nombre de sous-classes (extends): " + totalSubclasses);

        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}
