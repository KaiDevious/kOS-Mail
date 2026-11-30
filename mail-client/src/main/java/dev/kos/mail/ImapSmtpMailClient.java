package dev.kos.mail;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/** IMAPS + SMTP submission adapter for providers that explicitly allow password/app-password auth. */
public final class ImapSmtpMailClient implements MailClient {
    private Properties imapProperties(MailAccount a) {
        Properties p=new Properties(); p.put("mail.store.protocol", a.imapSsl ? "imaps" : "imap");
        p.put("mail.imap.host",a.imapHost); p.put("mail.imap.port",String.valueOf(a.imapPort));
        p.put("mail.imaps.host",a.imapHost); p.put("mail.imaps.port",String.valueOf(a.imapPort));
        p.put("mail.imap.connectiontimeout","15000"); p.put("mail.imap.timeout","20000");
        p.put("mail.imaps.connectiontimeout","15000"); p.put("mail.imaps.timeout","20000");
        p.put("mail.imap.ssl.enable",String.valueOf(a.imapSsl)); p.put("mail.imaps.ssl.enable","true");
        p.put("mail.imap.ssl.checkserveridentity","true"); p.put("mail.imaps.ssl.checkserveridentity","true");
        return p;
    }
    private Store open(MailAccount a,String password) throws Exception {
        Session s=Session.getInstance(imapProperties(a)); Store store=s.getStore(a.imapSsl?"imaps":"imap");
        store.connect(a.imapHost,a.imapPort,a.username,password); return store;
    }
    @Override public void testConnection(MailAccount a,String password) throws Exception {
        Store store=open(a,password); try { Folder inbox=store.getFolder("INBOX"); inbox.open(Folder.READ_ONLY); inbox.close(false); } finally { store.close(); }
    }
    @Override public List<MailMessage> listInbox(MailAccount a,String password,int limit) throws Exception {
        Store store=open(a,password); List<MailMessage> out=new ArrayList<>();
        try { Folder inbox=store.getFolder("INBOX"); inbox.open(Folder.READ_ONLY); Message[] all=inbox.getMessages();
            int start=Math.max(1,all.length-Math.max(1,Math.min(limit,100))+1);
            for(int i=all.length;i>=start;i--){ Message m=all[i-1]; out.add(summary(m)); }
            inbox.close(false); return out;
        } finally { store.close(); }
    }
    @Override public MailMessage readMessage(MailAccount a,String password,String messageId) throws Exception {
        Store store=open(a,password); try { Folder inbox=store.getFolder("INBOX"); inbox.open(Folder.READ_ONLY);
            int n=Integer.parseInt(messageId); if(n<1||n>inbox.getMessageCount()) throw new MessagingException("Message is no longer available");
            Message m=inbox.getMessage(n); MailMessage result=detail(m); inbox.close(false); return result;
        } finally { store.close(); }
    }
    @Override public void send(MailAccount a,String password,String to,String subject,String body) throws Exception {
        Properties p=new Properties(); p.put("mail.smtp.host",a.smtpHost); p.put("mail.smtp.port",String.valueOf(a.smtpPort));
        p.put("mail.smtp.auth","true"); p.put("mail.smtp.starttls.enable",String.valueOf(a.smtpStartTls));
        p.put("mail.smtp.starttls.required",String.valueOf(a.smtpStartTls)); p.put("mail.smtp.ssl.checkserveridentity","true");
        p.put("mail.smtp.connectiontimeout","15000"); p.put("mail.smtp.timeout","20000");
        Session session=Session.getInstance(p,new Authenticator(){ @Override protected PasswordAuthentication getPasswordAuthentication(){return new PasswordAuthentication(a.username,password);} });
        MimeMessage message=new MimeMessage(session); message.setFrom(new InternetAddress(a.email,a.displayName));
        message.setRecipients(Message.RecipientType.TO,InternetAddress.parse(to,false)); message.setSubject(subject==null?"":subject,"UTF-8");
        message.setText(body==null?"":body,"UTF-8"); Transport.send(message);
    }
    private MailMessage summary(Message m) throws Exception {
        Address[] from=m.getFrom(); String sender=from==null||from.length==0?"Unknown sender":from[0].toString();
        String subject=m.getSubject()==null?"(no subject)":m.getSubject(); String text=bodyText(m);
        String date=m.getReceivedDate()==null?"":DateFormat.getDateTimeInstance().format(m.getReceivedDate());
        return new MailMessage(String.valueOf(m.getMessageNumber()),sender,"",subject,date,text.length()>120?text.substring(0,120):text,text,m.isSet(Flags.Flag.SEEN)==false);
    }
    private MailMessage detail(Message m) throws Exception { MailMessage s=summary(m); Address[] to=m.getRecipients(Message.RecipientType.TO);
        return new MailMessage(s.id,s.from,to==null?"":InternetAddress.toString(to),s.subject,s.date,s.preview,bodyText(m),s.unread); }
    private String bodyText(Part part) throws Exception {
        Object content=part.getContent(); if(content instanceof String){String s=(String)content; return s.replaceAll("(?is)<(script|style)[^>]*>.*?</\\1>","").replaceAll("(?s)<[^>]+>"," ").replace("&nbsp;"," ").replace("&amp;","&").trim();}
        if(content instanceof Multipart){Multipart mp=(Multipart)content; for(int i=0;i<mp.getCount();i++){BodyPart bp=mp.getBodyPart(i); if(bp.isMimeType("text/plain")) return bodyText(bp);} for(int i=0;i<mp.getCount();i++){BodyPart bp=mp.getBodyPart(i); if(bp.isMimeType("text/html")) return bodyText(bp);}}
        return "";
    }
}
