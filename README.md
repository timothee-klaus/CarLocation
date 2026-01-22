# Application Mobile de Location de Véhicules 🚗

Application Android native développée en Kotlin avec Jetpack Compose et Firebase.

## 📋 État du Projet

### ✅ Complété

#### 1. Configuration du Projet
- ✅ Configuration Gradle avec toutes les dépendances
- ✅ Jetpack Compose activé
- ✅ Firebase (Auth, Firestore, Storage) configuré
- ✅ Material Design 3
- ✅ Navigation Compose
- ✅ Room Database
- ✅ Coil pour les images
- ✅ Coroutines et Flow

#### 2. Architecture MVVM
- ✅ Séparation en couches (data, domain, ui)
- ✅ Models de données (User, Vehicle, Booking, Inspection)
- ✅ Repositories (AuthRepository, VehicleRepository, BookingRepository)
- ✅ ViewModels (LoginViewModel, RegisterViewModel)
- ✅ Result wrapper pour la gestion des états

#### 3. UI/Theme
- ✅ Theme Material Design 3 complet
- ✅ Couleurs personnalisées (Bleu #1976D2, Orange #FF6F00)
- ✅ Typography complète
- ✅ Composants réutilisables:
  - VehicleCard
  - BookingCard
  - StatusBadge
  - PrimaryButton, SecondaryButton
  - CustomTextField
  - LoadingIndicator, EmptyState
  - ErrorMessage, SuccessMessage

#### 4. Module Authentification
- ✅ LoginScreen (connexion, mot de passe oublié)
- ✅ RegisterScreen (inscription complète)
- ✅ LoginViewModel avec gestion d'état
- ✅ RegisterViewModel avec validation
- ✅ AuthRepository avec Firebase Auth et Firestore

#### 5. Navigation
- ✅ Routes définies
- ✅ NavGraph configuré
- ✅ MainActivity avec Compose

#### 6. Utilitaires
- ✅ PriceCalculator (calcul des prix de réservation)
- ✅ Extensions sur les models

## 🚀 Prochaines Étapes

### À Implémenter

1. **HomeScreen** - Écran d'accueil
   - Header avec menu et notifications
   - Bienvenue avec avatar
   - Barre de recherche
   - Catégories de véhicules
   - Liste des véhicules disponibles
   - Bottom Navigation

2. **Module Véhicules**
   - VehicleListScreen (liste avec filtres)
   - VehicleDetailScreen (détails complets)
   - FilterScreen (filtres avancés)
   - VehicleViewModel

3. **Module Réservations**
   - CreateBookingScreen (formulaire de réservation)
   - BookingConfirmationScreen (confirmation)
   - MyBookingsScreen (liste des réservations)
   - BookingDetailScreen (détails)
   - BookingViewModel

4. **Module Inspection**
   - InspectionScreen (état des lieux)
   - Capture de photos (6 minimum)
   - Checklist
   - InspectionViewModel

5. **Module Profil**
   - ProfileScreen (affichage profil)
   - EditProfileScreen (édition)
   - DocumentsScreen (upload permis/CNI)
   - ProfileViewModel

6. **Module Contact**
   - ContactScreen (infos entreprise)
   - Intégration Google Maps

## 📦 Installation

### 1. Configuration Firebase

**Important**: Remplacez le fichier `app/google-services.json` par votre propre configuration Firebase.

1. Allez sur [Firebase Console](https://console.firebase.google.com/)
2. Créez un nouveau projet ou utilisez un existant
3. Ajoutez une application Android
4. Package name: `tg.univlome.locationdevoiture`
5. Téléchargez le fichier `google-services.json`
6. Remplacez `app/google-services.json` par le fichier téléchargé

### 2. Configuration Firebase (Console)

#### Activer Authentication
1. Authentication > Sign-in method
2. Activer "Email/Password"

#### Créer Firestore Database
1. Firestore Database > Create database
2. Mode "Test" (pour le développement)

#### Configurer Storage
1. Storage > Get started
2. Mode "Test" (pour le développement)

#### Règles de sécurité Firestore

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    function isAuthenticated() {
      return request.auth != null;
    }
    
    function isOwner(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }
    
    // Users
    match /users/{userId} {
      allow read, write: if isOwner(userId);
    }
    
    // Vehicles (lecture seule pour clients)
    match /vehicles/{vehicleId} {
      allow read: if isAuthenticated();
      allow write: if false; // Admin uniquement
    }
    
    // Bookings
    match /bookings/{bookingId} {
      allow read: if isAuthenticated() && resource.data.userId == request.auth.uid;
      allow create: if isAuthenticated() && request.resource.data.userId == request.auth.uid;
      allow update: if isAuthenticated() && resource.data.userId == request.auth.uid;
      allow delete: if false;
    }
  }
}
```

#### Règles de sécurité Storage

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /user_documents/{userId}/{allPaths=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    match /inspections/{allPaths=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### 3. Données de Test

#### Ajouter des véhicules dans Firestore

Collection: `vehicles`

```json
{
  "vehicleId": "vehicle_001",
  "brand": "Toyota",
  "model": "Corolla",
  "year": 2023,
  "category": "Économique",
  "licensePlate": "TG-1234-AB",
  "color": "Blanc",
  "seats": 5,
  "transmission": "Automatique",
  "fuelType": "Essence",
  "mileage": 15000,
  "pricePerDay": 25000,
  "description": "Véhicule économique et confortable pour vos déplacements quotidiens.",
  "imageUrls": [
    "https://example.com/toyota-corolla-1.jpg"
  ],
  "features": [
    "Climatisation",
    "Bluetooth",
    "GPS intégré",
    "Caméra de recul"
  ],
  "status": "Disponible",
  "isAvailable": true,
  "location": "Agence principale - Lomé",
  "createdAt": "2024-01-15T10:00:00Z"
}
```

Créez plusieurs véhicules avec différentes catégories:
- Économique: Toyota Corolla, Hyundai Accent
- SUV: Toyota RAV4, Honda CR-V
- Luxe: Mercedes Classe C, BMW Série 3
- Utilitaire: Toyota Hilux, Ford Ranger

### 4. Synchroniser le Projet

```bash
cd /home/richard/RICHARD/EPL/S5/programmation_mobile/LocationdeVoiture
./gradlew clean build
```

### 5. Lancer l'Application

1. Connectez un appareil Android ou lancez un émulateur
2. Dans Android Studio: Run > Run 'app'
3. Ou via la ligne de commande:
```bash
./gradlew installDebug
```

## 🔧 Structure du Projet

```
app/src/main/java/tg/univlome/locationdevoiture/
├── data/
│   ├── model/              # User, Vehicle, Booking, Inspection
│   └── repository/         # AuthRepository, VehicleRepository, BookingRepository
│
├── domain/
│   └── util/               # Result, PriceCalculator
│
├── ui/
│   ├── theme/              # Color, Theme, Type
│   ├── components/         # VehicleCard, BookingCard, CommonComponents
│   ├── auth/               # LoginScreen, RegisterScreen + ViewModels
│   ├── home/               # À implémenter
│   ├── vehicles/           # À implémenter
│   ├── booking/            # À implémenter
│   ├── mybookings/         # À implémenter
│   ├── inspection/         # À implémenter
│   ├── profile/            # À implémenter
│   └── contact/            # À implémenter
│
├── navigation/             # Routes, NavGraph
└── MainActivity.kt
```

## 🎨 Captures d'Écran

### Écrans Implémentés
- ✅ Login
- ✅ Register

### À Venir
- 🔜 Home
- 🔜 Liste véhicules
- 🔜 Détail véhicule
- 🔜 Réservation
- 🔜 Mes réservations
- 🔜 Profil

## 📱 Fonctionnalités

### ✅ Disponibles
- Inscription utilisateur
- Connexion/Déconnexion
- Réinitialisation mot de passe

### 🔜 À Venir
- Navigation complète
- Recherche et filtres de véhicules
- Réservation de véhicules
- Gestion des réservations
- État des lieux (photos)
- Gestion du profil
- Upload de documents

## 🛠️ Technologies

- **Langage**: Kotlin
- **UI**: Jetpack Compose
- **Architecture**: MVVM
- **Backend**: Firebase (Auth, Firestore, Storage)
- **Navigation**: Navigation Compose
- **Asynchrone**: Coroutines + Flow
- **Cache**: Room Database
- **Images**: Coil
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## 📝 Notes Importantes

1. **Firebase**: Le fichier `google-services.json` fourni est un exemple. Vous DEVEZ le remplacer par votre propre configuration.

2. **Permissions**: Les permissions nécessaires (CAMERA, INTERNET, etc.) seront ajoutées dans le `AndroidManifest.xml` au fur et à mesure de l'implémentation des fonctionnalités.

3. **Images**: Pour les tests, utilisez des URL d'images publiques ou ajoutez des images dans Firebase Storage.

4. **Firestore**: Ajoutez des documents de test dans Firestore pour pouvoir tester les écrans de liste.

## 🐛 Résolution de Problèmes

### Erreur de build
```bash
./gradlew clean
./gradlew build --refresh-dependencies
```

### Firebase non initialisé
Vérifiez que le fichier `google-services.json` est correct et à la bonne place (`app/google-services.json`).

### Erreurs de dépendances
Vérifiez votre connexion internet et synchronisez le projet dans Android Studio.

## 👨‍💻 Développement

Pour continuer le développement, implémentez les écrans dans l'ordre suivant:

1. **HomeScreen** - Interface principale
2. **VehicleListScreen** - Liste des véhicules
3. **VehicleDetailScreen** - Détails d'un véhicule
4. **CreateBookingScreen** - Nouvelle réservation
5. **MyBookingsScreen** - Mes réservations
6. **ProfileScreen** - Mon profil

Chaque écran doit avoir:
- Son ViewModel
- Sa logique de navigation
- Gestion des états (loading, error, success)
- Interface Compose complète

## 📄 License

Ce projet est destiné à un usage éducatif.

---

**Développé avec ❤️ en Kotlin et Jetpack Compose**
