# PS4 Controller — manette PS4 sur Android via Wi-Fi

Transforme votre téléphone Android en **manette pour PS4** grâce au protocole officiel
**Lecture à distance (Remote Play)** de Sony, en Wi-Fi. L'application s'associe à la console
avec **votre propre compte PSN**, puis lui envoie l'état des boutons : la PS4 voit alors une
manette active. Les boutons tactiles à l'écran remplacent la DualShock 4.

> ℹ️ **Pourquoi pas le Bluetooth ?** Une application Android sans root ne peut pas se faire
> passer pour une vraie DualShock 4 en Bluetooth : la PS4 identifie la manette par l'ID
> matériel Sony (non modifiable par une app) et refait périodiquement une authentification
> cryptographique signée par Sony. Une manette tierce logicielle est donc refusée, ou coupée
> au bout de ~8 minutes. Le Wi-Fi via Remote Play est le **seul chemin sans matériel** qui
> fonctionne vraiment, et il est 100 % légal (votre compte, aucune clé Sony extraite).

## Fonctionnalités

- Manette tactile complète : 2 sticks, croix directionnelle, △ ○ ✕ □, L1/R1/L2/R2,
  L3/R3, SHARE/OPTIONS, pavé tactile et bouton PS.
- Prise en charge d'une **manette physique** branchée/appairée au téléphone.
- Découverte automatique de la PS4 sur le réseau + ajout manuel par IP.
- **Réveil de la console** depuis le mode repos.
- Vibration du téléphone (retour haptique) quand le jeu l'envoie.
- Vidéo réglée par défaut sur **360p / 30 fps** (légère) ; réglable dans les paramètres.

## Prérequis

- Téléphone **Android 7.0+**.
- Une **PS4** (ou PS4 Pro) et le téléphone sur **le même réseau Wi-Fi/box**
  (PS4 en Ethernet + Wi-Fi 5 GHz fortement conseillés pour la réactivité).
- Un **compte PSN** (gratuit).

## Préparer la PS4 (une seule fois)

1. `Paramètres` → `Paramètres de connexion de la lecture à distance` →
   cochez **« Activer la lecture à distance »**.
2. `Paramètres` → `Gestion du compte` → **« Activer en tant que PS4 principale »**.
3. Pour pouvoir la réveiller depuis le téléphone :
   `Paramètres` → `Paramètres d'économie d'énergie` →
   `Fonctionnalités disponibles en mode repos` → cochez
   **« Rester connecté à Internet »** et **« Activer la mise en marche de la PS4 via le réseau »**.

## Installer l'application

1. Onglet **Actions** du dépôt → dernier build → artifact **`ps4-controller-apk`**
   (ou onglet **Releases** si disponible).
2. Copiez l'APK sur le téléphone, autorisez l'installation de sources inconnues, installez.

## Associer le téléphone à la PS4

1. Ouvrez l'application : elle détecte la PS4 sur le réseau (sinon, ajoutez-la par son IP).
2. Lancez l'association : il faut votre **identifiant de compte PSN** (l'app vous guide pour
   l'obtenir en vous connectant à Sony dans le navigateur).
3. Sur la PS4 : `Paramètres` → `Paramètres de connexion de la lecture à distance` →
   **« Ajouter un appareil »** → un **code à 8 chiffres** s'affiche.
4. Saisissez ce code dans l'application. L'association est enregistrée.
5. Les fois suivantes : ouvrez l'app, sélectionnez la console, **Connecter**.

## Limites connues

- Latence réseau ~30–80 ms selon le Wi-Fi : parfait pour la plupart des jeux, moins pour le
  très haut niveau compétitif.
- Conçu et testé pour la **PS4**. La PS5 utilise un protocole proche mais n'est pas garantie.
- Remote Play diffuse aussi l'image de la console : ce n'est pas désactivable côté PS4, mais
  la résolution est réglée au minimum par défaut pour rester léger.

## Compilation

```bash
git clone --recursive <url-du-dépôt>
cd Ps4-contr-leur-
./gradlew :app:assembleDebug
```

Nécessite le SDK Android (API 35), le NDK `28.2.13676358` et CMake `3.22.1`.
Le workflow GitHub Actions (`.github/workflows/build.yml`) compile l'APK à chaque push.

## Licence et attribution

Ce projet est distribué sous **AGPL-3.0** (voir [`LICENSE`](LICENSE)).

Le moteur Remote Play provient de **chiaki-ng** (https://github.com/streetpea/chiaki-ng),
lui-même dérivé de **Chiaki** de Florian Märkl, sous AGPL-3.0 avec exception OpenSSL. Il est
intégré ici comme sous-module Git (`third-party/chiaki-ng`, version `v1.10.1`). L'interface,
le branding et la configuration de ce dépôt ont été adaptés ; tout le crédit du moteur revient
à ces projets.
