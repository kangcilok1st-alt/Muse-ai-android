# Isi Skill Video — File Asli

Folder ini berisi **isi lengkap dan asli** 7 skill video yang terpasang di agent Muse milik Kang Cilok, disalin apa adanya dari folder `custom-skills/` di mesin agent pada 14 Desember 2026. Ini bukan ringkasan dan bukan buatan ulang dari deskripsi — ini file skill-nya langsung, termasuk `SKILL.md` dan semua file pendukungnya (script, referensi, data, template).

## Skill yang dibagikan

| Skill | Kegunaan singkat | Isi folder |
|---|---|---|
| [`subtitle-pro/`](subtitle-pro/) | Subtitle karaoke kata-per-kata sinkron narasi | `SKILL.md` |
| [`thumbnail-maker/`](thumbnail-maker/) | Thumbnail/cover viral dengan teks judul terbaca | `SKILL.md` |
| [`video-editor/`](video-editor/) | Editing video sentuhan manusia: ritme potongan, grading, overlay, sound berlapis | `SKILL.md` |
| [`ai-video-prompts/`](ai-video-prompts/) | Struktur prompt klip video AI sinematik + koleksi contoh prompt | `SKILL.md`, `prompts/` (±540 contoh), `data/` |
| [`openshorts/`](openshorts/) | Membuat Shorts vertikal 9:16 dari video panjang | `SKILL.md` + file pendukung |
| [`youtube-clipper/`](youtube-clipper/) | Memotong klip dari video YouTube + subtitle | `SKILL.md`, `scripts/`, `references/`, `templates/` |
| [`viral-animation-prompting/`](viral-animation-prompting/) | Prompt animasi viral: hook dan retensi | `SKILL.md` |

Total 580 file, semuanya teks (tidak ada file biner yang dilewati).

## Cara install

1. Salin folder skill yang diinginkan (misalnya `subtitle-pro/`) ke folder custom skills agent kamu, contohnya `~/workspace/custom-skills/subtitle-pro/`.
2. Pastikan `SKILL.md` ada di dalam folder itu — itulah panduan yang dibaca agent.
3. Setelah tersalin, skill bisa dipakai dengan memerintah hasilnya secara biasa, atau menyebut nama skill-nya bila ingin skill tertentu.

Tidak perlu build atau compile apa pun; skill adalah panduan kerja untuk agent, bukan aplikasi.

## Catatan

- Isi ini snapshot per 14 Desember 2026; versi di mesin agent bisa berubah bila skill diperbarui.
- Sebagian skill menyebut alat/API pihak ketiga; periksa dulu kebutuhan dan biayanya sebelum menjalankan script pendukungnya.
- Daftar lengkap 1.695 skill agent ini (nama, deskripsi, link repo sumber bila diketahui) ada di folder [`../`](../) — `daftar-skill-agent.md` / `daftar-skill-agent.csv`.
