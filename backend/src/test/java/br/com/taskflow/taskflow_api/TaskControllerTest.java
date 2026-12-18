package br.com.taskflow.taskflow_api;

import br.com.taskflow.taskflow_api.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {
    @Autowired MockMvc mvc;
    @Autowired TaskRepository repository;

    static final String DRAFT = """
        {"title":"Estudar Spring","description":"Revisar API","status":"pendente","priority":"alta","category":"Estudos","due":"2026-12-20"}
        """;

    @BeforeEach void reset() { repository.deleteAll(); }

    @Test void crudCompleto() throws Exception {
        mvc.perform(get("/api/tasks")).andExpect(status().isOk()).andExpect(content().json("[]"));
        var result = mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(DRAFT))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.title").value("Estudar Spring"))
            .andExpect(jsonPath("$.createdAt").isString()).andReturn();
        String url = result.getResponse().getHeader("Location");
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$.due").value("2026-12-20"));
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON)
            .content(DRAFT.replace("pendente", "concluida").replace("Estudar Spring", "Estudar Java")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("concluida"))
            .andExpect(jsonPath("$.title").value("Estudar Java"));
        mvc.perform(get("/api/tasks")).andExpect(jsonPath("$[0].status").value("concluida"));
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
        mvc.perform(get("/api/tasks")).andExpect(content().json("[]"));
    }

    @Test void rejeitaTituloVazio() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(DRAFT.replace("Estudar Spring", " ")))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/tasks")).andExpect(content().json("[]"));
    }

    @Test void rejeitaStatusInvalido() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(DRAFT.replace("pendente", "inventado")))
            .andExpect(status().isBadRequest());
    }

    @Test void idInexistente() throws Exception {
        mvc.perform(put("/api/tasks/inexistente").contentType(MediaType.APPLICATION_JSON).content(DRAFT))
            .andExpect(status().isNotFound());
        mvc.perform(delete("/api/tasks/inexistente")).andExpect(status().isNotFound());
    }
}
