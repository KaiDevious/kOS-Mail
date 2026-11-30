package dev.kos.mail;

/** Safe message summary/detail returned by the provider adapter. */
public final class MailMessage {
    public final String id, from, to, subject, date, preview, body;
    public final boolean unread;
    public MailMessage(String id, String from, String to, String subject, String date, String preview, String body, boolean unread) {
        this.id=id; this.from=from; this.to=to; this.subject=subject; this.date=date; this.preview=preview; this.body=body; this.unread=unread;
    }
}
