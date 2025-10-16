package defectsUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

import java.util.stream.Stream;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JarTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;

import CBO.CBOMetric;
import DitOomr.MethodCollector;
import NOCMetric.ChildrenNB;
import encapsulationMetric.EncapsulationConsoleApp;
import encapsulationMetric.EncapsulationMetrics;
import importConflicts.ImportMetric;
import importConflicts.ImportUtil;
import javalyzerx.JavalyzerxMetric;
import exceptionsMetric.ExceptionType;



public class Utility {
	public static String getPathFromPatch (String patchPath) {
		String thirdLine = "";
	     try (BufferedReader reader = new BufferedReader(new FileReader(patchPath))) {
        	reader.readLine();
        	reader.readLine();
        	thirdLine = reader.readLine(); 
        } catch (IOException e) {
            e.printStackTrace();
        }
	     
	     String path = thirdLine.substring("--- a/".length());
	     return path;
	}
	
	//get the classes that have bugs in each project
	public static ArrayList<String> getBugClassesFromPatches(String PathToPatchesFolder){
		ArrayList<String> clspaths = new ArrayList<>();
		Path folderPath = Paths.get(PathToPatchesFolder);

        try (Stream<Path> paths = Files.walk(folderPath)) {
            paths
                .filter(path -> path.getFileName().toString().contains("src"))
                .forEach(path -> clspaths.add(getPathFromPatch(path.toString())));
        }catch(IOException e) {
        }
		return clspaths;
	}
	
	
	public static CompilationUnit getCompilationUnit(String classPath, CombinedTypeSolver solver) throws FileNotFoundException {
	    ParserConfiguration config = new ParserConfiguration()
	            .setSymbolResolver(new JavaSymbolSolver(solver));
	    JavaParser parser = new JavaParser(config);

	    File file = new File(classPath);
	    return parser.parse(file).getResult().orElseThrow();
	}
	
	public static String getClassName (String classpath) {
		String[] parts = classpath.split("[/\\\\]");
		String[] name = parts[parts.length-1].split("\\.");
		return name[0];
	}
	
	
	public static CombinedTypeSolver getCombinedTypeSolver(String fullclasspath) throws FileNotFoundException {
		
		File file = new File(fullclasspath);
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
        String sourcePath = ImportUtil.getSourcePath(fullclasspath, cu);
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
        
        return combinedSolver;
    	
	}
	
