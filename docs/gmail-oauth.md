# Gmail OAuth integration

This branch adds a native Android Gmail provider adapter. Gmail authorization is performed by Google Play services using the Android OAuth client configured for the application's package name and signing certificate.

## Requested scopes

- `https://www.googleapis.com/auth/gmail.modify` — read and modify mailbox messages/labels.
- `https://www.googleapis.com/auth/gmail.send` — send messages.

The app must show the Google consent screen and handle cancellation. The user may decline either requested scope; features requiring a missing permission must remain unavailable.

## Token lifecycle

- `AuthorizationClient.authorize()` obtains a short-lived access token and can return a cached/renewed token while the user grant remains valid.
- Keep the access token in memory only. Do not put it in SharedPreferences, logs, Intents, analytics, crash reports, or Cloud sync.
- Call authorization again when a new token is needed. If Gmail returns HTTP 401, clear the invalid token cache with Google Play services and request authorization again.
- Do not request offline access or store refresh tokens in the Android app. Server-side offline access is a separate feature and is not required for foreground phone mail.
- Disconnect calls Google Play services to revoke the selected Google account grant, then clears the in-memory token and local account metadata. If revocation cannot complete (for example, while offline), the UI tells the user to remove kOS-Mail under Google Account security settings.

## API behavior

`GmailOAuthClient` calls the Gmail REST API directly over HTTPS. It supports profile lookup, recent INBOX listing/message detail, and plain-text sending. Calls are blocking and must run on a worker thread. It deliberately omits response bodies from API error messages.

## Google Cloud Console setup

1. Enable the Gmail API in the same Google Cloud project as the OAuth consent screen.
2. Configure the consent screen and publish/test-user settings as appropriate.
3. Configure Android OAuth client entries for the exact application IDs and signing-certificate SHA-1 fingerprints used by the build. The PhoneOS Gradle flavors currently produce these IDs:
   - `dev.kos.phone.emu.debug` (emulator debug)
   - `dev.kos.phone.physical.debug` (physical-device debug)
   - `dev.kos.phone.emu` (emulator release)
   - `dev.kos.phone.physical` (physical-device release)
   
   The Android OAuth client must match the exact installed APK ID and signing certificate. A client registered for the base namespace `dev.kos.phone` will not automatically match these suffixed variants.
4. Keep the Android OAuth client ID in Google Cloud Console; the Android Identity authorization flow does not require embedding a client secret in the APK.
5. Ensure the Gmail API scopes are configured and approved for the consent screen.

The Android OAuth client is not a Web application client. Do not embed a Web client secret in the APK.

## Privacy boundary

Gmail mailbox access belongs to kOS-Mail. No Gmail token, message body, attachment, or mailbox content is sent to kOS-Cloud. Cloud remains optional and independent of provider authorization.
