package dev.kos.mail;

import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Gmail REST API adapter. Call blocking methods from a worker thread only. */
public final class GmailOAuthClient {
    private static final String API = "https://gmail.googleapis.com/gmail/v1/users/me";
    private static final int TIMEOUT_MS = 20000;

    public String getEmailAddress(String accessToken) throws Exception {
        JSONObject profile = request("GET", API + "/profile", accessToken, null);
        return profile.optString("emailAddress", "");
    }

    public List<MailMessage> listInbox(String accessToken, int limit) throws Exception {
        int bounded = Math.max(1, Math.min(limit, 100));
        JSONObject response = request("GET", API + "/messages?labelIds=INBOX&maxResults=" + bounded,
                accessToken, null);
        JSONArray messages = response.optJSONArray("messages");
        List<MailMessage> result = new ArrayList<>();
        if (messages == null) return result;
        for (int i = 0; i < messages.length(); i++) {
            JSONObject item = messages.getJSONObject(i);
            result.add(getMessage(accessToken, item.getString("id")));
        }
        return result;
    }

    public MailMessage getMessage(String accessToken, String id) throws Exception {
        JSONObject message = request("GET", API + "/messages/" + encodePath(id) + "?format=full",
                accessToken, null);
        JSONObject payload = message.optJSONObject("payload");
        JSONObject headers = headers(payload == null ? null : payload.optJSONArray("headers"));
        String from = header(headers, "From");
        String to = header(headers, "To");
        String subject = header(headers, "Subject");
        String date = header(headers, "Date");
        String body = extractText(payload);
        JSONArray labels = message.optJSONArray("labelIds");
        boolean unread = false;
        if (labels != null) for (int i = 0; i < labels.length(); i++) {
            if ("UNREAD".equals(labels.optString(i))) unread = true;
        }
        String snippet = message.optString("snippet", "");
        return new MailMessage(message.optString("id"), from, to, subject, date,
                snippet, body, unread);
    }

    public void send(String accessToken, String to, String subject, String body) throws Exception {
        if (to == null || to.trim().isEmpty()) throw new IllegalArgumentException("Recipient is required.");
        if (to.indexOf("\\r") >= 0 || to.indexOf("\\n") >= 0) throw new IllegalArgumentException("Recipient contains invalid header characters.");
        String safeSubject = subject == null ? "" : subject.replace("\r", "").replace("\n", "");
        String mime = "To: " + to.trim() + "\r\n"
                + "Subject: " + safeSubject + "\r\n"
                + "MIME-Version: 1.0\r\n"
                + "Content-Type: text/plain; charset=UTF-8\r\n"
                + "Content-Transfer-Encoding: 8bit\r\n\r\n"
                + (body == null ? "" : body);
        String raw = Base64.encodeToString(mime.getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
        JSONObject payload = new JSONObject().put("raw", raw);
        request("POST", API + "/messages/send", accessToken, payload.toString());
    }

    private JSONObject request(String method, String endpoint, String token, String body) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(endpoint).openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("Authorization", "Bearer " + token);
        connection.setRequestProperty("Accept", "application/json");
        if (body != null) {
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }
        int status = connection.getResponseCode();
        InputStream stream = status >= 200 && status < 300
                ? connection.getInputStream() : connection.getErrorStream();
        String response = readAll(stream);
        connection.disconnect();
        if (status < 200 || status >= 300) {
            // Do not include response bodies: provider errors can contain private metadata.
            throw new java.io.IOException("Gmail API request failed (HTTP " + status + ").");
        }
        return response.isEmpty() ? new JSONObject() : new JSONObject(response);
    }

    private static String readAll(InputStream stream) throws Exception {
        if (stream == null) return "";
        try (InputStream in = stream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    private static JSONObject headers(JSONArray values) throws org.json.JSONException {
        JSONObject result = new JSONObject();
        if (values == null) return result;
        for (int i = 0; i < values.length(); i++) {
            JSONObject item = values.optJSONObject(i);
            if (item != null) result.put(item.optString("name").toLowerCase(java.util.Locale.ROOT),
                    item.optString("value"));
        }
        return result;
    }

    private static String header(JSONObject headers, String name) {
        return headers.optString(name.toLowerCase(java.util.Locale.ROOT), "");
    }

    private static String extractText(JSONObject part) {
        if (part == null) return "";
        String mimeType = part.optString("mimeType", "");
        JSONObject data = part.optJSONObject("body");
        if ("text/plain".equalsIgnoreCase(mimeType) && data != null) {
            String encoded = data.optString("data", "");
            if (!encoded.isEmpty()) {
                try {
                    return new String(Base64.decode(encoded, Base64.URL_SAFE | Base64.NO_WRAP),
                            StandardCharsets.UTF_8);
                } catch (IllegalArgumentException ignored) { return ""; }
            }
        }
        JSONArray children = part.optJSONArray("parts");
        if (children != null) {
            for (int i = 0; i < children.length(); i++) {
                String text = extractText(children.optJSONObject(i));
                if (!text.isEmpty()) return text;
            }
        }
        return "";
    }

    private static String encodePath(String value) {
        return value.replace("%", "%25").replace("/", "%2F").replace(" ", "%20");
    }
}
