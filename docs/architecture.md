# kOS-Mail Architecture

Status: early implementation / MVP.

## Responsibilities

1. Mail UX: inbox, message detail, compose, and send.
2. Provider adapter: IMAP/IMAPS reads and SMTP submission.
3. Local data layer: host-app credential storage and transient message cache.
4. PhoneOS integration: native navigation, lifecycle, and notifications.
5. Optional ecosystem adapter: no Cloud dependency for provider access.

## Identity boundaries

- A kOS-Cloud account does not create or authorize a mailbox.
- A mail-provider account separately authorizes mailbox access.
- Mail remains usable when Cloud is disabled.
- Do not invent Cloud endpoints or identity contracts.

## MVP provider behavior

The Android library exposes MailClient, MailAccount, and MailMessage. ImapSmtpMailClient supports INBOX listing/detail and plain-text SMTP send for providers permitting password or app-password authentication. OAuth is not yet implemented. Providers requiring OAuth-only access cannot be used until a provider-specific OAuth adapter is added.

## Security

- Host apps must encrypt credentials using Android Keystore-backed storage.
- Never log message bodies, passwords, access tokens, or refresh tokens.
- Call blocking provider methods on a worker thread.
- TLS hostname verification is enabled.
- Treat all message content as untrusted; the MVP strips HTML tags and displays text only.
- Do not sync message bodies, attachments, or provider credentials to Cloud.
- Do not claim end-to-end encryption.

## Deferred

OAuth, multiple accounts, folders/labels, search, drafts, attachments, push notifications, offline queue, and hosted mailbox provisioning.
