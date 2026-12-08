package healthtech.email.domain;

public record Appointment(String id, String patientEmail, String patientName, String clinician,
                          String appointmentTime, boolean confirmed) { }
