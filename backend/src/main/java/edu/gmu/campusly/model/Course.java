package edu.gmu.campusly.model;
public class Course extends BaseEntity {
 private String title;
 private String code;
 private String department;
 private String facultyId;
 private Integer semester;
 private Integer credits;
 private Integer seats;
 private Integer enrolled;
 public Course() {}
 public Course(String id) { super(id); }
 public String getTitle() { return title; }
 public void setTitle(String title) { this.title=title; }
 public String getCode() { return code; }
 public void setCode(String code) { this.code=code; }
 public String getDepartment() { return department; }
 public void setDepartment(String department) { this.department=department; }
 public String getFacultyId() { return facultyId; }
 public void setFacultyId(String facultyId) { this.facultyId=facultyId; }
 public Integer getSemester() { return semester; }
 public void setSemester(Integer semester) { this.semester=semester; }
 public Integer getCredits() { return credits; }
 public void setCredits(Integer credits) { this.credits=credits; }
 public Integer getSeats() { return seats; }
 public void setSeats(Integer seats) { this.seats=seats; }
 public Integer getEnrolled() { return enrolled; }
 public void setEnrolled(Integer enrolled) { this.enrolled=enrolled; }
 @Override public String summary() { return "Course: " + getTitle(); }
}
