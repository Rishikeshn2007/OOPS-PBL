import edu.gmu.campusly.model.*;
import edu.gmu.campusly.repository.*;
import edu.gmu.campusly.security.IdentityVerifier.VerifiedIdentity;
import edu.gmu.campusly.service.*;
import edu.gmu.campusly.exception.CampusException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.core.io.FileSystemResource;
import org.sqlite.SQLiteDataSource;
import java.util.*;
import java.time.LocalDate;
/** Offline executable check of the actual domain/repository/service classes, using an isolated in-memory DB. */
public class ApprovalSmokeTest {
 private static int checks;
 private static void check(boolean ok,String label) { if(!ok)throw new AssertionError(label);checks++; }
 private static void fails(Runnable operation,String label) { try { operation.run();throw new AssertionError(label); } catch(CampusException expected) { checks++; } }
 public static void main(String[] args) throws Exception {
  var ds=new SQLiteDataSource();ds.setUrl("jdbc:sqlite:file:approval-smoke?mode=memory&cache=shared&foreign_keys=on");
  try(var keeper=ds.getConnection()) {
   var schema=new ResourceDatabasePopulator(new FileSystemResource("backend/src/main/resources/schema.sql"));schema.setSeparator("@@");schema.execute(ds);
   var jdbc=new JdbcTemplate(ds);var mapper=new ObjectMapper();
   var campus=new CampusService(jdbc,mapper,new DataSourceTransactionManager(ds));
   var accounts=new AccountRepository(jdbc);var requests=new ResourceRequestRepository(jdbc);
   var approvals=new ApprovalService(accounts,requests,campus,mapper);
   var admin=new UserAccount("admin","admin@gmail.com","Admin","ADMIN",ApprovalStatus.APPROVED);
   var alice=accounts.register(new VerifiedIdentity("alice","alice@gmail.com","Alice"));
   check(alice.status()==ApprovalStatus.PENDING,"registration pending");
   fails(()->alice.requireApproved(),"pending user denied");
   var approved=approvals.reviewAccount(admin,"alice",ApprovalStatus.APPROVED);
   check(accounts.register(new VerifiedIdentity("alice","alice@gmail.com","Alice")).status()==ApprovalStatus.APPROVED,"login preserves approval");
   var room=campus.save("resources",null,mapper.valueToTree(Map.of("name","Lab","type","Lab","building","A","capacity",20,"status","Available")));
   var proposal=mapper.valueToTree(Map.of("resourceId",room.getId(),"date",LocalDate.now().plusDays(2).toString(),"start",9,"end",11,"purpose","Study","bookedBy","spoof"));
   var first=approvals.submit(approved,proposal);var second=approvals.submit(approved,proposal);
   check(first.status()==ApprovalStatus.PENDING,"request starts pending");
   check(first.email().equals("alice@gmail.com"),"server supplies identity");
   check(campus.list("bookings","").isEmpty(),"pending reserves nothing");
   var bob=accounts.register(new VerifiedIdentity("bob","bob@gmail.com","Bob"));
   bob=approvals.reviewAccount(admin,"bob",ApprovalStatus.APPROVED);
   check(approvals.requests(bob).isEmpty(),"ownership isolation");
   var saved=approvals.reviewRequest(admin,first.id(),ApprovalStatus.APPROVED,"OK");
   check(saved.bookingId()!=null && campus.list("bookings","").size()==1,"approval creates reservation");
   fails(()->approvals.reviewRequest(admin,first.id(),ApprovalStatus.APPROVED,""),"double approval denied");
   fails(()->approvals.reviewRequest(admin,second.id(),ApprovalStatus.APPROVED,""),"overlap denied");
   check(requests.find(second.id()).status()==ApprovalStatus.PENDING,"conflict rolls back review");
   check(campus.list("bookings","").size()==1,"no orphan bookings");
   approvals.reviewRequest(admin,second.id(),ApprovalStatus.REJECTED,"Taken");
   check(requests.find(second.id()).status()==ApprovalStatus.REJECTED,"rejection saved");
   check(campus.list("bookings","").size()==1,"rejection creates no booking");
   var other=mapper.valueToTree(Map.of("resourceId",room.getId(),"date",LocalDate.now().plusDays(2).toString(),"start",12,"end",13,"purpose","Study"));
   var third=approvals.submit(approved,other);
   approvals.reviewAccount(admin,"alice",ApprovalStatus.REJECTED);
   fails(()->approvals.reviewRequest(admin,third.id(),ApprovalStatus.APPROVED,""),"revoked owner denied");
   check(requests.find(third.id()).status()==ApprovalStatus.PENDING,"revoked review unchanged");
   fails(()->approvals.reviewAccount(approved,"bob",ApprovalStatus.REJECTED),"user cannot review");
   // Force a failure after reservation creation to verify the whole transaction rolls back.
   approvals.reviewAccount(admin,"alice",ApprovalStatus.APPROVED);
   jdbc.execute("CREATE TRIGGER fail_review BEFORE UPDATE ON resource_requests WHEN NEW.id='"+third.id()+"' BEGIN SELECT RAISE(ABORT,'test rollback'); END");
   try { approvals.reviewRequest(admin,third.id(),ApprovalStatus.APPROVED,"");throw new AssertionError("expected SQL failure"); }
   catch(org.springframework.dao.DataAccessException expected) { checks++; }
   check(campus.list("bookings","").size()==1,"booking rolls back when review write fails");
   check(requests.find(third.id()).status()==ApprovalStatus.PENDING,"review rollback preserves pending");
   System.out.println("PASS: "+checks+" domain and transaction checks");
  }
 }
}

