package healthtech.email;

import healthtech.email.application.AppointmentNotificationService;
import healthtech.email.domain.Appointment;
import healthtech.email.domain.LifecycleTemplate;
import healthtech.email.infra.InfraiEmailClient;

public final class AppointmentNotificationTest {
    public static void main(String[] args) {
        Appointment appointment = new Appointment("test-1", "patient@example.com", "Mina", "Dr. Chen", "tomorrow", false);
        AppointmentNotificationService service = new AppointmentNotificationService(null,
                new LifecycleTemplate("subject", "body"));
        if (!"NO_MESSAGE".equals(service.confirm(appointment))) throw new AssertionError("draft must not send");
        System.out.println("PASS: draft appointments do not send patient mail");
    }
}
