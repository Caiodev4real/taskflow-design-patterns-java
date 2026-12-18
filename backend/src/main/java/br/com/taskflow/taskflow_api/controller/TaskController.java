package br.com.taskflow.taskflow_api.controller;
import br.com.taskflow.taskflow_api.dto.*;
import br.com.taskflow.taskflow_api.service.TaskService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService service;
    public TaskController(TaskService service){this.service=service;}
    @GetMapping public List<TaskResponse> list(@AuthenticationPrincipal Jwt jwt){return service.list(jwt.getSubject());}
    @GetMapping("/{id}") public TaskResponse get(@AuthenticationPrincipal Jwt jwt,@PathVariable String id){return service.get(jwt.getSubject(),id);}
    @PostMapping public ResponseEntity<TaskResponse> create(@AuthenticationPrincipal Jwt jwt,@RequestBody @Valid TaskRequest request){
        var task=service.create(jwt.getSubject(),request);
        return ResponseEntity.created(URI.create("/api/tasks/"+task.id())).body(task);
    }
    @PutMapping("/{id}") public TaskResponse update(@AuthenticationPrincipal Jwt jwt,@PathVariable String id,@RequestBody @Valid TaskRequest request){return service.update(jwt.getSubject(),id,request);}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt,@PathVariable String id){service.delete(jwt.getSubject(),id);return ResponseEntity.noContent().build();}
}
