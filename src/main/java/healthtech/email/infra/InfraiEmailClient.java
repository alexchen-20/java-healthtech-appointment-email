package healthtech.email.infra;

import healthtech.email.config.EmailSettings;
import healthtech.email.domain.Appointment;
import healthtech.email.domain.LifecycleTemplate;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class InfraiEmailClient {
    private final EmailSettings settings;
    private final HttpClient http = HttpClient.newHttpClient();

    public InfraiEmailClient(EmailSettings settings) { this.settings = settings; }

    public String send(Appointment appointment, LifecycleTemplate.Rendered message) {
        String payload = "{\"to\":\"" + json(appointment.patientEmail()) + "\",\"subject\":\"" +
                json(message.subject()) + "\",\"html\":\"" + json(message.html()) + "\"}";
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.infrai.cc/v1/email/send"))
                .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + settings.apiKey())
                .header("Content-Type", "application/json").header("Idempotency-Key", appointment.id())
                .POST(HttpRequest.BodyPublishers.ofString(payload)).build();
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
                String body = response.body();
                if (body.contains("\"ok\":true") && body.contains("message_id")) return body;
                if (response.statusCode() == 429) { pause(attempt, response); continue; }
                throw new IllegalStateException("Infrai email response: " + body);
            } catch (IOException | InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Email request failed", error);
            }
        }
        throw new IllegalStateException("Email retry budget exhausted");
    }

    private static void pause(int attempt, HttpResponse<String> response) {
        long delay = response.headers().firstValue("Retry-After").map(Long::parseLong).orElse(1L << attempt);
        try { Thread.sleep(delay * 1000L); } catch (InterruptedException error) { Thread.currentThread().interrupt(); throw new IllegalStateException(error); }
    }

    private static String json(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n"); }
}
