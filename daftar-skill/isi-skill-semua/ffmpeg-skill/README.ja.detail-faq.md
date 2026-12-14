# FAQ・互換性・実際の映像でのテスト（全文）

[README.ja.md](README.ja.md) の詳細ファイルです。要約は README.ja.md に、ここには全文を置いています。節へのリンクは、その節を持つ詳細ファイルを指します。英語版 [README.md](README.md) が正です。

---

<a id="faq"></a>

## FAQ

<a id="can-i-pass-raw-ffmpeg-arguments-or-a-filter_complex"></a>

### ffmpeg の引数や filter_complex をそのまま渡せますか？

どの操作も、引数が自分の argparse のパーサーであるスクリプトで、`contract --json` と MCP の `inputSchema` はそのパーサーから作られます。それらがスクリプトとずれると CI がビルドを失敗させます。呼び出し側が渡すフィルターグラフ、`-vf` の文字列、そのほかの ffmpeg のオプションを引数として受け付けるスクリプトはありません。`doctor` は `ffmpeg -filters`（と `-encoders`、`-bsfs`）を読み、ツールが必要とするフィルターを、作業がそれにぶつかる前に報告します。MCP は `argv` の配列を受け付けますが、その配列は名指ししたスクリプト自身の CLI のフラグで、そのスクリプトに縛られたままです。スクリプトのフラグであって、ffmpeg のコマンドラインでもシェルでもありません。

<a id="what-if-i-need-an-option-no-tool-exposes"></a>

### どのツールにも無いオプションが必要なときは？

すぐに使うなら、スキルの外で FFmpeg を直接動かしてください。スキルでの対応を頼むなら、FFmpeg のオプション、それを使う映像の種類、必要な結果を書いて issue を開いてください。新しいオプションはテストつきの型のあるフラグとして足され、同じ契約を通して CLI と MCP のスキーマに現れます。

<a id="why-41-tools-isnt-that-overkill"></a>

### ツールが 41 個は多すぎませんか？

作業ごとに約束が違うので、作業ごとに 1 つのツールにし、ツールは実行後にその約束を測ります。`loudness.py` は統合ラウドネスとトゥルーピークを測り直します。`cut.py` はカットがキーフレームにどれだけ寄ったかを報告します。`silence.py` は残した区間を返します。`export.py` はプリセットの最大の長さを確かめます。ツールが読めなかった値は、その手順を `not_measured` として失敗にし、合格にはしません。モードのフラグを持つ 1 つのツールでも同じくらい大きなスキーマが必要になり、検査はもっとあいまいになります。

