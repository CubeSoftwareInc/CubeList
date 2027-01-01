# Build CubeList / Compilar o CubeList

**Android 8.0+ · API 26 minimum · Android SDK 35 · Build Tools 35.0.0 · JDK 17**

Open the repository root in Android Studio. Install the SDK components via SDK Manager and sync Gradle, or set `ANDROID_HOME`. The first build needs access to Gradle, Google Maven and Maven Central. No signing key or private API token is required for local development.

Abra a raiz do repositório no Android Studio. Instale os componentes pelo SDK Manager e sincronize o Gradle ou configure `ANDROID_HOME`. A primeira compilação exige internet. Para desenvolver, não é preciso usar a chave de distribuição nem um token privado.

**Windows (PowerShell)**

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

**Linux / macOS**

```sh
bash gradlew :app:testDebugUnitTest :app:assembleDebug
```

- APK for local testing / para testes: `app/build/outputs/apk/debug/app-debug.apk`.
- Unit tests / testes: `app/build/reports/tests/testDebugUnitTest/index.html`.
- For ARM64 only / só ARM64: add `-Parm64Only` before the tasks.
- GitHub Actions builds a **debug** artifact, not a public release. Never upload that artifact as a production APK.
- O GitHub Actions gera um APK de **depuração** para testes. Não o distribua como versão oficial.

## Sound effects / Efeitos sonoros

The six WAV files are included. To regenerate them, run `python tools/generate_sfx.py` from the root with Python 3.9+. No external samples are needed. Android resolves `R.raw.assistant_voice` by basename, not by file extension.

Os seis WAVs já estão incluídos. O comando acima só é necessário para recriá-los. Não mantenha um MP3 com o mesmo nome em `res/raw/`.

## Release checks / Antes da distribuição

1. Confirm the application ID and plan for users of the old debug version. / Confirme o identificador e planeje a migração dos usuários da versão de teste.
2. Review the [third-party notes](../THIRD_PARTY.md) and complete the [device checklist](TESTING.pt-BR.md).
3. Use Android Studio → **Build → Generate Signed Bundle / APK → APK → release**. Use a dedicated signing key outside this repository. Keep a secure backup. Never commit keys or passwords.
4. Verify the output with `apksigner verify --verbose --print-certs path/to/app-release.apk`. Check the certificate against your release key. Inspect the merged manifest for unintended permissions and ensure the APK isn't debuggable.
5. Use a clean device to test the signed APK, then tag the exact source commit. Do not use the debug build from Actions. A different signing key prevents an in-place update under the same application ID.

[Android signing / Assinatura no Android](https://developer.android.com/studio/publish/app-signing?hl=pt-br)
