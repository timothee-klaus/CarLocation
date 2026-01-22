#!/bin/bash

echo "🔄 Synchronisation de l'IDE Android Studio..."

# Arrêter tous les daemons Gradle
echo "1. Arrêt des daemons Gradle..."
./gradlew --stop

# Nettoyer les caches
echo "2. Nettoyage des caches..."
rm -rf .gradle app/.gradle app/build build

# Reconstruire le projet
echo "3. Reconstruction du projet..."
./gradlew clean assembleDebug --no-daemon

if [ $? -eq 0 ]; then
    echo "✅ Build réussi!"
    echo ""
    echo "📋 Étapes suivantes dans Android Studio:"
    echo "   1. File → Invalidate Caches / Restart"
    echo "   2. Sélectionnez 'Invalidate and Restart'"
    echo "   3. Attendez que l'indexation soit terminée"
    echo "   4. Le bouton Run devrait redevenir vert"
    echo ""
    echo "ℹ️  Si le problème persiste:"
    echo "   - File → Sync Project with Gradle Files"
    echo "   - Ou redémarrez complètement l'IDE"
else
    echo "❌ Erreur de build!"
    exit 1
fi
