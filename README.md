# Identixia FaceSDK for Kotlin Multiplatform

Kotlin Multiplatform SDK for face recognition, liveness detection, and biometric verification on Android and iOS.

<!-- identixia-sample-links -->
See the [Identixia Face SDK sample apps](https://github.com/identixia-IDV/identixia-face-samples) for platform examples and [release downloads](https://github.com/identixia-IDV/identixia-face-samples/releases).

Shared Android and iOS kit `com.identixia:face-kit-kmp`.

## Install

```kotlin
implementation("com.identixia:face-kit-kmp:2.0.4")
```

Resolve the package from GitHub Packages `identixia-IDV/identixia-face-kmp`. Android also needs `com.identixia:face-sdk-core:2.0.4`. iOS needs `IdentixiaFaceSDK.xcframework`.

## Models, license, and grant

This package does not contain models. Download the edition you licensed:

```
https://downloads.identixia.com/facesdk/2.0.4/models/
```

Ship `catalog.ixm`, the model files, `license.txt`, and `grant.json` with the app or server.
A license key is required to open the models.
