package edu.gmu.campusly.controller;
import edu.gmu.campusly.service.*;
import edu.gmu.campusly.model.BaseEntity;
import edu.gmu.campusly.model.UserAccount;
import edu.gmu.campusly.security.ApiAccessInterceptor;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.util.*;
@RestController
@RequestMapping("/api")
public class CampusController {
 private final CampusService service;private final ExportService exports;
 public CampusController(CampusService service,ExportService exports) {this.service=service;this.exports=exports;}
 @GetMapping("/state") public Map<String,Object> state(@RequestAttribute(ApiAccessInterceptor.PRINCIPAL) UserAccount user){
  if(user.isAdmin())return service.snapshot();
  // Users receive the catalog only; no student, faculty, or other users' booking details.
  return Map.of("resources",service.list("resources",""));
 }
 @GetMapping("/export") public ResponseEntity<byte[]> export(){return ResponseEntity.ok().header("Content-Disposition","attachment; filename=campusly-export.json").contentType(MediaType.APPLICATION_JSON).body(exports.export());}
 @GetMapping("/{module}") public List<? extends BaseEntity> list(@PathVariable String module,@RequestParam(defaultValue="")String q){return service.list(module,q);}
 @GetMapping("/{module}/{id}") public BaseEntity get(@PathVariable String module,@PathVariable String id){return service.get(module,id);}
 @PostMapping("/{module}") @ResponseStatus(HttpStatus.CREATED) public BaseEntity create(@PathVariable String module,@RequestBody JsonNode body){return service.save(module,null,body);}
 @PutMapping("/{module}/{id}") public BaseEntity update(@PathVariable String module,@PathVariable String id,@RequestBody JsonNode body){return service.save(module,id,body);}
 @DeleteMapping("/{module}/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String module,@PathVariable String id){service.delete(module,id);}
}
