# PS4 Controller — manette virtuelle DualShock 4 pour Android

Transforme votre téléphone Android en manette PS4 : l'application s'enregistre comme
périphérique Bluetooth HID avec le descripteur de rapport exact de la DualShock 4
(report ID 0x11, 78 octets) et envoie à la console exactement le même format de
signal qu'une vraie manette.

## Interface

- 2 sticks analogiques tactiles (gauche / droite)
- Croix directionnelle
- △ ○ ✕ □
- L1 / R1 / L2 / R2 (gâchettes analogiques 0–255)
- SHARE / OPTIONS / PS

## Installation

1. Ouvrez l'onglet **Releases** du dépôt (ou l'onglet **Actions** > dernier build > artifact `ps4-controller-apk`).
2. Téléchargez `app-debug.apk` sur votre téléphone.
3. Autorisez l'installation d'applications inconnues si demandé, puis installez.

## Connexion à la PS4

1. Ouvrez l'application et **autorisez l'accès Bluetooth**.
2. Attendez « HID : prêt ».
3. Appuyez sur **Rendre visible** (le téléphone devient détectable 5 minutes).
4. Sur la PS4 : *Paramètres > Périphériques > Appareils Bluetooth* — le téléphone apparaît dans la liste : sélectionnez-le pour l'appairer.
5. Retournez dans l'application : le statut passe à « PS4 : connectée ».
6. Pour les connexions suivantes, appuyez simplement sur **Connecter PS4**.

## Limites connues

- Nécessite Android 9+ ; l'appairage dépend du firmware de la PS4 (les consoles acceptant les manettes tierces fonctionnent).
- Aucune authentification cryptographique Sony : la PS5 n'est pas compatible.
- Latence Bluetooth tactile de 10–40 ms, non adaptée au très haut niveau compétitif.
- Pas de gyroscope ni de retour de vibration transmis à la console.

## Compilation

```bash
gradle app:assembleDebug
```
Le workflow GitHub Actions (.github/workflows/build.yml) construit l'APK à chaque push.
