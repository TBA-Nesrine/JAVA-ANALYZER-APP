package DitOomr;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;

import java.io.File;

public class SetupParser {
    public static JavaParser configureParser(File sourceRoot) {
        // Création d'un solver combiné qui inclut la réflexion et le code source
        CombinedTypeSolver typeSolver = new CombinedTypeSolver();
        typeSolver.add(new ReflectionTypeSolver()); // Pour résoudre les types du JDK (java.lang.Object, etc.)
        typeSolver.add(new JavaParserTypeSolver(sourceRoot)); // Pour résoudre les types de ton code source

        // Configurer le symbol solver avec le type solver
        JavaSymbolSolver symbolSolver = new JavaSymbolSolver(typeSolver);

        // Retourner un parser configuré avec le symbol solver
        ParserConfiguration config = new ParserConfiguration().setSymbolResolver(symbolSolver);
        return new JavaParser(config);
    }
}
