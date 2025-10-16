package CBO;

import java.io.File;
import java.io.IOException;


import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JarTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;


import importConflicts.ImportUtil;

public class Main {

	public static void main(String[] args) throws IOException {
		//String path ="C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop\\eclipse-workspace\\TPCollection\\src\\ex2\\Octet.java";
		//String path ="C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop\\eclipse-workspace\\TPCollection\\src\\ex2\\Random.java";
    	//String path ="C:\\Users\\aicha\\Videos\\projet_pluri\\Lang\\Bugs\\buggy_1\\src\\main\\java\\org\\apache\\commons\\lang3\\builder\\CompareToBuilder.java";
    	
    	//String path ="C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop\\eclipse-workspace\\Projet\\src\\main\\java\\importConflicts\\Main.java";
    	
    	//String fpath = "C:\\Users\\aicha\\Videos";
		String path ="C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop\\test\\ImportsResolver.java";
  
    	File file = new File(path);
    	CombinedTypeSolver combinedSolver = new CombinedTypeSolver();

        // 1. Add JDK classes using ReflectionTypeSolver
        combinedSolver.add(new ReflectionTypeSolver());

        // Step 2: Set up the parser configuration with symbol resolver
        ParserConfiguration config = new ParserConfiguration()
                .setSymbolResolver(new JavaSymbolSolver(combinedSolver));
        JavaParser parser = new JavaParser(config);

        // Step 3: Parse the Java file and get the CompilationUnit
        CompilationUnit cu = parser.parse(file).getResult().orElseThrow();

        // Step 4: Add project source code to the combined solver
        // Ensure this path is correct (ImportUtil.getSourcePath should return a valid source directory path)
        String sourcePath = ImportUtil.getSourcePath(path, cu);
        if (sourcePath != null) {
            combinedSolver.add(new JavaParserTypeSolver(new File(sourcePath)));  // Add your source folder
        } else {
            System.err.println("Source path is null. Unable to add source files.");
        }

        // Step 5: Optionally, add external JAR files (if any)
        File dependencyDir = new File("target/dependency");
        if (dependencyDir.exists()) {
            for (File jar : dependencyDir.listFiles((dir, name) -> name.endsWith(".jar"))) {
                try {
                    combinedSolver.add(new JarTypeSolver(jar));
                } catch (IOException e) {
                    System.err.println("Failed to load JAR: " + jar.getName());
                    e.printStackTrace();
                }
            }
        }
    	
        
        System.out.println(CBOMetric.countCBO(cu,combinedSolver));
        System.out.println(CBOMetric.calculateCBO(cu, combinedSolver));
        
		//System.out.println(CBOMetric.getCBO(cu,combinedSolver));
		
		//System.out.println(TypeUsageAnalyser.getGenericsType(cu));
		//System.out.println(CBOUtil.test(cu));
		//System.out.println(TypeUsageAnalyser.getInheiritedAndEmplementedClassesType(cu));
		
		//System.out.println(CBOUtil.getStaticClassesNames(cu));
		//System.out.println(CBOUtil.getObjectsType(cu,combinedSolver));
		//System.out.println(CBOUtil.getMostTypes(cu));
		//System.out.println(CBOUtil.getGenricTypes(cu));
		
    
    
        
        
      
        
  
       
        
        

		
	}
}
