# Korvex Audio

Android audio effects app prototype.

## Build
Pushes to `main` or `master` automatically run the GitHub Actions workflow. The debug APK is uploaded as the `Korvex-Audio-debug` artifact. You can also start a build manually from the Actions tab.

## Features
- Device-reported graphic equalizer bands
- Bass Boost
- Flat, Bass, Pop, and Rock presets
- Dark interface

## Android compatibility note
The app currently requests audio effects on audio session `0`. Android and device firmware do not guarantee that third-party apps can apply effects to all system audio. Some phones reject global session effects or apply them only in limited scenarios. This app does not bypass Android restrictions and does not guarantee a 500% system-wide volume increase.

Use moderate listening levels. Strong boosts can cause clipping and may damage hearing at high playback volumes.

## Volume Booster
The app now includes a 100–500% digital gain control using Android LoudnessEnhancer on audio session 0. System-wide effect support depends on the device firmware; Android may not allow third-party apps to boost other apps' playback. The percentage is a digital signal gain setting, not a guaranteed speaker loudness measurement.
