---
name: index-tts
description: IndexTTS (Bilibili) — TTS zero-shot voice cloning dari 1 klip referensi, kontrol emosi/kecepatan, versi 2.5 dukung China/Inggris/Jepang/Spanyol/Arab (TIDAK ada Indonesia). Alternatif TTS lokal/Colab, tapi bukan pengganti narasi Indonesia Wondering Seashell. Repo index-tts/index-tts, lisensi bilibili Model Use License (komersial harus izin).
---

# IndexTTS — TTS zero-shot voice cloning

Repo: https://github.com/index-tts/index-tts · Lisensi: **bilibili Model Use License Agreement** — BUKAN open-source bebas. README: "For commercial usage and cooperation, please contact indexspeech@bilibili.com". Artinya: **jangan pakai outputnya untuk video YouTube/TikTok yang dimonetisasi tanpa izin tertulis bilibili.** Ada batasan turunan model & kewajiban meneruskan lisensi ke penerima downstream. Baca `LICENSE` + `DISCLAIMER` di repo sebelum pakai apa pun.

## Apa ini
TTS autoregresif zero-shot: kloning timbre dari satu klip referensi pendek, kontrol emosi terpisah dari timbre (audio emosi lain / vektor emosi 8 dimensi / teks), kontrol kecepatan (`duration_factor` 0.5–2.0x di 2.5), kontrol pelafalan (Pinyin/CMU/Kana). Versi: 1.0 / 1.5 / 2 / 2.5 (terbaru). Model ~0.8B parameter (2.5). RTF ~0.21 di RTX 4090 bf16.

**Bahasa 2.5: China, Inggris, Jepang, Spanyol, Arab. TIDAK ada Bahasa Indonesia.** Ini batasan penentu untuk user.

## Relevansi ke pipeline video user (jujur)
- Narasi utama Shorts/dokumenter/TikTok user Bahasa Indonesia → **IndexTTS tidak bisa menggantikan Wondering Seashell** (`/opt/hatch/bin/tts`, default wajib). Memaksakan teks Indonesia lewat mode Inggris = pelafalan rusak.
- Kegunaan sah yang tersisa: (a) eksperimen/riset kualitas voice cloning lokal; (b) kalau nanti bikin konten berbahasa Inggris (mis. versi EN dokumenter untuk penonton global) — cloning suara presenter konsisten + emosi dramatis cocok untuk narasi sejarah; (c) dubbing klip pendek EN.
- Bahkan untuk (b), lisensi komersial di atas memblokir monetisasi sampai ada izin — jadi posisikan sebagai alat uji, bukan produksi channel, kecuali user mengurus izin.
- Voice cloning: hanya kloning suara yang user punya haknya (suara sendiri/dengan izin); suara kloningan user sebelumnya pernah ditolak user untuk video — jangan pakai tanpa minta eksplisit.

## Install (GPU; mesin ini tanpa GPU + Python 3.12 tidak cocok)
Syarat: Python `>=3.10,<3.12` (pyproject), CUDA Toolkit 12.8+ untuk GPU, manajer `uv` wajib menurut README. Di Colab T4:
```bash
git clone https://github.com/index-tts/index-tts.git && cd index-tts
pip install -U uv
uv sync --all-extras          # bikin .venv + Python yang benar otomatis; --extra webui saja kalau DeepSpeed bermasalah
uv tool install "huggingface-hub"
hf download IndexTeam/IndexTTS-2.5 --local-dir=checkpoints     # weights beberapa GB
# atau IndexTTS-2: hf download IndexTeam/IndexTTS-2 --local-dir=checkpoints_2
uv run tools/gpu_check.py
uv run webui.py               # UI di http://127.0.0.1:7860
```
Jangan aktifkan venv manual sebelum perintah `uv run` (README melarang, bikin konflik). Di mesin lokal: PEP 668 + Python 3.12.3 di luar rentang + RAM cell ~6GB → jangan install lokal; uv bisa mengambil Python 3.11 tapi inference CPU model 0.8B autoregresif akan sangat lambat dan rawan OOM seperti Chatterbox (~5.3GB). **Colab T4 saja.**

## Contoh pakai (Python API)
```python
from indextts.infer_v2_5 import IndexTTS2
tts = IndexTTS2(cfg_path="checkpoints/config.yaml", model_dir="checkpoints", use_bf16=True)
tts.infer(spk_audio_prompt="examples/voice_01.wav", text="In 1815, the mountain exploded.",
          lang="EN", output_path="gen.wav", verbose=True)
# emosi: emo_audio_prompt="examples/emo_sad.wav", emo_alpha=0.9
# atau emo_vector=[0,0,0.8,0,0,0,0,0]  # [happy,angry,sad,afraid,disgusted,melancholic,surprised,calm]
```
Jalankan via `uv run script.py` (tambah `PYTHONPATH="$PYTHONPATH:."` bila perlu).

## GPU/RAM/weights
- GPU NVIDIA praktis wajib; bf16/fp16 menurunkan VRAM. T4 16GB cukup untuk 0.8B bf16. DeepSpeed opsional (kadang lebih lambat).
- Weights checkpoints beberapa GB per versi — unduh 1 versi saja di Colab, jangan tumpuk di workspace lokal.
- CPU lokal: tidak realistis untuk produksi 120 dtk/dokumenter.

## Batasan ringkas
- ❌ Bahasa Indonesia tidak didukung. ❌ Komersial/monetisasi tanpa izin bilibili. ✅ Kualitas cloning + emosi untuk EN sangat bagus untuk riset/format EN non-komersial.
