-- Phones that agreed to receive notifications. A phone belongs to whoever signed in on it last.
CREATE TABLE push_devices (
  token VARCHAR(190) NOT NULL PRIMARY KEY,
  user_id BIGINT NOT NULL, platform VARCHAR(10) NOT NULL, language VARCHAR(5) NOT NULL DEFAULT 'en',
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  KEY ix_push_user (user_id),
  CONSTRAINT fk_push_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- The app's own notification list is read from the same outbox by recipient ("user:12" or "all").
ALTER TABLE notifications ADD KEY ix_notif_recipient (channel, recipient, id);

INSERT IGNORE INTO notification_templates (code, channel, subject, body) VALUES
 ('BOOKING_CONFIRMED','PUSH','Your booking is confirmed','{{service}}. {{when}}'),
 ('PAYMENT_CONFIRMED','PUSH','Payment received, booking confirmed','{{amount}} for {{service}}. {{when}}'),
 ('BOOKING_NEEDS_TIME','PUSH','Payment received, a new time is needed','We will contact you to arrange a time for {{service}}.'),
 ('BOOKING_CANCELLED','PUSH','Your booking was cancelled','{{service}}, booking #{{bookingId}}.'),
 ('BOOKING_RESCHEDULED','PUSH','Your consultation has a new time','{{service}}. {{when}}'),
 ('APPOINTMENT_REMINDER','PUSH','Your consultation is coming up','{{service}}. {{when}}'),
 ('REFUND_PROCESSED','PUSH','Your refund was processed','{{amount}} for {{service}}. Banks usually take a few working days to show it.'),
 ('REPORT_READY','PUSH','Your report is ready','{{service}}. Open the app to read it.');
