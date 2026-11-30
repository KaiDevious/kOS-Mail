package dev.kos.mail;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentSender;
import com.google.android.gms.auth.api.identity.AuthorizationRequest;
import com.google.android.gms.auth.api.identity.AuthorizationResult;
import com.google.android.gms.auth.api.identity.Identity;
import com.google.android.gms.common.api.Scope;
import java.util.Arrays;

/**
 * Requests Gmail permissions through Google Play services.
 * Access tokens are deliberately held by the caller in memory only.
 */
public final class GmailAuthorization {
    public static final int REQUEST_CODE = 7401;
    public static final String GMAIL_MODIFY = "https://www.googleapis.com/auth/gmail.modify";
    public static final String GMAIL_SEND = "https://www.googleapis.com/auth/gmail.send";

    public interface Callback {
        void onAuthorized(String accessToken);
        void onFailure(Exception error);
    }

    private GmailAuthorization() {}

    public static void authorize(Activity activity, Callback callback) {
        AuthorizationRequest request = AuthorizationRequest.builder()
                .setRequestedScopes(Arrays.asList(
                        new Scope(GMAIL_MODIFY),
                        new Scope(GMAIL_SEND)))
                .build();

        Identity.getAuthorizationClient(activity).authorize(request)
                .addOnSuccessListener(result -> finishOrResolve(activity, result, callback))
                .addOnFailureListener(callback::onFailure);
    }

    private static void finishOrResolve(Activity activity, AuthorizationResult result, Callback callback) {
        if (result.hasResolution()) {
            try {
                activity.startIntentSenderForResult(
                        result.getPendingIntent().getIntentSender(),
                        REQUEST_CODE, null, 0, 0, 0);
            } catch (IntentSender.SendIntentException error) {
                callback.onFailure(error);
            }
            return;
        }
        String token = result.getAccessToken();
        if (token == null || token.isEmpty()) {
            callback.onFailure(new IllegalStateException("Google did not return a Gmail access token."));
            return;
        }
        callback.onAuthorized(token);
    }

    public static void handleActivityResult(Activity activity, int requestCode,
            int resultCode, Intent data, Callback callback) {
        if (requestCode != REQUEST_CODE) return;
        if (resultCode != Activity.RESULT_OK || data == null) {
            callback.onFailure(new SecurityException("Gmail authorization was cancelled."));
            return;
        }
        try {
            AuthorizationResult result = Identity.getAuthorizationClient(activity)
                    .getAuthorizationResultFromIntent(data);
            String token = result.getAccessToken();
            if (token == null || token.isEmpty()) {
                callback.onFailure(new IllegalStateException("Google did not return a Gmail access token."));
            } else {
                callback.onAuthorized(token);
            }
        } catch (Exception error) {
            callback.onFailure(error);
        }
    }
}
