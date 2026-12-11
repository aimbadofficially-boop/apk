import com.github.javaparser.StaticJavaParser;
import java.nio.file.Paths;

/** Syntax parser only: does not resolve Android APIs/resources or compile the app. */
public final class ParseJava {
    public static void main(String[] args) throws Exception {
        for (String path : args) StaticJavaParser.parse(Paths.get(path));
        System.out.println("PASS: Java syntax parsed for " + args.length + " modified/new app sources");
    }
}
