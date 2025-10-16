package exceptionsMetric;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.StaticJavaParser;

import java.util.*;
import java.io.*;

public class ExceptionClasses {
	
	// this class get the name of exception classes in the defects project

    private static final String projectsFile = "C:\\Users\\Lilia\\Desktop\\projet_poo\\projects_name.txt";

    public static ArrayList<String> getClassNames() {
        ArrayList<String> classNames = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(projectsFile))) {
            String line;

            while ((line = br.readLine()) != null) {
                File folder = new File("C:\\defect_project\\" + line);

                if (folder.exists() && folder.isDirectory()) {
                    List<File> javaFiles = new ArrayList<>();
                    findJavaFiles(folder, javaFiles);

                    for (File file : javaFiles) {
                        try {
                            CompilationUnit unit = StaticJavaParser.parse(file);

                            unit.findAll(ClassOrInterfaceDeclaration.class).forEach(cls -> {
                                String pkg = unit.getPackageDeclaration()
                                                 .map(p -> p.getName().asString())
                                                 .orElse("");
                                String name = cls.getNameAsString();
                                String fullName = pkg.isEmpty() ? name : pkg + "." + name;
                                classNames.add(fullName);
                            });

                        } catch (Exception e) {
                            System.out.println("Could not parse: " + file.getPath());
                        }
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }

        return classNames;
    }

    private static void findJavaFiles(File folder, List<File> files) {
        for (File f : Objects.requireNonNull(folder.listFiles())) {
            if (f.isDirectory()) {
                findJavaFiles(f, files);
            } else if (f.getName().endsWith(".java")) {
                files.add(f);
            }
        }
    }

   /* public static void main(String[] args) {
        ArrayList<String> names = getClassNames();
        names.forEach(System.out::println);
    }*/
}