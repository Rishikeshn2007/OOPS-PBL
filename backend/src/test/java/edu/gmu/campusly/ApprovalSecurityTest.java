package edu.gmu.campusly;
import edu.gmu.campusly.model.*;
import edu.gmu.campusly.security.IdentityVerifier;
import edu.gmu.campusly.service.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import com.fasterxml.jackson.databind.*;
import java.time.LocalDate;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:sqlite::memory:?foreign_keys=on","campusly.admin.email=admin@gmail.com"})
@AutoConfigureMockMvc
class ApprovalSecurityTest {
 @org.springframework.test.context.DynamicPropertySource
 static void adminPassword(org.springframework.test.context.DynamicPropertyRegistry registry) {
  String hash=new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("test-admin-password");
  registry.add("campusly.admin.password-hash",()->hash);
 }
 @Autowired MockMvc mvc; @Autowired ObjectMapper mapper; @Autowired JdbcTemplate jdbc;
 @Autowired CampusService campus; @Autowired ApprovalService approvals;
 @MockitoBean IdentityVerifier verifier;
 private MockHttpSession admin;
 private String uid,resourceId;
 private final UserAccount administrator=new UserAccount("admin","admin@gmail.com","Admin","ADMIN",ApprovalStatus.APPROVED);
 @BeforeEach void setup() {
  uid=UUID.randomUUID().toString();
  when(verifier.verify("alice")).thenReturn(new IdentityVerifier.VerifiedIdentity(uid,"alice@gmail.com","Alice"));
  when(verifier.verify("bob")).thenReturn(new IdentityVerifier.VerifiedIdentity("bob-"+uid,"bob@gmail.com","Bob"));
  when(verifier.verify("invalid")).thenThrow(new edu.gmu.campusly.exception.CampusException(401,"Invalid token"));
  admin=new MockHttpSession();admin.setAttribute(AuthenticationService.ADMIN_SESSION,administrator);
  resourceId=campus.save("resources",null,mapper.valueToTree(Map.of("name","Test room","type","Classroom","building","Block A","capacity",20,"status","Available"))).getId();
 }
 @AfterEach void cleanup() {
  jdbc.update("DELETE FROM resource_requests");
  jdbc.update("DELETE FROM bookings WHERE resourceId=?",resourceId);
  jdbc.update("DELETE FROM resources WHERE id=?",resourceId);
  jdbc.update("DELETE FROM user_accounts");
 }
 private String proposal() throws Exception {
  return mapper.writeValueAsString(Map.of("resourceId",resourceId,"date",LocalDate.now().plusDays(2).toString(),"start",9,"end",11,"purpose","Study","bookedBy","Spoofed"));
 }
 private UserAccount registerApproved(String token,String id) throws Exception {
  mvc.perform(get("/api/auth/me").header("Authorization","Bearer "+token)).andExpect(status().isOk());
  return approvals.reviewAccount(administrator,id,ApprovalStatus.APPROVED);
 }
 private String submit(String token) throws Exception {
  var result=mvc.perform(post("/api/requests").header("Authorization","Bearer "+token).header("X-Campusly-Request","true")
    .contentType("application/json").content(proposal())).andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PENDING")).andReturn();
  return mapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
 }
 @Test void anonymousInvalidAndPendingCannotReadOrWrite() throws Exception {
  mvc.perform(get("/api/state")).andExpect(status().isUnauthorized());
  mvc.perform(get("/api/state").header("Authorization","Bearer invalid")).andExpect(status().isUnauthorized());
  mvc.perform(get("/api/auth/me").header("Authorization","Bearer alice")).andExpect(jsonPath("$.status").value("PENDING"));
  mvc.perform(get("/api/state").header("Authorization","Bearer alice")).andExpect(status().isForbidden());
  mvc.perform(post("/api/requests").header("Authorization","Bearer alice").header("X-Campusly-Request","true").contentType("application/json").content(proposal())).andExpect(status().isForbidden());
 }
 @Test void adminPasswordLoginLogoutAndSessionReplacement() throws Exception {
  mvc.perform(post("/api/auth/admin/login").header("X-Campusly-Request","true").contentType("application/json")
   .content("{\"email\":\"admin@gmail.com\",\"password\":\"wrong\"}")).andExpect(status().isUnauthorized());
  var old=new MockHttpSession();
  var result=mvc.perform(post("/api/auth/admin/login").session(old).header("X-Campusly-Request","true").contentType("application/json")
   .content("{\"email\":\"admin@gmail.com\",\"password\":\"test-admin-password\"}")).andExpect(status().isOk())
   .andExpect(jsonPath("$.role").value("ADMIN")).andReturn();
  assertTrue(old.isInvalid());
  var authenticated=(MockHttpSession)result.getRequest().getSession(false);
  mvc.perform(get("/api/admin/users").session(authenticated)).andExpect(status().isOk());
  mvc.perform(post("/api/auth/logout").session(authenticated).header("X-Campusly-Request","true")).andExpect(status().isNoContent());
  assertTrue(authenticated.isInvalid());
  mvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
 }
 @Test void onlyAdminsManageAndRequestsArePrivate() throws Exception {
  registerApproved("alice",uid);registerApproved("bob","bob-"+uid);
  String id=submit("alice");
  mvc.perform(get("/api/requests").header("Authorization","Bearer bob")).andExpect(jsonPath("$.length()").value(0));
  mvc.perform(get("/api/state").header("Authorization","Bearer alice")).andExpect(jsonPath("$.students").doesNotExist()).andExpect(jsonPath("$.bookings").doesNotExist());
  mvc.perform(get("/api/admin/users").header("Authorization","Bearer alice")).andExpect(status().isForbidden());
  mvc.perform(post("/api/bookings").header("Authorization","Bearer alice").header("X-Campusly-Request","true").contentType("application/json").content(proposal())).andExpect(status().isForbidden());
  mvc.perform(put("/api/admin/requests/"+id).header("Authorization","Bearer alice").header("X-Campusly-Request","true").contentType("application/json").content("{\"status\":\"APPROVED\"}")).andExpect(status().isForbidden());
  assertEquals("alice@gmail.com",approvals.requests(administrator).get(0).email());
 }
 @Test void approvalCreatesOneBookingAndConflictsRollback() throws Exception {
  registerApproved("alice",uid);
  String first=submit("alice"),second=submit("alice");
  assertEquals(0,campus.list("bookings","").size());
  var approved=approvals.reviewRequest(administrator,first,ApprovalStatus.APPROVED,"OK");
  assertNotNull(approved.bookingId());assertEquals(1,campus.list("bookings","").size());
  assertThrows(edu.gmu.campusly.exception.CampusException.class,()->approvals.reviewRequest(administrator,first,ApprovalStatus.APPROVED,"again"));
  assertThrows(edu.gmu.campusly.exception.CampusException.class,()->approvals.reviewRequest(administrator,second,ApprovalStatus.APPROVED,"conflict"));
  assertEquals(ApprovalStatus.PENDING,approvals.requests(administrator).stream().filter(r->r.id().equals(second)).findFirst().orElseThrow().status());
  approvals.reviewRequest(administrator,second,ApprovalStatus.REJECTED,"Unavailable");
  assertEquals(1,campus.list("bookings","").size());
 }
 @Test void revokedAccountsBlockedAndMissingCsrfHeaderRejected() throws Exception {
  registerApproved("alice",uid);String id=submit("alice");
  approvals.reviewAccount(administrator,uid,ApprovalStatus.REJECTED);
  mvc.perform(get("/api/requests").header("Authorization","Bearer alice")).andExpect(status().isForbidden());
  assertThrows(edu.gmu.campusly.exception.CampusException.class,()->approvals.reviewRequest(administrator,id,ApprovalStatus.APPROVED,""));
  mvc.perform(put("/api/admin/users/"+uid).session(admin).contentType("application/json").content("{\"status\":\"APPROVED\"}")).andExpect(status().isForbidden());
  mvc.perform(get("/api/auth/me").header("Authorization","Bearer alice")).andExpect(jsonPath("$.status").value("REJECTED"));
 }
}

