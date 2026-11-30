# kOS-Mail and kOS-PhoneOS Integration

Status: planned integration contract. No runtime integration is implemented yet.

## Repository responsibilities

- kOS-Mail owns mail domain logic, provider adapters, mailbox models, and mail-specific security.
- kOS-PhoneOS owns navigation, app lifecycle, system UI integration, notifications, and entry points.
- kOS-Cloud owns optional kOS account/device/sync services; it is not the mail transport provider.
- kOS-Core owns canonical shared data contracts.

## Initial client boundary

PhoneOS should depend on a stable kOS-Mail client module or documented interface, not duplicate provider protocol code inside Activities or views.

The future boundary should expose account connection state, mailbox summaries, paginated message metadata, message detail retrieval, draft/send status, attachment metadata/download, and explicit disconnect/credential cleanup. Concrete Java types and method signatures are deferred until provider and module choices are made.

## Authentication

- PhoneOS app identity and mail-provider authorization are separate.
- Never pass passwords or long-lived tokens through Android Intent extras, logs, analytics, or saved instance state.
- Use an explicit user-visible provider authorization flow.
- Keep provider tokens in secure platform storage and scope them to the mail adapter.
- Cloud sign-in must not silently authorize an external mailbox.

## Cloud sync

Cloud integration is optional and must not block local mail-provider access. Do not sync message bodies, attachments, or provider tokens to Cloud initially. Future settings/backup sync must follow reviewed Cloud APIs, Core schemas, lifecycle policy, and encryption/key-management design.

## Rollout

1. Agree on provider and module boundaries.
2. Define typed client contracts and test doubles.
3. Add a Mail entry point and isolated feature screen in PhoneOS.
4. Wire the client through a narrow application service.
5. Test signed-out, connected, expired authorization, offline, provider failure, and disconnect.
6. Add optional Cloud settings sync only after contracts stabilize.

## Current limitation

PhoneOS is currently an interactive Android app preview. Accounts, pairing, sync, and cloud services are not yet implemented. Mail must be presented as a staged feature, not an already-working service.