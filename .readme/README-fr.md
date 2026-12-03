<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <h1>AutoJs6 Image Quantization</h1>

  <p>Runtime natif de quantification PNG pour AutoJs6 qui réduit les fichiers PNG avec libimagequant 2.17.0, le moteur de pngquant</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-Image-Quantization?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-Image-Quantization?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/commit/2d76a219b8021e73e32e1d3b692a0fc152922aba"><img alt="Created" src="https://img.shields.io/date/1784742315?color=2e7d32&label=Created"/></a>
    <br>
    <a href="https://developer.android.com/studio/archive"><img alt="Android Studio" src="https://img.shields.io/badge/Android%20Studio-2023.3+-B64FC8"/></a>
    <a href="https://www.jetbrains.com/idea/download/other.html"><img alt="IntelliJ IDEA" src="https://img.shields.io/badge/IntelliJ%20IDEA-2023.3+-EE4677"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-Image-Quantization?color=534BAE&label=License"/></a>
  </p>
</div>

### Langues (Languages)

Le README.md actuel prend en charge les langues suivantes:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-en.md)
- Français [fr] # actuel
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ar.md)

### De quoi s'agit-il

Image Quantization est un plugin de runtime natif pour AutoJs6. Il intègre libimagequant 2.17.0 (le moteur de quantification derrière pngquant) et libpng 1.6.49 dans AutoJs6 afin que les scripts puissent quantifier des images PNG: réduire fortement le nombre de couleurs et la taille du fichier tout en restant visuellement quasi sans perte. Le plugin n'a pas d'interface propre. Une fois installé et activé dans le centre de plugins, AutoJs6 l'appelle automatiquement au besoin.

### Exemple exécutable et guide complet

Placez `input.png` à côté de l'exemple pour créer `output.quantized.png`. Le script affiche les tailles avant et après, la qualité obtenue, l'erreur de quantification et le pic de mémoire de travail supplémentaire. Le guide complet couvre le choix de l'ABI, toutes les options, les champs de résultat et les codes d'erreur.

