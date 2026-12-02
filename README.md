# NovaWall - Fond d'écran 4K

NovaWall est une application Android native développée en Kotlin avec Jetpack Compose. Elle permet de découvrir des fonds d'écran haute qualité, de les prévisualiser et de les appliquer à l'écran d'accueil du téléphone.

## Première version
- Interface sombre moderne adaptée au mobile
- Galerie de fonds d'écran avec catégories et recherche
- Aperçu plein écran
- Application d'un fond d'écran sur l'écran d'accueil
- Images chargées à la demande avec Coil
- Compilation APK debug via GitHub Actions

## Technologies
- Kotlin
- Android SDK 35 / minimum Android 7.0 (API 24)
- Jetpack Compose et Material 3
- Coil pour le chargement des images
- JDK 17 / Gradle 8.9

## Compilation
```bash
gradle assembleDebug
```

APK debug : `app/build/outputs/apk/debug/app-debug.apk`

## Identité
- Nom : **NovaWall - Fond d'écran 4K**
- Nom affiché : **NovaWall**
- Package : `com.novawall.wallpapers`
- Branche de développement : `feature/novawall-android`
