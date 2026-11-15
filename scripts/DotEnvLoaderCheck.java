import edu.gmu.campusly.config.DotEnvLoader;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Standalone checks: javac the loader and this file, then run from the repository root. */
public class DotEnvLoaderCheck {
 private static int count;
 private static void check(boolean condition) {
  if(!condition)throw new AssertionError("Dotenv check "+(count+1)+" failed");
  count++;
 }
 public static void main(String[] args)throws Exception {
  Path temporary=Files.createTempDirectory(Path.of("backend/target"),"dotenv-check-");
  Path root=Files.createDirectory(temporary.resolve("project"));
  Path backend=Files.createDirectory(root.resolve("backend"));
  check(DotEnvLoader.load(root).isEmpty());
  Files.writeString(root.resolve(".env"),"\uFEFF# comment\nFIREBASE_PROJECT_ID=compusly-test\n"+
   "GOOGLE_APPLICATION_CREDENTIALS=C:\\private\\service-account.json\n"+
   "CAMPUSLY_ADMIN_PASSWORD='  a$#=b password  '\n"+
   "export EMPTY=\nDOUBLE=\"double quoted\"\nDUPLICATE=old\nDUPLICATE=new\n",StandardCharsets.UTF_8);
  Map<String,Object> values=DotEnvLoader.load(root);
  check("compusly-test".equals(values.get("FIREBASE_PROJECT_ID")));
  check("C:\\private\\service-account.json".equals(values.get("GOOGLE_APPLICATION_CREDENTIALS")));
  check("  a$#=b password  ".equals(values.get("CAMPUSLY_ADMIN_PASSWORD")));
  check("".equals(values.get("EMPTY")));
  check("double quoted".equals(values.get("DOUBLE")));
  check("new".equals(values.get("DUPLICATE")));
  check(values.equals(DotEnvLoader.load(backend)));
  Files.writeString(backend.resolve(".env"),"LOCAL=yes\n");
  check("yes".equals(DotEnvLoader.load(backend).get("LOCAL")));
  Files.writeString(backend.resolve(".env"),"PASSWORD='never-print-this\n");
  try { DotEnvLoader.load(backend);throw new AssertionError("Unclosed quote accepted"); }
  catch(IllegalArgumentException expected) {
   check(!expected.getMessage().contains("never-print-this"));
  }
  Files.writeString(backend.resolve(".env"),"bad key=value\n");
  try { DotEnvLoader.load(backend);throw new AssertionError("Invalid key accepted"); }
  catch(IllegalArgumentException expected) { check(expected.getMessage().contains("line 1")); }
  System.out.println("PASS: "+count+" dotenv checks");
 }
}