エージェントが 41 個のスキーマを読むわけではありません。MCP では `tools/list` がコアの 12 個（下の太字）を示します。残りの 29 個は作業に必要なときに `tools/call` で名前を指定して呼ばれ、`FFMPEG_SKILL_MCP_FULL=1` で 41 個すべてが並びます。グループは [ツール](README.ja.detail-tools.md#tools) のものです。

| グループ | MCP の既定 / すべて | ツール |
|---|---|---|
| Analysis and inspection | 2 / 3 | **probe**, **look**, scenes |
| Editing | 3 / 23 | **cut**, **fit**, **silence**, join, cropdetect, deinterlace, denoise, redact, sphere, straighten, insert, background, reverse, stabilize, sequence, waveform, freeze, pad, speedramp, loop, broll, metadata, grid |
| Audio | 2 / 3 | **audio**, **loudness**, sync |
| Picture | 2 / 4 | **caption**, **graphics**, overlay, color |
| Delivery | 2 / 4 | **export**, **check**, proxy, report |
| Orchestration | 1 / 4 | **render**, batch, multicam, verify |
| **Total** | **12 / 41** | |

残りの 29 個が無ければ、エージェントはそうした作業に生の ffmpeg を書くことになり、そこでの間違いは 0 で終わることがよくあります。

- `stabilize.py` は vidstab を 2 パスで動かし、2 パス目は 1 パス目の変換のファイルを必要とします。
- `color.py` は HDR から SDR への連鎖を組みます。色のタグが間違っていても実行は終わり、映像は白っぽくなります。
- `join.py` は、サイズ、フレームレート、音声のレイアウトの違うクリップの間にトランジションを入れます。手でやるなら、まずそれらをそろえないと xfade が失敗します。
- `sync.py` と `multicam.py` は 2 つの収録のずれを音声の相互相関で見つけます。それを測る ffmpeg のフィルターはありません。

ツールが実行したと記録するコマンドはすべて、その `--json` の `commands` にあります（`batch.py` は手順のコマンドを並べず、測定のパスはツールが記録したところだけに並びます）。シェルの引用つきなので、貼り付けてもう一度実行できます。ただし、ツールが実行のために書いて終わるときに消したファイル（concat のリスト、ffmetadata のファイル、drawtext の文字のファイル、2 パスのログ、段の中間ファイルなど）を名指しする行は除きます。書き出すツールの `--dry-run` は、出力を書かずにコマンドを表示します（測定を動かすドライランもあり、`verify.py` は `--dry-run` を無視します。下を参照）。100 件のプロンプトによるエージェントの評価（1.17.0、[実際の映像でのテスト](#tested-on-real-footage)）では、エージェントは生の ffmpeg を一度も呼ばず、偽りの成功も報告しませんでした。

<a id="what-does-verified-check-and-what-can-it-not-tell-me"></a>

### `verified` は何を確かめ、何がわからないのですか？

`verified` は、ファイルから測れることを対象にします。どのツールも出力を測り直します。probe（ファイルが開けるか、長さ、コーデック、サイズ、フレームレート）と、ツール自身の約束です。たとえば `loudness.py` や `export.py` のあとのラウドネスとトゥルーピーク、頼んだ長さとの比較、`cut.py`、`join.py`、`export.py` ではストリームの数、映像と音声の終わる位置、すべてのストリームの両端がデコードできるか。`check.py` はファイルをプラットフォームの制限で評価します。読めない値はその手順を `not_measured` として失敗にし、合格にはしません。

結果が正しく見えるか、正しく聞こえるかはわかりません。そして結果がそう言います。書き出すツールはすべて、測らなかった性質を `unverified` に並べます。たとえば `picture_content`（フレームに何が映っているか）、組み直したあとの `subject_framing`、字幕とタイトルの `legibility`、測らなかったところの `rendered_placement`（焼き込んだ字幕、重ね合わせ、グラフィックスのテンプレートは描いた `placement` の箱を報告します。`render.py` は報告しません）、色の変換のあとの `grade_look`、無音のカットのあとの `removed_span_content`（取り除いた区間に話し声があったか）、`mix_balance`、`lip_sync`。これらは `look.py` でフレームを見て（コンタクトシート、またはプラットフォームの UI の部分を示す `--safe`）、結果が示すところを聞いてください。`silence.py` はすべてのカット点のレベルを並べ、`cut_warnings` は息や語尾にかかったかもしれないカットを名指しします。

GIF 以外の 1 ファイルの動画の納品では、あるはずの映像や音声のストリームが無い、映像のコーデック（編集用のマスターではプロファイルとピクセル形式も）、寸法、固定のフレームレートがプリセットと違う、長さやファイルサイズの上限を超える、のどれかで呼び出しが失敗します。
書き出したファイルは調べるために残ります。プラットフォームのプリセットがラウドネスを決めているとき、ラウドネスの検査に失敗すると書き出しは確認済みにならないので、呼び出し側がそろえ直すかやり直すかを決められます。

`check.py --content` は、該当するストリームがあるところで、黒いフレーム、止まった映像、閃光、落ちたり繰り返されたりしたフレーム、無音、音切れを探します。測れなかった性質の検査は WARN の行を見てください。
納品テンプレートは、既定で書き出したファイルにこれらの検査を行います。テンプレート 1 つの書き出しは、検査の段に達したとき `check.checks` に行を含めます。ドライランは `check_dry_run` を記録し、`check` は null のままです。実際の検査はデコードの時間を足します。意図した例外には、`--write-project` でテンプレートを埋め、書き出す前にプロジェクトに `"check": {"platform": "...", "content": false}` を書きます。検査に失敗したあとは、新しい出力を選ぶか、残ったファイルを意図して置き換えるなら `--overwrite` を渡します。JSON の `commands` は書き出しの FFmpeg のコマンドの行を記録します。テンプレート 1 つの書き出しは、内容の検査のコマンドを `check.commands` に並べます。SNS パックは出力ごとの判定を報告します。個々のファイルの行とコマンドをすべて見るには、そのファイルに `check.py FILE --platform NAME --content` を実行します。
別々の収録には、`sync.py` が音声のずれを測ります。ズレ（ドリフト）の測定も頼むなら `--fix-drift` を使います。短い収録や確からしさの低い収録では測れないことがあります。
口の動きと音のずれは、納品するファイルを見て聞いて確かめてください。

実際の書き出しで映像をプリセットのフレームに収めるとき、測定がうまくいけば `picture` がパッド、ぼかしの塗り、クロップの矩形を示します。失敗すれば、レポートは理由つきで `measured: false` を持ちます。プロジェクトの書き出しは、収める段と書き出しの段のレポートを `stage_pictures` に、最終のフレームのレポートを、あれば `picture` に持ちます。ドライランはどちらも省きます。

コンタクトシートは 1 ファイルを見渡すものです。カットの最初のフレームを見るには、頼んだ素材の位置を出力の始まりの隣に置きます。
`python3 scripts/look.py source.mp4 --at 12.5 --compare cut.mp4 --compare-at 0 -o start.png`。
PNG を開いて 2 つのフレームを見比べます。カットが複数あるときは、両方の時刻のフラグを繰り返して、素材のイン点と出力での位置を組にします。

<a id="how-do-i-finish-a-vertical-crop-for-reels"></a>

### Reels 用の縦型のクロップはどう仕上げますか？

1920×1080 の素材では、下の最初のコマンドが中央を **608×1080** にクロップします。
Reels のプリセットがそれを **1080×1920** の納品のフレームに拡大し、必要なら音声を補正します。納品全体を 1 つのプロジェクトで行うには `render.py --template reels` を使います。

```bash
python3 scripts/fit.py source.mp4 --aspect 9:16 --fit crop -o vertical.mp4
python3 scripts/export.py vertical.mp4 --preset reels -o reels.mp4
python3 scripts/check.py reels.mp4 --platform reels
```

書き出しが `loudness` のブロックを返すとき、`lufs` は書き出したファイルの測定値で、測れなければ `null` です。`loudness.normalized` は書き出しが補正したかを記録します。`loudness.ok` は目標を評価できれば true か false、できなければ `null` です。4.0.0 からは、プラットフォームのプリセットは既定で外れを補正します（`--no-normalize` は 3.x と同じく測って報告するだけ）。`--no-normalize` のときは、警告にある `loudness.py` のコマンドを使ってください。
無音のトラックは、レベルを補正する前に使える素材の音声が必要です。

<a id="are-silence-removal-and-captions-stable"></a>

### 無音の削除と字幕は安定していますか？

いちばん使われているツールで、プルリクエストごと、`main` への push ごとに、Linux、macOS、Windows で、FFmpeg 6.1 から 9 でテストしています。間がわかっている 20 のテストファイルで、`silence.py` は 1 つも見逃さず、残った無音は最大 1 ms でした（[実際の映像でのテスト](#tested-on-real-footage) を参照）。カットは前後に `--margin` 秒の余白を残し、既定は 0.2 秒です。語尾が消えていく話し手には 0.3 秒に上げてください。`--speech-aware` は文の中の短い息つぎを残します。フィラーは測った単語の時刻（`--words` か手元での `--transcribe`）からだけ取り除き、推測はしません。`--timemap` は、残した区間と取り除いた区間が素材と出力のどこにあるかを書き、字幕の時刻を合わせ直すのに使えます。`--threshold` を高くしすぎて息や弱い語尾に切り込むと、結果はそのカットで警告します。

`caption.py` は SRT/ASS を焼き込むか、切り替えられるトラックとして入れ、プラットフォームのセーフエリアに大きさを合わせ、その文字を含むフォントを選びます（日本語、中国語、韓国語、アラビア語、タイ語、ヒンディー語など）。FFmpeg の `subtitles` フィルター（libass）が必要で、このビルドにあるかは `doctor` が報告します。配置と読みやすさは `unverified` に並ぶので、納品の前にコンタクトシートを見てください。文字起こしはあなたが入れた手元のエンジンで動き、初回の実行でモデルをダウンロードすることがあります。

<a id="vietnamese-captions"></a>

#### ベトナム語の字幕

ベトナム語のフォントの対応は `doctor --json` → `fonts.scripts.vi` で確かめます。
見直した UTF-8 の字幕を焼き込むには `caption.py input.mp4 --srt vi.srt --lang vi` を使います。
フォントの検索は、ラベルの無い字幕でもよく使われるベトナム語の声調記号を見分けます。
手元での音声認識には
`caption.py input.mp4 --transcribe --lang vi --engine faster-whisper --model base` を使います。
多言語の Whisper のモデルを使い、納品の前に文字起こしを見直してください。
ベトナム語の回帰テストは、フォントの選択と SRT からの焼き込みを対象にしています。

<a id="which-engine-provides-word-timestamps-for-karaoke"></a>

### カラオケの単語の時刻はどのエンジンが出しますか？

`caption.py --transcribe --karaoke` では、音声認識エンジンがハイライトのための単語の時刻を出します。`--engine auto` では、条件に合う英語の話し声に Parakeet を先に使うことがあります。auto は Whisper のエンジンを whisper.cpp、faster-whisper、OpenAI Whisper の順に選びます。エンジンの失敗で自動の選択が止まることがあります。たとえば言語がわかっていて、whisper.cpp が単語の時刻を出せなかったときです。エンジンをはっきり選ぶには `--engine` を、モデルを選ぶには `--model` を使います。選んだモデルを初回の使用時にダウンロードするエンジンもあります。whisper.cpp にはローカルのモデルファイルが必要です。

Whisper の起動時の確認とエラーは、`doctor --json` を実行して `speech_engines` を見てください。faster-whisper の項目は、読めればインストールされている PyAV のバージョンを含みます。起動時の確認はモデルを読み込まずに行います。モデルがあるかと単語の時刻は、文字起こしをするときに確かめます。

<a id="how-well-does-hdr-to-sdr-work-and-what-should-i-watch-for"></a>

### HDR から SDR への変換はどのくらいうまくいき、何に気をつければよいですか？

`color.py --to-sdr` は PQ（HDR10）、HLG、iPhone の Dolby Vision 8.4 を、本物のトーンマッピング（`zscale` と `tonemap`、既定は `hable`。`--tonemap` で `mobius`、`reinhard`、`clip`、`linear`、`gamma`）で SDR BT.709 に変換します。SDR の伝達特性の BT.2020 の映像は色域の変換だけです。気をつけることは 4 つです。

- `zscale`（libzimg）が必要です。素の Homebrew の `ffmpeg` には無いので、`ffmpeg-full` を使ってください（keg-only です。`PATH` に置く方法は [インストール](README.ja.detail-install.md#install) を参照）。あるかどうかは `doctor` が報告します。
- `--peak`（既定 1000 nits）は PQ の素材のいちばん明るいレベルで、それが SDR の白になります。素材がマスタリングされた明るさ（MaxCLL かマスタリングのピーク）に合わせてください。高すぎると映像が暗くなり、低すぎるとハイライトが飛びます。HLG のピークは常に 1000 nits なので、`--peak` は使いません。
- トーンマッピングは判断で、結果もそう言います（`unverified` の `grade_look`）。`look.py` でフレームを比べ、肌や空がおかしければ別の `--tonemap` を試してください。
- どこでも再生できればよいだけの HDR の素材は、変換しなくてよいかもしれません。`--strip-dovi` は iPhone のクリップから Dolby Vision のレイヤーを取り除き、HLG の映像をストリームコピーで残します。

<a id="how-does-ffmpeg-skill-compare-with-remotion"></a>

### ffmpeg-skill と Remotion はどう違いますか？

ffmpeg-skill は、手元にある映像を、このマシンで、フラグが機械の読める契約（`contract --json`）になっている FFmpeg のツールで編集します。Remotion は React のコンポーネントから映像を描きます。2 つは補い合います。このリポジトリは Remotion を呼ばず、Remotion が書いたファイルはふつうの入力です（`probe.py`、`cut.py`、`fit.py`、`export.py`、`check.py`）。[`remotion-ffmpeg-skill`](https://github.com/kajisho5/remotion-ffmpeg-skill) が 2 つをつなぎます。このリポジトリで映像を測り、その測定から Remotion でグラフィックスを描き、またこのリポジトリで結果を確かめて届けます。両方を入れてください（`npx ffmpeg-skill`、続けて `npx remotion-ffmpeg-skill`）。ほかのスキルと同じく、依存は一方向です。あちらがこのツールを呼び、こちらからあちらを呼ぶことはありません。HyperFrames は HTML から映像を描くもので、同じ種類の隣人です。それが書くファイルもふつうの入力です。

<a id="does-it-validate-the-filter-graph-before-running"></a>

### 実行の前にフィルターグラフを検証しますか？

しません。`--dry-run` は書き出すツールが動かす ffmpeg のコマンドを表示し、ffmpeg を起動しないので、ffmpeg がそのフィルターグラフを解析することはありません。存在する入力をツールが調べるときは、ffprobe はやはり動きます。`--overwrite` を渡さない限り、既存の出力は ffmpeg の前に断ります（`kind: input`）。入力と同じファイルの出力はどちらでも断ります。メディアファイルは書かれず、`verified` は false です。`--plan FILE` は計画の JSON を書きます。まだディスクに無いパスは測りません。probe は仮のもの（0×0、長さ 0）なので、そこから取った数は測定ではありません。計画は結果の約束ではありません。`cut.py` のストリームコピーの計画は、実際の実行でまだ再エンコードされうる理由を `possible_reencode_reason` で名指しします（`tolerance`: コピーがどこに着地するかは書き出したファイルで測ります）。実際の `render.py` の実行は自分のドライランから始まるので、ある段がビルドに無いフィルターやエンコーダーを必要とするためにそのドライランが断られたら、実際の実行も最初の段がエンコードする前に同じように断られます。測るツール（`probe`、`check`、`sync`、`multicam`、`scenes`、`cropdetect`、`report`、`silence`、`loudness`、`stabilize`）は測定を行い、作るもの（成果物）だけを飛ばします。`--transcribe` 付きの `silence`（`--filler` か文のフラグと一緒に）は音声認識エンジンも動かし、モデルをダウンロードすることがあります。`overlay` は、複数行の `--text` を 1 行ずつ描く FFmpeg 8.0、8.0.1、8.1.0 では、その行を生成したフレームの上に 1 つの drawtext で測ります。`--auto-chapters` 付きの `metadata` と `--snap beats` 付きの `cut` は測定のために入力をデコードし、`render` と `batch` は各段や各手順をそれぞれのドライランとして動かすので、測る段は存在する入力を測ります。実際の実行でキャッシュから出す段や項目は動かしません。実際の実行も動かさないからです（`render` の `cache.would_hit`、`batch` の行の `cached: true` と、それを保存した実行が測って確かめたこと）。`verify` は `--dry-run` を受け付けて無視します。手順は動き、文書は `dry_run: false` と言います。`--plan FILE` はそのドライランを書き留めたものです。予定した argv、コマンドの行、存在する各入力の指紋（サイズと、最初と最後の 8 MiB の sha256）。`render.py` と `verify.py` は `--plan` を断ります。`render.py FILE` は、その指紋がまだ合うときだけ計画を実行します（合わなければ、各入力の期待した指紋と実際の指紋を `error.details` に入れて断り、`<plan>.audit.jsonl` に記録します）。記録した ffmpeg の行を実行するのではなく、予定した argv でツールをもう一度動かします。その実行での `--dry-run` は表示するだけです。`doctor` は、契約が名指しするフィルター、エンコーダー、ビットストリームフィルターがこのビルドにあるか（`ffmpeg -filters`、`-encoders`、`-bsfs`）と、どのフォントが入っているかを報告します。その一覧に名前があっても、このコマンドが組むグラフを確かめたことにはならず、GPU のエンコーダーが並んでいても、エンコードが成功したことにはなりません。

<a id="can-it-remove-burned-in-subtitles-or-logos"></a>

### 焼き込まれた字幕やロゴを消せますか？

位置がわかっていて、クリップ全体でじっとしている矩形なら、`redact.py --mode delogo`（ffmpeg の `delogo` フィルター）で周りの映像から埋められます。これは 1 px の縁を混ぜるもので、インペインティングではありません。動くロゴや、位置の変わる焼き込み字幕は対象外です。同じわかっている箱を、`--mode blur` や `--mode pixelate` で隠すこともできます。3 つとも箱を見つけはしません。`delogo` は箱がフレームの内側に 1 px 以上入っている必要があり、8 ビットの YUV しか補間しないので、HDR や 10 ビットの素材は `color.py --to-sdr` までは断ります。

<a id="does-it-auto-track-faces-or-subjects-for-reframing"></a>

### 組み直しのために顔や被写体を自動で追いますか？

追いません。`fit.py --fit crop` は固定の窓を 1 つ残し、`--crop-x` と
`--crop-y` を渡さなければ中央です。顔や被写体を追うものはありません。動く被写体を追うには、動くところでクリップを分け（`cut.py`）、区間ごとに `--crop-x` を与え、`join.py` でつなぎます。輝度の動きや輪郭の細部が残す窓の外に出た、サンプルした瞬間は `crop_check.review_points` で確かめます。1 つを見るには、示された
`output_time_estimate` で `look.py OUTPUT --at TIME` を使います。`fit.py --rect` は渡した矩形を切ります。
`cropdetect.py --motion-centre` は秒ごとに動きがどこにあったかを報告します。`sphere.py` は
360 度の視野をあなたが向けたところに向けます。被写体の収まりは、やはり目で確かめる必要があります。

<a id="does-it-encode-on-the-gpu"></a>

### GPU でエンコードしますか？

ツールが実際に使う GPU のエンコードの経路は、Apple Silicon の上の Apple VideoToolbox（h264、hevc、prores）と、macOS 以外の NVIDIA NVENC（`h264_nvenc`/`hevc_nvenc`。SDR だけで、HDR のソースは CPU のまま）です。`--hw` はその呼び出しでそれを頼みます。`FFMPEG_SKILL_HW=1` は、`export.py` の納品プリセット以外の再エンコードするすべてのツールで既定にします。プリセットは自分で `--hw` を受け取ります（プロジェクト全体なら `render.py --hw`）。AV1 は SVT-AV1 のままです。QSV、VAAPI、AMF は、ffmpeg のビルドに組み込まれていれば `doctor --json` の `gpu_encoders` が報告しますが、それでエンコードするツールはありません。明示しないと使わないという決まりの例外は 1 つのビルドだけです。`libx264` も `libx265` も無く、`h264_videotoolbox` か `hevc_videotoolbox` があるビルドでは、そうしたエンコードは `--hw` なしで VideoToolbox を使い、結果は `hw.source` が `"auto"` だと言います。`--no-hw` なら CPU のエンコーダーを頼めます。ハードウェアやドライバーが断った GPU の作業は CPU で再エンコードし、結果がそう言います（`hw.fallback`）。GPU のエンコードは、CPU のエンコードと同じではないという `notes` の行を足します。

<a id="ffmpeg-compatibility"></a>

## FFmpeg との互換性

ツールには FFmpeg 6.1 以上と Python 3.10 以上（標準ライブラリだけ）が必要です。3.0.0 で FFmpeg 5.x と Python 3.9 の対応をやめました。どのツールも、バージョンが 6.1 より古いと読める `ffmpeg`/`ffprobe` を断り（`kind: missing_tool`、`error.reason: ffmpeg_unsupported`。バージョンがリリース番号でない git のビルドは断りません）、`doctor` は対応外の FFmpeg や Python を `unsupported` に並べて `ok: false` にします。CI がプルリクエストごとに実際に動かしているのは、FFmpeg 6.1（Ubuntu 24.04 の apt）、7.1（Debian trixie の apt）、8.x（macOS の Homebrew）、9.x（Windows の gyan.dev）、8.0.1（Ubuntu 26.04 の apt）で、Python は 3.10 と 3.13（対応範囲の両端）です。機能のパーサーは、次のビルドの一覧に対して動かしてあります。

| FFmpeg | `-filters` の行の並び | 出どころ |
|---|---|---|
| 6.1.1 | フラグが 3 文字: `..C acompressor A->A` | Ubuntu 24.04 の apt、取得したもの |
| 7.1.x | 6.x と同じ | CI のコンテナの Debian trixie の apt（と tests/ の作った試験データ） |
| 8.1.2 | フラグが 2 文字: `TS aap AA->A`、3 文字の凡例、`------` の区切り | macOS の CI ランナーの Homebrew、取得したもの |
| 9.0.1 | 8.x と同じ、CRLF | Windows の CI ランナーの gyan.dev のビルド、取得したもの |

FFmpeg 8 は `ffmpeg -filters` のフラグの列を短くしました。古い幅に合わせたパーサーは FFmpeg 8 では何にも一致せず、「何も一致しない」を「何も入っていない」と読めば、すべてのフィルターを無いと報告します。0.9.0 が macOS と Windows でしたのがそれです。0.9.1 からは行を入出力の指定（`A->A`、`AA->A`、`|->V`、`N->N`）で見分けるので、フラグの幅、凡例、区切りは関係なく、それでも読めない一覧は `missing` ではなく `unknown` になります。取得した一覧は出どころとともに [tests/fixtures/](tests/fixtures/README.md) にあり、CI は各ランナーの一覧と `doctor --json` を成果物としてアップロードするので、新しい並びは問題になる前に見えます。

<a id="tested-on-real-footage"></a>

## 実際の映像でのテスト

**何をどこでテストしているか。** 契約とテスト一式（`tests/test_contract.py`、
`tests/test_all.py`。これはツールのグループごとに 1 つのモジュール、`test_analysis.py`、
`test_editing.py`、`test_audio.py`、`test_picture.py`、`test_delivery.py`、
`test_orchestration.py`、`test_accel.py`、`test_asr.py`、`test_cut_copy.py` を、`tests/_fixtures.py` の共通の映像の上でまとめます）は、プルリクエストごとに Linux、macOS、Windows で動きます。ただし [Development（英語）](README.md#development) に挙げた、POSIX のシムを使う一部のテストを除きます。実機のメディアのコーパス
（`tests/corpus.py`）は Linux と macOS で動かしました。コーパス全体を Windows ではまだ動かしておらず、メンテナー以外の人によるインストールもそこではまだ再現されていません。[issue #143](https://github.com/kajisho5/ffmpeg-skill/issues/143) が両方を追っています。下の数字は、すべての OS のすべての種類のファイルについての主張ではなく、Linux（と、書いてあるところでは macOS）で測ったものとして読んでください。

| 結果 | 測定 |
|---|---|
| **92 / 92** | 10 ファイルの実機のコーパス（GoPro、DJI、Dolby Vision を含む iPhone、Android の画面録画、HDR10、24p、Tears of Steel）での検証の手順、0.8.0、手元の ffmpeg 6.1 |
| **40 / 40 が 10 ms 以内** | `sync.py` のずれの検出。実際の会話と音楽で、±30 秒のずれに音量、ノイズ、EQ の変化を加え、120 秒の窓（最大の誤差 1.1 ms）。60 秒の厳しい窓では 95 % が 10 ms 以内で、5 つの外れのうち 4 つは確からしさで印が付きました（3.8.8 以前の確からしさ。2 位の候補の扱いが変わってからは測り直していません） |
| **見逃した間は 0** | `silence.py`、間がわかっている 20 のケース、残った無音は 1 ms 以下 |
| **F1 0.97** | `scenes.py`、1 テイクどうしの間の 53 のハードカット、既定のしきい値で適合率 0.95、再現率 1.00 |
| **サンプル単位で正確** | WAV、FLAC（44.1 kHz）、AAC → WAV での `cut.py --accurate`。WAV のストリームコピーは 2 ms 以内。AAC の出力はエンコーダーの前置きの +21 ms で、`codec_frame` として報告します（0.9.1） |
| **72 / 72** | 24 のプロンプト（英語の編集 12、日本語 8、断らなければならないもの 4）を 3 回ずつ、独立したモデルが採点したエージェントの実行: 振り分け、正直な断り、利用者の言語が 72/72、報告の形が 71/72、映像が変わったときの目での確認が 24/24（0.8.4） |

エージェントの評価の版ごとの記録（0.9.1 から 1.18.3 までの各回の行）は、英語版の [README.md](README.md#tested-on-real-footage) の同じ表にあります。数字と注記が多く、版ごとに英語の評価の結果のファイル（`evals/results/`）を指しているので、訳さずに英語のままにしています。

```bash
python3 tests/corpus.py --fetch --verify     # 約 1.4 GB をダウンロードしてから検証（4K では遅い）
python3 tests/bench_sync.py --cases 100
python3 tests/bench_silence.py
python3 tests/bench_scenes.py
```

ベンチマークは `tests/bench_*.py`、エージェントの評価は [evals/](evals/)、回ごとの結果は `evals/results/` にあります。同じ依頼をスキルありとなしで、モデルとリリースごとに比べた結果は [ベンチマークのページ](docs/benchmark.md) にあり、`benchmarks/results/` から作ります（`python3 benchmarks/run.py MODEL --arm skill|raw`）。

<a id="captions-on-a-phone-capture-and-a-2997-control"></a>

### スマートフォンで撮った素材と 29.97 の対照での字幕

`tests/caption_delivery.py`（#729）は、始まり近く、中ほど、終わり近くに 3 つのキューを置いたクリップで `cut.py --accurate`、`caption.py --mode mux`、`export.py --preset copy` を動かし、納品したキューを 1 つずつ頼んだものと比べます。開始が納品のフレーム 1 つ以内か、画面に初めて出るフレームが 1 フレームより遅れないか、終わりが `--min-duration` の与えた終わりと合うかです。素材の出どころと ffprobe のパケットの時刻、各段階のサンプルレート、カットが選んだ CFR の格子、納品の長さを記録します。自分で作る 30000/1001 の CFR の対照を必ず動かします。[その報告](docs/caption-delivery/cfr-30000-1001-control.md)（600 秒、FFmpeg 6.1.1）は合格で、0.4 秒の最後のキューは既定の最小値で 1 秒に延びています。このリポジトリにスマートフォンの映像は入っていません。自分の素材を確かめるには、ファイルを置いたまま次を実行します。

```bash
python3 tests/caption_delivery.py ~/Movies/IMG_0001.MOV --report-dir ~/caption-report
# or: FFMPEG_SKILL_PHONE_CAPTURE=~/Movies/IMG_0001.MOV python3 tests/caption_delivery.py --report-dir ~/caption-report
```

素材は読むだけです。カットしたもの、字幕を付けたもの、納品したものは一時フォルダに置き、あとで消します（`--work DIR` なら残します）。確認が 1 つでも失敗すれば終了コードは 1 です。報告はファイルの名前と、メーカー、機種、ソフトウェアのタグを示します（場所は示しません）。共有する前に読んでください。実際の VFR のスマートフォンの素材は、まだここでは動かしていません。

<a id="a-one-hour-recording"></a>

### 1 時間の収録

2.17.0（2026-10-25）で、60 分の 1080p30 の H.264 のファイル 1 本（4.3 GB、AAC モノラル 48 kHz、
合成した `testsrc2` の映像とトーン）で測りました。マシンは 2.1 GHz の 4 vCPU の Xeon、FFmpeg
6.1.1、Linux で、各ツールを単独で動かしました。分析の行は 1 時間全体を読みます
（`silence.py`、`scenes.py`、`check.py` は 3600 秒と報告します）。編集と書き出しの行は、そこからストリームコピーで切り出した 10 分の区間を使い、最後の行は 1 時間全体です。

| 手順 | 実時間 | 注記 |
|---|---|---|
| `probe.py` | 0.3 秒 | |
| `silence.py --list` | 14 秒 | 音声のデコード 1 回 |
| `loudness.py --measure-only` | 66 秒 | |
| `look.py`（コンタクトシート） | 97 秒 | |
| `scenes.py` | 241 秒 | |
| `check.py --platform youtube --content` | 308 秒 | 行は `dropouts` も含め、1 時間全体を対象にします |
| `cut.py`、10 分のストリームコピーの区間 | 2.4–4.4 秒 | 再エンコードなし |
| `join.py`、10 分の区間 2 つ | 624 秒 | `join.py` はクロスフェードとそろえのために既定で再エンコードします（合っているクリップには `--copy` でしません） |
| `export.py --preset youtube`、10 分の区間 | 514 秒 | 既定の `medium` のプリセットで実時間のおよそ 1.2 倍 |
| `export.py --preset youtube --fast`、同じ区間 | 162 秒 | `veryfast` で実時間のおよそ 3.7 倍 |
| `export.py --preset youtube`、1 時間全体 | 1802 秒で強制終了 | 既定の 1800 秒の `--timeout` で `kind: timeout`（下記） |

**1 時間全体の再エンコードは、既定の `--timeout` に収まりません。** 上限は ffmpeg の呼び出し 1 回あたり
1800 秒です。このマシンでは、1 時間全体への `export.py --preset youtube` は 1802 秒で `kind: timeout`（終了コード 124）として終了させられ、何も書かれませんでした。10 分の区間の速さなら約 50 分かかったはずです。1 時間全体の `join.py` は上限ぎりぎりになるでしょう。エラーメッセージは直し方を名指しします。長いマスターには `--timeout 0`（上限なし）かもっと大きな値、または `--fast` を渡します。`--fast` は測った速さで 1 時間をおよそ 16 分で処理します。分析のツールとストリームコピーのカットは上限よりずっと下です。

<a id="plan-a-long-edit-or-batch"></a>

### 長い編集や一括処理を計画する

1. マスターを調べ、見直し用の軽いコピーを 1 つ作ります。
   `python3 scripts/proxy.py master.mp4 --width 640 -o review.mp4`。
   最終のカットにはマスターを使い、選んだ境界はマスターのタイムラインで確かめます。
2. ファイル全体の分析は一度だけ行い、結果を保存します。たとえば
   `python3 scripts/silence.py master.mp4 --list --json > silence.json` は、
   見直す区間を並べます。選んだ区間を `cut.py --segments` に渡します。納品が選んだ素材だけを使うなら、
   組み直し、字幕、効果の前に切り詰めます。
3. 代表的な区間を最終の解像度、コーデック、品質で時間を測り、書き出しのタイムアウトを決めます。ツールとその FFmpeg の子プロセス全体のピークのメモリーを見てください。一括処理では `--jobs 1` から始め、同じサンプルで処理量が上がり、ワークステーションのメモリーに余裕があるときだけ `--jobs 2` に上げます。同時に動くエンコードはそれぞれ自分のデコーダー、フィルターのバッファー、エンコーダーのスレッドを持ちます。並列の一括処理は、項目全体で 1 つのタイムアウトを分け合います。
