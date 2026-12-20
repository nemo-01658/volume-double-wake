# Nemox

An Android 11+ utility that turns the screen on when **Volume Down is pressed twice quickly**. It does not unlock the phone.

## Install and use

1. Install the APK from the GitHub Release.
2. Open **Nemox**.
3. Tap **Enable Accessibility Service**.
4. Enable **Nemox** in Android Accessibility settings.
5. Lock the phone and press Volume Down twice within about 450 ms.

The app checks the public GitHub Releases feed for a newer APK and shows an update button when one is available. Android still asks for confirmation before installing an APK.

The app uses Accessibility Service key-event filtering because normal Android apps cannot receive volume-button events while in the background. It does not read screen content or access the internet.

## Limitations

Some phone manufacturers restrict Accessibility Services in the background. If it stops working, disable battery optimization for this app and keep the Accessibility Service enabled. Volume behavior can vary by device firmware.

## Releases

- Every push to `main` builds a debug APK and stores it as a workflow artifact.
- Push a tag such as `v1.0.1` to create a GitHub Release with the APK attached:

```bash
git tag v1.0.1
git push origin v1.0.1
```
