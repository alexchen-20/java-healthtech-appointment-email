package healthtech.email.domain;

import java.util.Map;

public record LifecycleTemplate(String subject, String html) {
    public Rendered render(Appointment appointment) {
        Map<String, String> template_vars = Map.of("patient_name", appointment.patientName(),
                "clinician", appointment.clinician(), "appointment_time", appointment.appointmentTime());
        String renderedSubject = subject;
        String renderedHtml = html;
        for (Map.Entry<String, String> entry : template_vars.entrySet()) {
            String token = "{{" + entry.getKey() + "}}";
            renderedSubject = renderedSubject.replace(token, entry.getValue());
            renderedHtml = renderedHtml.replace(token, entry.getValue());
        }
        return new Rendered(renderedSubject, renderedHtml, template_vars);
    }

    public record Rendered(String subject, String html, Map<String, String> template_vars) { }
}
