# Guide de Démarrage Rapide 🚀

## Étapes pour commencer

### 1. Synchroniser le projet

```bash
cd /home/richard/RICHARD/EPL/S5/programmation_mobile/LocationdeVoiture
./gradlew clean build
```

### 2. Configurer Firebase

#### Option A: Créer un nouveau projet Firebase
1. Allez sur https://console.firebase.google.com/
2. Cliquez sur "Ajouter un projet"
3. Nom du projet: "Location de Voiture"
4. Activez Google Analytics (optionnel)
5. Une fois créé, ajoutez une application Android:
   - Package: `tg.univlome.locationdevoiture`
   - Téléchargez `google-services.json`
   - Remplacez le fichier dans `app/google-services.json`

#### Option B: Utiliser le fichier temporaire (juste pour tester le build)
Le fichier `google-services.json` actuel est un placeholder. L'app ne fonctionnera pas avec Firebase sans une vraie configuration.

### 3. Activer les services Firebase

Dans la console Firebase:

1. **Authentication**
   - Menu: Authentication > Sign-in method
   - Activer: "Email/Password"

2. **Firestore Database**
   - Menu: Firestore Database
   - Créer une base de données en mode "test"
   - Copier les règles depuis le README.md

3. **Storage**
   - Menu: Storage
   - Démarrer en mode "test"
   - Copier les règles depuis le README.md

### 4. Ajouter des données de test

Dans Firestore, créez la collection `vehicles` avec quelques documents:

```javascript
// Document 1: vehicles/v001
{
  vehicleId: "v001",
  brand: "Toyota",
  model: "Corolla",
  year: 2023,
  category: "Économique",
  licensePlate: "TG-1234-AB",
  color: "Blanc",
  seats: 5,
  transmission: "Automatique",
  fuelType: "Essence",
  mileage: 15000,
  pricePerDay: 25000,
  description: "Véhicule économique et confortable",
  imageUrls: ["https://via.placeholder.com/400x300/1976D2/FFFFFF?text=Toyota+Corolla"],
  features: ["Climatisation", "Bluetooth", "GPS", "Caméra de recul"],
  status: "Disponible",
  isAvailable: true,
  location: "Agence principale - Lomé",
  createdAt: "2024-01-15T10:00:00Z"
}

// Document 2: vehicles/v002
{
  vehicleId: "v002",
  brand: "Toyota",
  model: "RAV4",
  year: 2023,
  category: "SUV",
  licensePlate: "TG-5678-CD",
  color: "Noir",
  seats: 5,
  transmission: "Automatique",
  fuelType: "Essence",
  mileage: 8000,
  pricePerDay: 45000,
  description: "SUV spacieux et puissant",
  imageUrls: ["https://via.placeholder.com/400x300/FF6F00/FFFFFF?text=Toyota+RAV4"],
  features: ["Climatisation", "4x4", "Toit ouvrant", "Caméra 360°"],
  status: "Disponible",
  isAvailable: true,
  location: "Agence principale - Lomé",
  createdAt: "2024-01-15T10:00:00Z"
}
```

### 5. Lancer l'application

#### Avec Android Studio
1. Ouvrez le projet dans Android Studio
2. Attendez la synchronisation Gradle
3. Cliquez sur Run (Shift+F10)

#### Avec la ligne de commande
```bash
# Installer sur un appareil connecté ou émulateur
./gradlew installDebug

# Ou construire l'APK
./gradlew assembleDebug
# L'APK sera dans: app/build/outputs/apk/debug/
```

### 6. Tester l'application

1. **Inscription**
   - Ouvrez l'app
   - Cliquez sur "S'inscrire"
   - Remplissez le formulaire
   - Acceptez les CGU
   - Cliquez sur "S'inscrire"

2. **Connexion**
   - Utilisez l'email et le mot de passe créés
   - Cliquez sur "Se connecter"

3. **Écran d'accueil**
   - Vous devriez voir un écran placeholder
   - Bouton "Se déconnecter" disponible

## ⚠️ Problèmes Courants

### Build échoue
```bash
# Nettoyer et rebuild
./gradlew clean
./gradlew build --stacktrace
```

### Dépendances non résolues
```bash
# Refresh dependencies
./gradlew build --refresh-dependencies
```

### Firebase Auth ne fonctionne pas
- Vérifiez que `google-services.json` est correct
- Vérifiez que l'authentification Email/Password est activée
- Vérifiez votre connexion internet

### App crash au démarrage
- Vérifiez les logs: `adb logcat | grep -i firebase`
- Assurez-vous que Firebase est bien configuré

## 📋 Checklist de Démarrage

- [ ] Gradle build réussit
- [ ] Fichier `google-services.json` configuré
- [ ] Firebase Authentication activé
- [ ] Firestore Database créé
- [ ] Storage activé
- [ ] Données de test ajoutées
- [ ] App lance sur émulateur/appareil
- [ ] Inscription fonctionne
- [ ] Connexion fonctionne

## 🎯 Prochaines Étapes

Une fois que l'app fonctionne:

1. Implémenter le **HomeScreen** avec:
   - Liste des catégories
   - Liste des véhicules disponibles
   - Barre de recherche
   - Bottom Navigation

2. Implémenter le **VehicleListScreen** avec:
   - Liste complète des véhicules
   - Filtres (catégorie, prix, transmission)
   - Navigation vers le détail

3. Et ainsi de suite selon le plan dans le README.md

## 💡 Astuces

### Voir les logs Firebase
```bash
adb logcat | grep -E "firebase|FirebaseAuth|Firestore"
```

### Voir les erreurs d'app
```bash
adb logcat | grep -E "AndroidRuntime|FATAL"
```

### Rebuild complet
```bash
./gradlew clean
rm -rf .gradle
./gradlew build
```

### Vérifier la configuration
```bash
# Vérifier que google-services.json existe
ls -la app/google-services.json

# Vérifier le package name
grep "package_name" app/google-services.json
```

## 📞 Support

Si vous rencontrez des problèmes:
1. Consultez le README.md complet
2. Vérifiez la documentation Firebase: https://firebase.google.com/docs
3. Consultez la documentation Jetpack Compose: https://developer.android.com/jetpack/compose

---

**Bon développement! 🎉**
