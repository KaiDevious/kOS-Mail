# kOS-Mail

kOS-Mail is the provider-neutral mail client for the kOS Everywhere ecosystem. It is a standalone Android library consumed by kOS-PhoneOS; provider logic remains outside PhoneOS Activities.

## Current implementation

The first MVP supports:
- IMAP/IMAPS mailbox connection and recent INBOX listing
- Plain-text message detail
- SMTP submission for providers that allow password/app-password authentication
- A typed Java client boundary, independent of PhoneOS UI

OAuth, multiple accounts, folders, search, drafts, attachments, push, offline queue, and hosted kOS mailboxes are not implemented yet. See docs/provider-client.md.

## Ecosystem boundaries

- kOS-PhoneOS provides native screens, lifecycle, and notifications.
- kOS-Mail owns mailbox models and provider adapters.
- kOS-Cloud is optional; it is not SMTP/IMAP hosting and does not receive mailbox contents or credentials.
- kOS-Core remains the source of truth for shared device and sync contracts.

A kOS-branded mailbox requires a domain and a functioning mail delivery/receiving provider. This client connects to an existing provider account; it does not issue @kos.com addresses.

## Security

- Use only provider-issued app passwords where explicitly supported; OAuth is a required future improvement for providers that prohibit basic authentication.
- The host app must keep credentials in Android Keystore-backed storage.
- Never log credentials, message bodies, or tokens.
- Network operations must run off the UI thread.
- No mailbox content or provider credentials are uploaded to kOS-Cloud.
- Do not claim end-to-end encryption.

## License

AGPL-3.0. See LICENSE.
