# XakaGramm

**XakaGramm is an unofficial Android client project based on the open-source Telegram for Android codebase.** It is not an official Telegram application and is not affiliated with Telegram.

The project is being customized with a separate interface and optional local features. Current development includes moving Settings out of the bottom tab bar and an initial on-device text-message archive that records messages received by the client and marks entries when Telegram reports their deletion.

## Important limitations

- The local archive can only keep messages that this installation actually received and saved. It cannot recover messages deleted before installation or before capture.
- The current archive implementation stores message text and a generic attachment marker, not the original media files. A dedicated archive screen and in-chat deleted-message presentation are still under development.
- Telegram's server-side privacy, read receipts, secret chats, and disappearing-message behavior are not bypassed by this project.
- Use your own Telegram API credentials and follow Telegram's API terms and the project's GPL license before distributing builds.

## Build

The upstream project requires Android Studio 2025.1.4, Android SDK 36, and Android NDK 27.2.12479018. See the upstream compilation guide and ensure your own API credentials and Firebase configuration are set before building.

For local build:

```bash
git clone --recursive https://github.com/lza387981-ai/XakaGramm.git
cd XakaGramm
./gradlew :TMessagesProj_App:assembleAfatRelease
```

The source is distributed under the GNU General Public License v2 or later, consistent with the upstream Telegram for Android codebase. See [LICENSE](LICENSE).
