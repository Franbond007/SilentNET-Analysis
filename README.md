# SilentNET malware analysis

SilentNET is a Windows infostealer that is passed around as a Minecraft mod. The JAR analysed here is only 66 KB. It takes the Minecraft session, then downloads an ordinary-looking anime picture with a 17 MB ZIP archive hidden inside. That archive contains the actual stealer.

This repository follows the chain from the JAR to the stealer and explains each stage. It also has the indicators and YARA rules needed to detect it.

**Made with Claude:** I supplied the samples and decided what to look into. [Claude](https://claude.com/claude-code), Anthropic's AI model, did the reverse engineering, wrote the readable code and wrote these pages. The hashes, the decryption and the YARA rules were checked against the real files, but no other analyst has reviewed the results. If you find a mistake, please open an issue.

> [!WARNING]
> This repository contains **no malware**: no samples, no payloads and no working stealer code. Attacker domains are written with `[.]` so they cannot be clicked. Do not visit them.

## Infection chain

```mermaid
flowchart TD
    A["mod.jar<br/>fake Fabric mod"] --> B["Read C2 domain<br/>from Polygon contract"]
    B --> C["Send Minecraft token<br/>(Minecraft start only)"]
    B --> D["Download PNG image"]
    D --> E["Extract hidden ZIP<br/>from hIds chunk"]
    E --> F["python.exe runs main.py,<br/>which loads app.pyd"]
    F --> G["Collect and upload data"]
    F --> H["Install stage 3"]
```

## Contents

| Folder | What it covers |
|---|---|
| [`01-jar-loader`](01-jar-loader/README.md) | The JAR: contents, classes, step-by-step behaviour, readable code |
| [`02-png-payload`](02-png-payload/README.md) | The PNG: how the archive is hidden and what is inside |
| [`03-stealer`](03-stealer/README.md) | `app.pyd`: what it steals, how it works, 182 recovered functions |
| [`04-stage-3`](04-stage-3/README.md) | What is known about the third stage, and what is not |
| [`05-indicators`](05-indicators/README.md) | Hashes, domains, paths and YARA rules |

## What is stolen

| Area | Data |
|---|---|
| Browsers | Passwords, cookies, credit cards, autofill, history, bookmarks, Google tokens |
| Accounts | Discord, Steam, Telegram, Roblox, Riot Games, Minecraft launchers |
| Crypto | 13 desktop wallets and 56 browser extension entries |
| Developer access | SSH keys, Git credentials, FileZilla, WinSCP, Claude Code credentials |
| Files | Files with names such as `password`, `seed`, `wallet` or `2fa` |
| System | Screenshot, user name, PC name, Windows version, hardware |

## If you ran it

1. Disconnect the PC from the network.
2. Use a **clean device** to change passwords, starting with e-mail and Microsoft.
3. Sign out of all sessions everywhere. Stolen cookies and tokens can work without a password.
4. Move crypto to a **new wallet with a new seed phrase**.
5. Replace SSH keys, Git tokens and stream keys. Tell your bank if cards were saved in the browser.
6. Reinstall Windows. Deleting the known folders is not enough, because stage 3 is not fully understood.

## How it was analysed

Everything was done by reading the files. The malware was never run.

| Part | Method | Confidence |
|---|---|---|
| JAR | Decompiled, all strings decoded | High |
| PNG and archive | Parsed and unpacked without running anything | High |
| `app.pyd` | Strings decrypted (CRC32 verified), constants mapped to machine code | High for data and targets, medium for exact logic |
| Browser DLL | Hash, imports and how it is called | Low |
| Stage 3 | Only the installer in `app.pyd` was analysed | Purpose unknown |

## Limitations

- `app.pyd` is Python compiled to machine code with Nuitka. The original Python source is not in the file and is not included here.
- Branches and loops in `app.pyd` were not fully reconstructed.
- Stage 3 was not downloaded.
- The results apply to the samples listed in [`05-indicators`](05-indicators/README.md). Other builds may differ.

Analysis date: 30 December 2026.
