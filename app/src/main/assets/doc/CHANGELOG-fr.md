******

### Historique des versions

******

# v1.0.1

###### 2026/09/11

* `Amélioration` Vérification à la compilation de l'alignement des pages de 16 KB des bibliothèques natives 64 bits, avec contrôle du contrat manifest et rapports JSON

# v1.0.0

###### 2026/08/31

* `Fonctionnalité` Ajoute `OPTIONS_API_VERSION=4` avec securite des ressources: les limites configurables par defaut de 16000000 pixels et 256 MiB de memoire de travail supplementaire echouent avec des details types avant un OOM; les resultats indiquent le pic de memoire comptabilise et l'annulation explicite ou l'arret du script interrompent le travail natif actif
* `Fonctionnalité` Ajoute des entrees et sorties aux couleurs correctes avec `OPTIONS_API_VERSION=3`: les Bitmaps courants, materiels et a large gamut sont normalises en sRGB; `preserveAlpha` controle tRNS ou la sortie opaque; et la nouvelle entree FileDescriptor diffuse le PNG sans construire un tableau complet d'octets encodes
* `Fonctionnalité` Publication du plugin autonome libimagequant 2.17.0 et libpng 1.6.49 pour AutoJs6 avec découverte par le contrat version 1
* `Fonctionnalité` Ajout d'APK à ABI unique pour arm64-v8a, armeabi-v7a, x86 et x86_64, ainsi que d'un APK universal contenant quatre bibliothèques libpngquant_bridge.so autonomes compilées avec c++_static, une pour chaque ABI
* `Fonctionnalité` Ajout des métadonnées localisées et des documents complets GPLv3, licences d'origine, offre de source correspondante et compilation reproductible
* `Correctif` Renforcement du pont JNI avec des lignes respectant stride, la vérification des retours et tailles, une limite C pour longjmp de libpng et la conversion en exceptions Java
* `Amélioration` Ajoute la regression JNI sur quatre ABI, des references stables de palette et de pixels, le fuzzing deterministe des dispositions invalides et la verification des empreintes ELF d'execution apres reconstruction propre face a `BUILD-SOURCE.md`
* `Amélioration` Ajoute un exemple AutoJs6 PNG vers PNG executable, des guides bilingues sur les parametres, l'installation et le depannage, ainsi qu'une comparaison reelle protegee par empreinte avec une reduction de 70.03% verifiee sur quatre ABI
* `Amélioration` Ajout de contrôles JVM et APK pour les métadonnées, ABI, architecture ELF, origine NDK, exports JNI, dépendances statiques et licences
* `Amélioration` Les noms des APK publiés incluent maintenant la version, la variante ABI et le résumé CRC32
