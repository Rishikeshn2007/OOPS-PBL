package edu.gmu.campusly;
import edu.gmu.campusly.model.*;
import edu.gmu.campusly.service.*;
import edu.gmu.campusly.exception.CampusException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import java.util.concurrent.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:sqlite::memory:?foreign_keys=on"})
@AutoConfigureMockMvc
class CampusIntegrationTest {
 @Autowired CampusService service; @Autowired ObjectMapper mapper; @Autowired MockMvc mvc; @Autowired JdbcTemplate jdbc;
 @Autowired org.springframework.web.context.WebApplicationContext context;
 @BeforeEach void authenticateAdmin() {
  var session=new org.springframework.mock.web.MockHttpSession();
  session.setAttribute(AuthenticationService.ADMIN_SESSION,new UserAccount("admin","admin@gmail.com","Admin","ADMIN",ApprovalStatus.APPROVED));
  mvc=org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup(context)
   .defaultRequest(get("/").session(session).header("X-Campusly-Request","true")).build();
 }
 private final List<String[]> created=new ArrayList<>();
 private BaseEntity add(String module,Map<String,Object> values) {
  var entity=service.save(module,null,mapper.valueToTree(values));created.add(new String[]{module,entity.getId()});return entity;
 }
 private Map<String,Object> resource(){return new HashMap<>(Map.of("name","Test Lab","type","Lab","building","Block A","capacity",20,"status","Available"));}
 private Map<String,Object> booking(String id,int start,int end){return new HashMap<>(Map.of("resourceId",id,"date",LocalDate.now().plusDays(2).toString(),"start",start,"end",end,"purpose","Test","bookedBy","Tester"));}
 @AfterEach void cleanup(){Collections.reverse(created);for(var x:created)service.delete(x[0],x[1]);}
 @Test void studentCrudSearchAndDuplicate()throws Exception {
  var data=new HashMap<String,Object>(Map.of("name","Test Student","usn","TEST-USN","email","test@example.com","department","CSE","year",2,"status","Active"));
  var s=(Student)add("students",data);assertTrue(service.list("students","TEST-USN").stream().anyMatch(x->x.getId().equals(s.getId())));
  data.put("name","Updated Student");service.save("students",s.getId(),mapper.valueToTree(data));assertEquals("Updated Student",((Student)service.get("students",s.getId())).getName());
  mvc.perform(post("/api/students").contentType("application/json").content(mapper.writeValueAsString(data))).andExpect(status().isConflict());
  data.put("year",2.5);mvc.perform(post("/api/students").contentType("application/json").content(mapper.writeValueAsString(data))).andExpect(status().isBadRequest());
  data.put("year",9);mvc.perform(post("/api/students").contentType("application/json").content(mapper.writeValueAsString(data))).andExpect(status().isBadRequest());
  mvc.perform(get("/api/students/does-not-exist")).andExpect(status().isNotFound());
 }
 @Test void courseForeignKeysAndCapacity()throws Exception {
  var f=add("faculty",Map.of("name","Test Teacher","email","teacher@example.com","department","CSE","status","Active","designation","Professor"));
  var values=new HashMap<String,Object>(Map.of("title","Test Course","code","TEST101","department","CSE","facultyId",f.getId(),"semester",3,"credits",4,"seats",30,"enrolled",20));
  var c=add("courses",values);
  mvc.perform(delete("/api/faculty/"+f.getId())).andExpect(status().isConflict());
  values.put("enrolled",31);mvc.perform(put("/api/courses/"+c.getId()).contentType("application/json").content(mapper.writeValueAsString(values))).andExpect(status().isBadRequest());
 }
 @Test void bookingOverlapAdjacentAndMaintenance() {
  var r=add("resources",resource());add("bookings",booking(r.getId(),9,11));
  assertEquals(409,assertThrows(CampusException.class,()->service.save("bookings",null,mapper.valueToTree(booking(r.getId(),10,12)))).getStatus());
  add("bookings",booking(r.getId(),11,12));
  var unavailable=resource();unavailable.put("status","Maintenance");var m=add("resources",unavailable);
  assertThrows(CampusException.class,()->service.save("bookings",null,mapper.valueToTree(booking(m.getId(),12,13))));
  var invalid=booking(r.getId(),14,15);invalid.put("date",LocalDate.now().minusDays(1).toString());assertThrows(CampusException.class,()->service.save("bookings",null,mapper.valueToTree(invalid)));
 }
 @Test void simultaneousBookingHasExactlyOneWinner()throws Exception {
  var r=add("resources",resource());var pool=Executors.newFixedThreadPool(8);var gate=new CountDownLatch(1);
  try{
   List<Future<String>> results=new ArrayList<>();
   for(int i=0;i<8;i++)results.add(pool.submit(()->{gate.await();try{return service.save("bookings",null,mapper.valueToTree(booking(r.getId(),12,14))).getId();}catch(CampusException e){assertEquals(409,e.getStatus());return null;}}));
   gate.countDown();int winners=0;for(var future:results){String id=future.get(15,TimeUnit.SECONDS);if(id!=null){winners++;created.add(new String[]{"bookings",id});}}
   assertEquals(1,winners);
  }finally{pool.shutdownNow();}
 }
 @Test void sqlTriggerProtectsDirectJdbcWrites() {
  var r=add("resources",resource());add("bookings",booking(r.getId(),9,11));
  assertThrows(org.springframework.dao.DataAccessException.class,()->jdbc.update("INSERT INTO bookings(id,resourceId,date,start,end,purpose,bookedBy) VALUES(?,?,?,?,?,?,?)",UUID.randomUUID().toString(),r.getId(),LocalDate.now().plusDays(2).toString(),10,12,"Direct JDBC","Test"));
 }
 @Test void polymorphicResourcesAndActivityCrud() {
  var r=add("resources",resource());assertInstanceOf(Laboratory.class,service.get("resources",r.getId()));assertTrue(service.get("resources",r.getId()).summary().startsWith("Practical laboratory"));
  var e=resource();e.put("type","Equipment");var equipment=add("resources",e);assertInstanceOf(Equipment.class,service.get("resources",equipment.getId()));
  add("activities",Map.of("title","Test Event","category","Technical","date",LocalDate.now().toString(),"venue","Test Lab","organizer","Club","status","Upcoming"));
 }
 @Test void exportAndMalformedRequests()throws Exception {
  mvc.perform(get("/api/export")).andExpect(status().isOk()).andExpect(header().string("Content-Disposition","attachment; filename=campusly-export.json")).andExpect(jsonPath("$.students").isArray());
  mvc.perform(post("/api/students").contentType("application/json").content("{")).andExpect(status().isBadRequest());
  mvc.perform(get("/api/not_a_table")).andExpect(status().isNotFound());
 }
}
