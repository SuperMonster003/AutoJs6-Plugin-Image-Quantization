******

### Historique des versions

******

# v1.1.1

###### 2026/12/03

* `Amélioration` Réécriture des instructions affichées dans le Centre des plugins en quatre parties: prise en main, utilisation dans les scripts, prérequis et questions fréquentes
* `Amélioration` Remplacement des liens vers autojs6.com par leurs adresses GitHub (ce domaine expire en mars 2027)

# v1.1.0

###### 2026/10/16

* `Fonctionnalité` Outil de plugin imagequant_quantize, pour que MCP, Agent et l'API de script plugins.tools quantifient une image ou l'écran en PNG à palette : les options sont celles d'images.quantize (quality / minQuality / maxQuality, maxColors, speed, ditheringLevel, posterizeBits, preserveAlpha), AutoJs6 écrit le PNG dans le répertoire de travail et le résultat indique sa taille, la qualité atteinte et l'erreur de quantification ; la quantification s'exécute dans le processus du plugin et refuse les images de plus de 16 mégapixels ou demandant plus de 256 MiB de mémoire de travail (AutoJs6 6.8.0 ou ultérieur requis)
* `Dépendance` Ajout de l'AAR du contrat d'outils de plugin AutoJs6 (version de contrat 1, construit depuis une révision source AutoJs6 figée, longueur et SHA-256 vérifiés)

# v1.0.4

###### 2026/10/05

* `Amélioration` Les icônes du centre de plugins utilisent les tailles, positions, images claires et sombres et fonds circulaires réglés dans Icon Studio, avec les sources et paramètres permettant de les reproduire
* `Amélioration` Les icônes des informations d'application Android utilisent les illustrations et les fonds clairs et sombres d'Icon Studio, en conservant les images transparentes du centre de plugins et les choix du lanceur

# v1.0.3

###### 2026/09/19

* `Correctif` Avertissements de lecture SDK XML v4 avec AGP 9.1 et contrôles d'alignement natif des APK déclenchés par erreur lors de l'assemblage des tests unitaires JVM, avec les plugins de compilation partagés 1.8.3
* `Amélioration` compileSdk et targetSdk passent à 37 (Android 17) ; le comportement du plugin ne dépend pas de la nouvelle cible

# v1.0.2

###### 2026/09/13

* `Correctif` Les dates de version utilisent un format anglais uniforme
* `Amélioration` Validation des versions, signatures et variantes complètes des APK avant la création des fichiers à télécharger

# v1.0.1

###### 2026/09/13

* `Amélioration` Organiser les fonctions principales, les étapes d'installation et les questions fréquentes, et harmoniser les instructions d'utilisation traduites dans l'application
* `Amélioration` Vérification à la compilation de l'alignement des pages de 16 KB des bibliothèques natives 64 bits, avec contrôle du contrat manifest et rapports JSON

# v1.0.0

###### 2026/08/31

* `Fonctionnalité` Ajoute `OPTIONS_API_VERSION=4` avec securite des ressources: les limites configurables par defaut de 16000000 pixels et 256 MiB de memoire de travail supplementaire echouent avec des details types avant un OOM; les resultats indiquent le pic de memoire comptabilise et l'annulation explicite ou l'arret du script interrompent le travail natif actif
* `Fonctionnalité` Ajoute des entrees et sorties aux couleurs correctes avec `OPTIONS_API_VERSION=3`: les Bitmaps courants, materiels et a large gamut sont normalises en sRGB; `preserveAlpha` controle tRNS ou la sortie opaque; et la nouvelle entree FileDescriptor diffuse le PNG sans construire un tableau complet d'octets encodes
* `Fonctionnalité` Première version: apporte la quantification PNG (compression avec perte) à AutoJs6, en intégrant le même moteur que pngquant, libimagequant 2.17.0, avec libpng 1.6.49, et découverte automatiquement par l'hôte via le contrat version 1
* `Fonctionnalité` Fournit des builds à ABI unique pour arm64-v8a, armeabi-v7a, x86 et x86_64, plus un build universal avec les quatre architectures; en cas de doute sur votre appareil, installez simplement le build universal (chaque build à ABI unique embarque la bibliothèque libpngquant_bridge.so correspondante, et le build universal inclut une bibliothèque autonome compilée avec c++_static par ABI)
* `Fonctionnalité` Inclut une documentation localisée dans toutes les langues prises en charge, ainsi que GPLv3 et les licences amont, l'offre de source correspondante et des matériaux de build reproductibles
* `Correctif` Renforcement du pont JNI: traite correctement les lignes respectant stride, vérifie strictement les valeurs de retour et tailles natives, confine le longjmp de libpng à une frontière C pure et convertit les erreurs de bas niveau en exceptions Java pour qu'une entrée mal formée ne puisse pas provoquer de plantage
* `Amélioration` Ajoute la regression JNI sur quatre ABI, des references stables de palette et de pixels, le fuzzing deterministe des dispositions invalides et la verification des empreintes ELF d'execution apres reconstruction propre face a `BUILD-SOURCE.md`
* `Amélioration` Ajoute un exemple AutoJs6 PNG vers PNG executable, des guides bilingues sur les parametres, l'installation et le depannage, ainsi qu'une comparaison reelle protegee par empreinte avec une reduction de 70.03% verifiee sur quatre ABI
* `Amélioration` Ajout d'un ensemble complet de contrôles JVM et APK qui vérifient les métadonnées du contrat, l'inventaire ABI, l'architecture ELF, l'origine du NDK, les exports JNI, les dépendances statiques et les licences au moment de l'empaquetage, gardant chaque version conforme et fiable
* `Amélioration` Les noms des APK publiés incluent maintenant la version, la variante ABI et un résumé CRC32 pour une vérification rapide lors de la distribution
