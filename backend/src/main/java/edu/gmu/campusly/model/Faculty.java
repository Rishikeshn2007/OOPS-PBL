package edu.gmu.campusly.model;
public class Faculty extends Person {
 private String designation;
 public Faculty() {}
 public Faculty(String id) { super(id); }
 public String getDesignation() { return designation; }
 public void setDesignation(String designation) { this.designation=designation; }
 @Override public String summary() { return "Faculty: " + getName(); }
}
