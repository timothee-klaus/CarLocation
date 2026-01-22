# 🏠 Guide d'Implémentation - HomeScreen

## Vue d'ensemble

Le HomeScreen est l'écran principal de l'application. C'est le hub central où l'utilisateur peut:
- Voir les catégories de véhicules
- Consulter les véhicules disponibles
- Effectuer une recherche
- Naviguer vers les autres sections

## 📋 Composants à créer

### 1. HomeViewModel.kt

```kotlin
package tg.univlome.locationdevoiture.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tg.univlome.locationdevoiture.data.model.User
import tg.univlome.locationdevoiture.data.model.Vehicle
import tg.univlome.locationdevoiture.data.model.VehicleCategory
import tg.univlome.locationdevoiture.data.repository.AuthRepository
import tg.univlome.locationdevoiture.data.repository.VehicleRepository
import tg.univlome.locationdevoiture.domain.util.Result

class HomeViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val vehicleRepository: VehicleRepository = VehicleRepository()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadHomeData()
    }
    
    private fun loadHomeData() {
        loadCurrentUser()
        loadVehicles()
    }
    
    private fun loadCurrentUser() {
        viewModelScope.launch {
            when (val result = authRepository.getCurrentUser()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(currentUser = result.data)
                }
                is Result.Error -> {
                    // Gérer l'erreur
                }
                is Result.Loading -> {}
            }
        }
    }
    
    private fun loadVehicles() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            when (val result = vehicleRepository.getAvailableVehicles()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        vehicles = result.data,
                        error = null
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }
    
    fun searchVehicles(query: String) {
        if (query.isBlank()) {
            loadVehicles()
            return
        }
        
        viewModelScope.launch {
            when (val result = vehicleRepository.searchVehicles(query)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        vehicles = result.data,
                        error = null
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(error = result.message)
                }
                is Result.Loading -> {}
            }
        }
    }
    
    fun loadVehiclesByCategory(category: VehicleCategory) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            when (val result = vehicleRepository.getVehiclesByCategory(category)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        vehicles = result.data
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }
    
    fun refresh() {
        loadHomeData()
    }
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val currentUser: User? = null,
    val vehicles: List<Vehicle> = emptyList(),
    val error: String? = null
)
```

### 2. HomeScreen.kt (Structure de base)

```kotlin
package tg.univlome.locationdevoiture.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import tg.univlome.locationdevoiture.data.model.VehicleCategory
import tg.univlome.locationdevoiture.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onVehicleClick: (String) -> Unit,
    onCategoryClick: (VehicleCategory) -> Unit,
    onProfileClick: () -> Unit,
    onMyBookingsClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedBottomItem by remember { mutableStateOf(0) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Location de Véhicules") },
                actions = {
                    IconButton(onClick = { /* Notifications */ }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Accueil") },
                    selected = selectedBottomItem == 0,
                    onClick = { selectedBottomItem = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DirectionsCar, contentDescription = null) },
                    label = { Text("Véhicules") },
                    selected = selectedBottomItem == 1,
                    onClick = { selectedBottomItem = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Assignment, contentDescription = null) },
                    label = { Text("Réservations") },
                    selected = selectedBottomItem == 2,
                    onClick = { 
                        selectedBottomItem = 2
                        onMyBookingsClick()
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Profil") },
                    selected = selectedBottomItem == 3,
                    onClick = { 
                        selectedBottomItem = 3
                        onProfileClick()
                    }
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header avec bienvenue
            item {
                HomeHeader(user = uiState.currentUser)
            }
            
            // Barre de recherche
            item {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { 
                        searchQuery = it
                        viewModel.searchVehicles(it)
                    },
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            // Catégories
            item {
                Text(
                    text = "Catégories",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
                
                CategoryRow(onCategoryClick = onCategoryClick)
            }
            
            // Liste des véhicules
            item {
                Text(
                    text = "Véhicules disponibles",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            when {
                uiState.isLoading -> {
                    item { LoadingIndicator() }
                }
                uiState.error != null -> {
                    item { ErrorMessage(message = uiState.error!!) }
                }
                uiState.vehicles.isEmpty() -> {
                    item { EmptyState(message = "Aucun véhicule disponible") }
                }
                else -> {
                    items(uiState.vehicles) { vehicle ->
                        VehicleCard(
                            vehicle = vehicle,
                            onClick = { onVehicleClick(vehicle.vehicleId) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(user: User?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Bonjour,",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = user?.firstName ?: "Utilisateur",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            
            // Avatar
            Surface(
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = user?.getInitials() ?: "U",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("Rechercher un véhicule...") },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = null)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Effacer")
                }
            }
        },
        singleLine = true
    )
}

@Composable
private fun CategoryRow(
    onCategoryClick: (VehicleCategory) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(VehicleCategory.values()) { category ->
            CategoryChip(
                category = category,
                onClick = { onCategoryClick(category) }
            )
        }
    }
}

@Composable
private fun CategoryChip(
    category: VehicleCategory,
    onClick: () -> Unit
) {
    FilterChip(
        selected = false,
        onClick = onClick,
        label = { Text(category.displayName) }
    )
}
```

## 🔄 Intégration dans NavGraph

Mettez à jour `navigation/NavGraph.kt`:

```kotlin
// Remplacer le placeholder par:
composable(Routes.HOME) {
    HomeScreen(
        onVehicleClick = { vehicleId ->
            navController.navigate(Routes.vehicleDetail(vehicleId))
        },
        onCategoryClick = { category ->
            // Navigation vers la liste filtrée
            navController.navigate(Routes.VEHICLES)
        },
        onProfileClick = {
            navController.navigate(Routes.PROFILE)
        },
        onMyBookingsClick = {
            navController.navigate(Routes.MY_BOOKINGS)
        }
    )
}
```

## ✅ Checklist d'Implémentation

- [ ] Créer `ui/home/HomeViewModel.kt`
- [ ] Créer `ui/home/HomeScreen.kt`
- [ ] Ajouter les imports manquants
- [ ] Intégrer dans NavGraph
- [ ] Tester avec des données Firebase
- [ ] Vérifier la recherche
- [ ] Tester la navigation
- [ ] Vérifier le Bottom Navigation

## 🎨 Améliorations Possibles

1. **Pull-to-refresh**
   ```kotlin
   // Ajouter SwipeRefresh
   ```

2. **Skeleton Loading**
   - Afficher des cartes placeholder pendant le chargement

3. **Animations**
   - Transitions entre écrans
   - Animations de liste

4. **Cache**
   - Utiliser Room pour mettre en cache les véhicules

## 🐛 Points d'Attention

1. **Vérifier que Firebase est configuré** avant de tester
2. **Ajouter des véhicules dans Firestore** pour voir la liste
3. **Gérer le cas où l'utilisateur n'est pas trouvé**
4. **Tester la recherche** avec différents mots-clés

## 📱 Résultat Attendu

Après implémentation, l'utilisateur devrait pouvoir:
- ✅ Voir son nom dans le header
- ✅ Rechercher des véhicules
- ✅ Voir les catégories
- ✅ Voir la liste des véhicules
- ✅ Cliquer sur un véhicule (navigation prête)
- ✅ Utiliser le bottom navigation

---

**Bon courage pour l'implémentation! 🚀**
