# ♥ Muse Clone Kaguya

> *♡ Perang cinta dimulai dari strategi — gengsi boleh, kalah jangan.*

Aplikasi Android **multi-akun** untuk membuka [muse.ai](https://muse.ai) dalam **100 slot WebView yang benar-benar terisolasi** — setiap slot punya proses dan penyimpanan cookie sendiri, jadi 100 akun bisa login bersamaan di satu HP tanpa saling menimpa sesi. Tampilannya bertema Kaguya Shinomiya: navy elegan ala akademi elit, aksen merah pita, dan detail emas.

Versi saat ini: **1.3.0** · package `id.arul.museclone100` · minSdk 21 (Android 5.0+) · targetSdk 28

## ⬇️ Unduh langsung (tanpa build)

Nggak perlu build sendiri — APK-nya sudah jadi, tinggal unduh dan pasang:

**[⬇️ Unduh Muse Clone Kaguya v1.3.0 (.apk)](https://github.com/kangcilok1st-alt/Muse-ai-android/releases/download/muse-clone-kaguya-v1.3.0/Muse.Clone.Kaguya-v1.3.0.apk)**

Halaman rilisnya: https://github.com/kangcilok1st-alt/Muse-ai-android/releases/tag/muse-clone-kaguya-v1.3.0

## 📸 Preview

| Daftar 100 slot | Panel chip & Mode PC | Ikon & tema Kaguya |
|---|---|---|
| ![Preview daftar slot Muse Clone Kaguya](preview/preview-daftar-slot.svg) | ![Preview panel chip dan Mode PC](preview/preview-panel-mode-pc.svg) | ![Preview ikon dan tema Kaguya](preview/preview-ikon-tema.svg) |
| 100 slot terisolasi, pencarian, filter, status sesi asli, label HP/PC per slot. | Chip melayang membuka panel pindah cepat, ganti Mode HP/PC, reload, reset sesi. | Background Kaguya Shinomiya + ikon launcher wajah Kaguya melet. |

> Gambar preview adalah mockup tampilan v1.3.0 dengan nama slot contoh generik.

## ✨ Fitur

- **100 slot terisolasi** — tiap slot berjalan di proses sendiri (`:s1`–`:s100`) dengan `WebView.setDataDirectorySuffix`, jadi cookie/storage tiap akun terpisah total.
- **Status sesi asli** — kartu slot menandai **● Sesi tersimpan** (hijau) hanya bila cookie muse.ai benar-benar ada, atau **○ Belum login** bila kosong.
- **Pencarian & filter** — cari nomor (1–100), nama akun, atau catatan; filter chip **Semua / Sesi / Kosong / Pin** dengan hitungan langsung.
- **Edit per slot** — nama akun, catatan opsional (mis. email/label), **pin ke posisi teratas (★)**, dan switch **Mode PC (Desktop Browser)**.
- **Mode HP / PC per slot** — mode PC memakai User-Agent desktop Chrome **dan** memaksa layout viewport 1280px (muse.ai memilih layout dari lebar layar, jadi UA saja tidak cukup), hasilnya tampilan desktop ter-zoom-out. Mode tersimpan per slot.
- **Chip melayang di WebView** — `🎀 #014 • HP ▾` di kanan atas membuka panel: **◀ Sebelumnya / Berikutnya ▶**, **Mode: HP (Ganti PC)**, **Reload**, **Beranda**, **Reset Sesi Ini**, **Daftar 100 Akun**, kolom **pindah cepat** (ketik nomor atau nama), dan daftar slot terfilter.
- **Reset per slot** — hapus seluruh cookie & storage WebView satu slot saja; slot lain tidak terpengaruh.
- **Tema Kaguya** — background halaman depan gambar Kaguya (digelapkan navy agar teks terbaca), kartu navy-emas semi-transparan, ikon launcher wajah Kaguya melet 😛.

## 📱 Cara install

1. Unduh file `.apk` dari link **Unduh langsung** di atas.
2. Buka file `.apk` itu di HP Android, lalu izinkan pemasangan dari sumber ini bila diminta.
3. Buka aplikasi, ketuk **Buka** pada slot mana pun, lalu login akun Muse kamu di slot itu. Ulangi di slot lain untuk akun berikutnya.

> Catatan: login Google di dalam WebView kadang ditolak Google (`disallowed_useragent`). Bila itu terjadi, login memakai email + kode verifikasi Muse.

## 🛠 Cara build (opsional, hanya untuk yang mau modifikasi)

Bagian ini **tidak wajib** — untuk memakai aplikasinya cukup unduh APK jadi di atas. Build sendiri hanya perlu kalau kamu mau mengubah source-nya.

Build manual tanpa Gradle, memakai `aapt`/`d8`/`zipalign`/`apksigner` langsung.

Kebutuhan:

- JDK 17 (`JAVA_HOME`, default `~/jdk17`)
- Android SDK dengan **build-tools 28.0.3** dan **platform android-28** (`ANDROID_HOME`, default `~/android-sdk`)
- Python 3 + **Pillow** (untuk `gen.py`: membuat manifest 100 activity-alias, ikon, dan background)

```bash
cd muse-clone-kaguya
bash build-rebuild.sh
```

Tanpa keystore, script berhenti setelah menghasilkan `out/app-aligned.apk` (unsigned). Untuk menandatangani dengan keystore **milikmu sendiri**:

```bash
KEYSTORE_PATH=/path/ke/keystore.kamu \
KEYSTORE_PASSWORD='password-keystore' \
KEY_ALIAS='alias-kunci' \
KEY_PASSWORD='password-kunci' \
bash build-rebuild.sh
```

Hasil akhir: `Muse Clone Kaguya-v1.3.0.apk` di folder ini.

## 📂 Struktur folder

```
muse-clone-kaguya/
├── README.md
├── build-rebuild.sh          # build manual (aapt + d8 + zipalign + apksigner)
├── gen.py                    # generate AndroidManifest (100 slot), ikon, background
├── assets-src/               # gambar tema hasil generate AI (base64 text)
│   ├── kaguya-background.webp.b64
│   └── kaguya-icon-melet.webp.b64
└── app/src/main/
    ├── AndroidManifest.xml   # hasil gen.py (100 activity-alias, proses :s1–:s100)
    └── java/id/arul/museclone100/
        ├── MainActivity.java # daftar 100 slot, pencarian, filter, edit/reset
        ├── SlotActivity.java # WebView per slot, chip + panel, mode HP/PC
        ├── SlotStore.java    # penyimpanan nama/catatan/pin/mode per slot
        └── CloneApp.java     # Application (data directory suffix per proses)
```

Gambar tema disimpan sebagai teks base64 (`.webp.b64`) dan di-decode `gen.py` saat build menjadi ikon launcher semua densitas + `res/drawable-nodpi/kaguya_bg.jpg`.

## ⚠️ Catatan jujur

- Ini aplikasi **tidak resmi** buatan penggemar untuk pemakaian pribadi. Bukan produk Meta, dan tidak berafiliasi dengan Meta maupun pemilik hak cipta *Kaguya-sama: Love Is War*.
- Gambar tema Kaguya adalah **hasil generate AI**, dipakai sebagai hiasan antarmuka.
- Repo ini **tidak** berisi keystore, password, token, cookie, atau data sesi apa pun. Tandatangani build kamu dengan keystore kamu sendiri, dan jangan pernah commit keystore/password ke repo publik.
- Setiap slot yang login adalah akun kamu sendiri — pakai sesuai ketentuan layanan Muse.

---

Dibuat dengan ♥ oleh **Kaguya** (kangcilok1st-alt).
