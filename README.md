# PocketMiner Pro

Android dashboard prototype for POCO X5 5G and compatible Android devices.

## Current status
This first build is a visual and interaction prototype. All hashrate, temperature and income figures are simulated. It does not mine cryptocurrency, connect to mining pools, control ASIC hardware or process payments.

Hardware control requires the exact miner model and its documented, authenticated API. Never enter a wallet seed phrase or private key into this app.

## Build
Open in Android Studio with JDK 17 and Android SDK 35, or run:
`gradle :app:assembleDebug`

APK: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds and uploads a debug APK artifact on pushes, pull requests and manual runs.

## Security
- No private keys, seed phrases or exchange passwords.
- Remote management requires explicit pairing, authentication and encrypted transport.
- Never expose miner management ports directly to the public internet.
- Continuous workloads can overheat phones and accelerate battery wear.
