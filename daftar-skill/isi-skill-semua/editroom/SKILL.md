---
name: editroom
description: Editor video desktop macOS open-source (robbietilton/Editroom) dengan fitur Magic AI (Claude/ChatGPT/lokal) dan MCP untuk agen. TIDAK bisa jalan di mesin Linux ini maupun HP Android user — catat sebagai referensi saja.
---

# Editroom (robbietilton/Editroom)

## Apa ini
Aplikasi editing video native **macOS** (Swift/Xcode, 7.5 MB, 4K realtime): color grading + LUT, speed ramp, transisi, audio mixing + target loudness (-14 LUFS), export segala rasio (termasuk vertikal), transkripsi + pencarian isi klip, cut-to-beat, voice isolation. Fitur "Magic": perintah bahasa natural dieksekusi Claude (via aplikasi Claude), ChatGPT/Codex, atau model on-device Apple; agen AI bisa mengedit proyek terbuka lewat MCP tanpa API key. Lisensi: **MIT** (© 2026 Wonder Assembly LLC); FFmpeg bawaan LGPL-2.1+, Sparkle MIT.

## Kapan dipakai di pipeline user — jujur: TIDAK BISA dipakai sekarang
- Syarat: **macOS 14+ di Mac Apple silicon** (Magic lokal butuh macOS 26 + Apple Intelligence; build dari source butuh Xcode 26+). Mesin ini Linux ~6GB RAM/1.5 CPU tanpa GPU, user phone-only Android tanpa PC/Mac. Tidak ada versi Linux/Windows/Android/web.
- Jadi Editroom tidak bisa menyentuh Shorts sejarah 120 detik, dokumenter >10 menit, repost TikTok, maupun affiliate faceless dalam setup saat ini. Subtitle karaoke, satu file full durasi, thumbnail+deskripsi viral/FYP tetap urusan pipeline ffmpeg/Remotion/coded-3D yang ada.
- Nilai simpan: referensi desain editor + pola MCP-untuk-agen (agen mengedit timeline langsung) kalau suatu saat user punya Mac, atau untuk inspirasi fitur (loudness target, cut-to-beat) di pipeline sendiri.

## Install persis (README) — hanya di Mac
Unduh DMG dari https://github.com/robbietilton/Editroom/releases/latest → drag ke Applications. Build: buka `Editroom.xcodeproj` di Xcode 26+, run scheme **Editroom**. Tidak ada jalur install di Linux; jangan coba compile di mesin ini.

## Contoh pemakaian (di Mac)
Buka proyek → ketik perintah Magic, mis. "Make an intro montage from the best moments. Cut to the beat", sebut klip dengan `@nama-klip` / `@playhead`, pilih eksekutor Claude/ChatGPT/Local → review di timeline (bisa undo) → export vertikal 9:16 dengan loudness -14 LUFS. Agen eksternal: Settings › Magic untuk koneksi MCP.

## Biaya / GPU / RAM
Aplikasi gratis open-source. Magic Claude/ChatGPT memakai plan berbayar masing-masing (**user FREE ONLY — jangan**); Magic Local gratis tapi butuh Mac Apple silicon + macOS 26. Tanpa Mac, tool ini nol guna praktis untuk user saat ini.
