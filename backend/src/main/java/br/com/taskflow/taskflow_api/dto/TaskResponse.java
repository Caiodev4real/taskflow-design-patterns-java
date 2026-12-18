package br.com.taskflow.taskflow_api.dto;

import br.com.taskflow.taskflow_api.model.Task;
import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(
    String id, String title, String description, String status, String priority,
    String category, LocalDate due, Instant createdAt
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(task.getId(), task.getTitle(), task.getDescription(),
            task.getStatus(), task.getPriority(), task.getCategory(), task.getDue(), task.getCreatedAt());
    }
}
