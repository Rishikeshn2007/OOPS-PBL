package edu.gmu.campusly.model;
public class Classroom extends Resource {
 public Classroom() { super(); }
 @Override public String summary() { return "Teaching space: " + getName(); }
}
