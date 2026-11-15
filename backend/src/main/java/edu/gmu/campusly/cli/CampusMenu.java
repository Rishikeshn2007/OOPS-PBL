package edu.gmu.campusly.cli;
import edu.gmu.campusly.service.CampusService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.Scanner;
@org.springframework.core.annotation.Order(1)
@Component
@Profile("cli")
public class CampusMenu implements CommandLineRunner {
 private final CampusService service;private final ObjectMapper mapper;
 public CampusMenu(CampusService service,ObjectMapper mapper){this.service=service;this.mapper=mapper;}
 public void run(String... args) {
  Scanner in=new Scanner(System.in);
  while(true){
   System.out.println("Campusly: 1 List/search  2 Add  3 Update  4 Delete  0 Exit menu");
   if(!in.hasNextLine())break;String option=in.nextLine();if(option.equals("0"))break;
   try {
    System.out.println("Module: students / faculty / courses / resources / activities / bookings");String module=in.nextLine();
    switch(option){
     case "1" -> {System.out.println("Search (blank for all):");String q=in.nextLine();for(var entity:service.list(module,q))System.out.println(entity.getId()+" | "+entity.summary()+" | "+mapper.writeValueAsString(entity));}
     case "2" -> {System.out.println("JSON record:");System.out.println(service.save(module,null,mapper.readTree(in.nextLine())).summary());}
     case "3" -> {System.out.println("ID:");String id=in.nextLine();System.out.println("Complete JSON record:");System.out.println(service.save(module,id,mapper.readTree(in.nextLine())).summary());}
     case "4" -> {System.out.println("ID:");service.delete(module,in.nextLine());System.out.println("Deleted");}
     default -> System.out.println("Invalid menu option");
    }
   } catch(Exception e){System.out.println("Error: "+e.getMessage());}
  }
 }
}
