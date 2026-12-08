package healthtech.email.config;

import healthtech.email.domain.LifecycleTemplate;

public record EmailSettings(String apiKey) {
    public EmailSettings {
        if (apiKey == null || apiKey.isBlank()) throw new IllegalArgumentException("apiKey is required");
    }

    public static LifecycleTemplate defaultTemplate() {
        return new LifecycleTemplate("Appointment confirmed for {{patient_name}}",
                "<p>Hello {{patient_name}},</p><p>Your appointment with {{clinician}} is confirmed for {{appointment_time}}.</p>");
    }
}
