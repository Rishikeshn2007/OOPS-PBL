package edu.gmu.campusly.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Reads local configuration without executing shell code or logging secret values. */
public final class DotEnvLoader {
 private DotEnvLoader() {}

 public static Map<String,Object> load(Path workingDirectory) {
  Path directory=workingDirectory.toAbsolutePath().normalize();
  Path file=directory.resolve(".env");
  // Support both the packaged root launch and Maven launched from backend/.
  if(!Files.isRegularFile(file) && directory.getFileName()!=null
      && "backend".equals(directory.getFileName().toString())) {
   file=directory.getParent().resolve(".env");
  }
  if(!Files.isRegularFile(file))return Map.of();
  try {
   Map<String,Object> values=new LinkedHashMap<>();
   int number=0;
   for(String source:Files.readAllLines(file,StandardCharsets.UTF_8)) {
    number++;
    String line=source.strip();
    if(number==1 && line.startsWith("\uFEFF"))line=line.substring(1).strip();
    if(line.isEmpty()||line.startsWith("#"))continue;
    if(line.startsWith("export "))line=line.substring(7).strip();
    int separator=line.indexOf('=');
    if(separator<1)throw invalid(number);
    String key=line.substring(0,separator).strip();
    if(!key.matches("[A-Za-z_][A-Za-z0-9_]*"))throw invalid(number);
    String value=line.substring(separator+1).strip();
    if(value.startsWith("\"")||value.startsWith("'")) {
     char quote=value.charAt(0);
     if(value.length()<2||value.charAt(value.length()-1)!=quote)throw invalid(number);
     value=value.substring(1,value.length()-1);
    }
    // Preserve literal dollar signs, backslashes, equals signs and password characters.
    values.put(key,value);
   }
   return values;
  } catch(IOException e) {
   throw new IllegalStateException("Cannot read the local .env configuration.",e);
  }
 }
 private static IllegalArgumentException invalid(int line) {
  return new IllegalArgumentException("Invalid .env syntax at line "+line+". Use KEY=value or KEY='value'.");
 }
}
