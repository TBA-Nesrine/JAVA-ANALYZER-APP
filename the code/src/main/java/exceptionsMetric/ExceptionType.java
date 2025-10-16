package exceptionsMetric;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.resolution.types.ResolvedReferenceType;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExceptionType {
	
	private int jdkExceptions = 0, customExceptions = 0;
	private  int jdkcheckedexceptions = 0;
	private int jdkruntimexceptions = 0;
	private  int jdkerrors = 0;
	private int total = 0 ;
	
	public  int getJdkExceptions() {
	    return jdkExceptions;
	}

	public int getCustomExceptions() {
	    return customExceptions;
	}

	public int getJdkCheckedExceptions() {
	    return jdkcheckedexceptions;
	}

	public int getJdkRuntimeExceptions() {
	    return jdkruntimexceptions;
	}

	public  int getJdkErrors() {
	    return jdkerrors;
	}

	public  int getTotal() {
	    return total;
	}
	
	
	public void setJdkExceptions(int value) {
	    jdkExceptions = value;
	}

	public  void setCustomExceptions(int value) {
	    customExceptions = value;
	}

	public  void setJdkCheckedExceptions(int value) {
	    jdkcheckedexceptions = value;
	}

	public void setJdkRuntimeExceptions(int value) {
	    jdkruntimexceptions = value;
	}

	public void setJdkErrors(int value) {
	    jdkerrors = value;
	}

	public void setTotal(int value) {
	    total = value;
	}


	
	
	public ExceptionType(String path) throws Exception,IOException {
		Exceptionscounter x = new Exceptionscounter(path);
		total = x.total;
		for(String exceptionname : Exceptionscounter.mergeExceptionSets()) {
			if(ListJDKClasses.jdkclasses1().contains(exceptionname)) {
				jdkExceptions++;
				Class<?> clazz = Class.forName(exceptionname);
				if (Error.class.isAssignableFrom(clazz)) {
                    jdkerrors++;
                } else if (RuntimeException.class.isAssignableFrom(clazz)) {
                    jdkruntimexceptions++;
                } else if (Exception.class.isAssignableFrom(clazz)) {
                    jdkcheckedexceptions++;
                }
			}else if(ListJDKClasses.jdkclasses2().contains(exceptionname)) {
				jdkExceptions++;
				Class<?> clazz = Class.forName(exceptionname);
				if (Error.class.isAssignableFrom(clazz)) {
                    jdkerrors++;
                } else if (RuntimeException.class.isAssignableFrom(clazz)) {
                    jdkruntimexceptions++;
                } else if (Exception.class.isAssignableFrom(clazz)) {
                    jdkcheckedexceptions++;
                }
			}else {
				customExceptions++;
			}
			x.setTotal(0);
			
		
	}}
	
	public static void classifyExceptions() {
		
	}
	
	public static void main(String[] args)throws Exception,IOException  {
		//ExceptionType a = new ExceptionType("C:\\defect_project\\Jsoup\\Bugs\\buggy_1\\src\\main\\java\\org\\jsoup\\DataUtil.java");
		ExceptionType a = new ExceptionType("C:\\Users\\Lilia\\Desktop\\TP_POO_s4\\tp4\\src\\tp4\\Octet.java");
		//ExceptionType a = new ExceptionType("C:\\Users\\Lilia\\Desktop\\projet_poo\\TestExceptions.java");
		//System.out.println("throws :: ");
		//Exceptionscounter.getDeclaredThrownExceptions().forEach(System.out::println);
		//System.out.println("threwwnew :: ");
		//Exceptionscounter.getThrownExceptions().forEach(System.out::println);
		//Exceptionscounter.mergeExceptionSets().forEach(System.out::println);
		System.out.println("jdk :: "+a.jdkExceptions);
		System.out.println("custom :: "+a.customExceptions);
		System.out.println("jdkruntime :: "+a.jdkruntimexceptions);
		System.out.println("jdkchecked :: "+a.jdkcheckedexceptions);
		System.out.println("jdkerrors :: "+a.jdkerrors);
		System.out.println("total :: "+a.total);
			
	}
	
}

