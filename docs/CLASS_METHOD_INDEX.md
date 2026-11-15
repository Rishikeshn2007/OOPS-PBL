# Java class and method inventory
Declared constructors and methods from the delivered source. Inherited Object methods are omitted. Getters and setters are included.

## CampuslyApplication.java
```java
public static void main(String[] args)
```

## cli/CampusMenu.java
```java
public CampusMenu(CampusService service,ObjectMapper mapper)
public void run(String... args)
```

## controller/CampusController.java
```java
public CampusController(CampusService service,ExportService exports)
public Map<String,Object> state()
public ResponseEntity<byte[]> export()
public List<? extends BaseEntity> list(@PathVariable String module,@RequestParam(defaultValue="")
public BaseEntity get(@PathVariable String module,@PathVariable String id)
public BaseEntity create(@PathVariable String module,@RequestBody JsonNode body)
public BaseEntity update(@PathVariable String module,@PathVariable String id,@RequestBody JsonNode body)
public void delete(@PathVariable String module,@PathVariable String id)
```

## exception/ApiExceptionHandler.java
```java
public ResponseEntity<?> campus(CampusException e)
public ResponseEntity<?> database(DataAccessException e)
public ResponseEntity<?> invalid(Exception e)
```

## exception/CampusException.java
```java
public CampusException(int status,String message)
public int getStatus()
```

## model/Activity.java
```java
public Activity()
public Activity(String id)
public String getTitle()
public void setTitle(String title)
public String getCategory()
public void setCategory(String category)
public String getDate()
public void setDate(String date)
public String getVenue()
public void setVenue(String venue)
public String getOrganizer()
public void setOrganizer(String organizer)
public String getStatus()
public void setStatus(String status)
public String summary()
```

## model/BaseEntity.java
```java
public BaseEntity()
public BaseEntity(String id)
public String getId()
public void setId(String id)
public abstract String summary()
```

## model/Bookable.java
```java
```

## model/Booking.java
```java
public Booking()
public Booking(String id)
public String getResourceId()
public void setResourceId(String resourceId)
public String getDate()
public void setDate(String date)
public Integer getStart()
public void setStart(Integer start)
public Integer getEnd()
public void setEnd(Integer end)
public String getPurpose()
public void setPurpose(String purpose)
public String getBookedBy()
public void setBookedBy(String bookedBy)
public String summary()
```

## model/Classroom.java
```java
public Classroom()
public String summary()
```

## model/Course.java
```java
public Course()
public Course(String id)
public String getTitle()
public void setTitle(String title)
public String getCode()
public void setCode(String code)
public String getDepartment()
public void setDepartment(String department)
public String getFacultyId()
public void setFacultyId(String facultyId)
public Integer getSemester()
public void setSemester(Integer semester)
public Integer getCredits()
public void setCredits(Integer credits)
public Integer getSeats()
public void setSeats(Integer seats)
public Integer getEnrolled()
public void setEnrolled(Integer enrolled)
public String summary()
```

## model/Equipment.java
```java
public Equipment()
public String summary()
```

## model/Faculty.java
```java
public Faculty()
public Faculty(String id)
public String getDesignation()
public void setDesignation(String designation)
public String summary()
```

## model/Laboratory.java
```java
public Laboratory()
public String summary()
```

## model/Person.java
```java
public Person()
public Person(String id)
public String getName()
public void setName(String name)
public String getEmail()
public void setEmail(String email)
public String getDepartment()
public void setDepartment(String department)
public String getStatus()
public void setStatus(String status)
```

## model/Resource.java
```java
public Resource()
public Resource(String id)
public String getName()
public void setName(String name)
public String getType()
public void setType(String type)
public String getBuilding()
public void setBuilding(String building)
public Integer getCapacity()
public void setCapacity(Integer capacity)
public String getStatus()
public void setStatus(String status)
public String summary()
public boolean canBook()
```

## model/Student.java
```java
public Student()
public Student(String id)
public String getUsn()
public void setUsn(String usn)
public Integer getYear()
public void setYear(Integer year)
public String summary()
```

## repository/CrudRepository.java
```java
```

## repository/JdbcRepository.java
```java
public JdbcRepository(JdbcTemplate jdbc,ObjectMapper mapper,String table,Class<T> type)
private T read(java.sql.ResultSet rs) throws java.sql.SQLException
public List<T> findAll()
public Optional<T> findById(String id)
public T save(T entity)
public boolean delete(String id)
```

## service/CampusService.java
```java
public CampusService(JdbcTemplate jdbc,ObjectMapper mapper,PlatformTransactionManager manager)
private <T extends BaseEntity> void register(JdbcTemplate jdbc,String name,Class<T> type)
private JdbcRepository<? extends BaseEntity> repo(String module)
public List<? extends BaseEntity> list(String module,String query)
public BaseEntity get(String module,String id)
public synchronized Map<String,Object> snapshot()
public synchronized BaseEntity save(String module,String id,JsonNode body)
private BaseEntity saveInside(String module,String id,JsonNode body)
private <T extends BaseEntity> T persist(String module,T entity)
public synchronized void delete(String module,String id)
private void required(String... values)
private void range(Integer v,int min,int max,String label)
private void choice(String value,String... options)
private LocalDate date(String text)
private void validate(BaseEntity e)
```

## service/DemoDataLoader.java
```java
public DemoDataLoader(JdbcTemplate jdbc,ObjectMapper mapper,CampusService service,PlatformTransactionManager manager)
public void run(ApplicationArguments args)throws Exception
private String fields(com.fasterxml.jackson.databind.JsonNode record)
private String placeholders(int size)
private Object[] values(com.fasterxml.jackson.databind.JsonNode record)
```

## service/ExportService.java
```java
public ExportService(CampusService campus,ObjectMapper mapper)
public byte[] export()
public void close()
```
## Interface method declarations
```java
// Bookable
boolean canBook();
// CrudRepository<T extends BaseEntity>
List<T> findAll();
Optional<T> findById(String id);
T save(T entity);
boolean delete(String id);
```

## Authentication extension class index

- ApprovalStatus: enum constants PENDING, APPROVED, REJECTED.
- UserAccount: record accessors, isAdmin(), requireApproved().
- ResourceRequest: immutable record accessors for proposal, ownership and review metadata.
- IdentityVerifier: verify(); nested VerifiedIdentity record.
- FirebaseIdentityVerifier: auth(), verify().
- AccountRepository: read(), register(), find(), all(), review().
- ResourceRequestRepository: read(), list(), find(), insert(), review().
- AuthenticationService: google(), admin(); nested Attempt record.
- ApprovalService: admin(), decision(), accounts(), reviewAccount(), requests(), submit(), submitInside(), reviewRequest(), reviewInside().
- ApiAccessInterceptor: preHandle().
- WebAccessConfiguration: addInterceptors().
- AuthController: login(), me(), logout(); nested AdminLogin record.
- ApprovalController: users(), reviewUser(), requests(), submit(), reviewRequest(); nested Review record.
- AdminPasswordTool: main().
- CampusService additions: validateBooking(), inTransaction().

All injected classes also declare constructors. Java records generate accessors, equals(), hashCode(), and toString().


- DotEnvLoader (config package): load(), invalid(); private constructor. Supplies local configuration without executing shell commands.
