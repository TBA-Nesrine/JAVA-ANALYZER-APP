package javalyzerx;

import java.io.*;
import java.nio.file.*;
import java.util.regex.*;
import java.util.stream.*;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.type.ClassOrInterfaceType;

import java.util.List;

public class MethodAndInterfaceCounter {
	
	public int interfcaeCounter(CompilationUnit cu) {
		List<ClassOrInterfaceDeclaration> classOrInterface = cu.findAll(ClassOrInterfaceDeclaration.class);
		int interfacecount = 0;
		for(ClassOrInterfaceDeclaration clazz : classOrInterface) {
            if (!clazz.isInterface()) {
                List<ClassOrInterfaceType> implementedInterfaces = clazz.getImplementedTypes();
                interfacecount += implementedInterfaces.size();
            }
        }
		return interfacecount;
	}

    /*public static void main(String[] args) throws IOException {
        /*if (args.length == 0) {
            System.out.println("Usage: java MethodAndInterfaceCounter <source-directory>");
            return;
        }

        Path sourceDir = Paths.get(args[0]);
    	
    	String path = "C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop\\eclipse-workspace\\TPInterfaceGraphic\\src\\EX2\\CalculatriceGrid.java";   
        Path sourcePath = Paths.get(path);

        int totalMethods = 0;
        int totalInterfaces = 0;

     
        Pattern methodPattern = Pattern.compile("\\b(public|protected|private)?\\s+\\w+(<.*?>)?\\s+\\w+\\s*\\([^)]*\\)\\s*(\\{?|[^;])");
      
        Pattern interfacePattern = Pattern.compile("\\binterface\\s+\\w+");

        try (Stream<Path> paths = Files.walk(sourceDir)) {
            for (Path file : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                List<String> lines = Files.readAllLines(file);

                for (String line : lines) {
                    line = line.trim();

                    if (methodPattern.matcher(line).find()) {
                        totalMethods++;
                    }
                    if (interfacePattern.matcher(line).find()) {
                        totalInterfaces++;
                    }
                }
            }

            System.out.println("=== Résultat de l'analyse ===");
            System.out.println("Nombre total de méthodes   : " + totalMethods);
            System.out.println("Nombre total d'interfaces : " + totalInterfaces);

        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }*/
}

