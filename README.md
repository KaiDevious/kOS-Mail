# kOS-Mail

kOS-Mail is the provider-neutral mail client for the kOS Everywhere ecosystem. It is a standalone Android library consumed by kOS-PhoneOS; provider logic remains outside PhoneOS Activities.

## Current implementation

The Android MVP supports:
- IMAP/IMAPS inbox access and SMTP sending for providers that explicitly permit app-password authentication.
- A native Gmail screen using Google Play services OAuth and the Gmail REST API.
- Gmail profile lookup, recent INBOX listing, message detail, and plain-text sending.
- A typed Java client boundary, independent of PhoneOS UI.

OAuth support currently covers Gmail only. Other OAuth-only providers, multiple simultaneous accounts, folders beyond INBOX, drafts, attachments, push notifications, offline send queue, and hosted kOS mailboxes are not implemented.

See [docs/provider-client.md](docs/provider-client.md) and [docs/gmail-oauth.md](docs/gmail-oauth.md).

## Ecosystem boundaries

- kOS-PhoneOS provides native screens, lifecycle, and notifications.
- kOS-Mail owns mailbox models and provider adapters.
- kOS-Cloud is optional; it is not SMTP/IMAP hosting and does not receive mailbox contents or credentials.
- kOS-Core remains the source of truth for shared device and sync contracts.

A kOS-branded mailbox requires a domain and a functioning mail delivery/receiving provider. This client connects to existing provider accounts; it does not issue @kos.com addresses.

## Security

- Gmail access uses Google's Android authorization flow; no client secret is embedded in the APK.
- Gmail access tokens remain in memory and are never written to disk or sent to kOS-Cloud.
- IMAP app passwords use Android Keystore-backed encryption in the host app.
- Never log credentials, message bodies, or tokens.
- Network operations run off the UI thread.
- Do not claim end-to-end encryption.

## License

AGPL-3.0. See LICENSE.
