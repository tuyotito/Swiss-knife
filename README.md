# 🧰 Swiss Knife

Application Android sobre et rapide qui ouvre **et modifie** vos fichiers : PDF, Word (.docx), Excel/CSV, PowerPoint (.pptx), images et texte. Fonctionne **hors ligne** et apparaît dans « Ouvrir avec » pour tous les fichiers.

*Android app that opens and edits PDF, Word, Excel/CSV, PowerPoint, images and text files, fully offline.*

## Fonctions
| Type | Modifications possibles |
|---|---|
| PDF | stylo, surligneur, texte, gomme, rotation/suppression/déplacement de pages, fusion |
| Word (.docx) | mise en forme de base, listes, titres, couleur, chercher/remplacer |
| Excel / CSV | édition des cellules, lignes/colonnes, tri, somme |
| PowerPoint (.pptx) | édition des textes |
| Images | rotation, rognage, redimensionnement, filtres, dessin, texte |
| Texte | édition, chercher/remplacer |

Les fichiers sont enregistrés comme **nouvelles copies** dans *Téléchargements* ; l'original n'est jamais écrasé.

## Compiler l'APK
**Android Studio** : ouvrez le dossier, puis *Build > Build APK(s)*. Le premier build télécharge les bibliothèques JS (Internet requis sur le PC uniquement). L'appli installée n'utilise pas le réseau.

**Ligne de commande** (Gradle 8.7, JDK 17) :
```
gradle assembleDebug
```
L'APK est dans `app/build/outputs/apk/debug/`.

**GitHub Actions** : chaque push compile un APK, téléchargeable dans l'onglet *Actions > Artifacts*.

## Structure
- `app/src/main/assets/index.html` : tout l'éditeur (HTML/JS), à modifier librement
- `app/src/main/java/com/swissknife/app/MainActivity.java` : coque Android (WebView, ouverture de fichiers, enregistrement)
- `app/src/main/AndroidManifest.xml` : types de fichiers pris en charge

## Limites connues
- Formules Excel converties en valeurs ; images et mise en page complexe des Word perdues à l'export.
- Anciens formats .doc / .xls / .ppt non pris en charge.
- PDF : on ajoute des annotations par-dessus, le texte d'origine n'est pas modifiable.

## Licence
[MIT](LICENSE). Bibliothèques tierces : voir [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
