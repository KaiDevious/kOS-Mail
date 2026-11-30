# kOS-Mail Architecture

Status: draft, pre-alpha. This is an architectural boundary document, not a production implementation specification.

## Responsibilities

1. Mail user experience: inbox, folders/labels, message list, message view, compose, drafts, search, and attachments.
2. Provider adapter: connects to a supported provider using documented authentication and mail APIs/protocols.
3. Local data layer: stores approved account configuration and limited cache data with platform-appropriate protection.
4. kOS ecosystem adapter: exposes kOS account/device context without conflating it with mail-provider identity.
5. PhoneOS integration: presents mail through the native app.

## Identity boundaries

- A kOS-Cloud account identifies a kOS user/session; it does not automatically create a mailbox.
- A mail-provider account separately authorizes access to a mailbox.
- Device enrollment and revocation should use canonical Cloud/Core contracts once stable.
- Do not invent token formats, account identifiers, endpoints, or key fields ahead of shared contracts.
- Mail should remain usable with an external provider when Cloud sync is disabled.

## Planned data flow

1. PhoneOS launches Mail.
2. Mail checks local app state and configured provider account.
3. The provider adapter obtains authorized mailbox data.
4. Mail renders messages and caches only data permitted by user settings.
5. Optional Cloud sync may handle eligible settings or encrypted backup objects only after Cloud APIs and encryption/key management are implemented and reviewed.

## Security

- Prefer provider-supported OAuth when available; do not collect provider passwords unnecessarily.
- Store tokens in Android Keystore-backed storage or an equivalent secure facility.
- Request least-privilege scopes.
- Redact secrets and message content from logs, analytics, crash reports, and fixtures.
- Treat attachments and message HTML as untrusted input.
- Bound attachment downloads and validate provider responses.
- Support disconnect/revoke and local credential deletion.
- Do not describe stored mail as end-to-end encrypted until implemented and reviewed.

## Non-goals

- Running a public SMTP/IMAP host.
- Issuing @kos.com or @kaidevious.github.io mailboxes.
- Implementing a custom identity provider.
- Defining a new Cloud API.
- Uploading raw mailbox contents to Cloud by default.

## Open decisions

Provider support, OAuth registration, backend requirements, cache policy, attachment policy, offline behavior, and search strategy remain undecided.