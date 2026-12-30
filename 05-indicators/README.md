# Indicators of compromise

A machine-readable list is in [`iocs.csv`](iocs.csv). Detection rules are in [`silentnet.yar`](silentnet.yar).

Domains are defanged with `[.]`. Replace it with `.` before using them in a blocklist.

## Strong signs of an infection

- The folder `%LOCALAPPDATA%\Microsoft\Windows\NtProfileIndex` exists
- The folder `%LOCALAPPDATA%\Microsoft\Windows\IManagementEngine` exists
- The file `%TEMP%\svchost_d.log` exists
- `python.exe` or `pythonw.exe` runs from one of these folders
- A program listens on `127.0.0.1:62143`

Quick check in PowerShell. It only reads and changes nothing:

```powershell
"$env:LOCALAPPDATA\Microsoft\Windows\NtProfileIndex",
"$env:LOCALAPPDATA\Microsoft\Windows\IManagementEngine",
"$env:TEMP\svchost_d.log" | ForEach-Object { "$_ : $(Test-Path -LiteralPath $_)" }
Get-NetTCPConnection -LocalPort 62143 -State Listen -ErrorAction SilentlyContinue
```

If everything is `False` and no connection is listed, these traces are missing. That does not prove the PC is clean.

## Not malicious on their own

The malware also uses legitimate services: public Polygon nodes, Cloudflare (`1.1.1.1`), `python.org`, `bootstrap.pypa.io` and the Discord API. Do not treat contact with them as proof of an infection.

## YARA rules

| Rule | Detects | Limits |
|---|---|---|
| `SilentNET_PNG_Container` | PNG files with a large `hIds` chunk | Only if the chunk name stays the same |
| `SilentNET_Stealer_PYD` | `app.pyd` through its decryption code | Other builds may use other values |
| `SilentNET_JAR_Loader` | This JAR build through its class names | Only builds with the same random names |
| `SilentNET_Memory_Strings` | Decrypted strings in memory or in dumps | Also matches texts about the malware |
