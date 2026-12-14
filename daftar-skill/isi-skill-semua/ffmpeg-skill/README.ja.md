<p align="center"><b>コーディング AI に、動画編集ソフトを。</b><br>
Claude Code、Cursor、Codex など MCP クライアントが、手元の FFmpeg で映像を編集し、できたファイルを自分で確かめます。<br>
クラウド不要 · API キー不要 · Python の標準ライブラリだけ<br>
<a href="SECURITY.md#what-you-install-and-what-it-touches">何がインストールされ、何に触れるか</a></p>

<p align="center"><a href="https://kajisho5.github.io/ffmpeg-skill/?lang=ja"><b>ウェブサイト</b></a> · <a href="#quick-start"><b>クイックスタート</b></a> · <a href="docs/use-cases/README.md"><b>使い方の例</b></a> · <a href="docs/demos.md">デモ</a> · <a href="#tools">ツール</a> · <a href="#mcp">MCP</a> · <a href="https://www.npmjs.com/package/ffmpeg-skill">npm</a></p>

<p align="center"><a href="README.md">English</a> · <b>日本語</b> · <a href="https://kajisho5.github.io/ffmpeg-skill/?lang=ja">日本語（サイト）</a></p>

この README は [README.md](README.md)（英語）の日本語訳の要約です。見出し、コマンド、ツールの数は英語版に合わせ、末尾に Detail Files だけ足しています。食い違いがあれば英語版が正です。「Development」は英語版だけにあります。全文は末尾の Detail Files に分けています。

```bash
npx ffmpeg-skill
```

