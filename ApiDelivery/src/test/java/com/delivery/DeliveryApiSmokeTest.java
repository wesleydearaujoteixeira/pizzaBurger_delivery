package com.delivery;

import com.delivery.application.service.VerificationMailService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

/**
 * Testes de fumaca end-to-end: sobem a aplicacao completa contra um
 * PostgreSQL real (Testcontainers) com as migrations Flyway aplicadas.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        // O fluxo de registro em 2 passos faz mais chamadas em /auth do que
        // o rate limit de producao (10/min) permite dentro de um unico teste
        properties = "app.rate-limit.auth-requests-per-minute=100")
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DeliveryApiSmokeTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    /** Sem SMTP real nos testes: o mock captura o codigo enviado. */
    @MockitoBean
    VerificationMailService mailService;

    @LocalServerPort
    int port;

    private RestClient client() {
        return RestClient.builder()
                .baseUrl("http://localhost:" + port)
                // 4xx/5xx nao lancam excecao: os testes verificam o status
                .defaultStatusHandler(status -> true, (req, res) -> { })
                .build();
    }

    @Test
    @Order(1)
    void listaCategoriasDoSeed() {
        ResponseEntity<String> res = client().get()
                .uri("/api/v1/categories")
                .retrieve().toEntity(String.class);

        assertThat(res.getStatusCode().value()).isEqualTo(200);
        List<String> slugs = JsonPath.read(res.getBody(), "$[*].slug");
        assertThat(slugs).contains("pizzas", "hamburgueres", "bebidas", "sobremesas");
    }

    @Test
    @Order(2)
    void listaProdutosPaginadosNoContratoDoFrontend() {
        ResponseEntity<String> res = client().get()
                .uri("/api/v1/products")
                .retrieve().toEntity(String.class);

        assertThat(res.getStatusCode().value()).isEqualTo(200);
        Integer totalElements = JsonPath.read(res.getBody(), "$.totalElements");
        List<String> names = JsonPath.read(res.getBody(), "$.content[*].name");
        Integer number = JsonPath.read(res.getBody(), "$.number");
        assertThat(totalElements).isGreaterThanOrEqualTo(2);
        assertThat(names).contains("Classic Burger");
        assertThat(number).isZero();
    }

    @Test
    @Order(3)
    void rotaProtegidaSemLoginRespondeJson401() {
        ResponseEntity<String> res = client().get()
                .uri("/api/v1/me")
                .retrieve().toEntity(String.class);

        assertThat(res.getStatusCode().value()).isEqualTo(401);
        assertThat(res.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_JSON)).isTrue();
        assertThat(res.getHeaders().getContentType().getCharset()).hasToString("UTF-8");
    }

    @Test
    @Order(4)
    void registroComVerificacaoDeEmailLoginRefreshComRotacaoELogout() {
        // passo 1: o registro nao cria a conta; envia o codigo por e-mail
        ResponseEntity<String> register = client().post()
                .uri("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Wesley Teste\",\"email\":\"Wesley@Teste.com\",\"password\":\"senha12345\"}")
                .retrieve().toEntity(String.class);
        assertThat(register.getStatusCode().value()).isEqualTo(202);
        assertThat(register.getHeaders().getOrEmpty(HttpHeaders.SET_COOKIE)).isEmpty();

        // captura o codigo entregue ao servico de e-mail (e-mail normalizado)
        ArgumentCaptor<String> codeCaptor = ArgumentCaptor.forClass(String.class);
        verify(mailService).sendVerificationCode(
                eq("wesley@teste.com"), anyString(), codeCaptor.capture(), anyLong());
        String code = codeCaptor.getValue();

        // codigo errado -> 422 com mensagem generica (e conta gastar tentativa)
        String wrongCode = code.equals("000000") ? "000001" : "000000";
        ResponseEntity<String> wrong = client().post()
                .uri("/api/v1/auth/register/confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"email\":\"wesley@teste.com\",\"code\":\"" + wrongCode + "\"}")
                .retrieve().toEntity(String.class);
        assertThat(wrong.getStatusCode().value()).isEqualTo(422);

        // passo 2: codigo correto cria a conta e emite os dois cookies
        ResponseEntity<String> confirm = client().post()
                .uri("/api/v1/auth/register/confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"email\":\"wesley@teste.com\",\"code\":\"" + code + "\"}")
                .retrieve().toEntity(String.class);
        assertThat(confirm.getStatusCode().value()).isEqualTo(201);
        String accessCookie = cookie(confirm, "access_token");
        String refreshCookie = cookie(confirm, "refresh_token");
        assertThat(accessCookie).isNotEmpty();
        assertThat(refreshCookie).isNotEmpty();

        // codigo e de uso unico: reutilizar nao funciona
        ResponseEntity<String> reuseCode = client().post()
                .uri("/api/v1/auth/register/confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"email\":\"wesley@teste.com\",\"code\":\"" + code + "\"}")
                .retrieve().toEntity(String.class);
        assertThat(reuseCode.getStatusCode().value()).isEqualTo(422);

        // email duplicado -> 409
        ResponseEntity<String> duplicate = client().post()
                .uri("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Outro\",\"email\":\"wesley@teste.com\",\"password\":\"senha12345\"}")
                .retrieve().toEntity(String.class);
        assertThat(duplicate.getStatusCode().value()).isEqualTo(409);

        // /me autenticado pelo cookie de access token
        ResponseEntity<String> me = client().get()
                .uri("/api/v1/me")
                .header(HttpHeaders.COOKIE, "access_token=" + accessCookie)
                .retrieve().toEntity(String.class);
        assertThat(me.getStatusCode().value()).isEqualTo(200);
        assertThat((String) JsonPath.read(me.getBody(), "$.email")).isEqualTo("wesley@teste.com");

        // senha errada -> 401 com mensagem generica
        ResponseEntity<String> badLogin = client().post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"email\":\"wesley@teste.com\",\"password\":\"senhaerrada\"}")
                .retrieve().toEntity(String.class);
        assertThat(badLogin.getStatusCode().value()).isEqualTo(401);

        // refresh rotaciona o token
        ResponseEntity<String> refresh = client().post()
                .uri("/api/v1/auth/refresh")
                .header(HttpHeaders.COOKIE, "refresh_token=" + refreshCookie)
                .retrieve().toEntity(String.class);
        assertThat(refresh.getStatusCode().value()).isEqualTo(200);
        String rotated = cookie(refresh, "refresh_token");
        assertThat(rotated).isNotEmpty().isNotEqualTo(refreshCookie);

        // o refresh token antigo foi revogado pela rotacao -> 401
        ResponseEntity<String> reuse = client().post()
                .uri("/api/v1/auth/refresh")
                .header(HttpHeaders.COOKIE, "refresh_token=" + refreshCookie)
                .retrieve().toEntity(String.class);
        assertThat(reuse.getStatusCode().value()).isEqualTo(401);

        // logout revoga e expira os cookies
        ResponseEntity<String> logout = client().post()
                .uri("/api/v1/auth/logout")
                .header(HttpHeaders.COOKIE, "refresh_token=" + rotated)
                .retrieve().toEntity(String.class);
        assertThat(logout.getStatusCode().value()).isEqualTo(204);
        ResponseEntity<String> afterLogout = client().post()
                .uri("/api/v1/auth/refresh")
                .header(HttpHeaders.COOKIE, "refresh_token=" + rotated)
                .retrieve().toEntity(String.class);
        assertThat(afterLogout.getStatusCode().value()).isEqualTo(401);
    }

    @Test
    @Order(5)
    void inicioDoOAuthCapturaOrigemDoFrontend() {
        ResponseEntity<String> res = client().get()
                .uri("/oauth2/authorization/google")
                .header(HttpHeaders.REFERER, "http://localhost:5173/login")
                .retrieve().toEntity(String.class);

        // redireciona ao Google e guarda a origem que iniciou o login
        assertThat(res.getStatusCode().value()).isEqualTo(302);
        assertThat(res.getHeaders().getLocation()).hasHost("accounts.google.com");
        assertThat(cookie(res, "oauth2_origin")).isEqualTo("http://localhost:5173");

        // origem desconhecida nao gera cookie (protecao contra open redirect)
        ResponseEntity<String> foreign = client().get()
                .uri("/oauth2/authorization/google")
                .header(HttpHeaders.REFERER, "https://malicioso.example.com/")
                .retrieve().toEntity(String.class);
        assertThat(cookie(foreign, "oauth2_origin")).isEmpty();
    }

    @Test
    @Order(6)
    void validacaoDeCamposResponde422() {
        ResponseEntity<String> res = client().post()
                .uri("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"X\",\"email\":\"nao-e-email\",\"password\":\"123\"}")
                .retrieve().toEntity(String.class);

        assertThat(res.getStatusCode().value()).isEqualTo(422);
        assertThat(res.getBody()).contains("fieldErrors");
    }

    /** PNG 1x1 valido para o upload de avatar. */
    private static final byte[] TINY_PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==");

    @Test
    @Order(7)
    void perfilAtualizaComFotoEExcluiContaComSenha() {
        // login com a conta verificada no teste 4
        ResponseEntity<String> login = client().post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"email\":\"wesley@teste.com\",\"password\":\"senha12345\"}")
                .retrieve().toEntity(String.class);
        assertThat(login.getStatusCode().value()).isEqualTo(200);
        String access = cookie(login, "access_token");

        // PATCH /me multipart: nome, telefone e foto
        HttpHeaders jsonPart = new HttpHeaders();
        jsonPart.setContentType(MediaType.APPLICATION_JSON);
        HttpHeaders pngPart = new HttpHeaders();
        pngPart.setContentType(MediaType.IMAGE_PNG);
        ByteArrayResource png = new ByteArrayResource(TINY_PNG) {
            @Override public String getFilename() { return "avatar.png"; }
        };
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("data", new HttpEntity<>(
                "{\"name\":\"Wesley Editado\",\"phone\":\"(44) 99999-0000\"}", jsonPart));
        form.add("avatar", new HttpEntity<>(png, pngPart));
        ResponseEntity<String> patch = client().patch()
                .uri("/api/v1/me")
                .header(HttpHeaders.COOKIE, "access_token=" + access)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(form)
                .retrieve().toEntity(String.class);
        assertThat(patch.getStatusCode().value()).isEqualTo(200);
        assertThat((String) JsonPath.read(patch.getBody(), "$.name")).isEqualTo("Wesley Editado");
        String avatarUrl = JsonPath.read(patch.getBody(), "$.avatarUrl");
        assertThat(avatarUrl).startsWith("/api/v1/users/").contains("/avatar");

        // a foto enviada e servida na URL retornada
        ResponseEntity<byte[]> img = client().get()
                .uri(avatarUrl)
                .header(HttpHeaders.COOKIE, "access_token=" + access)
                .retrieve().toEntity(byte[].class);
        assertThat(img.getStatusCode().value()).isEqualTo(200);
        assertThat(img.getHeaders().getContentType()).isEqualTo(MediaType.IMAGE_PNG);
        assertThat(img.getBody()).isEqualTo(TINY_PNG);

        // conta local: excluir sem a senha certa -> 401
        ResponseEntity<String> wrongPass = client().method(HttpMethod.DELETE)
                .uri("/api/v1/me")
                .header(HttpHeaders.COOKIE, "access_token=" + access)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"password\":\"senha-errada\"}")
                .retrieve().toEntity(String.class);
        assertThat(wrongPass.getStatusCode().value()).isEqualTo(401);

        // com a senha certa -> 204 e sessao encerrada
        ResponseEntity<String> deleted = client().method(HttpMethod.DELETE)
                .uri("/api/v1/me")
                .header(HttpHeaders.COOKIE, "access_token=" + access)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"password\":\"senha12345\"}")
                .retrieve().toEntity(String.class);
        assertThat(deleted.getStatusCode().value()).isEqualTo(204);

        // conta anonimizada: some do /me e o login antigo para de funcionar
        ResponseEntity<String> meAfter = client().get()
                .uri("/api/v1/me")
                .header(HttpHeaders.COOKIE, "access_token=" + access)
                .retrieve().toEntity(String.class);
        assertThat(meAfter.getStatusCode().value()).isEqualTo(404);
        ResponseEntity<String> loginAfter = client().post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"email\":\"wesley@teste.com\",\"password\":\"senha12345\"}")
                .retrieve().toEntity(String.class);
        assertThat(loginAfter.getStatusCode().value()).isEqualTo(401);
    }

    /** Extrai o valor de um cookie da resposta (Set-Cookie). */
    private String cookie(ResponseEntity<?> response, String name) {
        return response.getHeaders().getOrEmpty(HttpHeaders.SET_COOKIE).stream()
                .filter(c -> c.startsWith(name + "="))
                .map(c -> c.substring(name.length() + 1, c.indexOf(';')))
                .findFirst()
                .orElse("");
    }
}
