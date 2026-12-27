import com.sun.source.util.JavacTask;
import java.io.IOException;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import javax.tools.*;

/** Run from the project root: java tools/RunTests.java (no Gradle or Minecraft needed). */
public class RunTests {
    static List<Path> sources(String dir) throws IOException {
        try (var s = Files.walk(Path.of(dir))) {
            return new ArrayList<>(s.filter(p -> p.toString().endsWith(".java")).toList());
        }
    }

    public static void main(String[] args) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        var files = compiler.getStandardFileManager(null, null, null);
        // 1. Syntax of every mod source (no type checking against Minecraft).
        var errors = new DiagnosticCollector<JavaFileObject>();
        var all = sources("src/main/java");
        ((JavacTask) compiler.getTask(null, files, errors, null, null,
                files.getJavaFileObjectsFromPaths(all))).parse();
        if (errors.getDiagnostics().stream().anyMatch(d -> d.getKind() == Diagnostic.Kind.ERROR)) {
            errors.getDiagnostics().forEach(System.err::println);
            System.exit(1);
        }
        System.out.println("Syntax OK: " + all.size() + " files");
        // 2. Core behaviour against small stubs.
        var out = Files.createTempDirectory("vexora-test");
        var units = sources("tools/stubs");
        for (String f : new String[]{"Category", "Setting", "Module", "ModuleManager"}) {
            units.add(Path.of("src/main/java/vexora/core/" + f + ".java"));
        }
        units.addAll(sources("src/main/java/vexora/ui/theme"));
        units.addAll(sources("src/main/java/vexora/ui/anim"));
        units.add(Path.of("src/main/java/vexora/ui/Geometry.java"));
        units.add(Path.of("tools/CoreTest.java"));
        boolean ok = compiler.getTask(null, files, null, List.of("-d", out.toString()), null,
                files.getJavaFileObjectsFromPaths(units)).call();
        if (!ok) System.exit(1);
        try (var loader = new URLClassLoader(new URL[]{out.toUri().toURL()})) {
            loader.loadClass("CoreTest").getMethod("run").invoke(null);
        }
    }
}
