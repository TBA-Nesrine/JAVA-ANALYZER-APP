package javalyzerx;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;

import com.github.javaparser.Range;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.comments.Comment;

public class LineCounter {
	
	
	
	public static long countTotalLines(String path) throws IOException {      
        Path sourcePath = Paths.get(path);
        long lineCount = Files.lines(sourcePath).count();   
        
        return lineCount;
	}
	
	
	public static int countNonEmptyLines(String classPath) throws IOException {
		int linecount = 0;
		BufferedReader reader = new BufferedReader(new FileReader(classPath));
		String line;
		while ((line = reader.readLine()) != null) {
		    if (!line.trim().isEmpty()) {
		        linecount++;
		    }
		}
		reader.close();
		return linecount;
		
	}
	
	
	
	public static int countComments(CompilationUnit cu) {
		List<Comment> comments = cu.getAllContainedComments();
	    
	    int totalCommentLines = 0;

	    for (Comment comment : comments) {
	        if (comment.getRange().isPresent()) {
	            Range range = comment.getRange().get();
	            int linesSpanned = range.end.line - range.begin.line + 1;
	            totalCommentLines += linesSpanned;
	        }
	    }

	    return totalCommentLines;
	}
	
	
	
	
	
	
	
	

    public static void main(String[] args) throws IOException {
        /*if (args.length == 0) {
            System.out.println("Usage: java LineCounter <source-directory>");
            return;
        }*/
    	
        String path = "C:\\Users\\aicha\\OneDrive - etu.usthb.dz\\Desktop\\eclipse-workspace\\TPCollection\\src\\ex2\\Octet.java";   
        Path sourcePath = Paths.get(path);
        //Path sourcePath = Paths.get(args[0]);
        int totalLines = 0;

        System.out.println("=== Détail du nombre de lignes par fichier ===\n");

        try (Stream<Path> paths = Files.walk(sourcePath)) {
            List<Path> javaFiles = paths
                    .filter(p -> p.toString().endsWith(".java"))
                    .toList();

            for (Path file : javaFiles) {
                long lineCount = Files.lines(file).count();
                totalLines += lineCount;
                System.out.printf("%-60s : %5d lignes%n", file.getFileName(), lineCount);
            }

            System.out.println("\n=== Total de lignes dans le projet : " + totalLines + " ===");

        } catch (IOException e) {
            System.err.println("Erreur lors de l'analyse des fichiers : " + e.getMessage());
        }
    }
}
