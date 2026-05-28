# SkillBridge Android Application

SkillBridge is a modern, high-performance Android application designed to bridge the gap between job seekers and employers. Built using a robust, clean architecture with Kotlin and Jetpack Compose, the app integrates seamlessly with Firebase services to deliver real-time data syncing, user authentication, and secure cloud storage.

---

## 🚀 Key Features

* **Secure Authentication**: Fully integrated Firebase Authentication supporting secure user login, registration, and role-based access control.
* **Real-time Data Storage**: Cloud Firestore database for low-latency syncing of jobs, applications, and user profile information.
* **Secure Cloud Storage**: Dedicated Cloud Storage integration for handling CV uploads, profile images, and company media.
* **Modern Compose UI**: Sleek, responsive, and accessible user interfaces built entirely with Jetpack Compose.
* **Smooth Navigation**: Robust, type-safe app navigation utilizing Jetpack Compose Navigation.
* **Efficient Image Loading**: Optimized asynchronous image loading and caching using Coil.
* **Dynamic Permissions**: Fluid runtime permissions management using Google's Accompanist library.

---

## 🛠️ Architecture & Tech Stack

SkillBridge adheres to **Clean Architecture** principles and the recommended **MVVM (Model-View-ViewModel)** design pattern to ensure high maintainability, testability, and scalability.

* **Language**: [Kotlin](https://kotlinlang.org/) (100%)
* **UI Framework**: [Jetpack Compose](https://developer.android.com/compose)
* **Backend Services**: [Firebase Suite](https://firebase.google.com/) (Auth, Firestore, Cloud Storage)
* **Dependency Injection**: [Hilt / Kotlin-inject] (Firebase configuration module)
* **Image Loading**: [Coil](https://coil-kt.github.io/coil/)
* **Build System**: Gradle Kotlin DSL (`.gradle.kts`)
* **CI/CD**: GitHub Actions (Lint checks, Automated testing, Release packaging)

---

## 💻 Getting Started

### Prerequisites

Ensure you have the following installed on your development machine:
* **Android Studio** (Koala or newer recommended)
* **JDK 17** (Ensure `JAVA_HOME` is set correctly)
* **Android SDK Platform 35**

### Local Setup & Firebase Configuration

To protect project credentials, the production `google-services.json` file is ignored by Version Control. You can configure a local environment using the provided configuration template:

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd SkillBridge
   ```

2. **Initialize local Firebase configuration**:
   Copy the template file to the active configuration path:
   ```bash
   cp app/google-services.json.template app/google-services.json
   ```

3. **Configure your API credentials**:
   Open `app/google-services.json` and replace `"YOUR_API_KEY_HERE"` with your development Firebase Web API Key. Alternatively, you can download a fresh `google-services.json` from your Firebase Console and place it directly into the `app/` directory.

---

## 🏗️ Building & Running

To build and compile the application locally:

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

---

## 🧪 Testing & Linting

We maintain a high standard of code quality through automated lint checks and unit testing.

### Run Static Analysis (Linting)
```bash
./gradlew lintDebug
```

### Run Unit Tests
```bash
./gradlew testDebugUnitTest
```

### Run Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

---

## 🤖 CI/CD Workflows

SkillBridge employs GitHub Actions to automate development pipelines:

* **Android CI (`ci.yml`)**: Triggered on pushes to `develop` and pull requests to `main`/`develop`. It runs Android Lint checks, compiles a debug build, and runs the entire unit test suite.
* **Release CD (`cd.yml`)**: Triggered on merges/pushes to `main`. It compiles a production-ready Release APK, runs full release testing, and dynamically generates semantically versioned Git tags (`vX.Y.Z-build.N`).

---

## 🤝 Contributing

We welcome contributions from the community. Please follow these steps to contribute:

1. **Fork the repository** and create a feature branch off of the `develop` branch:
   ```bash
   git checkout develop
   git checkout -b feature/your-feature-name
   ```
2. **Commit your changes** following clear, professional commit messages.
3. **Open a Pull Request** targeting the `develop` branch. Ensure all automated CI checks pass before requesting a review.
