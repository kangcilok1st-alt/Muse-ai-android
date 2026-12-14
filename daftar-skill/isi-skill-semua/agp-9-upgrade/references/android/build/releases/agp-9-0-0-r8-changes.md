# AGP 9.0 — R8 changes (detail)

Detail for `agp-9-0-0-release-notes.md`. Open when debugging keep rules,
Kotlin null-check stripping, retracing, or D8/R8 command-line use.

## `-processkotlinnullchecks`

New R8 option, mandatory argument, one of `keep`, `remove_message`,
`remove` (weakest to strongest). It processes Kotlin-compiler null checks
on `kotlin.jvm.internal.Intrinsics`: `checkNotNull` (1- and 2-arg),
`checkExpressionValueIsNotNull`, `checkNotNullExpressionValue`,
`checkReturnedValueIsNotNull` (2- and 3-arg), `checkFieldIsNotNull`
(2- and 3-arg), `checkParameterIsNotNull`, `checkNotNullParameter`.

- `keep` — checks unchanged.
- `remove_message` — each call rewritten to `getClass()` on the first
  argument: null check kept, message dropped. **This is the default.**
- `remove` — checks removed entirely.

Any explicit specification overrides the default; if specified multiple
times, the strongest value wins.

## Keep info no longer propagates to companion methods

Keep rules matching desugared interface methods previously transferred the
*disallow optimization* and *disallow shrinking* bits to synthesized
companion methods. From AGP 9.0 they do not, consistent with other
compiler-synthesized members.

This breaks the old `minSdk < 24` flow (compile library with
default/static/private interface methods to DEX with keep rules, compile
app with `-applymapping`, merge — which only worked with `-applymapping`
since *disallow obfuscation* was never transferred). Workaround:

1. Desugar the library to class files with `minSdk < 24`.
2. Compile the desugared artifact with R8 and rules keeping the interface
   methods on the companion classes.
3. Compile the app with the library on the classpath.
4. Merge app and desugared artifact.

Side effect: inner-class and enclosing-method attributes can no longer be
kept for anonymous/local classes inside interface companion methods.

## Source file attribute `r8-map-id-<MAP_ID>`

In AGP since 8.12.0. Default emitted source file changes from `SourceFile`
to `r8-map-id-<MAP_ID>` when retracing is required (obfuscation or
optimization enabled), so an obfuscated stack trace carries the mapping
file ID needed for retracing (supports
[automated retracing of stack traces in Logcat](https://developer.android.com/studio/releases/past-releases/as-otter-3-feature-drop-release-notes#logcat-retrace)).
`<MAP_ID>` is the full map hash, not the previous 7-character prefix.
A custom `-renamesourcefileattribute` still takes precedence.

ProGuard compatibility mode (`android.enableR8.fullMode=false`): the new
attribute applies only if `SourceFile` is *not* kept. To get the map ID,
remove `-keepattributes SourceFile` or migrate to R8 full mode.

## L8 minimized synthetic names

AGP 9.0 configures L8 (core library desugaring) so the DEX with `j$`
classes uses shortened synthetic names (numeric ID, e.g. `$1`) instead of
D8's `$$ExternalSynthetic…` names, which also encode the synthetic kind
(e.g. `Backport`, `Lambda`), saving string-pool space and DEX size.

## Removals

- `-addconfigurationdebugging`: support removed; compiler warns if used.
- Generating L8 keep rules from D8/R8: removed (only affects direct
  D8/R8 command-line/API users). Use `TraceReferences` instead.
  `D8Command.builder.setDesugaredLibraryKeepRuleConsumer`,
  `R8Command.Builder.setDesugaredLibraryKeepRuleConsumer`, and the
  `--desugared-lib-pg-conf-output` flag are gone.
