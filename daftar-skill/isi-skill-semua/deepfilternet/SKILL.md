---
name: deepfilternet
description: DeepFilterNet (DeepFilterNet3) — speech enhancement/denoise real-time full-band 48kHz, model mungil ~8MB, jalan CPU. Pakai untuk membersihkan noise/reverb ringan audio narasi, rekaman voice-over HP, dan audio footage sebelum mixing. Repo Rikorose/DeepFilterNet, dual-license MIT/Apache-2.0 termasuk weights.
---

# DeepFilterNet — denoise ucapan 48kHz real-time CPU

Repo: https://github.com/Rikorose/DeepFilterNet · Lisensi: **dual MIT / Apache-2.0, pilih salah satu — berlaku untuk kode DAN model weights** (README eksplisit). Bebas komersial/monetisasi YouTube/TikTok, tanpa atribusi wajib ala CC (tetap simpan notice lisensi kalau redistribusi software-nya).

## Apa ini
Framework speech enhancement kompleksitas rendah: menekan noise latar (kipas, jalan, dengung, hiss) sambil menjaga kejernihan suara, full-band 48kHz, dirancang real-time bahkan di embedded device. Model: DeepFilterNet / 2 / **3** (terbaru, perceptually motivated — pakai ini). Bentuk: paket Python `deepfilternet` (PyTorch), binary Rust `deep-filter` tanpa dependensi Python, plugin LADSPA/PipeWire untuk mic real-time. Weights mungil: DeepFilterNet3.zip ~7.7MB di repo.

## Relevansi ke pipeline video user
- **Bersihkan narasi sebelum mixing:** narasi Wondering Seashell dari TTS sebenarnya sudah bersih — DeepFilterNet paling berguna untuk (a) rekaman suara asli user dari HP (voice-over affiliate, intro), (b) audio stock/footage yang berisik tapi mau dipakai suaranya, (c) hasil TTS lokal yang ada artefak/hiss.
- Urutan pipeline yang benar: denoise DULU di trek suara saja → baru campur musik/SFX pelan. **Jangan** denoise hasil mix akhir: model ini dioptimalkan ucapan dan akan menekan musik/ambience secara agresif.
- Bukan dereverb penuh / bukan bandwidth extension: gema ruangan besar hanya terbantu sebagian.
- Karaoke: jalankan denoise sebelum whisperX/faster-whisper — audio lebih bersih = alignment kata lebih stabil. Perhatikan delay model (lihat `--compensate-delay`) supaya timing tidak geser.
- Aturan SFX user tetap berlaku sesudahnya: efek pelan/tipis, whoosh dilarang.

## Install (mesin ini: PEP 668 → venv; CPU cukup)
Python >=3.8. Jalur Python (README):
```bash
python3 -m venv ~/workspace/venvs/deepfilternet
~/workspace/venvs/deepfilternet/bin/pip install torch torchaudio --index-url https://download.pytorch.org/whl/cpu
~/workspace/venvs/deepfilternet/bin/pip install deepfilternet
# ekstra training (Linux saja, tidak perlu untuk inference): pip install "deepfilternet[train]"
```
Catatan jujur: torch CPU wheel besar (~200MB+) dan install bisa >2 menit — lakukan sekali saat memang mau dipakai, bukan di tengah slot upload. Alternatif lebih ringan: binary `deep-filter` pre-compiled dari halaman Releases GitHub repo (tanpa Python/torch), model default DeepFilterNet2, bisa arahkan `-m` ke tar.gz DeepFilterNet3.

## Contoh pakai
Input wajib **wav 48kHz** (resample dulu pakai ffmpeg bila perlu: `ffmpeg -i in.mp3 -ar 48000 in48.wav`).
```bash
# Python CLI (model default paket; -m untuk pilih model, --pf post-filter untuk noise berat):
~/workspace/venvs/deepfilternet/bin/deepFilter --output-dir out/ narasi_noisy.wav
~/workspace/venvs/deepfilternet/bin/deepFilter -m DeepFilterNet3 --compensate-delay -o out/ narasi_noisy.wav

# Binary Rust:
deep-filter -D -o out/ narasi_noisy.wav
```
Python API:
```python
from df import enhance, init_df
model, df_state, _ = init_df()          # model default
enhanced = enhance(model, df_state, noisy_audio)  # tensor 48kHz
```

## GPU/RAM/weights
- **CPU realistis penuh di mesin ini** (cell ~6GB, 1.5 CPU): model ~8MB, real-time di CPU biasa; narasi 120 dtk/dokumenter 10+ mnt aman diproses lokal. GPU opsional via backend PyTorch, tidak perlu.
- RAM kecil (jauh di bawah kasus OOM Chatterbox) — tetap jangan tumpuk dengan render berat lain demi kecepatan, bukan demi RAM.
- `--pf` (post-filter) meng-over-attenuate bagian sangat berisik: bagus untuk noise parah, bisa bikin suara "berair" kalau noise ringan — A/B dulu 10 dtk.

## Batasan
- Hanya wav 48kHz untuk binary; format lain konversi dulu.
- Delay STFT+lookahead: pakai `-D/--compensate-delay` agar sinkron bibir/karaoke tidak geser.
- Suara yang sudah bersih tidak perlu dilewatkan (risiko artefak tanpa manfaat).