- [Script AutoJs6 directement exécutable](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [Guide complet de quantification PNG (anglais)](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.en.md)

### Comparaison du résultat

Cet exemple 1536x1024 a été traité par le véritable chemin JNI x86_64 du plugin avec 256 couleurs, speed 4, des limites de qualité best effort et un tramage de 1.0. Sur x86_64, le test exige les mêmes pixels ARGB décodés et mesures de qualité tout en autorisant des variations des octets compressés par zlib du système Android; la porte quatre ABI vérifie aussi la structure indexée, le taux de compression et l'erreur RGB décodée.

| PNG truecolor original | PNG quantifié par le plugin |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="PNG truecolor original" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="PNG quantifié par le plugin" width="480" /> |
| 2,416,557 octets, truecolor | 724,168 octets, palette de 256 couleurs |

Le fichier perd `1,692,389` octets, soit `70.03%`. Le plugin rapporte une qualité obtenue de `69` et une erreur de `9.832701580618945`; le SSIM des pixels décodés vaut `0.860355` et le PSNR `33.5517 dB`.

À 100%, un léger grain de tramage apparaît dans le ciel lisse et la végétation floue, et quelques textures peu contrastées fusionnent. Les contours, la peau des agrumes, l'émail, le lin et le bois restent nets. Il s'agit d'un exemple réel, pas d'un taux garanti pour toute image.

### Points forts

- Quantification PNG: utilise le même moteur libimagequant 2.17.0 que pngquant pour transformer des PNG en couleurs vraies en PNG à palette plus légers, réduisant souvent nettement la taille du fichier.
- Performance native: le cœur s'exécute en code natif C/C++ via le NDK, ce qui le rend rapide et maîtrise l'usage mémoire.
- Toutes les architectures: des builds à ABI unique pour arm64-v8a, armeabi-v7a, x86 et x86_64, plus un build universal qui contient les quatre.
- Aucune interface, aucun entretien: le plugin n'ajoute pas d'icône de lancement; il suffit de l'installer et de l'activer, et AutoJs6 le découvre et l'invoque à la demande.
- Outil de plugin: à partir d'AutoJs6 6.8.0, MCP, Agent et l'API de script plugins.tools appellent imagequant_quantize pour quantifier une image ou l'écran en PNG dans le répertoire de travail; il s'exécute dans le processus du plugin avec les options d'images.quantize.
- Ouvert et conforme: livré avec GPLv3, les licences amont, l'offre de source correspondante et des matériaux de build reproductibles.
- Renforcé: le pont JNI valide strictement les tailles d'entrée, le stride, les valeurs de retour et les erreurs natives, de sorte qu'une entrée mal formée ne peut pas faire tomber le processus hôte.

### Fonctionnement

AutoJs6 (l'hôte) trouve ce plugin via son mécanisme de découverte et lit le PluginInfo qu'il déclare (version du contrat, moteur, architectures prises en charge, etc.). Avant chaque demande de quantification, l'hôte revérifie que le plugin est installé, activé et compatible, puis seulement charge la bibliothèque native dans le processus hôte pour effectuer la compression. L'hôte conserve toujours le pont Java, et seule une charge qui passe les contrôles de compatibilité et de confiance est chargée. Remarque: si la bibliothèque native était déjà chargée en mémoire et qu'elle est ensuite mise à jour, redémarrez AutoJs6 pour que le changement prenne effet.

### Installation et utilisation

1. Téléchargez un APK depuis la page Releases. Si vous ignorez l'architecture de votre appareil, choisissez le build universal; pour un téléchargement plus léger, choisissez le build à ABI unique de votre appareil (arm64-v8a convient à la grande majorité des téléphones modernes).
2. Installez l'APK sur votre appareil. Le système peut vous demander d'autoriser l'installation d'applications de sources inconnues.
3. Ouvrez AutoJs6, allez dans le centre de plugins, trouvez Image Quantization et activez-le.
4. Appelez la quantification PNG depuis votre script comme le décrit la documentation d'AutoJs6. Le plugin n'a pas d'interface autonome; l'hôte orchestre tout.
5. Si vous mettez à jour le plugin alors qu'AutoJs6 tourne déjà, redémarrez AutoJs6 pour que la nouvelle bibliothèque native prenne effet.

### FAQ

**Que fait réellement ce plugin?**

Il apporte à AutoJs6 la quantification PNG (compression avec perte): il convertit des PNG en couleurs vraies en PNG à palette et les réduit nettement tout en restant visuellement quasi sans perte, comme l'outil en ligne de commande pngquant.

**Pourquoi n'y a-t-il aucune interface après l'installation?**

C'est voulu. Ce plugin est un composant de runtime pur, sans interface autonome; une fois installé et activé dans le centre de plugins, AutoJs6 l'appelle automatiquement quand un script en a besoin.

**Quel APK dois-je télécharger?**

En cas de doute, choisissez universal (il contient les quatre architectures). Pour un téléchargement plus léger, choisissez le build à ABI unique de votre appareil; la plupart des téléphones modernes sont arm64-v8a.

**La mise à jour n'a pas pris effet. Que faire?**

Si la bibliothèque native était déjà chargée en mémoire par AutoJs6 avant la mise à jour, redémarrez AutoJs6 et réessayez.

**Quelle version d'AutoJs6 faut-il?**

Il faut un AutoJs6 dont le code de version hôte est au moins 5239. L'hôte ne charge pas ce plugin sur les versions plus anciennes.

**Quelles permissions demande-t-il, et est-ce sûr?**

Le plugin n'a pas d'interface autonome et ne fournit que la capacité de quantification native; l'hôte ne le charge qu'après les contrôles de compatibilité et de confiance. Ne l'installez que depuis une source de confiance (les Releases officielles).

### Détails techniques

Les détails ci-dessous s'adressent aux utilisateurs avancés et aux intégrateurs; un usage normal n'en a pas besoin. Le plugin publie PluginInfo via ImageQuantPluginInfoService et IPluginInfoProvider, et l'hôte le découvre et le charge selon ce contrat:

```text
applicationId=io.github.supermonster003.autojs6.plugin.imagequant
pluginId=imagequant
engine=imagequant
variant=2.17.0
contractVersion=1
optionsApiVersion=1
requiredHostVersionCode=5239
nativeLibrary=libpngquant_bridge.so
androidNdk=28.2.13676358
stl=c++_static
runtimeProbe=libimagequant=2.17.0;libpng=1.6.49;nativeAbi=1;stl=c++_static
discovery=org.autojs.plugin.INFO|org.autojs.plugin.IMAGE_QUANT
category=imagequant-runtime
```

L'hôte conserve le pont Java et ne charge la charge native dans son processus qu'après les contrôles de compatibilité et de confiance.

**ABI prises en charge (architectures d'appareil)**

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

Les APK à ABI unique signalent une seule ABI; l'APK universal les signale toutes les quatre. Lorsque APK Builder doit produire plusieurs architectures, installez le build universal.

**Comportement à l'exécution**

Le plugin ne possède pas d'interface autonome. Un hôte normal le découvre à la demande et vérifie l'installation, l'activation et la version pour chaque requête. Redémarrez AutoJs6 après le remplacement d'une charge native déjà chargée.

### Compilation et vérification

Compile les deux variantes, exécute les tests JVM et applique les contrôles APK, ELF, JNI, métadonnées et licences:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

La vérification d'une version publiable exige également le fichier `sign.properties`, ignoré par Git:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

### Roadmap

La v1.0.1 fournit déjà un runtime natif de quantification PNG stable. Le lien ci-dessous liste des orientations optionnelles à venir (API de script, paramètres réglables, performance, tests, etc.); l'état des cases reflète l'avancement réel, et les éléments non cochés ne sont pas présumés présents dans la version actuelle. Voir la liste complète:

- [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/ROADMAP.md)

### Historique des versions

#### v1.1.0

###### 2026/10/16

* `Fonctionnalité` Outil de plugin imagequant_quantize, pour que MCP, Agent et l'API de script plugins.tools quantifient une image ou l'écran en PNG à palette : les options sont celles d'images.quantize (quality / minQuality / maxQuality, maxColors, speed, ditheringLevel, posterizeBits, preserveAlpha), AutoJs6 écrit le PNG dans le répertoire de travail et le résultat indique sa taille, la qualité atteinte et l'erreur de quantification ; la quantification s'exécute dans le processus du plugin et refuse les images de plus de 16 mégapixels ou demandant plus de 256 MiB de mémoire de travail (AutoJs6 6.8.0 ou ultérieur requis)
* `Dépendance` Ajout de l'AAR du contrat d'outils de plugin AutoJs6 (version de contrat 1, construit depuis une révision source AutoJs6 figée, longueur et SHA-256 vérifiés)

#### v1.0.4

###### 2026/10/05

* `Amélioration` Les icônes du centre de plugins utilisent les tailles, positions, images claires et sombres et fonds circulaires réglés dans Icon Studio, avec les sources et paramètres permettant de les reproduire
* `Amélioration` Les icônes des informations d'application Android utilisent les illustrations et les fonds clairs et sombres d'Icon Studio, en conservant les images transparentes du centre de plugins et les choix du lanceur

#### v1.0.3

###### 2026/09/19

* `Correctif` Avertissements de lecture SDK XML v4 avec AGP 9.1 et contrôles d'alignement natif des APK déclenchés par erreur lors de l'assemblage des tests unitaires JVM, avec les plugins de compilation partagés 1.8.3
* `Amélioration` compileSdk et targetSdk passent à 37 (Android 17) ; le comportement du plugin ne dépend pas de la nouvelle cible

##### Pour plus d'historique des versions

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-fr.md)

### Licence

Le pont et la distribution libimagequant sont fournis sous GPLv3 ou ultérieure. libpng conserve sa licence d'origine. Le runtime C++ LLVM lié statiquement relève de la licence Apache 2.0 avec exceptions LLVM.

Chaque APK contient `GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md` et `BUILD-SOURCE.md` sous `assets/licenses/imagequant/`. Le code source natif correspondant complet se trouve dans `app/src/main/cpp/`.

### Structure des ressources

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` contient les descriptions localisées du plugin; `plugin_instruction.md` contient les instructions d'utilisation affichées par l'hôte. README et CHANGELOG sont générés depuis des sources JSON par `.python/generate_markdown.py`, et la sortie CHANGELOG complète est écrite dans `app/src/main/assets/doc/`.

### Liens

- [AutoJs6](https://supermonster003.github.io/AutoJs6-Documentation/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
