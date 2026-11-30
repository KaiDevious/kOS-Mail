# kOS-Mail and kOS-PhoneOS Integration

Status: initial native integration implemented on feature branches; provider and UI work remains MVP quality.

## Repository responsibilities

- kOS-Mail owns mail domain models, IMAP/SMTP provider adapter, and native MailActivity UI module.
- kOS-PhoneOS owns the launcher entry point, Android lifecycle, and application manifest integration.
- kOS-Cloud remains optional and is not the mail transport provider.
- kOS-Core owns canonical shared ecosystem schemas.

## Implemented client boundary

PhoneOS consumes the kOS-Mail Android library as a pinned Git submodule. The library exposes typed MailAccount, MailMessage, and MailClient contracts plus an IMAP/SMTP implementation. The native screen currently supports account setup, connection testing, recent INBOX listing, local search over loaded messages, message reading, reply, compose/send, and disconnect.

Provider credentials are stored by the host app using AES-GCM with a non-exportable Android Keystore key. Blocking network operations run on a worker thread. The library does not persist credentials or upload mail to Cloud.

## Authentication limitations

The current adapter supports IMAP/IMAPS and SMTP STARTTLS for providers that explicitly permit password or app-password authentication. OAuth 2.0 is not implemented yet. Providers requiring OAuth-only access cannot connect until a provider-specific OAuth adapter and registered client are added. Never use a normal account password when a provider requires OAuth.

## Deferred features

Multiple accounts, folders/labels beyond INBOX, drafts, attachments, push notifications, offline queue, provider OAuth, and full integration tests remain future work.

## Cloud boundary

Cloud sign-in does not authorize an external mailbox. Mail access remains usable with Cloud disabled. Message bodies, attachments, and provider credentials are not sent to Cloud. Any future settings/backup sync must wait for stable Cloud/Core contracts and reviewed encryption/key management.
