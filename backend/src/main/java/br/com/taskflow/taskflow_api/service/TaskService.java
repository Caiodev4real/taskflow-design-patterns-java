package br.com.taskflow.taskflow_api.service;

import br.com.taskflow.taskflow_api.model.Task;
import br.com.taskflow.taskflow_api.dto.*;
import br.com.taskflow.taskflow_api.repository.TaskRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<TaskResponse> list() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
            .map(TaskResponse::from).toList();
    }

    private Task find(String id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarefa não encontrada"));
    }

    public TaskResponse get(String id) {
        return TaskResponse.from(find(id));
    }

    @Transactional
    public TaskResponse create(TaskRequest request) {
        return TaskResponse.from(repository.save(new Task(request)));
    }

    @Transactional
    public TaskResponse update(String id, TaskRequest request) {
        Task task = find(id);
        task.update(request);
        return TaskResponse.from(task);
    }

    @Transactional
    public void delete(String id) {
        repository.delete(find(id));
    }
}
