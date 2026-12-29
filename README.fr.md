# Vision Launcher

*[English version](README.md)*

## Pourquoi cette application

La [vision guidée](https://support.google.com/accessibility/android/answer/18365638?hl=fr), un mode de Gemini Live, décrit à voix haute ce que voit la caméra du téléphone et répond aux questions. Elle peut aider les personnes aveugles ou malvoyantes à lire une étiquette ou à retrouver un objet, par exemple.

Mais pour la lancer, il faut presque y voir. Il faut trouver la bonne application ou un petit bouton d'accessibilité, attendre sans savoir si cela fonctionne, puis retrouver l'écran d'accueil. Une seule fausse manipulation peut laisser l'utilisateur bloqué sur un écran inconnu.

Vision Launcher supprime ces obstacles, pour qu'une personne qui ne peut pas lire l'écran puisse lancer et arrêter la vision guidée sans aide :

- **Une seule action :** l'écran d'accueil est un bouton unique qui couvre presque tout l'écran, prêt dès que le téléphone est allumé.
- **Du son à chaque étape :** le téléphone dit ce qui se passe, y compris en cas d'échec.
- **Un arrêt simple :** il suffit de dire au revoir à Gemini ou d'appuyer sur le bouton marche/arrêt, et le téléphone revient de lui-même au bouton.

L'application ne remplace pas Gemini : elle en facilite seulement l'accès. Une personne voyante configure le téléphone une seule fois.

> **Attention :** la vision guidée peut se tromper. Google précise que ce n'est pas une aide à la mobilité, et qu'il ne faut pas l'utiliser pour se déplacer ou détecter des obstacles.

Ce projet est indépendant et n'est pas affilié à Google.

## Ce que l'utilisateur entend et fait

1. L'écran d'accueil dit : « Accueil. Pour voir, touchez le milieu de l'écran. »
2. Quand on touche le bouton, le téléphone vibre et dit : « J'ouvre la vision. Patientez. »
3. Un bip toutes les 2 secondes indique que Gemini démarre encore. Il s'arrête quand la caméra s'ouvre.
4. L'utilisateur parle avec Gemini.
5. Pour terminer, il dit au revoir à Gemini ou appuie brièvement sur le bouton marche/arrêt. Le téléphone revient au bouton.

En cas de problème, l'application dit quoi faire, à voix haute et à l'écran. Si TalkBack est activé, elle ne dit pas son message d'accueil, car TalkBack annonce déjà l'écran.

## Installation sur un téléphone

Une personne voyante doit s'en charger une fois, en plusieurs étapes dans les paramètres d'Android. Les noms ci-dessous sont ceux d'un Android récent proche de celui des Pixel ; d'autres marques peuvent les placer ailleurs.

### Ce qu'il faut

- Un téléphone sous Android 12 ou plus récent.
- L'application Gemini, à jour et connectée à un compte Google. Ne comparez pas les numéros de version de Gemini : Google a changé la numérotation, et la 1.0.411 (décembre 2026) est plus récente que la 1.0.1009.
- La vision guidée disponible sur ce téléphone. Google la déploie progressivement.
- Un ordinateur pour compiler et installer l'application : il n'y a pas encore de version prête à télécharger.

### 1. Préparer la vision guidée

1. Dans Gemini, touchez la photo de profil, puis Paramètres, et activez **Utiliser la vision guidée avec Live**.
2. Lancez une fois Gemini Live avec la caméra, et acceptez les autorisations du micro et de la caméra.
3. Dans les paramètres d'Android, ouvrez **Accessibilité > Vision guidée**, activez le **raccourci Vision guidée** et choisissez **Bouton Accessibilité**.

La vision guidée doit être le **seul** raccourci du bouton Accessibilité. S'il y en a plusieurs, Android peut afficher un menu au lieu d'ouvrir la vision guidée.

### 2. Installer l'application

1. Sur le téléphone, activez le [débogage USB](https://developer.android.com/studio/debug/dev-options?hl=fr), puis reliez le téléphone à l'ordinateur.
2. [Compilez et installez l'application](#compilation).

### 3. Activer le service Vision Launcher

1. Dans les paramètres d'Android, ouvrez **Accessibilité > Vision Launcher** et activez le service.
2. Laissez le **raccourci Vision Launcher désactivé**. S'il est activé, le gros bouton n'ouvre plus la vision guidée.

Si vous avez copié l'APK sur le téléphone au lieu de l'installer par USB, Android 13 ou plus récent peut refuser avec un message sur les paramètres restreints. Ouvrez **Paramètres > Applications > Vision Launcher**, puis le menu à trois points, et choisissez **Autoriser les paramètres restreints**.

### 4. Tester, puis en faire l'écran d'accueil

1. Ouvrez **Vision Launcher**, écoutez le message d'accueil et touchez le bouton. La vision guidée doit s'ouvrir.
2. Dites au revoir à Gemini. Après quelques secondes, le téléphone doit revenir au bouton.
3. Si tout fonctionne, ouvrez **Paramètres > Applications > Applications par défaut > Application d'accueil** et choisissez **Vision Launcher**.

### 5. Réglages conseillés

- **La navigation à trois boutons**, pour que le bouton Accueil soit toujours au même endroit.
- **Pas de code PIN**, si l'utilisateur accepte le risque : toute personne qui prend le téléphone peut alors s'en servir. Avec un code, il faut le saisir après chaque redémarrage et chaque verrouillage de l'écran, avant que Vision Launcher puisse s'ouvrir.

### Revenir en arrière

Pour retrouver l'écran d'accueil précédent, ouvrez les paramètres depuis le volet des notifications et choisissez une autre application dans **Applications > Applications par défaut > Application d'accueil**.

## En cas de problème

| Ce que dit l'application | Que faire |
| --- | --- |
| « La vision n'est pas disponible… » | Installez, activez ou mettez à jour Gemini. S'il est à jour, Google a peut-être modifié la vision guidée : voir [Limites](#limites). |
| « Quelqu'un doit activer Vision Launcher dans les réglages d'accessibilité… » | Activez le service Vision Launcher (étape 3). Android le désactive si on force l'arrêt de l'application. |
| « La vision est bloquée par son propre raccourci… » | Désactivez le raccourci Vision Launcher (étape 3). |
| « …choisir la vision guidée comme seul raccourci du bouton Accessibilité. » | Refaites l'étape 1, et retirez tout autre raccourci du bouton Accessibilité. |
| « La vision ne s'est pas ouverte… » | Réessayez. Si l'échec persiste, touchez directement le bouton Accessibilité d'Android : s'il échoue aussi, le problème vient de Gemini ou de ses réglages. |
| « La vision n'a pas démarré… » | Aucune caméra ne s'est ouverte en 45 secondes. Vérifiez la connexion internet et l'autorisation de la caméra pour Gemini. |
| Rien, ou de l'anglais sur un téléphone dans une autre langue | Installez une voix pour la langue du téléphone dans les paramètres de synthèse vocale d'Android. |

Pour lire les journaux, reliez le téléphone et lancez `adb logcat -s VisionLauncher`.

## Fonctionnement

L'application n'a pas accès au réseau, et n'utilise elle-même ni la caméra ni le micro. Elle compte trois classes, dans [`app/src/main/java`](app/src/main/java/io/github/rsaugier/visionlauncher) :

| Classe | Rôle |
| --- | --- |
| `MainActivity` | L'écran d'accueil : le bouton, les messages parlés et la vérification des réglages. |
| `VisionService` | Le service d'accessibilité, qui appuie sur le bouton Accessibilité et ramène à l'accueil. |
| `SessionWatcher` | Suit une session de vision guidée de l'extérieur, pour savoir quand elle commence et se termine. |

### Ouvrir la vision guidée

Le gros bouton demande à Android d'appuyer sur son propre bouton Accessibilité (`GLOBAL_ACTION_ACCESSIBILITY_BUTTON`), dont le raccourci est la vision guidée. Seul un service d'accessibilité peut le faire : c'est pourquoi il faut activer Vision Launcher dans les paramètres d'accessibilité. Le service ne reçoit aucun événement et ne peut pas lire l'écran.

La version 0.1 lançait directement la cible de ce raccourci : `com.google.android.apps.bard/.shellapp.VisualInterpreterShortcutActivity`. Dans nos essais avec Gemini 1.0.411, cette activité se fermait aussitôt quand une application ou adb la lançait, et ouvrait Gemini quand le système le faisait.

Android propose un raccourci pour chaque service d'accessibilité, et une application ne peut ni le masquer ni le verrouiller. Avant chaque lancement, l'application vérifie donc que la vision guidée est le seul raccourci du bouton Accessibilité. Sinon, elle le dit au lieu d'ouvrir le menu d'Android.

### Suivre la session

Android indique à toute application quand une caméra ou le micro est utilisé, sans donner accès aux images ni au son.

- **Début :** l'application émet un bip toutes les 2 secondes jusqu'à ce qu'une caméra s'ouvre. Si l'écran d'accueil est toujours affiché après 5 secondes, ou si aucune caméra ne s'est ouverte après 45 secondes, elle le dit à voix haute.
- **Fin :** quand les caméras et le micro sont tous libres depuis 4 secondes, le service ramène à l'accueil. Une simple pause de la caméra ne termine pas la session, car le micro reste utilisé. Mettre Gemini Live en attente libère les deux, et la termine donc.
- **Appels :** le service ne quitte jamais l'écran d'un appel entrant ou en cours.

### Terminer avec le bouton marche/arrêt

Éteindre l'écran pendant une session ramène aussi à l'accueil, sauf pendant un appel. Gemini ferme alors la caméra mais, sur notre téléphone sans verrouillage, continue d'écouter. Une application ne peut pas en arrêter une autre : le service prend donc la priorité audio pendant 10 secondes au plus, pour demander à Gemini de se taire. Dans notre essai (Gemini 1.0.411, décembre 2026), Gemini a aussitôt libéré le micro.

D'après Google, la conversation continue si l'utilisation de Gemini sans déverrouillage est activée dans les paramètres de Gemini (Gemini sur l'écran de verrouillage), et passe en attente sinon.

### Limites

- L'application dépend d'éléments non documentés d'Android et de Gemini : le nom de l'activité de la vision guidée et le réglage `accessibility_button_targets`. Google peut les modifier.
- Elle n'a été testée que sur un seul téléphone, un Fairphone 3.

## Langues

L'application suit la langue du téléphone, pour les messages affichés comme pour les messages parlés : français, allemand, anglais, arabe, espagnol, hindi, italien, japonais, néerlandais, polonais, portugais et turc. Avec Android 13 ou plus récent, on peut aussi choisir une langue pour cette seule application, dans **Paramètres > Applications > Vision Launcher > Langue**.

Si le téléphone n'a pas de voix pour sa langue, l'application parle anglais.

Toutes les traductions, sauf l'anglais et le français, sont automatiques et n'ont pas été relues par des locuteurs natifs. Les corrections sont bienvenues.

### Ajouter ou corriger une traduction

1. Copiez [`app/src/main/res/values/strings.xml`](app/src/main/res/values/strings.xml) dans `values-xx/strings.xml`, où `xx` est le code de la langue. Retirez `app_name`.
2. Donnez le même code à `tts_language` : il choisit la voix.
3. Traduisez les messages. La plupart sont lus à voix haute : gardez-les courts et faciles à suivre à l'oreille.
4. Pour la vision guidée et le bouton Accessibilité, reprenez les noms affichés par Android et Gemini dans cette langue, pour qu'un aidant les retrouve. La [page d'aide](https://support.google.com/accessibility/android/answer/18365638) de Google les donne : changez sa langue en bas de page.
5. Lancez `gradlew lintDebug`, qui signale les messages manquants. La langue s'ajoute d'elle-même aux paramètres d'Android.

## Compilation

Il faut le SDK Android (plateforme 35) et le JDK 17 ou plus récent. [Android Studio](https://developer.android.com/studio?hl=fr) contient les deux : ouvrez le dossier, reliez le téléphone et cliquez sur Run.

En ligne de commande, avec le téléphone relié :

```
gradlew installDebug
```

Sous macOS ou Linux, utilisez `./gradlew`. Pour obtenir seulement l'APK, lancez `gradlew assembleDebug` ; il est créé dans `app/build/outputs/apk/debug`.

`install.bat` (Windows) installe un APK nommé `VisionLauncher-<version>.apk` depuis ce dossier et garde un journal, ce qui aide quand quelqu'un d'autre doit s'en charger. La version attendue est indiquée au début du fichier.

Un APK compilé sur un autre ordinateur a une signature différente : Android le refuse comme mise à jour. Désinstallez d'abord Vision Launcher, puis refaites les étapes 2 à 4 de l'installation.

## Licence

[MIT](LICENSE)
