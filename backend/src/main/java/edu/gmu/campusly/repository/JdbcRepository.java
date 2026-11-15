package edu.gmu.campusly.repository;
import edu.gmu.campusly.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import java.util.stream.Collectors;
/** Column names come exclusively from registered Java bean types, never from HTTP input. */
public class JdbcRepository<T extends BaseEntity> implements CrudRepository<T> {
 private final JdbcTemplate jdbc; private final ObjectMapper mapper;
 private final String table; private final Class<T> type;
 public JdbcRepository(JdbcTemplate jdbc,ObjectMapper mapper,String table,Class<T> type) {
  this.jdbc=jdbc;this.mapper=mapper;this.table=table;this.type=type;
 }
 private T read(java.sql.ResultSet rs) throws java.sql.SQLException {
  Map<String,Object> row=new LinkedHashMap<>(); var md=rs.getMetaData();
  for(int i=1;i<=md.getColumnCount();i++) row.put(md.getColumnName(i),rs.getObject(i));
  if(type==Resource.class) {
   Class<? extends Resource> subtype=switch(String.valueOf(row.get("type"))) {
    case "Classroom" -> Classroom.class; case "Lab" -> Laboratory.class;
    case "Equipment" -> Equipment.class; default -> Resource.class;
   };
   return type.cast(mapper.convertValue(row,subtype));
  }
  return mapper.convertValue(row,type);
 }
 public List<T> findAll() { return jdbc.query("SELECT * FROM "+table+" ORDER BY rowid DESC",(rs,n)->read(rs)); }
 public Optional<T> findById(String id) { return jdbc.query("SELECT * FROM "+table+" WHERE id=?",(rs,n)->read(rs),id).stream().findFirst(); }
 public T save(T entity) {
  Map<String,Object> values=mapper.convertValue(entity,new com.fasterxml.jackson.core.type.TypeReference<LinkedHashMap<String,Object>>(){});
  String columns=String.join(",",values.keySet());
  String placeholders=values.keySet().stream().map(k->"?").collect(Collectors.joining(","));
  String updates=values.keySet().stream().filter(k->!k.equals("id")).map(k->k+"=excluded."+k).collect(Collectors.joining(","));
  jdbc.update("INSERT INTO "+table+" ("+columns+") VALUES ("+placeholders+") ON CONFLICT(id) DO UPDATE SET "+updates,values.values().toArray());
  return entity;
 }
 public boolean delete(String id) { return jdbc.update("DELETE FROM "+table+" WHERE id=?",id)>0; }
}
