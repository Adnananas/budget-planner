# Acceptance Test with End User (LO4-2.8)

**Release tested:** v1.2.0 (downloaded release files)
**Date and time:** ___
**End user:** ___ (student, tests on their phone)
**Observer:** ___

## Setup (laptop and phone in the same Wi-Fi)

1. Find the laptop IP: `ipconfig` -> IPv4 address (<IP>).
2. Backend: `$env:CORS_ALLOWED_ORIGIN="http://<IP>:5173"; java -jar backend-*.jar`
3. Frontend: unzip frontend-dist.zip, then `npx serve -l 5173 .` inside the folder.
4. Allow Java and Node in the Windows firewall (private network).
5. On the phone open http://<IP>:5173

## Tasks for the end user (observer does not help)

| # | Task | Done without help | Comment |
|---|---|---|---|
| 1 | Open the app, no login needed | | |
| 2 | Add income of 50 EUR | | |
| 3 | Add expense of 12.50 EUR, category Food | | |
| 4 | Read the balance (expected 37.50 EUR) | | |
| 5 | Delete one entry | | |
| 6 | Filter by the current month | | |

## Feedback

- Easy to use (1 to 5): ___
- What was confusing: ___
- What is missing: ___

**Result:** accepted / accepted with remarks / not accepted
Evidence: photo or screenshot of the phone with the app.
