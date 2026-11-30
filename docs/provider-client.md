# kOS-Mail provider client (MVP)

The first runnable client is an Android library consumed by PhoneOS. It supports standard IMAP/IMAPS inbox reads and SMTP submission for providers that explicitly permit password or app-password authentication.

## Current capabilities
- Test a mailbox connection
- Read recent INBOX messages and retrieve message details
- Send plain-text email
- Explicit disconnect by discarding the caller's credential material

## Authentication limitation
OAuth 2.0 provider flows are not implemented yet. Do not use a normal account password when a provider requires OAuth; use only a provider-issued app password where the provider explicitly supports it. Gmail, Microsoft, and other providers may restrict basic authentication. Provider-specific OAuth adapters require registered OAuth client IDs and reviewed scopes before they can be enabled.

## Security
The library never persists credentials, writes message bodies to logs, or syncs mailbox data to kOS-Cloud. The host app must store credentials using Android Keystore-backed encryption and invoke all network operations off the UI thread. TLS certificate and hostname checks remain enabled. Mail content is untrusted input; the MVP displays sanitized plain text only.

## Not yet implemented
OAuth, multiple simultaneous accounts, folders/labels beyond INBOX, search, drafts, attachments, push notifications, offline send queue, and end-to-end encryption. This is an honest MVP, not a hosted kOS mailbox service.
