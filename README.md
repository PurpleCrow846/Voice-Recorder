> **Fork Notice (December 24, 2026):** This is a modified fork of [FossifyOrg/Voice-Recorder](https://github.com/FossifyOrg/Voice-Recorder) by the Fossify project and its contributors, licensed under the GNU General Public License (GPL). Modifications by PurpleCrow846 (December 24, 2026): fixed the Android 11+ SAF save-folder confirmation loop for restricted folders (`Download`/`Android`), eliminated CPU busy-waiting while MP3 recordings are paused, joined the MP3 encoder thread and flushed trailing bytes on release, fixed stuck recording state when starting fails, finalized active recordings on device shutdown, enforced permission checks before auto-recording on launch and from the widget, and set the debug build launcher label to `Voice Recorder`.
> **Modifications (December 25, 2026, PurpleCrow846):** Added opt-in `RELEASE_APP_ID_SUFFIX` Gradle property support for publishing R8-optimized, non-debuggable release APKs, and kept the field names of Fossify Commons models serialized with Gson (`AlarmSound`, `PhoneNumber`, and contacts `Email`, `Address`, `Event`, `IM`).

# Fossify Voice Recorder

<img alt="Logo" src="graphics/icon.webp" width="120" />

<a href="https://play.google.com/store/apps/details?id=org.fossify.voicerecorder"><img alt='Get it on Google Play' src='https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png' height=80/></a> <a href="https://f-droid.org/packages/org.fossify.voicerecorder/"><img src="https://fdroid.gitlab.io/artwork/badge/get-it-on-en.svg" alt="Get it on F-Droid" height=80/></a> <a href="https://apt.izzysoft.de/fdroid/index/apk/org.fossify.voicerecorder"><img src="https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroid.png" alt="Get it on IzzyOnDroid" height=80/></a>

Introducing Fossify Voice Recorder – where capturing crystal-clear audio and preserving precious moments is effortless and enjoyable. Seamlessly blend
simplicity with functionality as you embark on a journey of seamless recording experiences tailored to your needs.

**🔊 HIGH-QUALITY AUDIO CAPTURE:**  
Remember every word, every note, and every emotion with pristine audio quality. Fossify Voice Recorder empowers you to capture high-fidelity recordings
effortlessly, ensuring that every detail is preserved with clarity and precision.

**🎙️ VERSATILE RECORDING OPTIONS:**  
From voice memos to musical inspirations, this intuitive app transforms your device into a versatile recording studio. Explore the freedom to document your
surroundings and unleash your creativity with ease.

**🚀 NO-FUSS FUNCTIONALITY:**  
Enjoy a clutter-free experience with Fossify Voice Recorder. Say goodbye to unnecessary features and hello to a streamlined interface designed for intuitive
navigation and seamless recording.

**📊 INTUITIVE VISUALIZATION:**  
Immerse yourself in the recording process with real-time sound volume visualization. Experience the thrill of monitoring your recordings with a sleek,
interactive display that enhances your recording experience.

**🔒 PRIVACY-FIRST APPROACH:**  
Rest easy knowing that your privacy is our priority. Fossify Voice Recorder operates offline, ensuring maximum privacy, security, and stability without the need
for internet access. Your recordings remain confidential and under your control at all times.

**🎨 CUSTOMIZABLE INTERFACE:**  
Personalize your recording experience with customizable colors and themes. Embrace the sleek elegance of material design and dark theme options, offering a
visually stunning experience tailored to your preferences.

**🤝 USER-FRIENDLY FEATURES:**  
Discover intuitive functionalities like customizable filename formats and practical widgets for quick recordings. With Fossify Voice Recorder, the power to
record is in your hands.

**🌐 AD-FREE & OPEN-SOURCE:**  
Say goodbye to intrusive ads and unnecessary permissions. Fossify Voice Recorder is ad-free, fully open-source, and grants you the freedom to use the app as you
please, without compromise.

Capture moments, preserve memories, and unleash your creativity with Fossify Voice Recorder. Download now and experience recording like never before.

➡️ Explore more Fossify apps: https://www.fossify.org<br>
➡️ Open-Source Code: https://www.github.com/FossifyOrg<br>
➡️ Join the community on Reddit: https://www.reddit.com/r/Fossify<br>
➡️ Connect on Telegram: https://t.me/Fossify

<div align="center">
<img alt="App image" src="fastlane/metadata/android/en-US/images/phoneScreenshots/1_en-US.png" width="30%">
<img alt="App image" src="fastlane/metadata/android/en-US/images/phoneScreenshots/2_en-US.png" width="30%">
<img alt="App image" src="fastlane/metadata/android/en-US/images/phoneScreenshots/3_en-US.png" width="30%">
</div>
