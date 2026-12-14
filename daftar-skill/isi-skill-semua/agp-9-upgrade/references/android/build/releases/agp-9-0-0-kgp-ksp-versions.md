# AGP 9.0 — KGP/KSP version overrides (detail)

Detail for `agp-9-0-0-release-notes.md`. Open when pinning a Kotlin Gradle
plugin (KGP) or KSP version above or below the AGP-bundled one.

Baseline (AGP 9.0–9.5): runtime dependency on KGP 2.2.10 for built-in
Kotlin; declaring nothing is fine; a lower declared KGP is auto-upgraded
to 2.2.10 and KSP below 2.2.10-2.0.2 to 2.2.10-2.0.2.

AGP 9.6 changes this: no declared KGP defaults to 2.4.20 (minimum still
2.2.10), KGP below 2.2.10 fails dependency resolution instead of
auto-upgrading, and AGP no longer constrains the KSP version. See
[Separate default and minimum KGP versions](https://developer.android.com/build/releases/agp-9-6-0-release-notes#kgp-default-and-minimum-versions)
and [Removed runtime version constraint on KSP](https://developer.android.com/build/releases/agp-9-6-0-release-notes#ksp-version-constraint-removed)
in the AGP 9.6 release notes.

## Higher KGP/KSP

Add to the top-level build file:

```kotlin
buildscript {
    dependencies {
        // For KGP
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:KGP_VERSION")
        // For KSP
        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin:KSP_VERSION")
    }
}
```

## Lower KGP/KSP (AGP 9.0–9.5 only)

Only possible after [opting out of built-in Kotlin](https://developer.android.com/build/migrate-to-built-in-kotlin#opt-out-of-built-in-kotlin),
since built-in Kotlin requires KGP 2.2.10+. Minimum downgrade: KGP 2.0.0.
Declare a [strict version](https://docs.gradle.org/current/userguide/dependency_versions.html#sec:strict-version)
in the top-level build file:

```kotlin
buildscript {
    dependencies {
        // For KGP
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin") {
            version { strictly("KGP_VERSION") }
        }
        // For KSP
        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin") {
            version { strictly("KSP_VERSION") }
        }
    }
}
```

Caution: a downgraded KGP may be incompatible with future AGP 9 minor
releases and may not work with test fixtures.

In AGP 9.6+, downgrading below 2.2.10 is unsupported even with
`android.builtInKotlin=false` and `strictly`; to use KGP 2.2.10–2.4.20,
declare that version directly with built-in Kotlin enabled
([Specify a KGP version](https://developer.android.com/build/releases/agp-9-6-0-release-notes#specify-kgp-version)).
