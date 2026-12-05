# IOS Weather (Android)

Application météo Android (Kotlin + Jetpack Compose).

## Mises à jour

Première installation manuelle de l’APK. Ensuite, les mises à jour sont proposées dans l’app (menu ☰) et via FabStore.

Signature release : fichier `~/.ios-weather-keystore.properties` (clés `storeFile`, `storePassword`, `keyAlias`, `keyPassword`) pointant typiquement vers `~/.android/ios-weather-release.jks`. Ni le keystore ni les mots de passe ne doivent être dans le dépôt.

Publication : `scripts/publish-update.sh [notes]` construit l’APK release signé et appelle le script FabStore `publish.sh` (release GitHub du dépôt ; métadonnées seules sur le serveur).
