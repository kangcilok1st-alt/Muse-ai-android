# AGP 9.0 — deprecated, removed DSL and APIs (detail)

Detail for `agp-9-0-0-release-notes.md`. Open when a build or plugin
references an old `android`-block API, DSL member, or variant API and you
need its exact replacement.

## Deprecated APIs blocked by the new DSL

| Deprecated API in the `android` block | Function | Replacement |
|---|---|---|
| `applicationVariants`, `libraryVariants`, `testVariants`, `unitTestVariants` | Extension points for plugins | [`androidComponents.onVariants`](https://developer.android.com/reference/tools/gradle-api/9.0/com/android/build/api/variant/AndroidComponentsExtension#onVariants(com.android.build.api.variant.VariantSelector,kotlin.Function1)), e.g. `androidComponents { onVariants() { variant -> variant.signingConfig.enableV1Signing.set(false) } }`. No direct replacement for every previous API; [file an issue](https://developer.android.com/studio/report-bugs) for uncovered use cases. |
| `variantFilter` | Disable selected variants | [`androidComponents.beforeVariants`](https://developer.android.com/reference/tools/gradle-api/9.0/com/android/build/api/variant/AndroidComponentsExtension#beforeVariants(com.android.build.api.variant.VariantSelector,kotlin.Function1)), e.g. `androidComponents { beforeVariants(selector().withBuildType("debug").withFlavor("color", "blue")) { variantBuilder -> variantBuilder.enable = false } }` |
| `deviceProvider`, `testServer` | Custom test environments | [Gradle-managed devices](https://developer.android.com/studio/test/managed-devices) |
| `sdkDirectory`, `ndkDirectory`, `bootClasspath`, `adbExecutable`, `adbExe` | SDK components for custom tasks | [`androidComponents.sdkComponents`](https://developer.android.com/reference/tools/gradle-api/9.0/com/android/build/api/dsl/SdkComponents) |
| `registerArtifactType`, `registerBuildTypeSourceProvider`, `registerProductFlavorSourceProvider`, `registerJavaArtifact`, `registerMultiFlavorSourceProvider`, `wrapJavaSourceSet` | Obsolete generated-source handling for Android Studio; stopped working in AGP 7.2.0 | No direct replacement |
| `dexOptions` | Obsolete `dx` settings; no effect since AGP 7.0 (`d8` replaced `dx`) | No direct replacement |
| `generatePureSplits` | Configuration splits for instant apps | Built into Android app bundles |
| `aidlPackagedList` | AIDL files to package in the AAR as API | Still on [`LibraryExtension`](https://developer.android.com/reference/tools/gradle-api/9.0/com/android/build/api/dsl/LibraryExtension), not on other extension types |

## Removed DSL

- `AndroidSourceSet.jni` — was not functional.
- `AndroidSourceSet.wearAppConfigurationName` — embedded Wear OS support removed.
- `BuildType.isRenderscriptDebuggable` — was not functional.
- `DependencyVariantSelection` — replaced by `DependencySelection`, exposed as `kotlin.android.localDependencySelection`.
- `Installation.installOptions(String)` — replaced by the mutable `Installation.installOptions` property.
- Experimental, never-stabilized `PostProcessing` block.
- `ProductFlavor.setDimension` — replaced by the `dimension` property.
- `LanguageSplitOptions` — only for deprecated Google Play Instant.
- `DensitySplit` — use [App Bundles](https://developer.android.com/guide/app-bundle).

## Removed APIs

- `AndroidComponentsExtension.finalizeDSl` → `finalizeDsl` (on `DslLifecycle`)
- `Component.transformClassesWith` → `Instrumentation.transformClassesWith`
- `Component.setAsmFramesComputationMode` → `Instrumentation.setAsmFramesComputationMode`
- `ComponentBuilder.enabled` → `ComponentBuilder.enable`
- `DependenciesInfoBuilder.includedInApk` → `includeInApk`
- `DependenciesInfoBuilder.includedInBundle` → `includeInBundle`
- `GeneratesApk.targetSdkVersion` → `targetSdk`
- `Variant.minSdkVersion` → `minSdk`; `Variant.maxSdkVersion` → `maxSdk`; `Variant.targetSdkVersion` → `targetSdk`
- `Variant.unitTest` (not applicable to `com.android.test`) → `unitTest` on `VariantBuilder` subtypes extending `HasUnitTest`
- `VariantBuilder.targetSdk` / `targetSdkPreview` (not meaningful in libraries) → `GeneratesApkBuilder.targetSdk` / `targetSdkPreview`
- `VariantBuilder.enableUnitTest` (not applicable to `com.android.test`) → `enableUnitTest` on `VariantBuilder` subtypes extending `HasUnitTestBuilder`
- `VariantBuilder.unitTestEnabled` → `enableUnitTest` on those same subtypes
- `VariantOutput.enable` → `enabled`
- Deprecated, disabled `FeaturePlugin` and `FeatureExtension`
- Deprecated, disabled `BaseExtension.registerTransform` (only remained for compiling against latest AGP while targeting AGP 4.2 or lower)

API reference base: https://developer.android.com/reference/tools/gradle-api/9.0/
(8.13 equivalents under `.../gradle-api/8.13/`).
