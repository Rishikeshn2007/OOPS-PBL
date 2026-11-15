package edu.gmu.campusly.model;
public abstract class Person extends BaseEntity {
 private String name;
 private String email;
 private String department;
 private String status;
 public Person() {}
 public Person(String id) { super(id); }
 public String getName() { return name; }
 public void setName(String name) { this.name=name; }
 public String getEmail() { return email; }
 public void setEmail(String email) { this.email=email; }
 public String getDepartment() { return department; }
 public void setDepartment(String department) { this.department=department; }
 public String getStatus() { return status; }
 public void setStatus(String status) { this.status=status; }
}
