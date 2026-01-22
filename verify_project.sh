#!/bin/bash

# Script de vérification du projet Location de Véhicules
# Ce script vérifie que tous les fichiers nécessaires sont présents

echo "🚗 Vérification du Projet Location de Véhicules"
echo "================================================"
echo ""

# Couleurs
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

check_file() {
    if [ -f "$1" ]; then
        echo -e "${GREEN}✓${NC} $1"
        return 0
    else
        echo -e "${RED}✗${NC} $1 ${RED}MANQUANT${NC}"
        return 1
    fi
}

check_dir() {
    if [ -d "$1" ]; then
        echo -e "${GREEN}✓${NC} $1/"
        return 0
    else
        echo -e "${RED}✗${NC} $1/ ${RED}MANQUANT${NC}"
        return 1
    fi
}

total=0
passed=0

# Configuration Gradle
echo "📦 Configuration Gradle"
echo "----------------------"
((total++)); check_file "gradle/libs.versions.toml" && ((passed++))
((total++)); check_file "build.gradle.kts" && ((passed++))
((total++)); check_file "app/build.gradle.kts" && ((passed++))
echo ""

# Firebase
echo "🔥 Firebase"
echo "-----------"
((total++))
if [ -f "app/google-services.json" ]; then
    if grep -q "location-voiture-togo" app/google-services.json; then
        echo -e "${YELLOW}⚠${NC} app/google-services.json ${YELLOW}(Placeholder - À remplacer)${NC}"
    else
        echo -e "${GREEN}✓${NC} app/google-services.json ${GREEN}(Configuré)${NC}"
    fi
    ((passed++))
else
    echo -e "${RED}✗${NC} app/google-services.json ${RED}MANQUANT${NC}"
fi
echo ""

# Models
echo "📋 Models"
echo "---------"
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/data/model/User.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/data/model/Vehicle.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/data/model/Booking.kt" && ((passed++))
echo ""

# Repositories
echo "🗄️  Repositories"
echo "---------------"
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/data/repository/AuthRepository.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/data/repository/VehicleRepository.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/data/repository/BookingRepository.kt" && ((passed++))
echo ""

# Domain
echo "🎯 Domain"
echo "---------"
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/domain/util/Result.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/domain/util/PriceCalculator.kt" && ((passed++))
echo ""

# UI Theme
echo "🎨 UI Theme"
echo "-----------"
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/ui/theme/Color.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/ui/theme/Type.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/ui/theme/Theme.kt" && ((passed++))
echo ""

# UI Components
echo "🧩 UI Components"
echo "----------------"
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/ui/components/VehicleCard.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/ui/components/BookingCard.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/ui/components/CommonComponents.kt" && ((passed++))
echo ""

# UI Auth
echo "🔐 UI Auth"
echo "----------"
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/ui/auth/LoginViewModel.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/ui/auth/LoginScreen.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/ui/auth/RegisterViewModel.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/ui/auth/RegisterScreen.kt" && ((passed++))
echo ""

# Navigation
echo "🧭 Navigation"
echo "-------------"
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/navigation/Routes.kt" && ((passed++))
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/navigation/NavGraph.kt" && ((passed++))
echo ""

# Main
echo "📱 Main"
echo "-------"
((total++)); check_file "app/src/main/java/tg/univlome/locationdevoiture/MainActivity.kt" && ((passed++))
((total++)); check_file "app/src/main/AndroidManifest.xml" && ((passed++))
echo ""

# Documentation
echo "📚 Documentation"
echo "----------------"
((total++)); check_file "README.md" && ((passed++))
((total++)); check_file "QUICKSTART.md" && ((passed++))
((total++)); check_file "PROJECT_SUMMARY.md" && ((passed++))
((total++)); check_file "IMPLEMENTATION_GUIDE_HOME.md" && ((passed++))
((total++)); check_file "FINAL_STATUS.md" && ((passed++))
echo ""

# Résumé
echo "================================================"
echo "📊 Résumé"
echo "================================================"
percentage=$((passed * 100 / total))

if [ $percentage -eq 100 ]; then
    echo -e "${GREEN}✓ Tous les fichiers sont présents! ($passed/$total)${NC}"
    echo ""
    echo "🎉 Votre projet est prêt!"
    echo ""
    echo "Prochaines étapes:"
    echo "1. Remplacer app/google-services.json avec votre config Firebase"
    echo "2. Lancer: ./gradlew clean build"
    echo "3. Installer: ./gradlew installDebug"
    echo "4. Consulter QUICKSTART.md pour plus de détails"
elif [ $percentage -ge 90 ]; then
    echo -e "${YELLOW}⚠ Presque tous les fichiers sont présents ($passed/$total - $percentage%)${NC}"
    echo "Vérifiez les fichiers manquants ci-dessus."
else
    echo -e "${RED}✗ Plusieurs fichiers manquent ($passed/$total - $percentage%)${NC}"
    echo "Certains fichiers essentiels sont manquants."
fi

echo ""
echo "Pour plus d'informations, consultez:"
echo "  - README.md (documentation complète)"
echo "  - QUICKSTART.md (guide de démarrage)"
echo "  - FINAL_STATUS.md (état du projet)"
echo ""

exit 0
