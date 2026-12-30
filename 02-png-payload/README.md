# Stage 2 container: The PNG image

The file served as `/cdn/v2/9f4e7a2c1b8d.png` is a valid image that opens normally and shows an anime character. Almost all of its size is a hidden archive.

## How the archive is hidden

A PNG file consists of blocks called chunks. Image viewers skip chunks they do not know. The malware adds its own chunk named `hIds`.

| Chunk | Count | Bytes | Purpose |
|---|---:|---:|---|
| `IHDR` | 1 | 13 | Image size and format |
| `pHYs` | 1 | 9 | Pixel dimensions |
| `IDAT` | 102 | 416,318 | The visible image |
| **`hIds`** | **1** | **16,920,744** | **Hidden payload** |
| `IEND` | 1 | 0 | End of file |

The loader reads the `hIds` chunk, decompresses it with zlib and gets a ZIP archive of 17,058,311 bytes. The archive is not encrypted.

## Contents of the archive

The ZIP holds 789 files. Most of them are ordinary software that the stealer needs to run.

| Content | Purpose |
|---|---|
| `python.exe`, `python312.dll`, `python312.zip` and others | Portable Python 3.12, so the victim needs no Python |
| `Lib/site-packages/Crypto` | Encryption and decryption |
| `Lib/site-packages/PIL` | Screenshots |
| `Lib/site-packages/win32`, `win32com` | Access to Windows functions |
| `Lib/site-packages/requests`, `urllib3`, `certifi`, `idna` | Network |
| `Lib/site-packages/psutil`, `wmi.py` | System information |
| `Lib/site-packages/vdf` | Reads Steam configuration files |
| `AppHost/main.py` (353 bytes) | Starts the stealer |
| **`AppHost/app.pyd`** (2,032,640 bytes) | **The stealer** |

## main.py

`main.py` contains no malicious logic. It loads `app.pyd` from the same folder as a Python module and calls `app.run()`.

The stealer itself is described in [`03-stealer`](../03-stealer/README.md).
