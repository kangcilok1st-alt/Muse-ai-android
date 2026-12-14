---
name: funclip
description: Clipping video berbasis ASR/LLM (modelscope/FunClip) — transkrip video lalu potong segmen berdasarkan teks/speaker, atau minta LLM memilih momen menarik. Pakai untuk mengambil momen viral dari dokumenter panjang jadi Shorts teaser, bukan untuk produksi utama.
---

# FunClip (modelscope/FunClip)

## Apa ini
Tool clipping open-source lokal dari Alibaba/FunASR. ASR Paraformer (default Mandarin, ada model Inggris `-l en`, SenseVoice multilingual, Fun-ASR-Nano) menghasilkan transkrip + timestamp; user memilih frasa/speaker ID lalu FunClip memotong segmennya + mengeluarkan SRT. Mode LLM: transkrip dikirim ke LLM (OpenAI-compatible: OpenRouter/OrcaRouter/dll) yang mengembalikan segmen `[start-end]` untuk di-clip. UI Gradio lokal (127.0.0.1:7860) atau CLI dua tahap. Lisensi: **MIT** (kode); weights model terpisah, Paraformer/SeACo/CAM++ di ModelScope berlisensi Apache-2.0 — cek halaman model sebelum redistribusi.

## Kapan dipakai di pipeline user
- **Paling relevan:** ambil momen paling kuat dari dokumenter 16:9 >10 menit → bahan Shorts teaser / repost TikTok. Pilih frasa hook dari transkrip, clip, lalu olah ulang: crop 9:16, subtitle karaoke kata-per-kata wajib, thumbnail+deskripsi viral/FYP wajib. Hasil clip mentah FunClip BELUM memenuhi aturan itu.
- Shorts sejarah utama 120 detik 9:16 (6x/hari) tetap diproduksi dari nol; FunClip hanya sumber teaser, bukan pengganti. Aturan satu file full durasi untuk video utama tidak dilanggar karena clip adalah produk turunan terpisah.
- Video affiliate faceless 15–45 detik: jarang relevan (tidak ada footage panjang untuk di-clip).
- **Peringatan bahasa:** ASR default Mandarin; model Inggris ada, tapi dukungan Bahasa Indonesia tidak dijanjikan README (SenseVoice multilingual mungkin bisa, belum terverifikasi). Untuk narasi Indonesia, faster-whisper yang sudah dipakai pipeline lebih aman; FunClip unggul di pemilihan segmen berbasis teks/speaker.

## Install persis (README)
Python 3.12, venv terpisah (mesin ini PEP 668 externally-managed — jangan pip global). Install pasangan torch/torchaudio yang cocok platform SEBELUM requirements:
```bash
git clone https://github.com/modelscope/FunClip.git ~/workspace/skill-installs/funclip
cd ~/workspace/skill-installs/funclip
python3.12 -m venv .venv && . .venv/bin/activate
python -m pip install -r requirements.txt   # funasr>=1.4.9, transformers 4.x, gradio 4, moviepy==1.0.3, torch, modelscope
python funclip/launch.py --help
```
Weights Paraformer dll diunduh saat run pertama (butuh izin + jaringan) — jangan unduh tanpa kebutuhan nyata.

## Contoh perintah dasar
```bash
python funclip/launch.py --no-examples        # UI Gradio lokal, Mandarin
python funclip/launch.py -l en --no-examples  # model Inggris
# CLI: tahap 1 transkrip, tahap 2 clip frasa persis dari transkrip
python funclip/videoclipper.py --stage 1 --file video.mp4 --output_dir ./output
python funclip/videoclipper.py --stage 2 --file video.mp4 --output_dir ./output \
  --dest_text 'frasa persis dari transkrip' --start_ost 0 --end_ost 100 \
  --output_file './output/res.mp4'   # sukses = res.mp4 + res.srt; nama tidak boleh sudah ada
```

## Biaya / GPU / RAM
- Mode teks/speaker: **gratis penuh**, lokal, tanpa API key.
- Mode LLM clipping: butuh API key LLM berbayar (OpenRouter/OrcaRouter/TwelveLabs/dll) — **user FREE ONLY sampai Bahrul1st monetisasi: mode LLM JANGAN dipakai** kecuali ada key gratis yang sah. Demo gratis: ModelScope/HuggingFace Space.
- Butuh torch + weights ASR (ratusan MB–GB). Mesin ini ~6GB RAM, 1.5 CPU, tanpa GPU lokal: transkrip dokumenter panjang di CPU akan lambat dan berisiko OOM bareng job ffmpeg/TTS. Jalur GPU gratis: **Colab T4**. Di mesin ini hanya untuk clip pendek sesekali, jalankan sendirian.
