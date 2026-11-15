package edu.gmu.campusly.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
@org.springframework.core.annotation.Order(0)
@Component
public class DemoDataLoader implements ApplicationRunner {
 private final JdbcTemplate jdbc;private final ObjectMapper mapper;private final CampusService service;private final TransactionTemplate tx;
 public DemoDataLoader(JdbcTemplate jdbc,ObjectMapper mapper,CampusService service,PlatformTransactionManager manager){this.jdbc=jdbc;this.mapper=mapper;this.service=service;this.tx=new TransactionTemplate(manager);}
 public void run(ApplicationArguments args)throws Exception {
  if(jdbc.queryForObject("SELECT COUNT(*) FROM app_meta WHERE key='seeded'",Integer.class)>0)return;
  try(var input=new ClassPathResource("seed.json").getInputStream()){
   var data=mapper.readTree(input);
   tx.executeWithoutResult(status->{
    for(String module:new String[]{"students","faculty","courses","resources","activities"}){
     for(var record:data.get(module)){
      // preserve supplied stable IDs so seed foreign keys reference the same objects
      String id=record.get("id").asText();
      jdbc.update("INSERT INTO "+module+" (id,"+fields(record)+") VALUES (?,"+placeholders(record.size()-1)+")",values(record));
     }
    }
    jdbc.update("INSERT INTO app_meta(key) VALUES ('seeded')");
   });
  }
 }
 private String fields(com.fasterxml.jackson.databind.JsonNode record){java.util.List<String> names=new java.util.ArrayList<>();record.fieldNames().forEachRemaining(k->{if(!k.equals("id"))names.add(k);});return String.join(",",names);}
 private String placeholders(int size){return String.join(",",java.util.Collections.nCopies(size,"?"));}
 private Object[] values(com.fasterxml.jackson.databind.JsonNode record){java.util.List<Object> values=new java.util.ArrayList<>();values.add(record.get("id").asText());record.fields().forEachRemaining(e->{if(!e.getKey().equals("id"))values.add(e.getValue().isNumber()?e.getValue().intValue():e.getValue().asText());});return values.toArray();}
}
