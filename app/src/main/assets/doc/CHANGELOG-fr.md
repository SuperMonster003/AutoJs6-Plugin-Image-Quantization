## Historique des versions

# v1.0.0

###### 2026/07/23

* `Fonctionnalité` Publication du plugin autonome libimagequant 2.17.0 et libpng 1.6.49 pour AutoJs6 avec découverte par le contrat version 1
* `Fonctionnalité` Ajout des APK arm64-v8a, armeabi-v7a, x86, x86_64 et universal contenant un seul libpngquant_bridge.so autonome compilé avec c++_static
* `Fonctionnalité` Ajout des métadonnées localisées et des documents complets GPLv3, licences d'origine, offre de source correspondante et compilation reproductible
* `Correction` Renforcement du pont JNI avec des lignes respectant stride, la vérification des retours et tailles, une limite C pour longjmp de libpng et la conversion en exceptions Java
* `Amélioration` Ajout de contrôles JVM et APK pour les métadonnées, ABI, architecture ELF, origine NDK, exports JNI, dépendances statiques et licences
