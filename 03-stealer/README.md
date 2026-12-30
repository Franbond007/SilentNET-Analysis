# Stage 2: The stealer (`app.pyd`)

`app.pyd` is a Python program compiled to machine code with Nuitka. It consists of 30 modules.

## How it was read

1. All strings and constants are stored in an encrypted resource of 417,001 bytes.
2. The decryption routine was found in the machine code. It is a custom byte cipher with a substitution table.
3. The routine was rebuilt. The CRC32 checksum stored in the file matches the decrypted data.
4. The constants were mapped back to the machine code. This recovered **182 named functions** and linked **4,352 of 4,409** module constants to the code that uses them.

The original Python source is not in the file. The [`functions`](functions) folder lists which names, texts and values each function uses.

## Order of execution

1. Read settings: customer ID, Minecraft data, C2 domain
2. Start the stage 3 installer in a separate thread
3. System information
4. Screenshot
5. Discord tokens
6. Chromium browsers
7. Firefox
8. History and bookmarks as text files
9. Minecraft launchers
10. Desktop wallets
11. Wallet browser extensions
12. Other logins
13. Files with interesting names
14. Upload data and files, with one retry if it fails
15. Upload logs and wait for the stage 3 installer

## What it steals

### Browsers

| Browser type | Data |
|---|---|
| Chromium (Chrome, Edge, Brave, Opera, Opera GX, Vivaldi, Yandex and more) | Passwords, cookies, credit cards with CVC, Google tokens, autofill, history, bookmarks |
| Firefox | Passwords, cookies, autofill, history, bookmarks |

Firefox passwords are only tried with an **empty primary password**. A primary password protects them from this code, but it does not protect cookies.

Functions: [`app.handlers.browser`](functions/app.handlers.browser.txt), [`app.handlers.firefox`](functions/app.handlers.firefox.txt)

### Discord

It searches the Discord clients and several browsers for tokens, tests each token against the Discord API and stores the account name, e-mail, phone number and Nitro status.

Functions: [`app.handlers.discord`](functions/app.handlers.discord.txt)

### Crypto wallets

- **Desktop:** Exodus, Atomic, Electrum, Electrum-LTC, Zcash, Armory, Bytecoin, Jaxx, Ethereum, Guarda, Coinomi, Cake Wallet, Monero
- **Extensions:** 56 entries, including MetaMask, Phantom, Coinbase, Binance, Trust Wallet and Ronin, plus an authenticator extension

Functions: [`app.handlers.wallets`](functions/app.handlers.wallets.txt), [`app.handlers.browser_extensions`](functions/app.handlers.browser_extensions.txt)

### Minecraft

Accounts from Lunar Client, Essential, Prism Launcher, Feather and Modrinth, plus the server list.

Functions: [`app.handlers.minecraft`](functions/app.handlers.minecraft.txt)

### Other logins

Telegram, Steam, Roblox, Riot Games, OBS stream keys, Mullvad VPN, Thunderbird, Git, SSH, FileZilla, WinSCP and Claude Code.

Functions: [`app.handlers.credentials`](functions/app.handlers.credentials.txt)

### Private files

It searches Desktop, Documents, Downloads and OneDrive for file names containing words such as `password`, `seed`, `wallet`, `2fa` or `bank`. The limits are 20 MB per file, and 150 files and 15 seconds per folder.

Functions: [`app.handlers.keywords`](functions/app.handlers.keywords.txt)

### System

Screenshot, user name, PC name, Windows version, CPU, GPU and RAM.

Functions: [`app.handlers.system_info`](functions/app.handlers.system_info.txt), [`app.handlers.screenshot`](functions/app.handlers.screenshot.txt)

## Techniques

| Technique | Description |
|---|---|
| Browser key theft | Starts the browser suspended, injects a DLL and receives the decrypted App-Bound Encryption key through a named pipe |
| Reading locked files | Tries a normal copy, then the browser's own open file handle, then closes the browser |
| DNS bypass | Resolves names through Cloudflare DNS over HTTPS |
| Encrypted upload | Compresses the data and encrypts it with AES-256-GCM |
| Fallback domain | Uses `sltnnt[.]ru` if the smart contract cannot be reached |

## Upload endpoints

| Path | Content |
|---|---|
| `/shard/submitData` | Collected data |
| `/shard/submitFile` | Files and ZIP archives |
| `/shard/submitLogs` | Log messages for the operator |

## Other findings

- **No autostart of its own:** no references to Run keys, scheduled tasks, services or the Startup folder were found. The registry is only read.
- **Other ways of spreading:** the code knows the start types Fabric, Forge, DoubleClick, Remote, EXE, DLL, Captcha, DiscordInjection and Powershell. This suggests that it is not only spread as a Minecraft mod.
- **Trace on disk:** it writes a log to `%TEMP%\svchost_d.log`.
