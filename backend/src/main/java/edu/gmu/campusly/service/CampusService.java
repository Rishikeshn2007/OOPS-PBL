package edu.gmu.campusly.service;
import edu.gmu.campusly.model.*;
import edu.gmu.campusly.repository.*;
import edu.gmu.campusly.exception.CampusException;
import com.fasterxml.jackson.databind.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import java.util.*;
import java.time.*;
import java.util.function.Predicate;
@Service
public class CampusService {
 private final Map<String,JdbcRepository<? extends BaseEntity>> repositories=new LinkedHashMap<>();
 private final ObjectMapper mapper; private final TransactionTemplate transactions;
 public CampusService(JdbcTemplate jdbc,ObjectMapper mapper,PlatformTransactionManager manager) {
  this.mapper=mapper; transactions=new TransactionTemplate(manager);
  register(jdbc,"students",Student.class);register(jdbc,"faculty",Faculty.class);
  register(jdbc,"courses",Course.class);register(jdbc,"resources",Resource.class);
  register(jdbc,"activities",Activity.class);register(jdbc,"bookings",Booking.class);
 }
 private <T extends BaseEntity> void register(JdbcTemplate jdbc,String name,Class<T> type) { repositories.put(name,new JdbcRepository<>(jdbc,mapper,name,type)); }
 private JdbcRepository<? extends BaseEntity> repo(String module) {
  var r=repositories.get(module); if(r==null) throw new CampusException(404,"Unknown module"); return r;
 }
 public List<? extends BaseEntity> list(String module,String query) {
  Predicate<BaseEntity> matches=x->mapper.valueToTree(x).toString().toLowerCase().contains(query.toLowerCase());
  return repo(module).findAll().stream().filter(matches).toList();
 }
 public BaseEntity get(String module,String id) { return repo(module).findById(id).orElseThrow(()->new CampusException(404,"Record not found")); }
 public synchronized Map<String,Object> snapshot() {
  Map<String,Object> data=new LinkedHashMap<>();repositories.keySet().forEach(k->data.put(k,list(k,"")));
  data.put("notifications",List.of());return data;
 }
 /** Monitor covers validation and commit, not just the availability read. DB triggers protect other processes too. */
 public synchronized BaseEntity save(String module,String id,JsonNode body) {
  return transactions.execute(status->saveInside(module,id,body));
 }
 private BaseEntity saveInside(String module,String id,JsonNode body) {
  repo(module); if(id!=null)get(module,id);
  Class<? extends BaseEntity> type=switch(module) {
   case "students"->Student.class;case "faculty"->Faculty.class;case "courses"->Course.class;
   case "resources"->Resource.class;case "activities"->Activity.class;default->Booking.class;
  };
  BaseEntity entity;
  try { entity=mapper.treeToValue(body,type); } catch(Exception e) { throw new CampusException(400,"Invalid fields or value types"); }
  entity.setId(id==null?UUID.randomUUID().toString():id);
  validate(entity);
  return persist(module,entity);
 }
 @SuppressWarnings("unchecked") private <T extends BaseEntity> T persist(String module,T entity) { return ((JdbcRepository<T>)repo(module)).save(entity); }
 public synchronized void delete(String module,String id) { if(!repo(module).delete(id))throw new CampusException(404,"Record not found"); }
 private void required(String... values) { for(String v:values)if(v==null||v.isBlank()||v.length()>250)throw new CampusException(400,"Required text must contain 1 to 250 characters"); }
 private void range(Integer v,int min,int max,String label) { if(v==null||v<min||v>max)throw new CampusException(400,label+" must be between "+min+" and "+max); }
 private void choice(String value,String... options) { required(value); if(!Arrays.asList(options).contains(value))throw new CampusException(400,"Invalid option: "+value); }
 private LocalDate date(String text) { try { return LocalDate.parse(text); } catch(Exception e) {throw new CampusException(400,"Date must be YYYY-MM-DD");} }
 public void validateBooking(Booking booking) { validate(booking); }
 /** Acquire the service monitor before opening a transaction, matching save's lock order. */
 public synchronized <T> T inTransaction(java.util.function.Supplier<T> operation) {
  return transactions.execute(status -> operation.get());
 }
 private void validate(BaseEntity e) {
  if(e instanceof Person p) {
   required(p.getName(),p.getEmail(),p.getDepartment(),p.getStatus());
   if(!p.getEmail().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))throw new CampusException(400,"Invalid email");
   choice(p.getDepartment(),"CSE","ISE","AIML","ECE","ME","CE");
  }
  if(e instanceof Student s) { required(s.getUsn());range(s.getYear(),1,4,"Year");choice(s.getStatus(),"Active","On leave","Alumni"); }
  if(e instanceof Faculty f) {
   choice(f.getStatus(),"Active","On leave");choice(f.getDesignation(),"Professor","Associate Professor","Assistant Professor","Lecturer");
  }
  if(e instanceof Course c) {
   required(c.getTitle(),c.getCode(),c.getDepartment(),c.getFacultyId());get("faculty",c.getFacultyId());
   choice(c.getDepartment(),"CSE","ISE","AIML","ECE","ME","CE");
   range(c.getSemester(),1,8,"Semester");range(c.getCredits(),1,6,"Credits");range(c.getSeats(),1,10000,"Seats");range(c.getEnrolled(),0,c.getSeats(),"Enrolled");
  }
  if(e instanceof Resource r) {
   required(r.getName(),r.getBuilding());range(r.getCapacity(),1,10000,"Capacity");
   choice(r.getType(),"Classroom","Lab","Equipment","Seminar Hall","Auditorium","Meeting Room");choice(r.getStatus(),"Available","Maintenance");
  }
  if(e instanceof Activity a) {
   required(a.getTitle(),a.getVenue(),a.getOrganizer());date(a.getDate());
   choice(a.getCategory(),"Academic","Technical","Workshop","Cultural","Sports","Career","Community");choice(a.getStatus(),"Upcoming","Ongoing","Completed","Cancelled");
  }
  if(e instanceof Booking b) {
   required(b.getResourceId(),b.getPurpose(),b.getBookedBy());LocalDate day=date(b.getDate());
   range(b.getStart(),8,17,"Start");range(b.getEnd(),b.getStart()+1,18,"End");
   if(day.isBefore(LocalDate.now())||(day.equals(LocalDate.now())&&b.getStart()<LocalTime.now().getHour()))throw new CampusException(400,"Booking cannot be in the past");
   Resource r=(Resource)get("resources",b.getResourceId());
   Bookable bookable=r; if(!bookable.canBook())throw new CampusException(409,"Resource is under maintenance");
   boolean overlap=list("bookings","").stream().map(x->(Booking)x).anyMatch(x->!x.getId().equals(b.getId())&&x.getResourceId().equals(b.getResourceId())&&x.getDate().equals(b.getDate())&&b.getStart()<x.getEnd()&&b.getEnd()>x.getStart());
   if(overlap)throw new CampusException(409,"Booking overlaps an existing reservation");
  }
 }
}
