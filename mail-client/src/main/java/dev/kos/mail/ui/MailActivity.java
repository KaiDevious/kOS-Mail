package dev.kos.mail.ui;
import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import dev.kos.mail.ImapSmtpMailClient;
import dev.kos.mail.MailAccount;
import dev.kos.mail.MailClient;
import dev.kos.mail.MailMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
/** Native inbox, message reader, account setup, and compose/send experience. */
public final class MailActivity extends Activity {
 private final ExecutorService worker=Executors.newSingleThreadExecutor();private final Handler ui=new Handler(Looper.getMainLooper());private final MailClient client=new ImapSmtpMailClient();private final List<MailMessage> messages=new ArrayList<>();
 private MailCredentialStore credentials;private LinearLayout root,content,list;private EditText email,displayName,username,imapHost,imapPort,smtpHost,smtpPort,password,search;private CheckBox imapSsl,startTls;private TextView status;private MailAccount account;private String secret;
 private static final int BG=Color.rgb(8,11,17),SURFACE=Color.rgb(17,22,31),TEXT=Color.rgb(235,240,248),MUTED=Color.rgb(145,158,178),ACCENT=Color.rgb(95,151,255);
 @Override public void onCreate(Bundle b){super.onCreate(b);credentials=new MailCredentialStore(this);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);try{account=storedAccount();secret=credentials.read();if(secret!=null&&!secret.isEmpty()){showInbox();return;}}catch(Exception ignored){}showSetup(true);}
 private int dp(int n){return(int)(n*getResources().getDisplayMetrics().density+.5f);}
 private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(android.graphics.Typeface.DEFAULT,android.graphics.Typeface.BOLD);return t;}
 private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 private void gap(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
 private EditText field(LinearLayout p,String hint,String value){EditText e=new EditText(this);e.setSingleLine(true);e.setTextColor(TEXT);e.setHintTextColor(MUTED);e.setHint(hint);e.setText(value==null?"":value);e.setPadding(dp(12),0,dp(12),0);e.setBackgroundColor(SURFACE);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.bottomMargin=dp(9);p.addView(e,lp);return e;}
 private Button button(String title,Runnable action){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));b.setOnClickListener(v->action.run());return b;}
 private void base(String title){root=column();root.setBackgroundColor(BG);root.setPadding(dp(18),dp(16),dp(18),dp(16));TextView back=label("‹   kOS PhoneOS",14,ACCENT,true);back.setOnClickListener(v->finish());root.addView(back);gap(root,14);root.addView(label(title,29,TEXT,true));gap(root,6);status=label("Private by design · Cloud sync is not required",12,MUTED,false);root.addView(status);ScrollView sc=new ScrollView(this);content=column();sc.addView(content);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);}
 private String pref(String k,String d){return getSharedPreferences("kos-mail-settings",MODE_PRIVATE).getString(k,d);}
 private void showSetup(boolean initial){base("Connect your mailbox");content.addView(label("Enter your provider's IMAP and SMTP settings. Use an app password only when your provider explicitly supports it.",13,MUTED,false));gap(content,15);
  email=field(content,"Email address",pref("email",""));displayName=field(content,"Your name",pref("display",""));username=field(content,"Provider username",pref("username",""));imapHost=field(content,"IMAP server",pref("imapHost",""));imapPort=field(content,"IMAP port",pref("imapPort","993"));smtpHost=field(content,"SMTP server",pref("smtpHost",""));smtpPort=field(content,"SMTP port",pref("smtpPort","587"));
  imapSsl=new CheckBox(this);imapSsl.setText("Use IMAP over SSL/TLS");imapSsl.setTextColor(TEXT);imapSsl.setChecked(true);imapSsl.setEnabled(false);content.addView(imapSsl);startTls=new CheckBox(this);startTls.setText("Use SMTP STARTTLS");startTls.setTextColor(TEXT);startTls.setChecked(true);startTls.setEnabled(false);content.addView(startTls);
  password=field(content,"Provider app password",null);password.setInputType(129);gap(content,8);content.addView(button("Test connection and open inbox",this::connect));gap(content,8);content.addView(button("Connect Gmail with Google",()->startActivity(new android.content.Intent(this,dev.kos.mail.GmailConnectActivity.class))));
  if(!initial){gap(content,8);content.addView(button("Cancel",this::showInbox));}gap(content,12);content.addView(label("Gmail uses Google OAuth in a separate secure sign-in flow. Other OAuth-only providers need their own adapter. kOS-Mail does not create @kos.com mailboxes.",11,MUTED,false));
 }
 private MailAccount readAccount(){return new MailAccount(email.getText().toString(),displayName.getText().toString(),imapHost.getText().toString(),Integer.parseInt(imapPort.getText().toString()),imapSsl.isChecked(),smtpHost.getText().toString(),Integer.parseInt(smtpPort.getText().toString()),startTls.isChecked(),username.getText().toString());}
 private void connect(){try{account=readAccount();secret=password.getText().toString();if(secret.isEmpty())throw new IllegalArgumentException("Enter your provider app password.");}catch(Exception e){dialog("Check account details",e.getMessage());return;}status.setText("Testing secure mailbox connection…");worker.execute(()->{try{client.testConnection(account,secret);credentials.save(secret);saveSettings();ui.post(()->{status.setText("Connected as "+account.email);showInbox();});}catch(Exception e){ui.post(()->{status.setText("Connection failed");dialog("Could not connect",safe(e));});}});}
 private void saveSettings(){getSharedPreferences("kos-mail-settings",MODE_PRIVATE).edit().putString("email",account.email).putString("display",account.displayName).putString("username",account.username).putString("imapHost",account.imapHost).putString("imapPort",String.valueOf(account.imapPort)).putString("smtpHost",account.smtpHost).putString("smtpPort",String.valueOf(account.smtpPort)).putBoolean("imapSsl",imapSsl.isChecked()).putBoolean("startTls",startTls.isChecked()).apply();}
 private MailAccount storedAccount(){return new MailAccount(pref("email",""),pref("display",""),pref("imapHost",""),Integer.parseInt(pref("imapPort","993")),getSharedPreferences("kos-mail-settings",MODE_PRIVATE).getBoolean("imapSsl",true),pref("smtpHost",""),Integer.parseInt(pref("smtpPort","587")),getSharedPreferences("kos-mail-settings",MODE_PRIVATE).getBoolean("startTls",true),pref("username",""));}
 private void showInbox(){try{if(account==null)account=storedAccount();if(secret==null)secret=credentials.read();}catch(Exception e){account=null;}if(account==null||secret==null){showSetup(false);return;}
  base("Inbox");LinearLayout actions=row();actions.addView(button("Refresh",this::refresh),new LinearLayout.LayoutParams(0,dp(46),1));actions.addView(button("Compose",this::compose),new LinearLayout.LayoutParams(0,dp(46),1));content.addView(actions);gap(content,8);content.addView(button("Open Gmail",()->startActivity(new android.content.Intent(this,dev.kos.mail.GmailConnectActivity.class))));gap(content,10);search=field(content,"Search loaded messages","");list=column();content.addView(list);
  search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){renderMessages(s.toString());}public void afterTextChanged(Editable e){}});
  gap(content,10);content.addView(button("Account settings",()->showSetup(false)));gap(content,8);content.addView(button("Disconnect and erase saved credential",this::disconnect));refresh();
 }
 private void refresh(){status.setText("Loading recent messages…");worker.execute(()->{try{List<MailMessage> loaded=client.listInbox(account,secret,50);ui.post(()->{messages.clear();messages.addAll(loaded);status.setText(messages.size()+" recent messages · "+account.email);renderMessages(search==null?"":search.getText().toString());});}catch(Exception e){ui.post(()->{status.setText("Mailbox unavailable");dialog("Inbox could not be loaded",safe(e));});}});}
 private void renderMessages(String filter){if(list==null)return;list.removeAllViews();String q=filter==null?"":filter.toLowerCase(java.util.Locale.ROOT);int count=0;for(MailMessage m:messages){if(!(m.subject+" "+m.from+" "+m.preview).toLowerCase(java.util.Locale.ROOT).contains(q))continue;count++;LinearLayout card=column();card.setPadding(dp(13),dp(12),dp(13),dp(12));card.setBackgroundColor(SURFACE);card.addView(label((m.unread?"● ":"")+m.from,13,m.unread?TEXT:MUTED,true));card.addView(label(m.subject,16,TEXT,true));card.addView(label(m.preview,12,MUTED,false));card.addView(label(m.date,10,MUTED,false));card.setOnClickListener(v->openMessage(m));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);list.addView(card,lp);}if(count==0)list.addView(label(messages.isEmpty()?"No messages loaded yet.":"No messages match your search.",13,MUTED,false));}
 private void openMessage(MailMessage item){status.setText("Opening message…");worker.execute(()->{try{MailMessage m=client.readMessage(account,secret,item.id);ui.post(()->{ScrollView sc=new ScrollView(this);LinearLayout box=column();box.setPadding(dp(18),dp(16),dp(18),dp(16));box.setBackgroundColor(BG);box.addView(label(m.subject,22,TEXT,true));box.addView(label("From: "+m.from+"\nTo: "+m.to+"\n"+m.date,12,MUTED,false));gap(box,15);box.addView(label(m.body,15,TEXT,false));sc.addView(box);new AlertDialog.Builder(this).setView(sc).setPositiveButton("Close",null).setNeutralButton("Reply",(d,w)->composeReply(m)).show();status.setText("Inbox · "+account.email);});}catch(Exception e){ui.post(()->dialog("Message unavailable",safe(e)));}});}
 private void compose(){composeReply(null);}
 private void composeReply(MailMessage reply){LinearLayout form=column();form.setPadding(dp(8),dp(8),dp(8),dp(4));EditText to=field(form,"To",reply==null?"":reply.from);EditText subject=field(form,"Subject",reply==null?"":"Re: "+reply.subject);EditText body=field(form,"Message",reply==null?"":"\n\n--- Original message ---\n"+reply.body);body.setSingleLine(false);body.setMinLines(6);
  new AlertDialog.Builder(this).setTitle("New message").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Send",(d,w)->{String recipient=to.getText().toString().trim(),sub=subject.getText().toString(),txt=body.getText().toString();if(recipient.isEmpty()){dialog("Recipient required","Add at least one recipient.");return;}status.setText("Sending message…");worker.execute(()->{try{client.send(account,secret,recipient,sub,txt);ui.post(()->{status.setText("Message sent");dialog("Sent","Your provider accepted the message for delivery.");});}catch(Exception e){ui.post(()->{status.setText("Send failed");dialog("Message not sent",safe(e));});}});}).show();
 }
 private void disconnect(){new AlertDialog.Builder(this).setTitle("Disconnect mailbox?").setMessage("This erases the saved app password and local account settings. It does not delete messages from your provider.").setNegativeButton("Cancel",null).setPositiveButton("Disconnect",(d,w)->{credentials.clear();getSharedPreferences("kos-mail-settings",MODE_PRIVATE).edit().clear().apply();account=null;secret=null;messages.clear();showSetup(true);}).show();}
 private String safe(Exception e){String s=e.getMessage();return s==null?"Provider operation failed.":s.replaceAll("(?i)(password|token|authorization)\\s*[:=]\\s*[^\\s]+","$1=[redacted]");}
 private void dialog(String title,String body){new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("OK",null).show();}
 @Override protected void onDestroy(){super.onDestroy();worker.shutdownNow();}
}
