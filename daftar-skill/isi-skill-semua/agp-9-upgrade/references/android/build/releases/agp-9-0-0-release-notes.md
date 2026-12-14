# Android Gradle plugin 9.0 release notes

AGP 9.0 is a major release with API and behavior changes. To update to
9.0.1, use the [AGP Upgrade Assistant](https://developer.android.com/build/agp-upgrade-assistant);
it preserves existing behaviors where appropriate, so a project can move
to 9.0 before adopting all new defaults.

Agent skills for the upgrade: non-KMP apps use the
[AGP 9 upgrade skill](https://github.com/android/skills/tree/main/build-system/agp/agp-9-upgrade)
(Android skills repo); KMP apps use JetBrains'
[AGP 9 upgrade skill](https://github.com/Kotlin/kotlin-agent-skills/tree/main/skills/kotlin-tooling-agp9-migration).
See [Extend Agent Mode with skills](https://developer.android.com/studio/gemini/skills).

## Compatibility

Maximum supported API level: **36.1**.

|  | Minimum | Default |
|---|---|---|
| Gradle | 9.1.0 | 9.1.0 |
| SDK Build Tools | 36.0.0 | 36.0.0 |
| NDK | — | 28.2.13676358 (r28c) |
| JDK | 17 | 17 |
| Kotlin Gradle plugin (KGP) | 2.2.10 | 2.2.10 |

## New DSL interfaces only

AGP 9.0 uses the [new public DSL interfaces](https://developer.android.com/reference/tools/gradle-api)
exclusively, with fully hidden implementations. The old DSL types (e.g.
`BaseExtension`, which 7.x/8.x kept alongside the new interfaces) and the
old variant API are gone. Upgrading may require:

- **Built-in Kotlin:** `org.jetbrains.kotlin.android` is not compatible
  with the new DSL (see below).
- **KMP:** switch to the [Android Gradle Library Plugin for KMP](https://developer.android.com/kotlin/multiplatform/plugin).
  `org.jetbrains.kotlin.multiplatform` in the same subproject as
  `com.android.library`/`com.android.application` is incompatible, and the
  new KMP integration cannot share a subproject with the Android
  Application plugin — extract the Android app to its own subproject.
- **Build files:** small DSL changes are possible (see Changed DSL).
- **Custom build logic:** replace internal DSL references with the public
  interfaces (mostly one-to-one); replace `applicationVariants` and
  similar with the [`androidComponents` API](https://developer.android.com/build/extend-agp#variant-api-artifacts-tasks),
  which is designed for longer plugin compatibility and may not map
  directly. Examples: [Gradle Recipes, agp-9.0 branch](https://github.com/android/gradle-recipes/tree/agp-9.0).
- **Third-party plugins:** move to AGP 9.0-compatible versions.

Exact replacements for each blocked deprecated API are in the detail file
below. This error means old types are still referenced:

```
java.lang.ClassCastException: class com.android.build.gradle.internal.dsl.ApplicationExtensionImpl$AgpDecorated_Decorated
cannot be cast to class com.android.build.gradle.BaseExtension
```

**Opt-out:** if incompatible plugins block you, `android.newDsl=false` in
`gradle.properties` restores the old DSL implementations and variant API
(new interfaces remain available, so your own logic can still migrate).
Old classes are deprecated in 9.0, so opting out brings deprecation
warnings, including on the `android` block itself. **The opt-out is
removed in AGP 10.0 (mid-2026).** AGP 9.4 adds per-module opt-out
([Variant API module opt-out](https://developer.android.com/build/releases/agp-9-4-0-release-notes#new-dsl-opt-out)).

Migration can start before 9.0: the new interfaces have existed for many
versions and can mix with the old; the
[AGP API reference](https://developer.android.com/reference/tools/gradle-api)
shows each member's added-in version. Missing DSL/variant capability:
[file an issue](https://issuetracker.google.com/issues/new?component=192708&template=840533).

## Built-in Kotlin

Enabled by default in 9.0: Kotlin sources compile without applying
`org.jetbrains.kotlin.android` (`kotlin-android`), simplifying the
integration, avoiding deprecated APIs, and improving performance in some
cases. On upgrade,
[migrate to built-in Kotlin](https://developer.android.com/build/migrate-to-built-in-kotlin)
or [opt out](https://developer.android.com/build/migrate-to-built-in-kotlin#opt-out-of-built-in-kotlin);
it can also be [selectively disabled](https://developer.android.com/build/migrate-to-built-in-kotlin#selectively-disable)
for subprojects without Kotlin sources.

AGP 9.0 has a runtime dependency on KGP 2.2.10: no KGP version need be
declared, a lower declared KGP is auto-upgraded to 2.2.10, and KSP below
2.2.10-2.0.2 is upgraded to 2.2.10-2.0.2. Pinning higher/lower versions:
see the KGP/KSP detail file. Note AGP 9.6 changes the defaults — no
declared KGP means 2.4.20 (minimum still 2.2.10), KGP below 2.2.10 fails
resolution instead of auto-upgrading, and the KSP constraint is removed.

## Other new features

- **Test fixtures:** full Android Studio IDE support for
  [test fixtures](https://developer.android.com/reference/tools/gradle-api/9.0/com/android/build/api/dsl/TestFixtures).
- **Fused Library Plugin (Preview):** publish multiple libraries as a
  single Android Library AAR
  ([guide](https://developer.android.com/build/publish-library/fused-library)).

## Behavior changes

- Default NDK is r28c; consider specifying the NDK version explicitly.
- Default source/target Java version switches from Java 8 to Java 11.
- Library consumers must by default use the same or higher compile SDK.
  If that is not possible, or consumers need more time, set
  `AarMetadata.minCompileSdk` explicitly.

Gradle property defaults flipped from AGP 8.13 (set the old value in
`gradle.properties` to preserve 8.13 behavior while migrating):

| Property | 8.13 → 9.0 | What to do |
|---|---|---|
| `android.newDsl` | false → true | New DSL only; legacy variant API (`android.applicationVariants`) inaccessible. Opt out with `=false`, remove once compatible. |
| `android.builtInKotlin` | false → true | Migrate to built-in Kotlin or opt out. |
| `android.uniquePackageNames` | false → true | Give every library a distinct package name; disable only while migrating. |
| `android.useAndroidx` | false → true | Adopt AndroidX dependencies. |
| `android.default.androidx.test.runner` | false → true | On-device tests default to `androidx.test.runner.AndroidJUnitRunner` instead of deprecated `InstrumentationTestRunner`; adopt it or set `testInstrumentationRunner` explicitly. |
| `android.dependency.useConstraints` | true → false | Dependency constraints now only in application device tests (AndroidTest). `=true` restores 8.13; accepting the new default also speeds project import for many-library builds. |
| `android.enableAppCompileTimeRClass` | false → true | Apps compile against a non-final R class, like libraries. Refactor R fields used as constants (e.g. switch cases) to chained ifs. |
| `android.sdk.defaultTargetSdkToCompileSdkIfUnset` | false → true | Unset target SDK defaults to compile SDK (was min SDK). Specify target SDK explicitly for apps/tests. |
| `android.onlyEnableUnitTestForTheTestedBuildType` | false → true | Unit tests only for the tested build type (typically just debug). No change unless both debug and release tests are needed. |
| `android.proguard.failOnMissingFiles` | false → true | Build fails if a DSL keep file does not exist (typos were silently ignored). Remove invalid declarations. |
| `android.r8.optimizedResourceShrinking` | false → true | R8 keeps fewer resources by considering classes and resources together. No change if keep rules are complete. |
| `android.r8.strictFullModeForKeepRules` | false → true | `-keep class A` no longer implies keeping the default constructor. Add `-keep class A { <init>(); }` where the constructor must be kept. |
| `android.defaults.buildfeatures.resvalues` | true → false | Enable per subproject: `android { buildFeatures { resValues = true } }`. |
| `android.defaults.buildfeatures.shaders` | true → false | Enable per subproject with shaders: `android { buildFeatures { shaders = true } }`. |
| `android.r8.proguardAndroidTxt.disallowed` | false → true | `getDefaultProguardFile()` supports only `proguard-android-optimize.txt`, not `proguard-android.txt` (which carries `dontoptimize`). Specify `dontoptimize` in a custom proguard file if truly needed, alongside `proguard-android-optimize.txt`, and remove it if possible since it reduces R8 optimization; opt out with `android.r8.globalOptionsInConsumerRules.disallowed=false`. |
| `android.r8.globalOptionsInConsumerRules.disallowed` | false → true | Library/feature publishing fails if consumer keep files contain global options (`dontoptimize`, `dontobfuscate`); app compilation silently ignores them from pre-compiled JAR/AAR (see `# REMOVED CONSUMER RULE` comments in `configuration.txt`, typically `<app_module>/build/outputs/mapping/<build_variant>/configuration.txt`). Remove from published libraries; move required rules to an app-module proguard file; opt out with `=false` while migrating. |
| `android.sourceset.disallowProvider` | false → true | No providers for generated sources via `AndroidSourceSet` DSL; use the `Sources` API on `androidComponents`. |
| `android.custom.shader.path.required` | false → true | If shader compilation is enabled, set `glslc.dir=/path/to/shader-tools` in `local.properties`. |

## Removed features

- **Embedded Wear OS apps** (no longer supported in Play), including the
  `wearApp` configurations and `AndroidSourceSet.wearAppConfigurationName`.
  See [Distribute to Wear OS](https://developer.android.com/training/wearables/packaging).
- **`androidDependencies` and `sourceSets` report tasks.**
- **Density split APKs** and their APIs; use
  [app bundles](https://developer.android.com/guide/app-bundle) instead.

## Changed DSL

`CommonExtension` parameterization is removed (source-level break to
avoid future ones). Its block methods moved to `ApplicationExtension`,
`LibraryExtension`, `DynamicFeatureExtension`, and `TestExtension`, so
plugin code must drop the type parameters and call getters directly —
which is binary compatible with AGP below 9.0:

```kotlin
// AGP 8.13
val commonExtension: CommonExtension<*, *, *, *, *, *> =
        extensions.getByType(CommonExtension::class)
commonExtension.apply { defaultConfig { minSdk { version = release(28) } } }

// AGP 9.0
val commonExtension: CommonExtension =
        extensions.getByType(CommonExtension::class)
commonExtension.apply { defaultConfig.apply { minSdk { version = release(28) } } }
```

Removed DSL members and removed variant APIs, with replacements, are in
the detail file below.

## Removed and enforced Gradle properties

Removed (enable the feature per subproject instead):
`android.defaults.buildfeatures.aidl` → `android { buildFeatures { aidl = true } }`;
`android.defaults.buildfeatures.renderscript` → `android { buildFeatures { renderScript = true } }`
in each subproject with such sources. Both features have been off by
default since AGP 8.0 or lower; enabling them only where used makes the
build more efficient.

Enforced — AGP 9.0 errors if set, and the Upgrade Assistant will not
upgrade projects using them:

- `android.r8.integratedResourceShrinking` — resource shrinking always
  runs as part of R8; the old implementation is removed.
- `android.enableNewResourceShrinker.preciseShrinking` — precise resource
  shrinking is always used.

## R8

Headlines: new `-processkotlinnullchecks` option (default
`remove_message`); keep rules no longer propagate to desugared interface
companion methods; emitted source file becomes `r8-map-id-<MAP_ID>`
(since 8.12); L8 uses minimized synthetic names; `-addconfigurationdebugging`
and generating L8 rules from D8/R8 are removed. Details in the detail
file below.

## Detail Files

- `~/workspace/custom-skills/agp-9-upgrade/references/android/build/releases/agp-9-0-0-removed-and-deprecated-apis.md` — every
  deprecated `android`-block API blocked by the new DSL, removed DSL
  member, and removed variant API with its replacement. Open with
  `muse.read` when a build/plugin references an old API name.
- `~/workspace/custom-skills/agp-9-upgrade/references/android/build/releases/agp-9-0-0-kgp-ksp-versions.md` — buildscript snippets
  to pin higher KGP/KSP, or lower KGP (9.0–9.5 only, built-in Kotlin
  opted out, strict versions), plus the AGP 9.6 changes. Open with
  `muse.read` when overriding Kotlin/KSP versions.
- `~/workspace/custom-skills/agp-9-upgrade/references/android/build/releases/agp-9-0-0-r8-changes.md` — full R8 changes:
  `-processkotlinnullchecks` values and affected `Intrinsics` methods,
  companion-method keep workaround for `minSdk < 24`, `r8-map-id`
  retracing, L8 synthetic names, removals. Open with `muse.read` when
  debugging keep rules, null-check stripping, or retracing.
