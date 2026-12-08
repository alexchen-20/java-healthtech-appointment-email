package healthtech.email.application;

import healthtech.email.domain.Appointment;
import healthtech.email.domain.LifecycleTemplate;
import healthtech.email.infra.InfraiEmailClient;

public final class AppointmentNotificationService {
    private final InfraiEmailClient client;
    private final LifecycleTemplate template;

    public AppointmentNotificationService(InfraiEmailClient client, LifecycleTemplate template) {
        this.client = client;
        this.template = template;
    }

    public String confirm(Appointment appointment) {
        if (!appointment.confirmed()) return "NO_MESSAGE";
        LifecycleTemplate.Rendered message = template.render(appointment);
        return client.send(appointment, message);
    }
}
