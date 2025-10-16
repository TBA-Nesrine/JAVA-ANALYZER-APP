package defectsUtils;

import java.io.File;
import java.util.ArrayList;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;

import CBO.CBOMetric;
import importConflicts.ImportUtil;

public class Main {
	public static void main(String[] args) throws Exception {
		//System.out.println(Utility.getPathFromPatch("C:\\Users\\aicha\\Videos\\defects4j\\framework\\projects\\Closure\\patches\\2.src.patch"));
		/*ArrayList<String> paths = Utility.getBugClassesFromPatches("C:\\Users\\aicha\\Videos\\defects4j\\framework\\projects\\JacksonXml\\patches");
		for(String s : paths) {
			System.out.println(s);
		}*/
		String path ="C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop\\eclipse-workspace\\TPCollection\\src\\ex2\\Octet.java";
		
		/*File file = new File(path);
		CompilationUnit cu = StaticJavaParser.parse(file);
		String pkg = cu.getPackageDeclaration().get().getNameAsString();
	    System.out.println(pkg);*/
		//System.out.println(ImportUtil.getSourcePath(path,cu));
		//System.out.println(CBOMetric.getCBO(Utility.getCompilationUnit(path,Utility.getCombinedTypeSolver(path)),Utility.getCombinedTypeSolver(path)));
		
		//String projectsfolder = "C:\\Users\\aicha\\Videos\\projet_pluri";
		//String projectname ="JacksonXml";
		//String path = "src/main/java/com/fasterxml/jackson/dataformat/xml/deser/FromXmlParser.java";
		//String fullclasspath = projectsfolder +"\\"+ projectname + "\\Bugs\\Buggy_1" + "\\" + path;
		//System.out.println(Utility.getclassname(path));
		//System.out.println(fullclasspath);
		//System.out.println( ImportUtil.getSourcePath(fullclasspath, Utility.getCompilationUnit(fullclasspath)));
		//Utility.WriteCsvDefects4j("C:\\Users\\aicha\\Videos\\defects4j", "C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop", "JacksonXml", "C:\\Users\\aicha\\Videos\\projet_pluri");
		Utility.WriteCsvFile("C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop", path);
	}
}
