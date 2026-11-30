package dev.kos.mail;

import java.util.List;

/** Blocking provider operations. Call from a worker thread, never the Android UI thread. */
public interface MailClient {
    List<MailMessage> listInbox(MailAccount account, String password, int limit) throws Exception;
    MailMessage readMessage(MailAccount account, String password, String messageId) throws Exception;
    void send(MailAccount account, String password, String to, String subject, String body) throws Exception;
    void testConnection(MailAccount account, String password) throws Exception;
}
