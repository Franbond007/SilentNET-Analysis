# Stage 1: The JAR loader

`mod.jar` (66,054 bytes) claims to be a Fabric mod named "Library", version 1.0.0. It is a loader: it steals the Minecraft session and brings the real stealer onto the PC.

## Contents of the JAR

| File | Size (bytes) | Purpose |
|---|---:|---|
| `META-INF/MANIFEST.MF` | 457 | Sets the class that runs on double-click |
| `fabric.mod.json` | 209 | Registers the fake mod with Fabric |
| `net/fabric/cDjjstjaey.class` | 12,237 | Entry point when Minecraft starts |
| `net/fabric/fnodk_bb_qwy_mhbz.class` | 7,743 | Entry point on double-click |
| `net/fabric/TDFOOC.class` | 25,630 | Reads the Minecraft session |
| `net/fabric/vjiypuzMqybhVfkzLarwc.class` | 54,916 | Main loader |
| `net/fabric/znsdmltWsfofvsVnqjcniXweif.class` | 23,678 | Network client |
| `...Xweif$loQjywsmNxifdwId.class` | 1,439 | HTTP response object |
| `...Xweif$fxFdbsQfmgGrabv.class` | 1,031 | Certificate check that accepts any chain |
| `...Xweif$dVGEmEMAgaIY.class` | 748 | DNS cache entry |

The package name `net.fabric` imitates the real Fabric project, which uses `net.fabricmc`.

## Readable code

[`readable-code`](readable-code) contains a reconstruction written by Claude from the decompiled classes, with clear names and comments.

| File | Original class | Purpose |
|---|---|---|
| [`ModEntry.java`](readable-code/ModEntry.java) | `cDjjstjaey` | Start through Minecraft |
| [`DoubleClickEntry.java`](readable-code/DoubleClickEntry.java) | `fnodk_bb_qwy_mhbz` | Start by double-click |
| [`SessionStealer.java`](readable-code/SessionStealer.java) | `TDFOOC` | Reads username, UUID and access token |
| [`Loader.java`](readable-code/Loader.java) | `vjiypuzMqybhVfkzLarwc` | C2 lookup, download, start of the stealer |
| [`Http.java`](readable-code/Http.java) | `znsdmltWsfofvsVnqjcniXweif` | Network client, described only |
| [`Json.java`](readable-code/Json.java) | copied into several classes | JSON helpers |
| [`Defanged.java`](readable-code/Defanged.java) | **not part of the malware** | Blocks every dangerous call |

The code is **deliberately non-functional**. Network access, process start and file writes always throw an error. Junk code was removed and repeated code was merged, so it is not a line-by-line copy.

## Step by step

### Path A: Minecraft starts the mod

1. Fabric calls `onInitialize()`. The malware works in its own thread, so the game loads normally.
2. It finds the Minecraft client object through reflection and reads the username, UUID and access token. It knows the names used by several Minecraft mappings.
3. It asks a smart contract on Polygon for the current C2 domain.
4. It sends the access token to `/shard/prefireMc` immediately, before the main stealer is even downloaded.
5. It starts itself again as a hidden `javaw.exe` process. This process survives closing Minecraft.

### Path B: The user double-clicks the JAR

The JAR restarts itself in the background with the argument `-restarted` and runs the same loader. There is no Minecraft session to steal, but the stealer is still installed.

### Inside the hidden process

1. Create `%LOCALAPPDATA%\Microsoft\Windows\NtProfileIndex`.
2. If `python.exe` or `AppHost\main.py` is missing, download `/cdn/v2/9f4e7a2c1b8d.png` (up to three attempts).
3. Take the hidden archive out of the image and unpack it. See [`02-png-payload`](../02-png-payload/README.md).
4. Start `python.exe` with `main.py` and pass the stolen Minecraft data as arguments.
5. Send `logs/latest.log`, the Windows user name, the OS name and the Java version to `/shard/submitMinecraftLog`.

The developers do not hide the purpose in their own log messages. The original text reads `Spawning stealer...`.

## Techniques

### C2 domain in a smart contract ("EtherHiding")

The loader sends an `eth_call` to public Polygon nodes and decodes the returned text as a domain. The operator can change the domain in the contract without shipping a new JAR. If every node fails, it uses a domain stored in the code.

On 30 December 2026 the contract returned `thisisafalsepositive[.]st`, the same value as the built-in fallback.

### Obfuscation

Strings are built one character at a time with XOR, addition or subtraction:

```java
// Original style
sb.append((char)(29371 ^ 29390));   // 'u'
```

Random names and calculations without effect make the code harder to read.

### DNS bypass

The network client builds its own DNS packets and sends them over HTTPS directly to `1.1.1.1`. The Windows DNS settings, the `hosts` file and local DNS filters are not used.

### Camouflage

- The download uses the headers of a browser loading an image.
- The folder name `NtProfileIndex` looks like a Windows component.
- `javaw.exe` is used because it opens no console window.
