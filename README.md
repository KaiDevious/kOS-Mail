# kOS-Mail

kOS-Mail is the email experience for the kOS Everywhere ecosystem. It is a standalone product so mailbox logic, provider adapters, and account integration can evolve independently of PhoneOS.

## Status

Early foundation. No production mail service is implemented. This repository does not yet provide mailbox hosting, SMTP/IMAP services, a production API, account registration, or a working mobile client.

## Ecosystem

- kOS-PhoneOS provides the native mobile experience.
- kOS-Mail owns mailbox logic and provider adapters.
- kOS-Cloud provides optional kOS account, device, and sync services. Its current API is conceptual, not a stable authentication contract.
- kOS-Core remains the source of truth for shared device and sync contracts.
- External mail providers supply actual mailbox access and delivery; kOS-Cloud is not itself an SMTP/IMAP host.

See docs/architecture.md and docs/phoneos-integration.md.

## Principles

- Keep mail-provider credentials separate from kOS-Cloud credentials.
- A kOS account does not automatically create an email mailbox.
- Make provider connectivity and permissions visible to users.
- Separate local cache from server-side mailbox data.
- Never log message bodies, passwords, or access/refresh tokens.
- Do not claim end-to-end encryption until a reviewed protocol is implemented.

A kOS-branded mailbox requires a domain and a functioning mail delivery/receiving provider.

## License

AGPL-3.0. See LICENSE.