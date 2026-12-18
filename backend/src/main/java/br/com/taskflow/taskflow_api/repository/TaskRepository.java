package br.com.taskflow.taskflow_api.repository;

import br.com.taskflow.taskflow_api.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, String> {}
