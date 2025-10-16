package importConflicts;

import java.io.File;
import java.io.IOException;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;



public class Main {
    public static void main(String[] args) throws IOException {
    	
    	//String path ="C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop\\eclipse-workspace\\TPCollection\\src\\ex2\\Octet.java";
    	//String path ="C:\\Users\\aicha\\Videos\\projet_pluri\\Lang\\Bugs\\buggy_1\\src\\main\\java\\org\\apache\\commons\\lang3\\builder\\CompareToBuilder.java";
    	
    	//String path ="C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop\\eclipse-workspace\\Projet\\src\\main\\java\\importConflicts\\ImportUtil.java";
    	
    	//String fpath = "C:\\Users\\aicha\\Videos";
    	String path ="C:\\Users\\aicha\\Videos\\projet_pluri\\JacksonXml\\Bugs\\Buggy_3\\src/main/java/com/fasterxml/jackson/dataformat/xml/deser/FromXmlParser.java";
  
    	File file = new File(path);
		CompilationUnit cu = StaticJavaParser.parse(file);
		
		/*ImportMetric imp = new ImportMetric();
		
		imp.filterUsedAndUnusedImports(cu,path);
		System.out.println("Total Imports: " + imp.countImports(cu));
		//System.out.println("Imports conflicts: " + imp.countImportConflicts(cu,path) + ImportUtil.getImportConflictsSpecific(cu) + ImportUtil.getImportConflictsWildCard(cu,path));
		System.out.println("Used Imports: " + imp.countUsedImports(cu)+imp.getUsed());
		System.out.println("Unused Imports: " + imp.countUnusedImports(cu)+imp.getUnused());*/
		//System.out.println("Dublicate Imports: " + imp.countDuplicateImports(cu));
		//System.out.println("Wild card imports: " + imp.countWildCardImports(cu));
		//System.out.println("Cannot be classified: "+ imp.countUnjudgedImports()+imp.getNotClassified());
		
		//System.out.println(ImportsResolver.getImports(cu));
		
		
		
		
		       
		    
		
		 
		
    }
}
