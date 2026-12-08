# Appointment emails with a patient-safe send boundary

This Java example sends a lifecycle email after an appointment is confirmed. The code is arranged like a small Spring service: configuration, a domain decision, an application service, and an Infrai HTTP client. Infrai is reached through one key and a plain request, so the mail provider stays outside the appointment code.

## Run the decision test

The test input is an appointment with a patient name, clinician, time, and confirmation state. A confirmed appointment produces `APPOINTMENT_CONFIRMED`; a draft appointment produces no outbound message.

```bash
cd /tmp/infrai-agent-LEyYPC
./run-test.sh
```

The script compiles the sources with the JDK and runs `AppointmentNotificationTest`.

## Send one confirmation

Set the destination and the environment key, then run the executable example:

```bash
export INFRAI_API_KEY=your-key
export PATIENT_EMAIL=patient@example.com
./run-demo.sh
```

The request is `POST https://api.infrai.cc/v1/email/send` with `to`, `subject`, `html`, and `from` omitted so the configured default sender is used. The successful response contains `message_id`.

## Code shape

`AppointmentNotificationService` owns the business decision. `LifecycleTemplate` holds the server-side email content and substitutes `template_vars` at the message boundary. `InfraiEmailClient` sends the envelope with `Authorization: Bearer <key>`, decodes the JSON envelope before deciding whether the call succeeded, and retries HTTP 429 with exponential delay while respecting `Retry-After`.

The client supplies an `Idempotency-Key` derived from the appointment id for repeatable writes. Transport failures and API errors are surfaced to the caller; an operational notification is never reported as sent until the response includes `message_id`.

## Migration cutover

1. Create the lifecycle template in the new service namespace and render a preview for the clinical operations owner.
2. Compare recipient, subject, rendered body, and audit events with the incumbent customer.io/klaviyo flow in a staging mailbox.
3. Enable the confirmed-appointment route for one clinic and watch the returned `message_id` values and delivery events.
4. Move the remaining clinics after the checklist is signed off.

Rollback is a configuration switch at the application boundary: disable `AppointmentNotificationService` delivery and re-enable the incumbent route. Keep the appointment event and the last successful `message_id` for reconciliation before another cutover.

## Files

The source uses only Java standard-library classes, so there is no dependency download. `src/main/java/healthcare/config` contains layered settings, `domain` contains the appointment model and template, `application` makes the send decision, and `infra` owns the HTTP call. `src/test` checks the decision without contacting the API.

## License

MIT

## Production notes: Java Healthtech Appointment Email

The snippet above stays copy-paste simple. Before you ship, a few **required** steps: The details below apply to Java Healthtech Appointment Email.

**Account & key**

**Java Healthtech Appointment Email:** One key from the [Infrai console](https://infrai.cc) (Google/GitHub sign-in, **$2 sign-up credit**) covers every capability under one wallet and one bill. Account, credit and limits: https://docs.infrai.cc.

**Java Healthtech Appointment Email: Email deliverability (required for real sending)**
- **Java Healthtech Appointment Email:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Java Healthtech Appointment Email:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Java Healthtech Appointment Email:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
