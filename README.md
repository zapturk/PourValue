# PourValue

Compare alcohol deals by **ABV**, **pack count**, **container volume**, and **total price** to find the true best value per standard drink and per unit of pure alcohol.

[![Latest Release](https://img.shields.io/github/v/release/zapturk/PourValue?label=release)](https://github.com/zapturk/PourValue/releases/latest)
[![Build Release](https://github.com/zapturk/PourValue/actions/workflows/release.yml/badge.svg)](https://github.com/zapturk/PourValue/actions/workflows/release.yml)

---

## Download (Android)

Grab the latest signed APK from the [GitHub Releases](https://github.com/zapturk/PourValue/releases/latest) page and install it on your Android device (Android 7.0 / API 24+).

Each release includes a `SHA256SUMS.txt` file if you want to verify the APK checksum before installing.

---

## Features

- **Side-by-Side Deal Comparison** — Rank any number of deals across different package types, sizes, units, and ABVs. Highlights the best value, percentage savings vs. #2, savings per 12 standard drinks, and each option's break-even price.
- **Quick Calculator** — Live cost-per-standard-drink, pure alcohol volume, per-container cost, and pure ethanol breakdown as you type, with one-tap **Add to Compare**.
- **Smart Category & Unit Presets** — Selecting **Beer**, **Seltzer**, **Wine**, **Spirits**, or **Other** automatically sets sensible default units, pack sizes, and common container sizes; switching units (`fl oz`, `mL`, `L`) updates common sizes in ascending order.
- **Flexible Metrics & Standards**
  - View rankings by **Per Standard Drink**, **Per Pure Alcohol Unit**, or **Pure Alcohol / Price**.
  - Choose between **US (14g)**, **UK (8g)**, **AU/NZ (10g)**, and **Canada (13.6g)** standard drink definitions.
  - Supports **USD ($)**, **EUR (€)**, **GBP (£)**, **CAD (C$)**, and **AUD (A$)**.
- **Offline & Private** — Runs completely on-device with no accounts, tracking, or internet connection required.

---

## How the Math Works

```text
Total Volume        = Count × Container Volume
Pure Alcohol        = Total Volume × (ABV ÷ 100)
Standard Drinks     = Pure Alcohol (mL) ÷ Standard Drink Unit (mL)
Cost per Std Drink  = Total Price ÷ Standard Drinks
```

Deals are always ranked by the lowest cost per unit of pure alcohol, regardless of container size, unit, or packaging.

---

## Development

### Prerequisites
- **JDK 21** (e.g., Eclipse Temurin 21)
- **Android SDK** with Platform **API 37.0** (`platforms;android-37.0`) and **Build Tools 37.0.0** (`build-tools;37.0.0`)

### Run Unit Tests
```bash
./gradlew testDebugUnitTest
```

### Build a Signed Release APK Locally
Provide your upload keystore (alias `upload`) via environment variables:
```bash
KEYSTORE_PATH=/path/to/my-upload-key.jks \
STORE_PASSWORD="<store-password>" \
KEY_PASSWORD="<key-password>" \
./gradlew assembleRelease
```
The signed APK is output to `app/build/outputs/apk/release/app-release.apk`.

---

## Automated Releases (GitHub Actions)

Releases are built and published automatically by [`.github/workflows/release.yml`](.github/workflows/release.yml):

- **Tag push:** Pushing a tag matching `v*` (e.g., `git tag v0.1.0 && git push origin v0.1.0`) runs unit tests, builds a signed release APK, generates `SHA256SUMS.txt`, and publishes a GitHub Release.
- **Manual run:** Trigger **Actions → Build Release → Run workflow** to produce a workflow artifact (with an option to publish a GitHub Release).

Required repository Actions secrets:
- `KEYSTORE_BASE64` — Base64-encoded JKS/PKCS12 keystore containing key alias `upload`
- `STORE_PASSWORD` — Keystore password
- `KEY_PASSWORD` — Key password for the `upload` alias

---

## Roadmap

- **iOS support** via Kotlin Multiplatform (KMP) + Compose Multiplatform sharing domain logic, state, and UI with Android.

---

*For price comparison and informational math only. Please enjoy responsibly.*
