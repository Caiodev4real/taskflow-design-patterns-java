package br.com.taskflow.taskflow_api.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record TaskRequest(
    @NotBlank @Size(max = 100) String title,
    @Size(max = 500) String description,
    @NotNull @Pattern(regexp = "pendente|andamento|concluida") String status,
    @NotNull @Pattern(regexp = "baixa|media|alta") String priority,
    @NotNull @Pattern(regexp = "Trabalho|Estudos|Pessoal|Projetos") String category,
    @NotNull LocalDate due
) {}
