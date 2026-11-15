package edu.gmu.campusly;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
public class CampuslyApplication {
 public static void main(String[] args) {
  if(java.util.Arrays.asList(args).contains("--hash-admin-password")) {
   edu.gmu.campusly.security.AdminPasswordTool.main(args);return;
  }
  var application=new SpringApplication(CampuslyApplication.class);
  application.setDefaultProperties(edu.gmu.campusly.config.DotEnvLoader.load(java.nio.file.Path.of("")));
  application.run(args);
 }
}
