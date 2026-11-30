# kOS-Mail provider client

The Android library consumed by PhoneOS supports two provider paths.

## Gmail OAuth

Gmail uses Google Play services authorization and the Gmail REST API. See [gmail-oauth.md](gmail-oauth.md) for scopes, Android OAuth client configuration, and token handling.

## IMAP/SMTP app-password providers

The generic adapter supports:
- Test a mailbox connection
- Read recent INBOX messages and retrieve message details
- Send plain-text email
- Explicit disconnect by discarding the caller's credential material

Use only provider-issued app passwords where explicitly supported. Never use a normal account password when a provider requires OAuth.

## Security

The host app stores IMAP app passwords using Android Keystore-backed encryption. Gmail access tokens are held in memory only. The library never logs message bodies or credentials and does not sync mailbox data to kOS-Cloud. Invoke blocking provider methods off the UI thread. TLS certificate and hostname checks remain enabled. Mail content is untrusted input and is displayed as sanitized plain text.

## Not yet implemented

OAuth for providers other than Gmail, multiple simultaneous accounts, folders/labels beyond INBOX, drafts, attachments, push notifications, offline send queue, and end-to-end encryption. This is not a hosted kOS mailbox service.
