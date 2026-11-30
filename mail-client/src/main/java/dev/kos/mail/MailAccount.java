package dev.kos.mail;

/** Connection settings for a provider mailbox. Secrets are supplied separately. */
public final class MailAccount {
    public final String email, displayName, imapHost, smtpHost, username;
    public final int imapPort, smtpPort;
    public final boolean imapSsl, smtpStartTls;
    public MailAccount(String email, String displayName, String imapHost, int imapPort,
            boolean imapSsl, String smtpHost, int smtpPort, boolean smtpStartTls, String username) {
        this.email = required(email, "email"); this.displayName = displayName == null ? "" : displayName;
        this.imapHost = required(imapHost, "IMAP host"); this.smtpHost = required(smtpHost, "SMTP host");
        if (imapPort < 1 || imapPort > 65535 || smtpPort < 1 || smtpPort > 65535) throw new IllegalArgumentException("Invalid mail port");
        this.imapPort = imapPort; this.smtpPort = smtpPort; this.imapSsl = imapSsl; this.smtpStartTls = smtpStartTls;
        this.username = required(username, "username");
    }
    private static String required(String value, String field) { if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " is required"); return value.trim(); }
}
