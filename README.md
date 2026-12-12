# PocketMiner Pro

Android application for POCO X5 5G and compatible Android devices.

## Current version: 0.3.0

This release is a local device-monitoring app, not a cryptocurrency miner. It displays live Android-reported battery level and battery temperature, the app process CPU-time share, the number of available CPU cores, the device model, and attached USB peripheral descriptors (when Android exposes them). The interface includes an animated device avatar and device/USB status screens.

## Not implemented

- Cryptocurrency mining or mining-pool connections.
- Hashrate, balances, earnings, or payout calculations.
- Wallet connection, private-key storage, or transactions.
- USB computer telemetry or remote miner control.

No simulated earnings or hashrate are presented as real data. A USB connection alone does not provide a safe or universal way to control a computer; any future diagnostic integration must use an explicitly paired, documented protocol.

## Build

Open in Android Studio with JDK 17 and Android SDK 35, or run:

`gradle :app:assembleDebug`

GitHub Actions builds and uploads a debug APK artifact on pushes, pull requests and manual runs.

## Safety

Continuous high-load computation can heat a phone and accelerate battery wear. This app does not run background mining jobs. Never enter wallet seed phrases, private keys, exchange passwords, or banking credentials into an untrusted application.
