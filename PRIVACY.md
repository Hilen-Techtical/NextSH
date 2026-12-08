# NextSH Privacy Policy

Last updated: 8 December 2026

This privacy policy applies to **NextSH for Android** (package
`fr.techtical.nextsh`) and **NextSH Desktop** (Windows and Linux), version
1.1.0 and later. NextSH is an SSH client published by Techtical (Thibaud
Maneval, France, [techtical.fr](https://www.techtical.fr)). Its source code is
public at [github.com/Hilen-Techtical/NextSH](https://github.com/Hilen-Techtical/NextSH),
so every statement below can be checked against the code.

## In short

- NextSH has no user account, no advertising and no analytics of its own.
- Techtical operates no server that receives your data. We never see your
  hosts, credentials, keys, commands or files.
- Your data stays on your device. It leaves it only to reach the servers you
  connect to and, if you turn on LAN sync, your own computer.
- Two third-party components contact their provider: the QR code scanner of
  the Android app (Google ML Kit) and the one-time download of the browser
  engine of the Desktop app. Both are described below.

## Data stored on your device

NextSH stores what you enter in order to work:

| Data | Examples |
|---|---|
| Hosts | Label, address, port, user name, group, connection options |
| Credentials | Passwords, SSH private keys, key passphrases, certificates |
| SSH public keys | Public key, key type, FIDO2 key handle |
| Tunnels | Local and remote host and port, browser start path |
| Snippets and terminal themes | Commands and colours you saved |
| Known hosts | Host key fingerprints of the servers you accepted |
| LAN sync | Name and certificate fingerprint of your enrolled device, its last known address on your network, a random device identifier, the shared secret |
| Recovery phrase (Desktop) | A 12-word phrase that can unlock the vault. It is shown to you once; a copy you write down, copy or save to a file is yours to protect |
| Settings | Font size, timeouts, auto-lock delay, language |

How it is protected:

- **Credentials** are kept in an encrypted vault. On Android the vault key is
  held in the Android Keystore (hardware-backed where the device supports it)
  and the app is unlocked with your screen lock or biometrics. On Desktop the
  vault is encrypted with AES-256-GCM, with keys protected by your PIN and,
  where available, by the credential store of the operating system.
- **Other data** (host labels, addresses, user names, tunnels, snippets, known
  hosts, settings) is stored in the private storage of the app. NextSH does
  not encrypt it separately; it relies on the protection of your device and
  of your user account.
- **Biometrics** are handled by the operating system. NextSH never receives
  your fingerprint or face data, only the result of the check.
- **Screen capture** of the Android app is blocked.
- **Logs**: NextSH writes no log file by default. Diagnostic messages go to
  the system log (Android) or to the console (Desktop). In Android release
  builds they are filtered to remove host names, addresses, paths and secrets.

## Network connections

### Servers you connect to

SSH sessions, SFTP transfers and tunnels connect directly from your device to
the hosts you configured. NextSH sends them what the SSH protocol requires:
your user name, the authentication you chose, your commands and the files you
transfer. What these servers record is under their administrator's control,
not ours.

### LAN sync between your phone and your computer (optional)

LAN sync does nothing until you enrol a device by scanning, with the phone,
the QR code shown by the Desktop app.

- **Enrolment** is a short exchange over plain HTTP on your local network. It
  is protected by an ephemeral key exchange (X25519), so the shared secret
  itself is never sent. It carries a device name (the host name of the
  computer; the phone sends "Android"), a random device identifier, the
  platform, a certificate fingerprint and public keys.
- **What is synchronised**: hosts, tunnels, SSH public keys, snippets,
  terminal themes and, encrypted a second time with a separate key, the
  passwords, private keys, passphrases and certificates of the vault. Keys
  bound to hardware (biometric keys of the Android Keystore, FIDO2 security
  keys) never leave the device that holds them.
- **How**: directly, device to device, over an encrypted and authenticated
  channel (pinned TLS certificate, per-request signature, AES-256-GCM
  payload). There is no relay and no cloud server.
- **When**: once enabled, the phone synchronises automatically in the
  background at the interval you chose, only over Wi-Fi, Ethernet or a VPN.
  Mobile data without a VPN is refused. While sync is on, the Desktop app
  listens on your local network (port 47731, and 47732 or above during
  enrolment).
- **Finding your computer again** after its address changed: the phone sends
  a signed probe on the local network and may look up the name of your
  computer through the DNS resolver your device is configured to use (that of
  your network, of your VPN, or the Private DNS provider you chose).

### In-app tunnel browser

The browser opens the local end of an SSH tunnel on your own device. A link to
any other address is opened only after you confirm, in the browser of your
system. The pages of your tunnelled service may themselves load resources from
other sites, as in any browser.

- Android: cookies, site storage and cached files of these pages are kept in
  the storage of the app. "Wipe the vault" erases the cookies and the site
  storage; cached files are removed when you clear the data of the app or
  uninstall it.
- Desktop: cookies, history and cache are kept in memory only and are gone
  when the browser closes.

The browser relies on the Android System WebView and, on Desktop, on the
Chromium Embedded Framework. These third-party engines may have network
behaviour of their own that NextSH does not control.

### Third-party components that contact their provider

**Google ML Kit, Android only.** The QR code scanner used to enrol a device is
the barcode scanning library of Google ML Kit. Camera images are analysed on
the device, are never stored and are never sent anywhere by NextSH; only the
text of the QR code is used. According to
[Google's ML Kit data disclosure](https://developers.google.com/ml-kit/android-data-disclosure),
the library itself sends diagnostics and usage data to Google: device
information (manufacturer, model, OS version), application information
(package name and version), device or other identifiers, performance metrics,
API configuration, feature input and output size, feature version, event type
and error codes. Google states that this data is encrypted in transit and is
not transferred to third parties. NextSH cannot turn this collection off. It
is governed by the [Google Privacy Policy](https://policies.google.com/privacy).

**Browser engine download, Desktop only.** The first time you open the tunnel
browser, the Desktop app downloads the Chromium engine (a few hundred MB). It
asks the GitHub API for the JetBrains Runtime releases and downloads the
package from the address listed there, on GitHub or JetBrains servers. As with
any download, these providers receive your IP address and technical request
data. See the
[GitHub Privacy Statement](https://docs.github.com/site-policy/privacy-policies/github-general-privacy-statement)
and the [JetBrains Privacy Notice](https://www.jetbrains.com/legal/docs/privacy/privacy/).

### What NextSH does not do

Apart from the connections above, NextSH itself makes no other connection. In
particular it has no update check, no crash reporting, no usage statistics, no
advertising and no connection to a Techtical server.

The store or site you install NextSH from (Google Play, GitHub) applies its
own privacy policy to the download.

## Android permissions

| Permission | Why |
|---|---|
| Internet, network state | SSH, SFTP, tunnels, LAN sync; detecting Wi-Fi, Ethernet, VPN or mobile data |
| Camera | Scanning the enrolment QR code of LAN sync, and nothing else. No photo or video is recorded |
| Biometrics, fingerprint | Unlocking the app and using SSH keys protected by biometrics |
| NFC | Talking to a FIDO2 security key when you authenticate with one. USB security keys are detected when you plug them in |
| Notifications | Showing running sessions, tunnels and transfers, with their stop actions |
| Foreground services | Keeping sessions, tunnels and transfers alive while the app is in the background |
| Wake lock, run at startup | Added by the Android background work library (WorkManager), which runs the periodic LAN sync and reschedules it after a restart |
| Storage (Android 12 and earlier) | Importing a file you selected |

NextSH reads and writes only the files you choose with the file picker of the
system.

**Launcher shortcuts.** NextSH publishes up to four of your favourite hosts
and tunnels as app shortcuts. The system and your launcher receive only their
label (for example "Connect to" followed by the label you chose) and an
internal identifier, never the address, the user name or a credential. A
shortcut you pinned to the home screen stays there until you remove it.

## Clipboard

- NextSH writes to the clipboard what you copy: a terminal selection, a public
  key and, on Desktop, a file path or the recovery phrase. A remote host can
  also place text in your clipboard through the standard OSC 52 terminal
  sequence. NextSH never lets a remote host read your clipboard.
- Text copied from the terminal is cleared from the clipboard after a delay
  you can set (60 seconds by default, 0 turns it off). On Desktop the same
  delay applies to anything copied while a NextSH window is in front. On
  Android a copied public key is not cleared automatically.
- On Android, NextSH reads the clipboard only when you paste. On Desktop it
  also checks the clipboard about twice a second while it runs, to notice
  these copies and clear them in time. The text is compared in memory only; it
  is never stored or sent.

## Backups and exports

- **Backup file (`.nextsh`)**: created only at your request, saved where you
  choose, encrypted with a passphrase you set (AES-256-GCM, key derived with
  PBKDF2). It contains your hosts, tunnels, SSH keys with their private keys
  and passphrases, passwords, certificates, snippets, terminal themes, known
  hosts and some display settings. Where you keep this file is your choice.
- **Android system backup**: NextSH opts out of Android cloud backup. The
  vault and the database are also excluded from device-to-device transfer.

## Sharing

We do not sell, rent or share your data, because we do not receive it. The
only third parties involved are those listed above, plus the servers and
devices you decide to connect to.

## Retention and deletion

Your data stays on your device until you delete it. Techtical keeps no copy,
so we cannot restore it and have nothing to delete on our side.

- You can delete any host, key, credential, tunnel, snippet or known host
  individually in the app.
- **Android**: Settings, "Wipe the vault" closes every session, then erases
  the vault, the database, biometric keys, known hosts, the LAN sync
  enrolment and the cookies and site storage of the tunnel browser. Display
  settings are kept. Uninstalling NextSH or clearing its data in the Android
  settings removes everything.
- **Desktop**: Settings, "Wipe the vault" erases the vault (recovery phrase
  included), the database, known hosts and the LAN sync enrolment. "Delete all
  local data" also removes the master key from the credential store of the
  system and the NextSH data folders, then closes the app. Settings such as
  font size, timeouts, language and window position stay in the preference
  store of the operating system.
- Backup files you exported, a recovery phrase you saved and data on the
  servers you connected to are outside NextSH: deleting them is up to you.

## Your rights

Under the EU General Data Protection Regulation and similar laws you have
rights of access, rectification and erasure of your personal data. Since
Techtical holds no personal data about the users of NextSH, you exercise them
directly on your device with the functions described above. For the data
collected by Google ML Kit, refer to Google. If you write to us, we use what
you send only to answer you.

## Children

NextSH is a tool for system administrators and developers. It is not directed
at children and collects no data about them.

## Scope and changes

This policy covers the open-source apps in their standalone and LAN sync
modes. A future server-based team mode would come with its own terms.

When this policy changes, this file is updated along with the date at the top.
Its history is public in the repository.

## Contact

For any question about this policy or about privacy in NextSH:

- open an issue at
  [github.com/Hilen-Techtical/NextSH/issues](https://github.com/Hilen-Techtical/NextSH/issues)
  (issues are public: never include credentials, keys or real host details);
- or contact Techtical through [techtical.fr](https://www.techtical.fr).

To report a security vulnerability, follow [SECURITY.md](SECURITY.md) instead.
