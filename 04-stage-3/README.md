# Stage 3: Unknown program

Stage 3 is **not** inside the JAR or the PNG. The stealer downloads it from the C2 server. It was not downloaded for this analysis, so its purpose is **not confirmed**.

Everything under "Confirmed" comes from the installer code in [`app.staging`](../03-stealer/functions/app.staging.txt).

## Confirmed

1. The installer checks `http://127.0.0.1:62143`. If a program answers there with JSON-like text, the installation is skipped with the message `Persistence already active`.
2. It downloads Python 3.12.7 from the official `python.org` site and installs `pip`.
3. It downloads three files from the C2 server:

   | File | Path |
   |---|---|
   | `requirements.txt` | `/cdn/b7e2f1d9c3a6` |
   | `main.py` (encrypted) | `/cdn/e/d6c9a4e1f7b3` |
   | `app.pyd` (encrypted) | `/cdn/e/a1f8d3b7c2e9` |

4. It decrypts `main.py` and `app.pyd` with a Fernet key stored in the stealer.
5. It places everything in `%LOCALAPPDATA%\Microsoft\Windows\IManagementEngine`. The name imitates the Intel Management Engine.
6. It starts `main.py` without a window and passes the customer ID.

## Assessment

Stage 3 is probably meant to **stay on the PC**. The status port and the word "Persistence" point to a program that keeps running.

It may be a **remote access tool**. This is a guess, based on two hints: stage 2 already steals everything once, and the stealer knows a start type called `Remote`.

## Open questions

- What does stage 3 do?
- How does it start again after a reboot?
- What does the service on port 62143 return?
