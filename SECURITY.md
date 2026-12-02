# Security policy

## Supported versions

LivestockCraft is in early development. Only the latest published release receives fixes.

## Reporting a vulnerability

Please **do not open a public issue**. Report it privately through GitHub instead:
**Security > Report a vulnerability** on this repository, or
[open a private advisory](https://github.com/NoltoxGit/LivestockCraft-mod/security/advisories/new).

Include the mod version and loader, what an attacker can do, and the steps to reproduce.
This is a volunteer project: reports are handled on a best-effort basis, and you will be kept
informed until the issue is fixed or declined.

In scope: the mod's code and data, the published jars, and this repository's build and
release workflows. Vulnerabilities in Minecraft, NeoForge, Fabric or GeckoLib belong to
those projects; report them there.

## Verifying a download

The jars attached to GitHub releases carry a build provenance attestation. To check that a
jar was built by this repository's release workflow, use the [GitHub CLI](https://cli.github.com/):

```bash
gh attestation verify livestockcraft-<version>.jar --repo NoltoxGit/LivestockCraft-mod
```
