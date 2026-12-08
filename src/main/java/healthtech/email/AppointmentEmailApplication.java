package healthtech.email;

import healthtech.email.application.AppointmentNotificationService;
import healthtech.email.config.EmailSettings;
import healthtech.email.domain.Appointment;
import healthtech.email.infra.InfraiEmailClient;

public final class AppointmentEmailApplication {
    public static void main(String[] args) {
        String recipient = required("PATIENT_EMAIL");
        String key = required("INFRAI_API_KEY");
        Appointment appointment = new Appointment("apt-1042", recipient, "Mina", "Dr. Chen", "2026-11-04 09:30", true);
        AppointmentNotificationService service = new AppointmentNotificationService(
                new InfraiEmailClient(new EmailSettings(key)), EmailSettings.defaultTemplate());
        System.out.println(service.confirm(appointment));
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalStateException(name + " is required");
        return value;
    }
}
