package com.delivery.application.service;

import com.delivery.common.exception.BusinessException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.HtmlUtils;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Envia o e-mail transacional com o codigo de confirmacao do cadastro.
 * O nome do usuario e escapado antes de entrar no HTML (evita injecao
 * de markup no corpo do e-mail) e o codigo nunca e logado.
 *
 * Com BREVO_API_KEY definida o envio sai pela API HTTPS da Brevo em vez
 * de SMTP: o Railway (e outros PaaS) bloqueia portas SMTP de saida fora
 * do plano Pro, entao em producao so o caminho HTTPS funciona. Sem a
 * chave, cai no SMTP tradicional (dev local com Gmail).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationMailService {

    private static final String SENDER_NAME = "Pizza & Burger Delivery";
    private static final String BREVO_SEND_URL = "https://api.brevo.com/v3/smtp/email";

    private final JavaMailSender mailSender;
    // Mesmos timeouts do SMTP (connect 5s / leitura 10s) para a requisicao
    // nao segurar a thread do cadastro alem do necessario
    private final RestClient brevoClient = buildBrevoClient();

    @Value("${app.mail.from}")
    private String from;

    @Value("${spring.mail.username}")
    private String smtpUsername;

    @Value("${app.mail.brevo-api-key}")
    private String brevoApiKey;

    public void sendVerificationCode(String to, String name, String code, long ttlMinutes) {
        String sender = !from.isBlank() ? from : smtpUsername;
        if (sender.isBlank()) {
            log.error("Envio de e-mail nao configurado: defina MAIL_USERNAME/MAIL_PASSWORD "
                    + "(SMTP) ou BREVO_API_KEY + MAIL_FROM (API HTTPS)");
            throw new BusinessException(
                    "Envio de e-mail indisponivel no momento. Tente novamente mais tarde.",
                    HttpStatus.SERVICE_UNAVAILABLE);
        }
        String safeName = HtmlUtils.htmlEscape(firstName(name));
        String subject = "Seu código de confirmação — Pizza & Burger";
        String text = plainText(safeName, code, ttlMinutes);
        String html = htmlBody(safeName, code, ttlMinutes);
        try {
            if (!brevoApiKey.isBlank()) {
                sendViaBrevo(sender, to, name.trim(), subject, text, html);
            } else {
                sendViaSmtp(sender, to, subject, text, html);
            }
        } catch (Exception e) {
            log.error("Falha ao enviar e-mail de verificacao para {}", to, e);
            throw new BusinessException(
                    "Nao foi possivel enviar o e-mail de confirmacao. Verifique o endereco e tente novamente.",
                    HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private void sendViaSmtp(String sender, String to, String subject, String text, String html)
            throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        // multipart=true: alternativa em texto puro melhora a entregabilidade
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(sender, SENDER_NAME);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(text, html);
        mailSender.send(message);
    }

    /** O remetente precisa estar validado como sender na conta Brevo. */
    private void sendViaBrevo(String sender, String to, String toName,
                              String subject, String text, String html) {
        Map<String, Object> payload = Map.of(
                "sender", Map.of("name", SENDER_NAME, "email", sender),
                "to", List.of(Map.of("email", to, "name", toName)),
                "subject", subject,
                "textContent", text,
                "htmlContent", html);
        brevoClient.post()
                .uri(BREVO_SEND_URL)
                .header("api-key", brevoApiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }

    private static RestClient buildBrevoClient() {
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        factory.setReadTimeout(Duration.ofSeconds(10));
        return RestClient.builder().requestFactory(factory).build();
    }

    private String firstName(String name) {
        String trimmed = name.trim();
        int space = trimmed.indexOf(' ');
        return space > 0 ? trimmed.substring(0, space) : trimmed;
    }

    private String plainText(String name, String code, long ttlMinutes) {
        return """
                Seja bem-vindo ao Pizza & Burger!

                Olá, %s! Use o código abaixo para confirmar a criação da sua conta:

                %s

                O código expira em %d minutos e só pode ser usado uma vez.
                Se você não criou esta conta, ignore este e-mail — nenhuma conta é criada sem o código.
                """.formatted(name, code, ttlMinutes);
    }

    /**
     * Template proprio da marca (tabela + estilos inline, o unico CSS que
     * clientes de e-mail como o Gmail respeitam). Cores do design system
     * do front: brand #d62300, creme #fef3ee, cocoa #3e1a0c.
     */
    private String htmlBody(String name, String code, long ttlMinutes) {
        return HTML_TEMPLATE
                .replace("{{name}}", name)
                .replace("{{code}}", code)
                .replace("{{ttl}}", String.valueOf(ttlMinutes));
    }

    private static final String HTML_TEMPLATE = """
            <div style="display:none;max-height:0;overflow:hidden;mso-hide:all;">
              Seu código de confirmação: {{code}}
            </div>
            <table role="presentation" width="100%" cellpadding="0" cellspacing="0"
                   style="background-color:#fef3ee;padding:32px 12px;font-family:'Segoe UI',Arial,sans-serif;">
              <tr><td align="center">
                <table role="presentation" width="100%" cellpadding="0" cellspacing="0"
                       style="max-width:480px;background-color:#ffffff;border-radius:20px;overflow:hidden;
                              box-shadow:0 4px 24px rgba(80,35,20,0.12);">
                  <tr>
                    <td align="center" style="background-color:#d62300;padding:28px 24px 24px;">
                      <table role="presentation" cellpadding="0" cellspacing="0"><tr>
                        <td align="center" style="background-color:#ffffff;border-radius:16px;
                                                  width:56px;height:56px;font-size:28px;line-height:56px;">
                          &#127829;&#127828;
                        </td>
                      </tr></table>
                      <div style="margin-top:14px;color:#ffd9cc;font-size:11px;font-weight:800;
                                  letter-spacing:4px;text-transform:uppercase;">Pizza &amp; Burger</div>
                      <div style="color:#ffffff;font-size:26px;font-weight:800;line-height:1.2;">
                        Delivery</div>
                    </td>
                  </tr>
                  <tr>
                    <td style="padding:32px 32px 8px;" align="center">
                      <h1 style="margin:0;color:#3e1a0c;font-size:22px;line-height:1.3;">
                        Seja bem-vindo ao Pizza &amp; Burger! &#127881;</h1>
                      <p style="margin:14px 0 0;color:#6b4a38;font-size:15px;line-height:1.6;">
                        Olá, <strong>{{name}}</strong>! Falta só um passo para matar a sua fome:
                        use o código abaixo para confirmar a criação da sua conta.
                      </p>
                    </td>
                  </tr>
                  <tr>
                    <td align="center" style="padding:22px 32px;">
                      <div style="display:inline-block;background-color:#fef3ee;border:2px dashed #d62300;
                                  border-radius:14px;padding:16px 28px;">
                        <span style="color:#d62300;font-size:34px;font-weight:800;letter-spacing:10px;
                                     font-family:'Courier New',monospace;">{{code}}</span>
                      </div>
                      <p style="margin:16px 0 0;color:#9a7b6b;font-size:13px;">
                        O código expira em <strong>{{ttl}} minutos</strong> e só pode ser usado uma vez.
                      </p>
                    </td>
                  </tr>
                  <tr>
                    <td style="padding:8px 32px 28px;" align="center">
                      <p style="margin:0;padding-top:16px;border-top:1px solid #f5e4da;color:#9a7b6b;
                                font-size:12px;line-height:1.6;">
                        Se você não criou esta conta, pode ignorar este e-mail com segurança
                        — nenhuma conta é criada sem este código.
                      </p>
                    </td>
                  </tr>
                </table>
                <p style="margin:18px 0 0;color:#b09384;font-size:11px;">
                  Pizza &amp; Burger Delivery · e-mail automático, não responda
                </p>
              </td></tr>
            </table>
            """;
}
