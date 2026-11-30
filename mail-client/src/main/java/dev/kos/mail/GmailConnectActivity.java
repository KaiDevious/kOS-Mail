package dev.kos.mail;

import android.app.Activity;
import android.accounts.Account;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.google.android.gms.auth.api.identity.Identity;
import com.google.android.gms.auth.api.identity.RevokeAccessRequest;
import com.google.android.gms.common.api.Scope;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Native Gmail screen. OAuth access tokens remain in memory and are never persisted. */
public final class GmailConnectActivity extends Activity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final GmailOAuthClient gmail = new GmailOAuthClient();
    private final List<MailMessage> messages = new ArrayList<>();
    private String accessToken;
    private String emailAddress = "";
    private LinearLayout root, list;
    private TextView status;
    private static final int BG = Color.rgb(8,11,17);
    private static final int SURFACE = Color.rgb(17,22,31);
    private static final int TEXT = Color.rgb(235,240,248);
    private static final int MUTED = Color.rgb(145,158,178);
    private static final int ACCENT = Color.rgb(95,151,255);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        renderConnect();
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private LinearLayout column() { LinearLayout v = new LinearLayout(this); v.setOrientation(LinearLayout.VERTICAL); return v; }
    private TextView label(String value, int size, int color, boolean bold) {
        TextView v = new TextView(this); v.setText(value); v.setTextSize(size); v.setTextColor(color);
        if (bold) v.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        return v;
    }
    private Button button(String value, Runnable action) {
        Button b = new Button(this); b.setText(value); b.setAllCaps(false); b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        b.setOnClickListener(v -> action.run()); return b;
    }
    private void base(String title) {
        root = column(); root.setPadding(dp(18),dp(16),dp(18),dp(16)); root.setBackgroundColor(BG);
        TextView back = label("‹   Back to Mail",14,ACCENT,true); back.setOnClickListener(v -> finish()); root.addView(back);
        View gap = new View(this); root.addView(gap,new LinearLayout.LayoutParams(1,dp(14)));
        root.addView(label(title,28,TEXT,true));
        status = label("Google authorization · Cloud sync is not required",12,MUTED,false); root.addView(status);
        ScrollView scroll = new ScrollView(this); LinearLayout content = column(); scroll.addView(content);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1)); setContentView(root); list = content;
    }
    private void renderConnect() {
        base("Connect Gmail");
        list.addView(label("Authorize kOS-Mail to read and send mail using Google's secure account permission screen.",14,MUTED,false));
        View gap = new View(this); list.addView(gap,new LinearLayout.LayoutParams(1,dp(14)));
        list.addView(button("Continue with Google",this::authorize));
        View gap2 = new View(this); list.addView(gap2,new LinearLayout.LayoutParams(1,dp(12)));
        list.addView(label("Requested permissions: read/modify Gmail and send messages. Your access token stays in memory and is not sent to kOS-Cloud.",12,MUTED,false));
    }
    private void authorize() {
        status.setText("Waiting for Google authorization…");
        GmailAuthorization.authorize(this,new GmailAuthorization.Callback() {
            @Override public void onAuthorized(String token) { acceptToken(token); }
            @Override public void onFailure(Exception error) { ui.post(() -> showError("Gmail authorization failed",safe(error))); }
        });
    }
    private void acceptToken(String token) {
        accessToken = token;
        status.setText("Checking Gmail account…");
        worker.execute(() -> {
            try {
                String account = gmail.getEmailAddress(token);
                List<MailMessage> loaded = gmail.listInbox(token,40);
                ui.post(() -> { emailAddress=account; messages.clear(); messages.addAll(loaded); renderInbox(); });
            } catch (Exception error) {
                ui.post(() -> { accessToken=null; status.setText("Gmail connection failed"); showError("Could not open Gmail",safe(error)); });
            }
        });
    }
    private void renderInbox() {
        base("Gmail");
        status.setText(emailAddress + " · " + messages.size() + " recent messages");
        LinearLayout actions = new LinearLayout(this); actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.addView(button("Refresh",this::refresh),new LinearLayout.LayoutParams(0,dp(48),1));
        actions.addView(button("Compose",this::compose),new LinearLayout.LayoutParams(0,dp(48),1));
        list.addView(actions);
        View gap = new View(this); list.addView(gap,new LinearLayout.LayoutParams(1,dp(10)));
        for (MailMessage message : messages) {
            LinearLayout card=column(); card.setPadding(dp(12),dp(12),dp(12),dp(12)); card.setBackgroundColor(SURFACE);
            card.addView(label((message.unread?"● ":"")+message.from,12,message.unread?TEXT:MUTED,true));
            card.addView(label(message.subject,16,TEXT,true));
            card.addView(label(message.preview,12,MUTED,false));
            card.addView(label(message.date,10,MUTED,false));
            card.setOnClickListener(v -> openMessage(message));
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2); params.bottomMargin=dp(8); list.addView(card,params);
        }
        if(messages.isEmpty()) list.addView(label("Your inbox is empty.",14,MUTED,false));
        View gap2=new View(this); list.addView(gap2,new LinearLayout.LayoutParams(1,dp(12)));
        list.addView(button("Disconnect Gmail",this::disconnect));
    }
    private void refresh() {
        status.setText("Refreshing Gmail…");
        worker.execute(() -> {
            try { List<MailMessage> loaded=gmail.listInbox(accessToken,40); ui.post(() -> { messages.clear(); messages.addAll(loaded); renderInbox(); }); }
            catch(Exception error) { ui.post(() -> showError("Refresh failed",safe(error))); }
        });
    }
    private void openMessage(MailMessage summary) {
        status.setText("Opening message…");
        worker.execute(() -> {
            try {
                MailMessage message=gmail.getMessage(accessToken,summary.id);
                ui.post(() -> new AlertDialog.Builder(this).setTitle(message.subject)
                    .setMessage("From: "+message.from+"\nTo: "+message.to+"\n\n"+message.body)
                    .setPositiveButton("Close",null).setNeutralButton("Reply",(d,w)->composeReply(message)).show());
            } catch(Exception error) { ui.post(() -> showError("Message unavailable",safe(error))); }
        });
    }
    private EditText input(String hint, LinearLayout parent, int minLines) {
        EditText e=new EditText(this); e.setHint(hint); e.setTextColor(TEXT); e.setHintTextColor(MUTED);
        e.setBackgroundColor(SURFACE); e.setPadding(dp(10),dp(8),dp(10),dp(8)); e.setMinLines(minLines);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(8); parent.addView(e,p); return e;
    }
    private void compose() { composeReply(null); }
    private void composeReply(MailMessage reply) {
        LinearLayout form=column(); form.setPadding(dp(8),dp(8),dp(8),dp(4));
        EditText to=input("To",form,1); if(reply!=null)to.setText(reply.from);
        EditText subject=input("Subject",form,1); if(reply!=null)subject.setText("Re: "+reply.subject);
        EditText body=input("Message",form,6);
        new AlertDialog.Builder(this).setTitle("New Gmail message").setView(form).setNegativeButton("Cancel",null)
            .setPositiveButton("Send",(dialog,which)->{
                String recipient=to.getText().toString().trim(), title=subject.getText().toString(), text=body.getText().toString();
                if(recipient.isEmpty()){showError("Recipient required","Enter an email address.");return;}
                status.setText("Sending message…");
                worker.execute(()->{try{gmail.send(accessToken,recipient,title,text);ui.post(()->{status.setText("Message sent");new AlertDialog.Builder(this).setMessage("Gmail accepted the message for delivery.").setPositiveButton("OK",null).show();});}
                    catch(Exception error){ui.post(()->showError("Message not sent",safe(error)));}});
            }).show();
    }
    private void disconnect() {
        new AlertDialog.Builder(this).setTitle("Disconnect Gmail?")
            .setMessage("This revokes kOS-Mail's Google authorization for this account.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Disconnect", (dialog, which) -> {
                String accountEmail = emailAddress;
                accessToken = null;
                messages.clear();
                Identity.getAuthorizationClient(this).revokeAccess(
                    RevokeAccessRequest.builder()
                        .setAccount(new Account(accountEmail, "com.google"))
                        .setScopes(Arrays.asList(new Scope(GmailAuthorization.GMAIL_MODIFY),
                                new Scope(GmailAuthorization.GMAIL_SEND)))
                        .build())
                    .addOnSuccessListener(unused -> {
                        emailAddress = "";
                        renderConnect();
                        status.setText("Google access revoked.");
                    })
                    .addOnFailureListener(error -> {
                        emailAddress = "";
                        renderConnect();
                        status.setText("Local session cleared. Revoke kOS-Mail in your Google Account settings if needed.");
                    });
            }).show();
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,android.content.Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        GmailAuthorization.handleActivityResult(this,requestCode,resultCode,data,new GmailAuthorization.Callback(){
            @Override public void onAuthorized(String token){acceptToken(token);}
            @Override public void onFailure(Exception error){ui.post(()->showError("Gmail authorization failed",safe(error)));}
        });
    }
    private String safe(Exception error) {
        if(error instanceof java.io.IOException && error.getMessage()!=null)return error.getMessage();
        return "The operation failed. Check your connection and Google permissions, then try again.";
    }
    private void showError(String title,String message) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("OK",null).show();
    }
    @Override protected void onDestroy(){super.onDestroy();worker.shutdownNow();accessToken=null;}
}
