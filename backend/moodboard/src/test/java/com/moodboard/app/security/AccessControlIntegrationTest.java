package com.moodboard.app.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Garante que cada usuário só acessa os próprios dados e que a entrada é validada. */
@SpringBootTest
@AutoConfigureMockMvc
class AccessControlIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private final ObjectMapper json = new ObjectMapper();

    private static final String PASSWORD = "senha-segura-123";

    private String tokenA, tokenB;
    private int idA, idB;

    @BeforeEach
    void setUp() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        idA = register("a" + suffix + "@teste.com");
        idB = register("b" + suffix + "@teste.com");
        tokenA = login("a" + suffix + "@teste.com");
        tokenB = login("b" + suffix + "@teste.com");
    }

    // ---------- helpers ----------

    private int register(String email) throws Exception {
        MvcResult r = mvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Teste\",\"lastName\":\"Silva\",\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn();
        return json.readTree(r.getResponse().getContentAsString()).get("userId").asInt();
    }

    private String login(String email) throws Exception {
        MvcResult r = mvc.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn();
        return json.readTree(r.getResponse().getContentAsString()).get("token").asText();
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder b, String token) {
        return b.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }

    private JsonNode body(MvcResult r) throws Exception {
        return json.readTree(r.getResponse().getContentAsString());
    }

    private long createNote(String token, String content) throws Exception {
        MvcResult r = mvc.perform(auth(post("/api/notes"), token)
                        .content("{\"title\":\"t\",\"content\":\"" + content + "\",\"userId\":999,\"moodIds\":[]}"))
                .andExpect(status().isCreated()).andReturn();
        return body(r).get("id").asLong();
    }

    // ---------- autenticação ----------

    @Test
    void semTokenOuComTokenInvalido_retorna401() throws Exception {
        mvc.perform(get("/api/notes/user/" + idA)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/notes/user/" + idA).header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- dados de outro usuário ----------

    @Test
    void naoLeDadosPeloIdDeOutroUsuario() throws Exception {
        mvc.perform(auth(get("/api/notes/user/" + idA), tokenB)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/events/user/" + idA + "?year=2026&month=1"), tokenB)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/activities/user/" + idA), tokenB)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/activities/user/" + idA + "/streak"), tokenB)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/moods/user/" + idA), tokenB)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/water/user/" + idA), tokenB)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/water/user/" + idA + "/month?year=2026&month=1"), tokenB)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/groups/user/" + idA), tokenB)).andExpect(status().isForbidden());
        // o próprio usuário continua tendo acesso
        mvc.perform(auth(get("/api/notes/user/" + idA), tokenA)).andExpect(status().isOk());
    }

    @Test
    void notaDeOutroUsuario_naoPodeSerLidaEditadaNemApagada() throws Exception {
        long noteId = createNote(tokenA, "segredo da A");

        mvc.perform(auth(get("/api/notes/" + noteId), tokenB)).andExpect(status().isNotFound());
        mvc.perform(auth(put("/api/notes/" + noteId), tokenB).content("{\"title\":\"x\",\"content\":\"invadida\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(auth(delete("/api/notes/" + noteId), tokenB)).andExpect(status().isNotFound());

        // continua intacta para o dono
        MvcResult r = mvc.perform(auth(get("/api/notes/" + noteId), tokenA)).andExpect(status().isOk()).andReturn();
        assertEquals("segredo da A", body(r).get("content").asText());
    }

    @Test
    void userIdNoCorpoEIgnorado_aNotaPertenceAoDonoDoToken() throws Exception {
        long noteId = createNote(tokenB, "da B"); // corpo diz userId 999
        MvcResult mine = mvc.perform(auth(get("/api/notes/user/" + idB), tokenB)).andExpect(status().isOk()).andReturn();
        assertTrue(mine.getResponse().getContentAsString().contains("\"id\":" + noteId));
        MvcResult other = mvc.perform(auth(get("/api/notes/user/" + idA), tokenA)).andExpect(status().isOk()).andReturn();
        assertEquals(0, body(other).size());
    }

    @Test
    void eventoDeOutroUsuario_naoPodeSerAlteradoApagadoNemReordenado() throws Exception {
        MvcResult created = mvc.perform(auth(post("/api/events"), tokenA)
                        .content("{\"title\":\"Dentista\",\"eventDate\":\"2026-03-10\",\"eventTime\":\"09:00:00\",\"userId\":" + idB + "}"))
                .andExpect(status().isCreated()).andReturn();
        long eventId = body(created).get("id").asLong();

        mvc.perform(auth(put("/api/events/" + eventId), tokenB)
                        .content("{\"title\":\"x\",\"eventDate\":\"2026-03-11\"}")).andExpect(status().isNotFound());
        mvc.perform(auth(delete("/api/events/" + eventId), tokenB)).andExpect(status().isNotFound());
        mvc.perform(auth(put("/api/events/" + eventId + "/completed"), tokenB).content("{\"completed\":true}"))
                .andExpect(status().isNotFound());
        mvc.perform(auth(put("/api/events/reorder"), tokenB).content("{\"eventIds\":[" + eventId + "]}"))
                .andExpect(status().isNotFound());
        // o evento é do A (userId do corpo foi ignorado)
        MvcResult listA = mvc.perform(auth(get("/api/events/user/" + idA + "?year=2026&month=3"), tokenA)).andReturn();
        assertEquals(1, body(listA).size());
        assertEquals(false, body(listA).get(0).get("completed").asBoolean());
        // o dono consegue marcar como feito
        MvcResult done = mvc.perform(auth(put("/api/events/" + eventId + "/completed"), tokenA).content("{\"completed\":true}"))
                .andExpect(status().isOk()).andReturn();
        assertEquals(true, body(done).get("completed").asBoolean());
        MvcResult listB = mvc.perform(auth(get("/api/events/user/" + idB + "?year=2026&month=3"), tokenB)).andReturn();
        assertEquals(0, body(listB).size());
    }

    @Test
    void atividadeDeOutroUsuario_naoPodeSerConcluidaNemApagada() throws Exception {
        MvcResult created = mvc.perform(auth(post("/api/activities"), tokenA).content("{\"title\":\"Meditar\"}"))
                .andExpect(status().isCreated()).andReturn();
        long id = body(created).get("id").asLong();

        mvc.perform(auth(post("/api/activities/" + id + "/complete"), tokenB)).andExpect(status().isNotFound());
        mvc.perform(auth(delete("/api/activities/" + id), tokenB)).andExpect(status().isNotFound());
        mvc.perform(auth(post("/api/activities/" + id + "/complete"), tokenA)).andExpect(status().isOk());
    }

    @Test
    void aguaSempreDoUsuarioDoToken() throws Exception {
        mvc.perform(auth(post("/api/water/increment?userId=" + idA + "&date=2026-03-01"), tokenB)).andExpect(status().isOk());
        MvcResult a = mvc.perform(auth(get("/api/water/user/" + idA + "?date=2026-03-01"), tokenA)).andReturn();
        assertEquals(0, body(a).get("quantity").asInt());
        MvcResult b = mvc.perform(auth(get("/api/water/user/" + idB + "?date=2026-03-01"), tokenB)).andReturn();
        assertEquals(1, body(b).get("quantity").asInt());
    }

    @Test
    void grupo_soMembrosVeemEApenasODonoAltera() throws Exception {
        MvcResult g = mvc.perform(auth(post("/api/groups"), tokenA).content("{\"name\":\"Casa\"}"))
                .andExpect(status().isCreated()).andReturn();
        long groupId = body(g).get("id").asLong();
        String code = body(g).get("inviteCode").asText();

        mvc.perform(auth(get("/api/groups/" + groupId), tokenB)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/groups/" + groupId + "/members"), tokenB)).andExpect(status().isForbidden());
        mvc.perform(auth(get("/api/shared-lists/group/" + groupId), tokenB)).andExpect(status().isForbidden());

        mvc.perform(auth(post("/api/groups/join"), tokenB).content("{\"inviteCode\":\"" + code + "\",\"userId\":" + idA + "}"))
                .andExpect(status().isOk());
        mvc.perform(auth(get("/api/groups/" + groupId), tokenB)).andExpect(status().isOk());

        // membro não é dono: não renomeia, não remove o dono e não apaga o grupo
        mvc.perform(auth(put("/api/groups/" + groupId), tokenB).content("{\"name\":\"Hackeado\",\"userId\":" + idA + "}"))
                .andExpect(status().isForbidden());
        mvc.perform(auth(delete("/api/groups/" + groupId + "/members/" + idA), tokenB)).andExpect(status().isForbidden());
        mvc.perform(auth(delete("/api/groups/" + groupId), tokenB)).andExpect(status().isForbidden());
        mvc.perform(auth(delete("/api/groups/" + groupId), tokenA)).andExpect(status().isNoContent());
    }

    @Test
    void idsInexistentesRetornam404_naoErro500() throws Exception {
        mvc.perform(auth(get("/api/notes/99999999"), tokenA)).andExpect(status().isNotFound());
        mvc.perform(auth(delete("/api/events/99999999"), tokenA)).andExpect(status().isNotFound());
    }

    // ---------- validação ----------

    @Test
    void cadastroRejeitaSenhaCurtaEEmailInvalido() throws Exception {
        mvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"A\",\"lastName\":\"B\",\"email\":\"x@teste.com\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"A\",\"lastName\":\"B\",\"email\":\"nao-e-email\",\"password\":\"senha-segura-123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void emailEhCaseInsensitive_semDuplicarConta() throws Exception {
        String email = "Maiusculo" + UUID.randomUUID().toString().substring(0, 6) + "@Teste.com";
        register(email);
        mvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"A\",\"lastName\":\"B\",\"email\":\"" + email.toLowerCase() + "\",\"password\":\"senha-segura-123\"}"))
                .andExpect(status().isConflict());
        login(email.toUpperCase()); // login ignora maiúsculas/minúsculas
    }

    @Test
    void conteudoGrandeDemaisEhRejeitado() throws Exception {
        String big = "x".repeat(5001);
        mvc.perform(auth(post("/api/notes"), tokenA).content("{\"title\":\"t\",\"content\":\"" + big + "\"}"))
                .andExpect(status().isBadRequest());
    }

    /** Validade do token em segundos (exp - iat), lida do payload do JWT. */
    private long lifetimeSeconds(String token) throws Exception {
        byte[] payload = java.util.Base64.getUrlDecoder().decode(token.split("\\.")[1]);
        JsonNode node = json.readTree(payload);
        return node.get("exp").asLong() - node.get("iat").asLong();
    }

    @Test
    void lembrarDeMim_geraTokenDeLongaDuracao() throws Exception {
        String email = "lembrar" + UUID.randomUUID().toString().substring(0, 6) + "@teste.com";
        register(email);

        MvcResult normal = mvc.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn();
        MvcResult remembered = mvc.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\",\"rememberMe\":true}"))
                .andExpect(status().isOk()).andReturn();

        long shortLife = lifetimeSeconds(body(normal).get("token").asText());
        long longLife = lifetimeSeconds(body(remembered).get("token").asText());
        assertEquals(3600, shortLife);   // jwt.expiration-ms dos testes
        assertEquals(7200, longLife);    // jwt.remember-expiration-ms dos testes
    }

    @Test
    void loginBloqueiaAposVariasFalhas() throws Exception {
        String email = "forca" + UUID.randomUUID().toString().substring(0, 6) + "@teste.com";
        register(email);
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"" + email + "\",\"password\":\"errada-" + i + "\"}"))
                    .andExpect(status().isUnauthorized());
        }
        // a partir daqui, mesmo a senha correta é bloqueada temporariamente
        mvc.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isTooManyRequests());
    }
}