`ffmpeg-skill` は `SKILL.md` を読むエージェントのための [Agent Skill](https://docs.anthropic.com/en/docs/agents-and-tools/agent-skills) です。手順（調べる → できるだけ劣化なしで編集する → 検査する → 確かめる）と、`ffmpeg` / `ffprobe` で作業する **41 個のツール**（カット、結合、無音削除、字幕、HDR → SDR、音声、同期、ラウドネス、納品、一括処理など）を同梱します。MCP の `tools/list` はコアの 12 個、`FFMPEG_SKILL_MCP_FULL=1` で全件を示し、どちらでも全ツールが呼べます。オフラインでも動きます。入力と同じ出力先は拒否し、置き換えには `--overwrite` が必要です。型のあるオプションを渡し、コマンドはツールが組み立て、素材と出力を調べてから報告します。

> **SPEC**（Self-Producing Execution Contract）: `input_schema` は手書きせず `argparse` のパーサーから実行時に作られ、ずれると CI が失敗します。→ [詳しい説明](#what-is-spec)

例: [使い方](docs/use-cases/README.md) · [デモ](docs/demos.md) · [コマンド](docs/showcase.md)。

<a id="review-page"></a>

### レビューページ

`npx ffmpeg-skill review project.json --result run.json` で、素材、手順と検査、セーフエリアつきの仕上がり、タイムラインが並ぶローカルの HTML ができます。直したいことを書くと指示文になります。アップロードはなく、4 言語に対応します。

<a id="standalone-and-in-an-ecosystem"></a>

## 単体で、そしてエコシステムの中で

**単体では**手元のエンジンで、API キーもアカウントも不要です。**[kajisho5](https://github.com/kajisho5) のエコシステムでは**「手」で、切り、測り、書き出します。カット点や承認や字幕の文は決めません。

| やりたいこと | 使うもの |
|---|---|
| 切る、つなぐ、測る、書き出す | **このリポジトリ**、単体で |
| カット点、承認、計画 | video-production-agent / AI-video-production-OS（kajisho5） |
| 型のある編集グラフ | video-editing-skill / audio-production-skill（kajisho5） |
| Remotion を載せる | remotion-ffmpeg-skill（kajisho5。測定・確認・合成・書き出しはここ） |

依存は一方向で、こちらからほかを呼ぶことはありません。

<a id="why"></a>

## なぜ

エージェントは推測します（fps の決めつけ、合わないコーデック、不要な再エンコード、結果を見ない報告）。まず `probe.py` で測り、型のあるツールと `contract --json` を使い、実行後に調べ、映像が変わればシートで見ます。ローカルが基本です。音声認識（Parakeet か whisper）は任意で手元で動き、無ければ推測せず断ります。音声はアップロードされませんが、初回にモデルをダウンロードします。

<a id="paper"></a>

## 論文

Kajiyama, S. (2026). *What Is Verification-Driven Coding? — A Discipline for Not Trusting Generation.* Zenodo. https://doi.org/10.5281/zenodo.23720216（自己評価は部分的適合です。）

<a id="quick-start"></a>

## クイックスタート

`npx ffmpeg-skill setup` は見つかったエージェントに入れ、FFmpeg が無ければ入れ（`--no-ffmpeg` で抑止）、`doctor` を実行します。Node 16 以上と Python 3.10 以上が必要です。

```bash
npx ffmpeg-skill setup
```

同じ手順を 1 つずつ行うと:

```bash
# 0. FFmpeg 本体を一度だけ（Ubuntu/Debian の例。macOS と Windows は下の「インストール」の表に）
sudo apt install ffmpeg

# 1. Claude Code にスキルを入れる（Cursor: --cursor、Codex: --codex、3 つすべて: --all）
npx ffmpeg-skill

# 2. マシンを点検する: ffmpeg、ffprobe、ツールが必要とする FFmpeg のすべての部品
npx ffmpeg-skill doctor

# 3. （エージェントフレームワーク向け）機械が読める契約を読む
npx ffmpeg-skill contract --json | head -40
```

文字起こしには音声認識エンジンが要ります（`pip install faster-whisper`）。無くてもほかは動きます。再実行でコピーは新しくなり、自動更新はしません。`doctor` の `ok` はどれかの必要物が欠ければ false なので、ツールごとは `tools` を見てください。

<a id="deliver-to-a-platform"></a>

### プラットフォームへ届ける

```bash
python3 $S/render.py talk.mp4 --template tiktok --cues cues.txt
```

9:16 のクロップ、UI にかからない 1 語ずつの字幕、−14 LUFS、プリセット、検査まで行います。指定のない字幕は文を分けず収まるまで小さくします。テンプレートは主要プラットフォームと `podcast`、`audiogram` で、`--template all` は 7 つの届け先と表を書きます。

```bash
S=~/.claude/skills/ffmpeg-skill/scripts
python3 $S/probe.py input.mp4 --compact
python3 $S/fit.py input.mp4 --duration 60 --method trim --aspect 9:16 --dry-run    # 尺の切り詰めと縦型化を計画する
python3 $S/export.py input.mp4 --preset reels --json                 # 出力を調べた結果つきの構造化された結果
```

Windows の python.org 版は `python` です。

<a id="how-it-works"></a>

## しくみ

エージェントは `SKILL.md` を読み、型のあるツールを実行し、構造化された結果を確認します。MCP は契約から同じツールを公開します。[構成図](references/architecture.ja.md)を参照。

<a id="design-principles"></a>

## 設計の原則

1. **まず調べる。** `probe.py` が長さ、fps、解像度、HDR、色、音声を測ります。ファイル名では判断しません。
2. **できるだけ劣化なしで。** 触らないものはコピーし、再エンコードは必要なときだけです。
3. **計画してから書く。** `--dry-run`、`--plan FILE`（指紋つき）、`--json`、`--timeout`、`--overwrite`。
4. **契約。** `contract --json` が全ツールと別名 `crop` を記述します。
5. **MCP は契約から**作られ、テストが同じに保ちます。
6. **検出。** `doctor` が必要な部品を作業前に報告します。
7. **不明は不在ではない。** 読めない一覧は `unknown` です。
8. **確かめる。** 映像が変われば `look.py` を見ます。見るのはエージェントの視覚で、被写体検出はありません。
9. **ラベルは 1 つ。** `Done:` か `Failed:`、一部だけなら `Notes:`。
10. **元を残す。** 出力は新しいファイルで、入力はハッシュで確かめます。

<a id="tools"></a>

## ツール

すべて標準ライブラリだけで、`--help`、`--dry-run`、`--json`、`--plan FILE` を持ち、失敗は 0 以外と stderr の理由です。フラグごとは [references/scripts.md](references/scripts.md)、全文はツール詳細にあります。

**Analysis and inspection**: `probe.py`、`scenes.py`、`look.py`。
**Editing**: `cut.py`、`join.py`、`silence.py`、`fit.py`（別名 `crop`）、`cropdetect.py`、`deinterlace.py`、`denoise.py`、`redact.py`、`sphere.py`、`straighten.py`、`insert.py`、`background.py`、`reverse.py`、`stabilize.py`、`sequence.py`、`waveform.py`、`freeze.py`、`pad.py`、`speedramp.py`、`loop.py`、`broll.py`、`metadata.py`、`grid.py`。
**Audio**: `audio.py`、`sync.py`、`loudness.py`。**Picture**: `caption.py`、`overlay.py`、`graphics.py`、`color.py`。**Delivery**: `export.py`、`proxy.py`、`check.py`、`report.py`。

**Orchestration**:

| ツール | すること |
|---|---|
| `render.py` | 宣言的な `project.json`（クリップ、トランジション、字幕、SNS のステッカー/フック/ミームのグラフィックスや、最終のフレームに合わせたピクチャーインピクチャーやクロマキーの `video` レイヤーを含む重ね合わせ、音楽とステムのレベル、ラウドネス、書き出し、チャプターマーカー、検査）から編集全体を書き出します。`--init`、`--dry-run`、`--stop-after`、`--cache DIR`/`--from STAGE`（変わっていない段を使い回す）。字幕のブロックは大きさの調整の方針（`fit_size`、`min_size`、`fit_size_scope`）を受け取り、実行は字幕の段の数を `caption` として報告します。`--template NAME INPUT` は同梱の納品テンプレートを書き出します（`--template all` は SNS パック全体とその表を書きます）。`--export-timeline edit.fcpxml\|.xml\|.edl\|.otio` (2.1) は書き出す代わりに、カットを Final Cut、DaVinci Resolve、Premiere 用の編集タイムラインとして書きます（`.xml` は Premiere がそのまま読み込める Final Cut Pro 7 XML / XMEML）。クリップ、速度、ディゾルブ、リンクされたクリップ音声、音楽のベッド、チャプターマーカーが引き継がれます。`.xml` では、映像ディゾルブの片側だけに音声がある場合、その音声はクロスフェードされずカットされ、タイムラインの `notes` がそれを報告します。残ったものは `not_exported` が名指しします |
| `batch.py` | レシピかプロジェクトをフォルダに適用。キャッシュ、`--watch`、`--jobs N` |
| `multicam.py` | 音声でそろえて切り替える。`--switch energy`、`--min-shot`、`--edl` |
| `verify.py` | 実機のファイルで一式を動かし PASS / FAIL を報告 |

面の一部でツールではないもの: `mcp/server.py` と `scripts/_contract.py`（`contract --json`、`doctor`）。

<a id="audio-is-a-first-class-input"></a>

## 音声も一人前の入力

WAV、FLAC、MP3、M4A/AAC、OGG、Opus、MKA は動画と同じコマンドを通り、書く形式は拡張子で決まります。動画に音声の拡張子を付けると取り出し、逆は断ります。結合はレートとレイアウトをそろえ、音声と動画は混ぜられません。正確なカットは精度を報告し、ダイナミクスは型のあるフラグだけです。ポッドキャストは `-I -16 --tp -1.5` です。映像のツールは音声ファイルを断ります。

<a id="built-for-agents"></a>

## エージェントのために作られている

<a id="what-is-spec"></a>

### SPEC とは

**SPEC** は作者 [kajisho5](https://github.com/kajisho5) の型です。`input_schema` は手書きせず `argparse` パーサーから実行時に作られ、残りは `TOOL_META` から来ます。MCP は契約から変換され、ずれは CI が失敗させます。フラグを足せば契約と MCP が自動で更新されます。

<a id="machine-readable-contract"></a>

### 機械が読める契約

```bash
npx ffmpeg-skill contract --json            # または: python3 scripts/_contract.py --json
npx ffmpeg-skill contract --json --static   # 環境の検出なしで
npx ffmpeg-skill contract --json --tool cut # `tools` の下の 1 ツール分だけ（繰り返し可）: 約 950 KB ではなく約 60 KB
```

全ツールと別名 `crop` のスキーマ、役割、必要な機能、検証、安定性（12 個が `stable`、29 個が `beta`）などを記述します。失敗は安定した理由コードを持ち、警告は `diagnostics` にあります。シェルは動かしません。詳細は [docs/contract.md](docs/contract.md)。

<a id="mcp"></a>

### MCP

```json
{"mcpServers": {"ffmpeg-skill": {"command": "python3", "args": ["/Users/you/.claude/skills/ffmpeg-skill/mcp/server.py"],
  "env": {"FFMPEG_SKILL_ROOTS": "/Users/you/Videos"}}}}
```

`FFMPEG_SKILL_ROOTS` を付けると挙げたディレクトリの外の入出力を断ります。既定の一覧はコアの 12 個で、全件は `FFMPEG_SKILL_MCP_FULL=1` です。並んでいなくても呼べます。読み取り専用と上書きしうるものは印が付き、5 つのレシピも頼めます。

<a id="capability-detection"></a>

### 機能の検出

```bash
npx ffmpeg-skill doctor          # 人が読む形
npx ffmpeg-skill doctor --json   # available / missing / missing_optional / unknown / detection / errors / tools / gpu_encoders / ffmpeg_security / ffmpeg_tested
npx ffmpeg-skill doctor --usage  # counts from the local usage record, when FFMPEG_SKILL_USAGE_LOG turned it on
```

機能ごとに `available` / `missing` / `unknown` を出し、フォントとツールごとの `usable` も報告します。GPU は VideoToolbox と NVENC（SDR のみ）で頼んだときだけ使い、断られれば CPU に切り替えます。速い代わりにバイト数が増えるので既定ではありません。CVE の表（2026-10-22 確認）とも比べ、古ければ警告だけします。使用記録は既定で無効です。

<a id="gotchas-and-best-practices"></a>

## 注意点とよいやり方

理由つきの版は [SKILL.md](SKILL.md) と Detail Files のエージェント詳細にあります。

- VFR は一定レートにそろえ、コピーのカットはキーフレームに寄ります。正確な H.264 カットはカット点だけ再エンコードします。
- HDR はそのまま残します。ラウドネスは SNS が −14 LUFS、ポッドキャストが `-I -16 --tp -1.5`、放送が `-I -23` です。
- アルファは頼んだときだけ残ります。組み直してから文字を入れ、16:9 → 9:16 は幅の 70 % を捨てます。
- 字幕は文を書き換えず、大きさを下げて収めます。ビートとフィラーは測れたときだけ使います。
- 描けない文字体系は失敗します。無音の既定は −35 dBFS、同期の確からしさ 0.3 未満は疑います。
- 使えない入力は理由つきで断り、警告や代替は記録されます。長いものは上限を伸ばし、連鎖は計画にまとめます。

<a id="faq"></a>

## FAQ

<a id="can-i-pass-raw-ffmpeg-arguments-or-a-filter_complex"></a>

### ffmpeg の引数や filter_complex をそのまま渡せますか？

渡せません。引数は各スクリプトの `argparse` のもので、契約と MCP はそこから作られます。フィルターグラフや `-vf` の文字列は受け付けず、MCP の `argv` もそのスクリプトのフラグに縛られます。

<a id="what-if-i-need-an-option-no-tool-exposes"></a>

### どのツールにも無いオプションが必要なときは？

すぐ使うなら外で FFmpeg を直接動かしてください。対応を頼むなら、オプション、映像の種類、必要な結果を書いて issue を開いてください。テストつきの型のあるフラグとして足されます。

<a id="why-41-tools-isnt-that-overkill"></a>

### ツールが 41 個は多すぎませんか？

作業ごとに約束が違うので 1 つずつにし、実行後に測ります。MCP ではコアの 12 個が並びます。

| グループ | MCP の既定 / すべて | ツール |
|---|---|---|
| Analysis and inspection | 2 / 3 | **probe**, **look**, scenes |
| Editing | 3 / 23 | **cut**, **fit**, **silence**, join, cropdetect, deinterlace, denoise, redact, sphere, straighten, insert, background, reverse, stabilize, sequence, waveform, freeze, pad, speedramp, loop, broll, metadata, grid |
| Audio | 2 / 3 | **audio**, **loudness**, sync |
| Picture | 2 / 4 | **caption**, **graphics**, overlay, color |
| Delivery | 2 / 4 | **export**, **check**, proxy, report |
| Orchestration | 1 / 4 | **render**, batch, multicam, verify |
| **Total** | **12 / 41** | |

無ければ生の ffmpeg を書くことになります。100 件の評価（1.17.0）では生の ffmpeg も偽りの成功もありませんでした。

<a id="what-does-verified-check-and-what-can-it-not-tell-me"></a>

### `verified` は何を確かめ、何がわからないのですか？

測れること（長さ、コーデック、サイズ、fps、ツールの約束）を確かめ、読めない値は失敗します。見た目や聞こえはわからず、`unverified` に並びます。`look.py` で見て聞いてください。

<a id="how-do-i-finish-a-vertical-crop-for-reels"></a>

### Reels 用の縦型のクロップはどう仕上げますか？

中央を **608×1080** に切り、**1080×1920** に拡大します。

```bash
python3 scripts/fit.py source.mp4 --aspect 9:16 --fit crop -o vertical.mp4
python3 scripts/export.py vertical.mp4 --preset reels -o reels.mp4
python3 scripts/check.py reels.mp4 --platform reels
```

プリセットは既定でラウドネスを補正します。

<a id="are-silence-removal-and-captions-stable"></a>

### 無音の削除と字幕は安定していますか？

3 つの OS と FFmpeg 6.1 から 9 でテストし、無音の見逃しは 0 でした。字幕は libass が要り、読みやすさはシートで見てください。

<a id="vietnamese-captions"></a>

#### ベトナム語の字幕

対応は `fonts.scripts.vi` で確かめ、言語を指定して焼き込みます。文字起こしは多言語モデルで、納品の前に見直してください。

<a id="which-engine-provides-word-timestamps-for-karaoke"></a>

### カラオケの単語の時刻はどのエンジンが出しますか？

音声認識エンジンが出します。自動選択は英語で Parakeet、Whisper 系は whisper.cpp、faster-whisper、OpenAI Whisper の順で、失敗で止まることがあります。

<a id="how-well-does-hdr-to-sdr-work-and-what-should-i-watch-for"></a>

### HDR から SDR への変換はどのくらいうまくいき、何に気をつければよいですか？

本物のトーンマッピングで SDR にします。`zscale` とピーク合わせが要り、見た目は `unverified` です。

<a id="how-does-ffmpeg-skill-compare-with-remotion"></a>

### ffmpeg-skill と Remotion はどう違いますか？

こちらは手元の映像を編集し、Remotion は React から描きます。補い合い、依存は一方向です。

<a id="does-it-validate-the-filter-graph-before-running"></a>

### 実行の前にフィルターグラフを検証しますか？

しません。`--dry-run` は書き出すツールが動かす ffmpeg のコマンドを表示し、ffmpeg を起動しないので、ffmpeg がそのフィルターグラフを解析することはありません。存在する入力をツールが調べるときは、ffprobe はやはり動きます。`--overwrite` を渡さない限り、既存の出力は ffmpeg の前に断ります（`kind: input`）。入力と同じファイルの出力はどちらでも断ります。メディアファイルは書かれず、`verified` は false です。`--plan FILE` は計画の JSON を書きます。まだディスクに無いパスは測りません。probe は仮のもの（0×0、長さ 0）なので、そこから取った数は測定ではありません。計画は結果の約束ではありません。`cut.py` のストリームコピーの計画は、実際の実行でまだ再エンコードされうる理由を `possible_reencode_reason` で名指しします（`tolerance`: コピーがどこに着地するかは書き出したファイルで測ります）。実際の `render.py` の実行は自分のドライランから始まるので、ある段がビルドに無いフィルターやエンコーダーを必要とするためにそのドライランが断られたら、実際の実行も最初の段がエンコードする前に同じように断られます。測るツール（`probe`、`check`、`sync`、`multicam`、`scenes`、`cropdetect`、`report`、`silence`、`loudness`、`stabilize`）は測定を行い、作るもの（成果物）だけを飛ばします。`--transcribe` 付きの `silence`（`--filler` か文のフラグと一緒に）は音声認識エンジンも動かし、モデルをダウンロードすることがあります。`overlay` は、複数行の `--text` を 1 行ずつ描く FFmpeg 8.0、8.0.1、8.1.0 では、その行を生成したフレームの上に 1 つの drawtext で測ります。`--auto-chapters` 付きの `metadata` と `--snap beats` 付きの `cut` は測定のために入力をデコードし、`render` と `batch` は各段や各手順をそれぞれのドライランとして動かすので、測る段は存在する入力を測ります。実際の実行でキャッシュから出す段や項目は動かしません。実際の実行も動かさないからです（`render` の `cache.would_hit`、`batch` の行の `cached: true` と、それを保存した実行が測って確かめたこと）。`verify` は `--dry-run` を受け付けて無視します。手順は動き、文書は `dry_run: false` と言います。`--plan FILE` はそのドライランを書き留めたものです。予定した argv、コマンドの行、存在する各入力の指紋（サイズと、最初と最後の 8 MiB の sha256）。`render.py` と `verify.py` は `--plan` を断ります。`render.py FILE` は、その指紋がまだ合うときだけ計画を実行します（合わなければ、各入力の期待した指紋と実際の指紋を `error.details` に入れて断り、`<plan>.audit.jsonl` に記録します）。記録した ffmpeg の行を実行するのではなく、予定した argv でツールをもう一度動かします。その実行での `--dry-run` は表示するだけです。`doctor` は、契約が名指しするフィルター、エンコーダー、ビットストリームフィルターがこのビルドにあるか（`ffmpeg -filters`、`-encoders`、`-bsfs`）と、どのフォントが入っているかを報告します。その一覧に名前があっても、このコマンドが組むグラフを確かめたことにはならず、GPU のエンコーダーが並んでいても、エンコードが成功したことにはなりません。

<a id="can-it-remove-burned-in-subtitles-or-logos"></a>

### 焼き込まれた字幕やロゴを消せますか？

位置が決まって動かない矩形なら周りから埋められます。インペインティングではなく、動くものは対象外です。ぼかしやモザイクでも隠せます。箱は見つけず、HDR や 10 ビットは先に SDR 化が要ります。

<a id="does-it-auto-track-faces-or-subjects-for-reframing"></a>

### 組み直しのために顔や被写体を自動で追いますか？

追いません。固定の窓で既定は中央です。動く被写体は分けて区間ごとに位置を与えます。動きの報告は判断材料で、収まりは目で確かめます。

<a id="does-it-encode-on-the-gpu"></a>

### GPU でエンコードしますか？

VideoToolbox と NVENC（SDR のみ）で、頼んだときだけです。AV1 は SVT-AV1 のまま、QSV などは報告だけで使いません。x264/x265 の無いビルドだけ自動で使い、断られれば CPU に切り替えて報告します。

<a id="ffmpeg-compatibility"></a>

## FFmpeg との互換性

FFmpeg 6.1 以上と Python 3.10 以上が必要です。CI は 6.1 から 9.x を動かします。フィルター一覧は入出力の指定で見分け、読めなければ `unknown` です。

<a id="tested-on-real-footage"></a>

## 実際の映像でのテスト

実機コーパスは Linux と macOS で、Windows ではまだ全体を動かしていません（[issue #143](https://github.com/kajisho5/ffmpeg-skill/issues/143)）。検証 92 / 92、同期 40 / 40 が 10 ms 以内、無音の見逃し 0、シーン F1 0.97、評価 72 / 72 でした。

```bash
python3 tests/corpus.py --fetch --verify     # 約 1.4 GB をダウンロードしてから検証（4K では遅い）
python3 tests/bench_sync.py --cases 100
python3 tests/bench_silence.py
python3 tests/bench_scenes.py
```

<a id="captions-on-a-phone-capture-and-a-2997-control"></a>

### スマートフォンで撮った素材と 29.97 の対照での字幕

3 つのキューで納品まで通して比べ、30000/1001 の対照は合格です。スマホ映像は同梱せず、実際の VFR 素材はまだ動かしていません。

```bash
python3 tests/caption_delivery.py ~/Movies/IMG_0001.MOV --report-dir ~/caption-report
# or: FFMPEG_SKILL_PHONE_CAPTURE=~/Movies/IMG_0001.MOV python3 tests/caption_delivery.py --report-dir ~/caption-report
```

<a id="a-one-hour-recording"></a>

### 1 時間の収録

2.17.0（2026-10-25）に 60 分の 1080p30 を測りました。分析は数秒から 308 秒、10 分の書き出しは 514 秒（高速では 162 秒）でした。**1 時間全体の再エンコードは既定の 1800 秒に収まらず**、1802 秒でタイムアウトして何も書かれませんでした。長いマスターには上限を伸ばすか高速を使います。

<a id="plan-a-long-edit-or-batch"></a>

### 長い編集や一括処理を計画する

軽いコピーで見直し、最終はマスターを使います。全体の分析は一度だけ保存し、選んだ区間を先に切り詰めます。代表区間で時間とメモリーを測って上限を決め、並列は 1 から上げます。

<a id="install"></a>

## インストール

npm、プラグイン、拡張機能、MCP、リリースから入れられます。ディレクトリにはまだ載っていません。

```bash
npx ffmpeg-skill              # Claude Code   → ~/.claude/skills/ffmpeg-skill
npx ffmpeg-skill --cursor     # Cursor        → ~/.cursor/skills/ffmpeg-skill
npx ffmpeg-skill --codex      # Codex         → ~/.agents/skills/ffmpeg-skill（Cursor もこの場所を読みます）
npx ffmpeg-skill --all        # 3 つすべて
npx ffmpeg-skill setup        # このマシンで見つかったすべてのエージェントに。FFmpeg が無ければそれも入れ、最後に doctor
npx ffmpeg-skill --project    # このプロジェクトに → ./.claude/skills/ffmpeg-skill
npx ffmpeg-skill --dir ./my-skills
npx ffmpeg-skill --uninstall  # 選んだ先から取り除く（--codex は古い ~/.codex/skills の場所も片付けます）
```

```bash
/plugin install ffmpeg-skill --marketplace kajisho5/ffmpeg-skill      # Claude Code 2.1.275 以降で
claude plugin marketplace add kajisho5/ffmpeg-skill --sparse .claude-plugin   # 2.1.69 から 2.1.274: マーケットプレイスを足し、
claude plugin install ffmpeg-skill@ffmpeg-skill                               # そこから入れる
```

```bash
codex plugin marketplace add kajisho5/ffmpeg-skill --sparse .claude-plugin   # Codex: マーケットプレイスを足し、
codex plugin add ffmpeg-skill@ffmpeg-skill                                   # 続けてプラグインを
gemini extensions install https://github.com/kajisho5/ffmpeg-skill   # Gemini CLI（リポジトリ全体を複製します。下を参照）
```

```bash
codex plugin marketplace add kajisho5/ffmpeg-skill
codex plugin add ffmpeg-skill@ffmpeg-skill
```

プラグインは小さい `plugin` ブランチを指し、Gemini CLI だけ全体を複製します。Node なしでは必要なファイルだけコピーします。

```bash
npx ffmpeg-skill doctor           # 必要な FFmpeg の部品はすべてあるか
npx ffmpeg-skill contract --json  # エージェントフレームワークに見えるもの
```

FFmpeg は macOS が `brew install ffmpeg-full`、Ubuntu / Debian が `sudo apt install ffmpeg`、Windows が `winget install Gyan.FFmpeg` です。macOS では軽いフォーミュラがあればスキルが `ffmpeg-full` を自分で使います。

<a id="updating"></a>

### 更新

リリースは頻繁です。入れた方法に合わせて更新してください。

```bash
grep '"version"' ~/.claude/skills/ffmpeg-skill/package.json   # 入っているバージョン（Cursor: ~/.cursor/skills、Codex: ~/.agents/skills）
npm view ffmpeg-skill version                                  # 最新のリリース
npx ffmpeg-skill@latest setup                                   # 見つかったエージェントごとに入れるか新しくする。FFmpeg が無ければシステムのパッケージマネージャーを動かすことがある
npx ffmpeg-skill@latest setup --preview                         # インストール先と FFmpeg の処理を表示。インストールも doctor も実行しない
npx ffmpeg-skill@latest setup --no-ffmpeg                       # 同じことをパッケージマネージャーなしで。doctor は動く（FFmpeg が無ければ 0 以外）
npx ffmpeg-skill@latest --cursor                                # setup なしでエージェント 1 つ（--claude、--codex も）。doctor は飛ばす
npx ffmpeg-skill@latest --project                               # 同じプロジェクトのディレクトリから実行する
npx ffmpeg-skill@latest --dir ./my-skills                        # 前と同じ親ディレクトリを使う
```

プレビューは表示だけです。プラグインは各ホストの更新コマンドを使います。変更は [CHANGELOG.md](CHANGELOG.md) にあります。

<a id="troubleshooting-an-installed-copy"></a>

### インストールしたコピーを調べる

スキルを動かす環境で、コピーの `scripts/` があるディレクトリから確認します。

```bash
python3 scripts/_contract.py doctor --json  # from the directory that holds scripts/
npx ffmpeg-skill doctor --json              # checks the invoked npm package, not a plugin copy
```

実行ファイルのパス、`usable` と `fix`、報告の版を見てください。

<a id="requirements"></a>

## 動作環境

FFmpeg 6.1 以上、Python 3.10 以上、Node 16 以上（インストーラーだけ）です。必要な部品は `doctor` が言います。処理は既定 1800 秒でタイムアウトします。

<a id="stability"></a>

## 安定性

4.x ではコアの 12 個が名前、引数、JSON のキー、終了コードを 5.0 まで保ち、残りの 29 個は予告のあとマイナーで変わることがあります。`main` ではなくタグに固定してください。2.0、3.0、4.0 の破壊的変更は契約の文書にまとめてあります。

<a id="docs"></a>

## ドキュメント

[使い方](docs/use-cases/README.md) · [英語版](README.md) · [CONTRIBUTING.md](CONTRIBUTING.md) · [設計の判断](docs/design-decisions.md) · [SECURITY.md](SECURITY.md) · [SKILL.md](SKILL.md) · [フラグ](references/scripts.md) · [契約](docs/contract.md) · [例](examples/README.md) · [CHANGELOG.md](CHANGELOG.md)

<a id="support"></a>

## 支援

[GitHub Sponsors](https://github.com/sponsors/kajisho5) で保守を支えられます。issue やプルリクエストも歓迎します。

<a id="license"></a>

## ライセンス

[MIT](LICENSE)。FFmpeg は別の実行ファイルとして動かし、そのビルドのライセンスに従います。GPL の部品を含むビルドは GPL の条件で、`--enable-nonfree` のビルドは再配布できません。`doctor` がライセンスを表示します。

## Detail Files

このファイルは要約です。元の全文は次の詳細ファイルに分けています。必要なときに `muse.read` で開いてください。

- [README.ja.detail-intro.md](README.ja.detail-intro.md) — 導入から設計の原則までの全文。例や設計の理由が要るときに開きます。
- [README.ja.detail-tools.md](README.ja.detail-tools.md) — 全ツールの表と音声入力の全文。フラグや例外を確かめるときに開きます。
- [README.ja.detail-agents.md](README.ja.detail-agents.md) — SPEC、契約、MCP、doctor、注意点の全文。フィールドや理由が要るときに開きます。
- [README.ja.detail-faq.md](README.ja.detail-faq.md) — FAQ、互換性、テストの全文。数値や例外の言い回しが要るときに開きます。
- [README.ja.detail-install.md](README.ja.detail-install.md) — インストールからライセンスまでの全文。手順の細部が要るときに開きます。
