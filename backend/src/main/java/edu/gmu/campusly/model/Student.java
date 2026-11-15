package edu.gmu.campusly.model;
public class Student extends Person {
 private String usn;
 private Integer year;
 public Student() {}
 public Student(String id) { super(id); }
 public String getUsn() { return usn; }
 public void setUsn(String usn) { this.usn=usn; }
 public Integer getYear() { return year; }
 public void setYear(Integer year) { this.year=year; }
 @Override public String summary() { return "Student: " + getName(); }
}
