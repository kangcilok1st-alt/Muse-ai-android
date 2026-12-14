# Lemo-Opuscar 授权细节

`README.zh-CN.md`「授权」一节的详细说明。

**LemoLab × Claude Opus 5.5** 出品。

哪个文件适用哪种协议，以 [`LICENSE`](LICENSE) 为准；各协议全文在 [`LICENSES/`](LICENSES)，[`REUSE.toml`](REUSE.toml) 按文件逐一列出同样的规则。简单说：

- **代码**：[MIT 协议](LICENSES/MIT.txt)。`core/`、`tools/`、`styleboard/` 里的代码，`plugin/` 里的脚本，各样片的代码，以及随这些代码一起的数据、配置和 `CREDITS`（像素小人录屏的代码画出的 Clawd 和 Claude 应用界面不在此授权内，见 [`LICENSE`](LICENSE)）。
- **文档**：[CC BY-NC 4.0](https://creativecommons.org/licenses/by-nc/4.0/deed.zh-hans)。全部 Markdown 文件（各风格的 `STYLE.md`、`DEMO.md`，各份指南 `AGENTS.md`、`DIRECTOR.md`、`TECHNIQUE.md`、`MY-STYLES.md` 等）和生图提示词。可以非商用地转载和改编；须署名 **Lemo-Opuscar by Lemomo (LemoLab)**，附本仓库链接和协议链接，改动过的须注明。在这个协议之外，我们另外给你和与你一起做这支片子的人（员工、外包、客户）一项全球范围、免版税、非独占、不可撤销的许可：为了做自己的片子（商用片、给客户做的片子都算）阅读、照做、复制和改编这些文档，并把文档或改编后的版本放进你为这支片子交付的项目文件；把风格改成你自己的风格也算在内（[改成你自己的风格](README.zh-CN.md#改成你自己的风格)）。这项额外许可不包括在上述人员和交付文件之外把文档或改编后的版本分享给别人，也不包括出售。除此之外的任何商用（比如出售这些文档，或把它们整体、部分或改编后放进以商业利益为目的的产品或服务，不论收不收费）都需要商用授权：请发邮件到 [lemomo.studio@gmail.com](mailto:lemomo.studio@gmail.com)。
- **样片视频及其海报、静帧、字幕，以及由样片做成的图片**（`styles/`、`docs/`、画廊页和 Releases 中的）：[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/deed.zh-hans)。项目有权授权的部分可依据该协议转载、改编和商用。须署名 **Lemo-Opuscar by Lemomo (LemoLab)**，附本仓库链接和协议链接，改动过的须注明。其中的第三方影像、照片、卫星图、音乐和地图沿用各自的授权（见该片的 `CREDITS`）；OPUSCAR 98、感谢片和像素小人录屏（Mascot Screencast）里的 Clawd 是 Anthropic 的角色，不在此授权内；片中出现的第三方产品界面、名称和 logo（比如像素小人录屏里 Anthropic 的 Claude 应用界面）也不在此授权内（见 [`LICENSE`](LICENSE)）。
- **两种外部贡献的风格**：条款相同，作者已书面同意，商用授权也包括在内。署名时连作者一起写：*Memphis Diorama by EianLu, in Lemo-Opuscar by Lemomo (LemoLab)*、*Crayon World 3D by 2nd1st, in Lemo-Opuscar by Lemomo (LemoLab)*。
- **你用本库做出的片子**：归你自己，可以商用，无须署名（愿意写一句「用 Lemo-Opuscar 制作」我们会很高兴）；片子里用到的第三方素材（比如 CC BY 的采样）沿用各自的条款。
- **第三方素材**：沿用各自的授权：`core/fonts/` 里的字体（OFL）、`core/assets/polyhaven/` 里的 Poly Haven 模型和贴图（CC0）、工具包下载的采样库（见 [`core/audio/INSTRUMENTS.md`](core/audio/INSTRUMENTS.md)），以及各样片里的影像、照片、数据、地图和音乐（见各样片的 `CREDITS`）。`REUSE.toml` 记录文件级授权信息。复用前请核对原始来源的许可条件。
- **有六段配音不在 CC BY 4.0 范围内**：黑板粉笔（Chalkboard）、电路板（Circuit Board）、桌面卡片穿梭（Tabletop App Flythrough）、等距小人场景（Isometric People Scene）、刮版画长镜头（Scratchboard Long Take）的旁白（微软 Edge TTS，在线服务），以及电视新闻包装（Broadcast News Package）的旁白（豆包 TTS，受火山引擎条款约束）。它们不适用上面的授权：请不要把配音抽出来或用到别的作品里。复用旁白须依据对应服务条款或另行取得许可，整片分享也适用这一要求。你自己的片子请用 Kokoro（默认）或你有权使用的声音。

**商用授权**覆盖书面协议载明的库版本及之后的版本，以我们有权授权或获授权许可的部分为限。第三方素材、工具下载或调用的模型和软件、六段配音、Clawd、第三方界面、名称和 logo、片中重现的第三方作品元素（如 OPUSCAR 98 里的电影场景）、真人的肖像、姓名和声音、引用的第三方文字以及所有商标都不在内，协议里逐项列明。

> [!NOTE]
> **2.0.0 的授权变化。** 从 2.0.0 起，我们用 Claude Fable 5.2 全面更新了风格库，更新后的文档（风格提示词、指南）改用 CC BY-NC 4.0：可以非商用地分享和改编，也可以用来做你自己的片子，商用片也一样；除此之外的商用需要商用授权。代码仍是 MIT，用本库做出来的片子归你，商用也可以。2.0.0 之前已发布的版本（包括已有的 fork）仍按原来的协议。
>
> 为什么改：有人把风格库打包进收费产品出售。改授权是为了让它对所有人保持免费：谁都可以用，可以把任何风格改成自己的，也可以拿它二次开发、做别的项目，只要不商用、注明出处。代码、旧版本和你做的片子都不受影响。

你在自己片子里使用的素材由你负责。
