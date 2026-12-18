package br.com.taskflow.taskflow_api.repository;
import br.com.taskflow.taskflow_api.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;
import java.util.List;
import java.util.Optional;
public interface TaskRepository extends JpaRepository<Task,String> {
    List<Task> findAllByOwner_Id(String ownerId,Sort sort);
    Optional<Task> findByIdAndOwner_Id(String id,String ownerId);
}
