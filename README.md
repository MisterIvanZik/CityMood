# CityMood

Application mobile Android développée en **Kotlin** avec **Jetpack Compose** et **Material 3** dans le cadre du projet **ESGI 4AL1**.

**Auteurs** : Ivan Zazic & Clara Lisika

---

## Présentation

**CityMood** permet de découvrir des lieux autour de soi selon son ambiance (*Mood*) et son budget, de sauvegarder ses favoris **100 % hors-ligne** dans des carnets personnalisés, de vaincre l'indécision avec un tirage aléatoire (*Le Déclic*) et de planifier une soirée en 2 étapes.

### Fonctionnalités principales
- **Accueil & Authentification locale** : inscription et connexion locales avec Room (mots de passe hashés en SHA-256) et maintien automatique de session via Jetpack DataStore.
- **Carte interactive** : Google Maps SDK for Compose, géolocalisation GPS, marqueurs colorés par Mood (*Food*, *Fête*, *Chill*, *Date*, *Plein air*), filtres rapides Mood + Budget (`€`, `€€`, `€€€`), bouton *"Rechercher dans cette zone"* et carte d'aperçu.
- **Fiche détail d'un lieu** : adresse, catégorie, budget, horaires, ajout à un carnet thématique et lancement d'itinéraire externe Google Maps.
- **Mes Carnets (100 % hors-ligne)** : création et suppression de carnets personnalisés (*Restos*, *Bars avec les potes*, *À tester*...) et gestion des lieux sauvegardés avec Room.
- **Le Déclic** : sélection d'un Mood et d'un Budget puis tirage aléatoire animé d'un lieu à proximité.
- **Planificateur de soirée** : assemblage et sauvegarde locale d'une soirée en 2 étapes (*Étape 1 → Étape 2*) à partir des lieux enregistrés.
- **Dark Mode natif** : adaptation automatique au thème clair/sombre d'Android (`isSystemInDarkTheme()`).

---

## Architecture & Stack technique

Le projet suit une architecture **MVVM** stricte avec séparation claire des responsabilités (`Screen` → `ViewModel` + `StateFlow` → `Repository` → `DAO` / `DataStore` / `Retrofit`) :

```text
com.esgi.citymood/
├── model/          # Modèles métier immuables (Mood, Budget, Place)
├── data/
│   ├── local/      # Room (entités, DAO, CityMoodDatabase) + DataStore (SessionManager)
│   ├── remote/     # API Geoapify Places v2 (Retrofit + Gson, DTO)
│   └── repository/ # Logique métier & cache mémoire TTL (5 min)
└── ui/
    ├── theme/      # Palette CityMood (Light & Dark Material 3)
    ├── components/ # Composants réutilisables (CityMoodBottomBar)
    ├── navigation/ # Routes & CityMoodNavGraph
    └── screens/    # welcome, auth, map, detail, declic, notebooks, planner
```

- **Langage & UI** : Kotlin 2.2, Jetpack Compose (Material 3), Navigation Compose, Coil
- **Données locales** : Room (KSP), Jetpack DataStore Preferences
- **Réseau & Cartographie** : Retrofit + Gson, API Geoapify Places (avec cache TTL en mémoire), Google Maps Compose, Play Services Location
- **Tests** : JUnit 4, Mockito (`mockito-kotlin`), `kotlinx-coroutines-test`

---

## Lancer le projet

1. Cloner le dépôt et l'ouvrir dans **Android Studio**.
2. Ajouter vos clés API dans le fichier `local.properties` à la racine du projet (ignoré par Git) :
   ```properties
   MAPS_API_KEY=votre_cle_google_maps_sdk_for_android
   GEOAPIFY_API_KEY=votre_cle_geoapify_places
   ```
3. Lancer l'application sur un émulateur ou un appareil Android (`minSdk = 28`).

### Lancer les tests unitaires
```bash
./gradlew :app:testDebugUnitTest
```