	public static void WriteCsvDefects4j(String defects4jpath, String csvfolderpath, String projectname, String projectsfolder) throws Exception {
	
		String csvpathbuggy = csvfolderpath +"\\"+ projectname +"_Bugs"+ ".csv";
		String csvpathfixed = csvfolderpath +"\\"+ projectname +"_Fixed"+ ".csv";
		System.out.println(csvpathbuggy);
		String patchpath = defects4jpath + "\\framework\\projects\\" + projectname + "\\patches";
		ArrayList<String> classpaths = getBugClassesFromPatches(patchpath);
		
		FileWriter writerbugs = new FileWriter(csvpathbuggy);
		FileWriter writerfixed = new FileWriter(csvpathfixed);
		writerbugs.write(" ,ICT,ICU,ICUN,ICD,ICUJ,ICC,ICW,CBO,TA,PUBA,PRIA,PROA,DA,LCOM5,JAXTL,JAXCL,JAXCD,JAXNC,JAXID,JAXII,JAXAC,JAXAM,NOC,TNE,JEC,CEC,JCKE,RTE,ERR,DIT,TM,EDM,ORM,OLM,ORR,OLR,ORMNA,ECORM,EOLM,AOLM,OOM,OMSC\n");
		writerfixed.write(" ,ICT,ICU,ICUN,ICD,ICUJ,ICC,ICW,CBO,TA,PUBA,PRIA,PROA,DA,LCOM5,JAXTL,JAXCL,JACD,JAXNC,JAXID,JAXII,JAXAC,JAXAM,NOC,TNE,JEC,CEC,JCKE,RTE,ERR,DIT,TM,EDM,ORM,OLM,ORR,OLR,ORMNA,ECORM,EOLM,AOLM,OOM,OMSC\n");
		String fullclasspathbugs ="";
		String fullclasspathfixed ="";
		
		
		int i =1;
		for(String path : classpaths) {
			fullclasspathbugs = projectsfolder +"\\"+ projectname + "\\Bugs\\Buggy_" + i + "\\" + path;
			
			File filebugs = new File(fullclasspathbugs);
			
			
			CombinedTypeSolver combinedsolver = getCombinedTypeSolver(fullclasspathbugs);
			CompilationUnit cu = getCompilationUnit(fullclasspathbugs,combinedsolver);
			ImportMetric imp = new ImportMetric(cu,fullclasspathbugs);
			EncapsulationMetrics encap = EncapsulationConsoleApp.analyzeEncapsulation(filebugs);
			JavalyzerxMetric jxm = new JavalyzerxMetric(cu,fullclasspathbugs);
			CBOMetric cbom = new CBOMetric(cu,combinedsolver);
			ChildrenNB nocm = new ChildrenNB(fullclasspathbugs);
			ExceptionType ex = new ExceptionType(fullclasspathbugs);
			MethodCollector mc = new MethodCollector(filebugs);
			
			
			//imp.filterUsedAndUnusedImports(cu, fullclasspath);
			//TM,EDM,ORM,OLM,ORR,OLR,ORMNA,ECORM,EOLM,AOLM,OOM,OMSC
			writerbugs.write("Buggy "+i+" : " + getClassName(path) + "," + imp.getTotalImports() + "," + imp.getUsedImports() + "," 
					+ imp.countUnusedImports(cu) +"," + imp.countDuplicateImports(cu) + "," + imp.countUnjudgedImports()
					+ "," + imp.getImportConflicts() + "," + imp.getWildCardImports() 
					+","+ cbom.getCBO()+ "," + encap.getTotal() + "," + encap.getPublic() + "," + encap.getPrivate() + "," 
					+ encap.getProtected() + "," + encap.getDefault() + "," + encap.getLCOM5()+ "," + 
					+jxm.getTotalLines() + "," +jxm.getLinesWithComments()+ "," + jxm.getClassDeclaration() +"," + jxm.getNestedClasses()
					+ "," +jxm.getInterfaceDeclaration()+ "," +jxm.getImplementedInterfaces()+ "," +jxm.getAbstractClasses()
					+ "," +jxm.getAbstractMethods()+","+nocm.getNOC()
					+"," +ex.getTotal() + "," + ex.getJdkExceptions()+ "," + ex.getCustomExceptions()+ "," + ex.getJdkCheckedExceptions() 
					+ "," +ex.getJdkRuntimeExceptions() + "," +ex.getJdkErrors() 
					+ "," +mc.getTotalMethods()+ "," +mc.getExplictmethods() + "," + mc.getOrmethods() + "," +mc.getOlmethods()  
					+ "," +mc.getOrratio()+ "," +mc.getOlration()+ "," +mc.getOrwithnoano()+ "," +mc.getMtconstmethods()
					+ "," +mc.getExcesiveol()+ "," +mc.getAmbgmethods()+ "," +mc.getOlandor()+ "," +mc.getOrwithsuper()+"\n");
			
			
			
			fullclasspathfixed = projectsfolder +"\\"+ projectname + "\\Fixed\\Fixed_" + i + "\\" + path;
			File filefixed = new File(fullclasspathfixed);
			
			CombinedTypeSolver combinedsolverfixed = getCombinedTypeSolver(fullclasspathfixed);
			CompilationUnit cufixed = getCompilationUnit(fullclasspathfixed,combinedsolverfixed);
			ImportMetric impfixed = new ImportMetric(cufixed,fullclasspathfixed);
			EncapsulationMetrics encapfixed = EncapsulationConsoleApp.analyzeEncapsulation(filefixed);
			JavalyzerxMetric jxmfixed = new JavalyzerxMetric(cufixed,fullclasspathfixed);
			CBOMetric cbomfixed = new CBOMetric(cufixed,combinedsolverfixed);
			ChildrenNB nocmfixed = new ChildrenNB(fullclasspathfixed);
			ExceptionType exfixed = new ExceptionType(fullclasspathfixed);
			MethodCollector mcfixed = new MethodCollector(filefixed);
			
			
			//imp.filterUsedAndUnusedImports(cu, fullclasspath);
			
			writerfixed.write("Fixed "+i+" : " + getClassName(path) + "," + impfixed.getTotalImports() + "," + impfixed.getUsedImports() + "," 
					+ impfixed.countUnusedImports(cu) +"," + impfixed.countDuplicateImports(cu) + "," + impfixed.countUnjudgedImports()
					+ "," + impfixed.getImportConflicts() + "," + impfixed.getWildCardImports() 
					+","+ cbomfixed.getCBO()
					+ "," + encapfixed.getTotal() + "," + encapfixed.getPublic() + "," + encapfixed.getPrivate() + "," 
					+ encapfixed.getProtected() + "," + encapfixed.getDefault() + "," + encapfixed.getLCOM5()+ "," + 
					+jxmfixed.getTotalLines() + "," +jxmfixed.getLinesWithComments()+ "," + jxmfixed.getClassDeclaration() +"," + jxmfixed.getNestedClasses()
					+ "," +jxmfixed.getInterfaceDeclaration()+ "," +jxmfixed.getImplementedInterfaces()+ "," +jxmfixed.getAbstractClasses()
					+ "," +jxmfixed.getAbstractMethods()+","+nocmfixed.getNOC()
					+"," +exfixed.getTotal() + "," + exfixed.getJdkExceptions()+ "," + exfixed.getCustomExceptions()+ "," + exfixed.getJdkCheckedExceptions() 
					+ "," +exfixed.getJdkRuntimeExceptions() + "," +ex.getJdkErrors() 
					+ "," +mcfixed.getTotalMethods()+ "," +mcfixed.getExplictmethods() + "," + mcfixed.getOrmethods() + "," +mcfixed.getOlmethods()  
					+ "," +mcfixed.getOrratio()+ "," +mcfixed.getOlration()+ "," +mcfixed.getOrwithnoano()+ "," +mcfixed.getMtconstmethods()
					+ "," +mcfixed.getExcesiveol()+ "," +mcfixed.getAmbgmethods()+ "," +mcfixed.getOlandor()+ "," +mcfixed.getOrwithsuper()+"\n");
			
			
			i++;
		
		}
		writerbugs.close();
		writerfixed.close();
		
		System.out.println("done");
		
		
	}
	
	
	public static void WriteCsvFile(String csvfolderpath, String fullclasspath) throws Exception {
		
		
		
		File file = new File(fullclasspath);
		
		
		CombinedTypeSolver combinedsolver = getCombinedTypeSolver(fullclasspath);
		CompilationUnit cu = getCompilationUnit(fullclasspath,combinedsolver);
		
		ImportMetric imp = new ImportMetric(cu,fullclasspath);
		EncapsulationMetrics encap = EncapsulationConsoleApp.analyzeEncapsulation(file);
		JavalyzerxMetric jxm = new JavalyzerxMetric(cu,fullclasspath);
		CBOMetric cbom = new CBOMetric(cu,combinedsolver);
		ChildrenNB nocm = new ChildrenNB(fullclasspath);
		ExceptionType ex = new ExceptionType(fullclasspath);
		MethodCollector mc = new MethodCollector(file);
		
		//imp.filterUsedAndUnusedImports(cu, fullclasspath);
		String csvpath = csvfolderpath +"\\"+getClassName(fullclasspath)+ ".csv";
		
		FileWriter writer = new FileWriter(csvpath);
		writer.write(" ,ICT,ICU,ICUN,ICD,ICUJ,ICC,ICW,CBO,TA,PUBA,PRIA,PROA,DA,LCOM5,JXTL,JXCL,JCD,JXNC,JXID,JXII,JXAC,JXAM,NOC,TNE,JEC,CEC,JCKE,RTE,ERR,,DIT,TM,EDM,ORM,OLM,ORR,OLR,ORMNA,ECORM,EOLM,AOLM,OOM,OMSC\n");
			
		writer.write( getClassName(fullclasspath)+".java" + "," + imp.getTotalImports() + "," + imp.getUsedImports() + "," 
						+ imp.countUnusedImports(cu) +"," + imp.countDuplicateImports(cu) + "," + imp.countUnjudgedImports()
						+ "," + imp.getImportConflicts() + "," + imp.getWildCardImports() 
						+","+ cbom.getCBO()+ "," + encap.getTotal() + "," + encap.getPublic() + "," + encap.getPrivate() + "," 
						+ encap.getProtected() + "," + encap.getDefault() + "," + encap.getLCOM5()+ "," + 
						+jxm.getTotalLines() + "," +jxm.getLinesWithComments()+ "," + jxm.getClassDeclaration() +"," + jxm.getNestedClasses()
						+ "," +jxm.getInterfaceDeclaration()+ "," +jxm.getImplementedInterfaces()+ "," +jxm.getAbstractClasses()
						+ "," +jxm.getAbstractMethods()+","+nocm.getNOC()
						+"," +ex.getTotal() + "," + ex.getJdkExceptions()+ "," + ex.getCustomExceptions()+ "," + ex.getJdkCheckedExceptions() 
						+ "," +ex.getJdkRuntimeExceptions() + "," +ex.getJdkErrors() 
						+ "," +mc.getTotalMethods()+ "," +mc.getExplictmethods() + "," + mc.getOrmethods() + "," +mc.getOlmethods()  
						+ "," +mc.getOrratio()+ "," +mc.getOlration()+ "," +mc.getOrwithnoano()+ "," +mc.getMtconstmethods()
						+ "," +mc.getExcesiveol()+ "," +mc.getAmbgmethods()+ "," +mc.getOlandor()+ "," +mc.getOrwithsuper()+"\n");
		writer.close();
		
		System.out.println("done");
		
		
	}
	
	
	
	
	
}
