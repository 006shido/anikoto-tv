# Security model

Anikoto TV renders a hosted web player. JavaScript from the catalog, player, and their script dependencies can run in WebView. A compromised allowed website remains a risk; these changes do not turn that content into trusted local code or stop all tracking.

## Boundaries

- Catalog requests, links, pagination, and every native HTTP redirect must use HTTPS on exactly `anikoto.cz`, without credentials or a nonstandard port.
- Native images must use one of the four exact CDN hosts in `SecurityPolicy.java`. Redirects, response bytes, and decoded dimensions are bounded.
- Playback script injection is limited to exact catalog/player origins. Native status messages are accepted only from non-main frames on the verified player origin `https://megaplay.buzz`. Unknown player origins receive no native status interface or app playback script.
- Frame commands require an allowed parent origin, the expected parent window, a routing nonce, and a recognized bounded command. They are sent to an exact target origin; no wildcard target is used. The nonce is not a secret or a defense against compromise of an allowed origin.
- Status payloads have a 16 KiB limit, finite bounded times, at most 32 caption tracks, and bounded labels. No file, account, shell, or native navigation API is exposed.
- Top-level WebView requests must stay on the catalog origin. Navigations through `shouldOverrideUrlLoading` are limited to catalog/player origins. This callback does not cover every initial iframe or WebView subresource request: HTTPS resources and dependencies of the hosted player can still load from other origins. This is not a complete WebView network firewall.
- Cleartext and mixed content are disabled, SSL errors are canceled, system CAs are used, file/content access is disabled, Safe Browsing is enabled where supported, and third-party cookies are disabled. Cookies or other storage owned by allowed origins may still exist.

The allowlist currently covers the player host verified during device testing. Other servers or changed domains may not work until their origins are reviewed. Disabling third-party cookies can also affect host compatibility. The hardened build still needs playback testing on a connected TV.

## Distribution

The root `Anikoto-TV.apk` is the signed release artifact for version 0.12.0 onward. Release builds explicitly disable debugging and WebView inspection. Development builds continue to allow inspection for local testing.

Run `scripts/build-release.ps1` with `JAVA_HOME`, `ANDROID_HOME`, `ANIKOTO_KEYSTORE`, and `ANIKOTO_KEYSTORE_PASSWORD` set locally. Never commit the signing key or its password. The initial local release identity is stored under ignored `.build-tools/signing/`; retain a separate secure backup to sign future updates.

Android verifies that an APK update matches the installed application's signing identity. There is no in-app updater or downloadable plugin system, so no custom update-signature protocol was added. The release key differs from the old development key: replacing the installed debug app requires uninstalling it first, which removes its local data.

`Anikoto-TV.apk.sha256` detects file corruption when obtained through a trusted channel. It does not authenticate a maliciously replaced APK by itself. Verify the APK's signer using Android `apksigner verify --print-certs` against a previously trusted signing fingerprint.

Initial release certificate SHA-256: `833a6b3edc91736f1b69439618635cfcd93e77f3d47b9ae5ac6d159eb2b2758f`. This is a public certificate fingerprint, not the private signing key.

Certificate pinning was not added: this app does not control the catalog/player certificates, and pins require an intentional rotation and recovery plan. Rooted devices, compromised WebView/OS installations, and compromised trusted origins remain outside the guarantees of these checks.

## Verification

- `node tests/playback-security.test.mjs` checks exact target origins, parent/source validation, command bounds, and rejection of unknown origins.
- `./gradlew testDebugUnitTest` checks URL origin confusion and malformed/oversized playback status.
- `./gradlew assembleRelease` builds the non-debuggable variant; verify its merged manifest and signed APK before distribution.

Version 0.12.0: seven Java security tests and the JavaScript adversarial checks passed. Release APK signature schemes v1/v2/v3 verified, and APK metadata has no debuggable flag. Device playback testing remains pending because no TV was connected.
