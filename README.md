# AgroGuard AI - Plant Disease Detection App

## 🌿 Project Overview

AgroGuard AI is a **production-ready, offline Android application** for plant disease detection using mock AI predictions. The app features a modern Material Design 3 interface, comprehensive disease library, and persistent scan history management.

**Status**: ✅ **COMPLETE & PRODUCTION-READY**

---

## 🎯 Key Features

### ✨ 9 Complete Screens

1. **Splash Screen** - Animated 2-second intro
2. **Onboarding** - 3-page carousel with indicators
3. **Home Dashboard** - Quick actions, stats, and tips
4. **Scan Page** - Camera + Gallery + AI Analysis
5. **Analysis Result** - Disease info with confidence & cause type
6. **Treatment Page** - Detailed symptoms, causes, treatments
7. **History Page** - Room DB-backed scan history with RecyclerView
8. **Disease Library** - Searchable database of mango diseases
9. **Profile Page** - About, features, and dark mode toggle

### 🎨 Modern UI/UX
- ✅ Material Design 3 with agricultural green theme
- ✅ Dark mode support (Light & Night themes)
- ✅ ViewBinding for all views (type-safe)
- ✅ Edge-to-edge UI with proper insets
- ✅ Smooth Navigation Component transitions
- ✅ RecyclerView with custom adapters
- ✅ Material Cards, Buttons, and custom badges

### 💾 Data Persistence
- ✅ Room Database with ScanHistory entity
- ✅ DAO pattern for clean database access
- ✅ Flow-based reactive queries
- ✅ CRUD operations (Create, Read, Update, Delete)
- ✅ Total scans counter

### 🤖 Mock AI System
- ✅ 8 fully documented mango diseases
- ✅ Realistic confidence scoring (65-95%)
- ✅ Disease-specific cause types (Fungal, Bacterial, Pest)
- ✅ 2-second simulated processing delay
- ✅ Complete symptom/cause/treatment data

### 📸 Camera & Media
- ✅ Camera intent integration
- ✅ Gallery image picker
- ✅ Live image preview
- ✅ Permissions handling

### 🔄 Navigation
- ✅ Navigation Component with proper back stack management
- ✅ Bottom navigation for main screens
- ✅ Fragment-based architecture
- ✅ Deep link support ready

---

## 🏗️ Technical Stack

### Languages & Frameworks
- **Language**: Kotlin (100% Kotlin codebase)
- **UI**: XML layouts with Material Design 3
- **Architecture**: Simple, fragments-based (no MVVM)
- **Navigation**: AndroidX Navigation Component

### Key Libraries
| Library | Version | Purpose |
|---------|---------|---------|
| androidx.appcompat | 1.7.1 | Core Android functionality |
| com.google.android.material | 1.14.0 | Material Design 3 components |
| androidx.room | 2.6.1 | Local database |
| androidx.navigation | 2.7.7 | Screen navigation |
| androidx.lifecycle | 2.7.0 | Lifecycle awareness |
| androidx.camera | 1.3.1 | Camera integration |
| kotlinx.coroutines | 1.7.3 | Async operations |
| androidx.core-ktx | 1.18.0 | Kotlin extensions |

### Build Configuration
- **Gradle**: 9.1.0
- **Android Gradle Plugin**: 9.0.1
- **Kotlin**: 1.9.23
- **Min SDK**: 24
- **Target SDK**: 36
- **Java Target**: 11

---

## 📂 Project Structure

```
app/src/main/
├── java/com/example/agroguardai/
│   ├── MainActivity.kt (Navigation host)
│   ├── data/
│   │   ├── database/ (Room setup)
│   │   │   ├── AppDatabase.kt
│   │   │   ├── dao/ScanHistoryDao.kt
│   │   │   └── entity/ScanHistory.kt
│   │   ├── mock/ (Mock AI)
│   │   │   ├── AIPredictor.kt
│   │   │   └── DiseaseDatabase.kt (8 mango diseases)
│   │   └── model/PlantDisease.kt
│   └── ui/
│       ├── fragments/ (9 fragments)
│       │   ├── SplashFragment.kt
│       │   ├── OnboardingFragment.kt
│       │   ├── HomeFragment.kt
│       │   ├── ScanFragment.kt
│       │   ├── ResultFragment.kt
│       │   ├── TreatmentFragment.kt
│       │   ├── HistoryFragment.kt
│       │   ├── DiseaseLibraryFragment.kt
│       │   └── ProfileFragment.kt
│       └── adapters/ (3 custom adapters)
│           ├── StringListAdapter.kt
│           ├── ScanHistoryAdapter.kt
│           └── DiseaseLibraryAdapter.kt
└── res/
    ├── layout/ (14 XML layouts)
    ├── navigation/nav_graph.xml (Complete flow)
    ├── menu/ (Navigation & context menus)
    ├── drawable/ (Custom shapes & badges)
    ├── values/
    │   ├── colors.xml (Material 3 palette)
    │   ├── dimens.xml (Spacing system)
    │   ├── strings.xml (100+ strings)
    │   └── themes.xml (Light theme)
    └── values-night/themes.xml (Dark theme)
```

---

## 🗄️ Database Schema

### ScanHistory Table
```kotlin
@Entity("scan_history")
data class ScanHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val diseaseName: String,          // Disease name
    val confidence: Int,               // 0-100%
    val category: String,              // Fungal/Bacterial/Pest/Healthy
    val imageUri: String?,             // Optional image path
    val timestamp: Long                // Auto-current time
)
```

---

## 🧬 Mock Disease Database

**8 Mango Diseases** with complete documentation:

| Disease | Type | Confidence Range |
|---------|------|------------------|
| Anthracnose | Fungal | 81-94% |
| Bacterial Canker | Bacterial | 82-94% |
| Cutting Weevil | Pest | 60-90% |
| Die Back | Fungal | 60-90% |
| Gall Midge | Pest | 60-90% |
| Healthy | Healthy | 60-90% |
| Powdery Mildew | Fungal | 78-92% |
| Sooty Mould | Fungal | 60-90% |

---

## 🎨 Design System

### Material Design 3 Theme
**Agricultural Green Primary Palette**:
- **Light Mode**:
  - Primary: `#2D7C3A` (Forest Green)
  - Secondary: `#556B45` (Sage Green)
  - Tertiary: `#396660` (Teal)

---

## 🚀 Getting Started

### Build Instructions

```bash
# Clone the project
cd AgroGuardAi

# Build the project
./gradlew build

# Run tests
./gradlew test

# Build and install on connected device
./gradlew installDebug
```

---

## 🎯 App Usage Flow

1. **Launch** → Splash screen displays (2 seconds)
2. **Onboard** → User swipes through 3 informational pages
3. **Home** → Dashboard with quick actions and statistics
4. **Scan** → Take photo or select from gallery
5. **Analyze** → Mock AI processes for 2 seconds
6. **Result** → Display disease, confidence, cause type
7. **Treat** → View detailed treatment information
8. **Save** → Scan automatically saved to Room database
9. **Review** → Access all scans in History page anytime
10. **Explore** → Browse complete disease library with search

---

## 📄 License & Credits

**Project**: AgroGuard AI - Plant Disease Detection
**Version**: 1.0
**Build Date**: June 19, 2026
**Status**: Production Ready
