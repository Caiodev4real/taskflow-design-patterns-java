package br.com.taskflow.taskflow_api.service;
import br.com.taskflow.taskflow_api.model.Task;
import br.com.taskflow.taskflow_api.dto.*;
import br.com.taskflow.taskflow_api.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional(readOnly=true)
public class TaskService {
    private final TaskRepository repository;
    private final UserAccountRepository users;
    public TaskService(TaskRepository repository, UserAccountRepository users){this.repository=repository;this.users=users;}
    public List<TaskResponse> list(String ownerId){
        return repository.findAllByOwner_Id(ownerId,Sort.by(Sort.Direction.DESC,"createdAt")).stream().map(TaskResponse::from).toList();
    }
    private Task find(String ownerId,String id){
        return repository.findByIdAndOwner_Id(id,ownerId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Tarefa não encontrada"));
    }
    public TaskResponse get(String ownerId,String id){return TaskResponse.from(find(ownerId,id));}
    @Transactional public TaskResponse create(String ownerId, TaskRequest request){
        var owner=users.findById(ownerId).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return TaskResponse.from(repository.save(new Task(request,owner)));
    }
    @Transactional public TaskResponse update(String ownerId,String id,TaskRequest request){
        var task=find(ownerId,id);task.update(request);return TaskResponse.from(task);
    }
    @Transactional public void delete(String ownerId,String id){repository.delete(find(ownerId,id));}
}
