package br.com.taskflow.taskflow_api.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import br.com.taskflow.taskflow_api.dto.TaskRequest;

@Entity
@Table(name = "tasks")
public class Task {
    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;
    @Column(nullable = false, length = 100)
    private String title;
    @Column(nullable = false, length = 500)
    private String description;
    @Column(nullable = false, length = 15)
    private String status;
    @Column(nullable = false, length = 10)
    private String priority;
    @Column(nullable = false, length = 30)
    private String category;
    @Column(nullable = false)
    private LocalDate due;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    // Nullable apenas para preservar tarefas legadas da versão anterior.
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="owner_id")
    private UserAccount owner;
    protected Task() {}

    public Task(TaskRequest request, UserAccount owner) {
        this.owner = java.util.Objects.requireNonNull(owner);
        this.id = UUID.randomUUID().toString();
        this.createdAt = Instant.now();
        update(request);
    }

    public void update(TaskRequest request) {
        this.title = request.title().trim();
        this.description = request.description() == null ? "" : request.description().trim();
        this.status = request.status();
        this.priority = request.priority();
        this.category = request.category();
        this.due = request.due();
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getPriority() { return priority; }
    public String getCategory() { return category; }
    public LocalDate getDue() { return due; }
    public Instant getCreatedAt() { return createdAt; }
}
