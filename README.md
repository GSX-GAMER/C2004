# C2004 — YTM Legacy (Android)

> **Original Project & Code Credit:** The core YTM Legacy Android codebase was created by **[Basket5125](https://github.com/Basket5125)** in the upstream repository **[Basket5125/ytmlegacy-android](https://github.com/Basket5125/ytmlegacy-android)**. Full credit for the original architecture, Holo UI, InnerTube client, local streaming proxy, MP4 repacker, and legacy TLS implementation goes to **Basket5125**. This repository builds on top of their work for experimentation and added features.

A lightweight YouTube Music client for **Android 2.3 and newer** (built for legacy devices like the Sony Xperia M Dual C2004 as well as modern Android), styled after the Holo look of the Android 4 era. It needs no account and has no ads or tracking. Metadata comes directly from YouTube Music's InnerTube API (`WEB_REMIX`), and audio streams straight from YouTube's servers (`googlevideo`) with no middleman server.

## What's New
- **YouTube Music-style Videos section in Search:**
  - Music videos are enabled in search results by default (still toggleable in **Settings → Content**).
  - Unfiltered (**All**) searches group video results into a dedicated **Videos** section with a **More** shortcut (falling back to YouTube's video search when the unfiltered response omits videos).
  - The **Videos** filter chip (`All | Songs | Videos | Albums | Artists | Playlists`) is visible directly in Search with full infinite-scroll pagination.
- **Audio-only playback for videos:**
  - Tapping any video result plays its audio-only stream (`itag 140`/`139`/`251` adaptive audio, or audio-only `MediaPlayer` playback with no video surface) right inside the standard Now Playing audio UI.
- **Prebuilt test APK:** [`test 1.apk`](./test%201.apk) is included in the repository for quick testing on Android 5.0+ (for Android 2.3–4.4 builds with Conscrypt TLS and rasterized vector PNGs, use the Gradle build or GitHub Actions artifact).

## Features
- Tabs: **Home / Explore / Library / Settings**, with sideways swipe paging.
- **Search** with suggestions, search history, filters (**All / Songs / Videos / Albums / Artists / Playlists**), and a dedicated **Videos** section.
- Pages for albums, playlists (paged), artists, charts, moods, and genres.
- **Now Playing** screen with cover art, seek bar, shuffle, repeat (all/one), queue reordering (drag handle), lyrics, sleep timer ("End on a whole song"), like, download, and landscape layout.
- **Endless radio** that tracks queued tracks and automatically re-seeds when YouTube's continuation starts repeating.
- **Background playback** with system notifications, lock-screen controls (`RemoteControlClient` on Android 4.0–4.4, `MediaSession` / `MediaStyle` on Android 5+), headset/Bluetooth controls, and a resizable 4×1 **home-screen widget**.
- **Audio quality & offline support:** Low (AAC 48 kbps), Normal (AAC 128 kbps), High (Opus 160 kbps on Android 8+), separate mobile/download quality, LRU disk cache, offline downloads, and **CSV playlist import/export** (Spotify/Exportify, Google Takeout, or link/ID lists).
- **Audio effects:** crossfade (1–12 s), equalizer, bass boost, virtualizer, loudness normalization, and >100% volume boost (Android 4.4+).
- **Stand mode** (burn-in-safe dock fullscreen display) and on-device **listening statistics**.
- **Themes & languages:** Dark, Light, OLED (true black), and Follow System (Android 10+); English, German, Spanish, French, Italian, Polish, Portuguese, and Ukrainian.

## How Audio Plays
1. The app queries the InnerTube `player` endpoint (`VISIONOS` client with `visitorData`, falling back to `ANDROID` `itag 18`) for direct `googlevideo` audio URLs.
2. Audio is fetched in HTTP `Range` chunks into the local cache (`AudioCache`) to avoid plain-`GET` throttling, and served to Android's `MediaPlayer` over a loopback HTTP server on `127.0.0.1` (`StreamProxy`).
3. On Android 4.4+, `MediaPlayer` plays DASH fMP4 directly; on Android 2.3–4.3 (or devices where fMP4 fails), `Mp4Classic` repacks the container into a classic MP4 without re-encoding audio samples.

## TLS on Old Android
- Android 4.0–4.4: TLS 1.2 via Conscrypt (BoringSSL).
- Android 2.3: system TLS (Conscrypt aborts natively on 2.3).
- Android < 7.1: current root CAs bundled in `app/src/main/res/raw/extra_roots.pem` alongside the system store (certificate verification is never disabled).

## Building
```bash
JAVA_HOME=<JDK 17> ./gradlew testDebugUnitTest assembleRelease
```
- Release APK output: `app/build/outputs/apk/release/app-release.apk` (signed with the local debug key unless `YTM_KEYSTORE` / `YTM_KEYSTORE_PASSWORD` is configured).
- GitHub Actions automatically runs unit tests and builds both debug and release APKs on every push to `main`.

If YouTube updates its web client version, you can override it under **Settings → Advanced → WEB_REMIX client version**.

## Credits & Attribution
- **Original Creator & Code Provider:** **[Basket5125](https://github.com/Basket5125)** — original repository: [https://github.com/Basket5125/ytmlegacy-android](https://github.com/Basket5125/ytmlegacy-android)
- All credit for the original YTM Legacy Android client goes to **Basket5125**. This fork/repository extends their codebase with additional features (starting with the default YouTube Music-style Videos search section and audio-only video playback).
