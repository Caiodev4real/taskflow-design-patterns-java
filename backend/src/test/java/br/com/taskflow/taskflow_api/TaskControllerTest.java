package br.com.taskflow.taskflow_api;

import br.com.taskflow.taskflow_api.repository.TaskRepository;
import br.com.taskflow.taskflow_api.repository.UserAccountRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {
    @Autowired MockMvc mvc;
    @Autowired TaskRepository repository;
    @Autowired UserAccountRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired JdbcTemplate jdbc;

    static final String DRAFT = """
        {"title":"Estudar Spring","description":"Revisar API","status":"pendente","priority":"alta","category":"Estudos","due":"2026-12-20"}
        """;
    // Credencial propositalmente fictícia, exclusiva dos testes automatizados.
    static final String TEST_PASSWORD="example-test-only-2026";
    String registerBody(String email){
        return "{\"displayName\":\"Teste\",\"email\":\""+email+"\",\"password\":\""+TEST_PASSWORD+"\"}";
    }
    @BeforeEach void reset(){repository.deleteAll();users.deleteAll();}
    String register(String email)throws Exception{
        var result=mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(registerBody(email)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.user.passwordHash").doesNotExist()).andReturn();
        return "Bearer "+JsonPath.<String>read(result.getResponse().getContentAsString(),"$.accessToken");
    }
    String create(String bearer)throws Exception{
        var result=mvc.perform(post("/api/tasks").header("Authorization",bearer).contentType(MediaType.APPLICATION_JSON).content(DRAFT))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.title").value("Estudar Spring")).andReturn();
        return result.getResponse().getHeader("Location");
    }
    @Test void cadastroLoginEHash()throws Exception{
        register("teste@example.test");
        var user=users.findByEmail("teste@example.test").orElseThrow();
        assertNotEquals(TEST_PASSWORD,user.getPasswordHash());
        assertTrue(encoder.matches(TEST_PASSWORD,user.getPasswordHash()));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(registerBody("TESTE@example.test")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.user.email").value("teste@example.test"));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(registerBody("teste@example.test").replace(TEST_PASSWORD,"wrong-test-password")))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(registerBody("teste@example.test")))
            .andExpect(status().isConflict());
    }
    @Test void exigeJwtValido()throws Exception{
        mvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/tasks").header("Authorization","Bearer invalid")).andExpect(status().isUnauthorized());
    }
    @Test void crudCompleto()throws Exception{
        String bearer=register("a@example.test");
        mvc.perform(get("/api/tasks").header("Authorization",bearer)).andExpect(status().isOk()).andExpect(content().json("[]"));
        String url=create(bearer);
        mvc.perform(get(url).header("Authorization",bearer)).andExpect(status().isOk()).andExpect(jsonPath("$.due").value("2026-12-20"));
        mvc.perform(put(url).header("Authorization",bearer).contentType(MediaType.APPLICATION_JSON).content(DRAFT.replace("pendente","concluida")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("concluida"));
        mvc.perform(delete(url).header("Authorization",bearer)).andExpect(status().isNoContent());
        mvc.perform(get(url).header("Authorization",bearer)).andExpect(status().isNotFound());
    }
    @Test void isolamentoEntreContas()throws Exception{
        String a=register("a@example.test"),b=register("b@example.test");
        String url=create(a);
        mvc.perform(get("/api/tasks").header("Authorization",b)).andExpect(content().json("[]"));
        mvc.perform(get(url).header("Authorization",b)).andExpect(status().isNotFound());
        mvc.perform(put(url).header("Authorization",b).contentType(MediaType.APPLICATION_JSON).content(DRAFT)).andExpect(status().isNotFound());
        mvc.perform(delete(url).header("Authorization",b)).andExpect(status().isNotFound());
        mvc.perform(get(url).header("Authorization",a)).andExpect(status().isOk());
    }
    @Test void validacao()throws Exception{
        String bearer=register("a@example.test");
        mvc.perform(post("/api/tasks").header("Authorization",bearer).contentType(MediaType.APPLICATION_JSON).content(DRAFT.replace("Estudar Spring"," ")))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/tasks").header("Authorization",bearer).contentType(MediaType.APPLICATION_JSON).content(DRAFT.replace("pendente","invalido")))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(registerBody("b@example.test").replace(TEST_PASSWORD,"curta")))
            .andExpect(status().isBadRequest());
    }
    @Test void tarefaLegadaNaoVazaParaContaNova()throws Exception{
        jdbc.update("insert into tasks(id,title,description,status,priority,category,due,created_at) values (?,?,?,?,?,?,CURRENT_DATE,CURRENT_TIMESTAMP)",
            "legacy-task","Tarefa antiga","","pendente","baixa","Pessoal");
        String bearer=register("new@example.test");
        mvc.perform(get("/api/tasks").header("Authorization",bearer)).andExpect(content().json("[]"));
        mvc.perform(get("/api/tasks/legacy-task").header("Authorization",bearer)).andExpect(status().isNotFound());
        assertEquals(1,repository.count());
    }
}
