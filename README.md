# 📱 FinUp - Smart Personal Finance & Bank Notification Tracker

FinUp is a modern, secure, and intelligent personal finance Android application built with **Jetpack Compose** and **Kotlin**. It automatically captures and categorizes bank transaction notifications (money received and spent) across multiple financial institutions, providing a centralized dashboard to track your wealth, manage goals, and stay on top of your budget.

---

## 📸 Capturas de Tela (Screenshots)

| Tela de Splash & Branding | Tela de Login (Sign In) | Tela de Cadastro (Sign Up) | Dashboard Principal (Home) |
| :-----------------------: | :---------------------: | :------------------------: | :------------------------: |
| <img width="335" height="747" alt="image" src="https://github.com/user-attachments/assets/4e311668-495d-47bc-a5a1-ffddba274d31" /> | <img width="335" height="747" alt="image" src="https://github.com/user-attachments/assets/2366400a-eec4-4f81-aa7e-6a0b10480cb6" />   | <img width="335" height="747" alt="image" src="https://github.com/user-attachments/assets/c13ee324-15a9-4d96-8454-7c5f9beb074a" />    | <img width="335" height="747" alt="image" src="https://github.com/user-attachments/assets/21c43569-8f7d-42b3-8241-e255ab390768" />       |

> *O FinUp possui suporte completo a temas claros e escuros (Dark/Light Mode), design system em Material 3 e navegação fluida em Jetpack Compose.*

---

## ✨ Key Features

- 🔐 **Advanced Authentication & Security**:
  - Secure **Sign In**, **Sign Up**, and **Forgot Password** flows with hashed credentials.
  - **Biometric Authentication** support (Fingerprint / Face Unlock) using `BiometricHelper` and AndroidX Biometric Prompt.
- 🏦 **Automated Bank Notification Parsing**:
  - Background notification listener service (`NotificationReaderService`) that listens to push notifications from supported banking apps.
  - Intelligent transaction parser (`ParseBankNotificationUseCase`) that extracts transaction amounts, types (income vs. expense), and bank sources in real-time.
- 📊 **Financial Dashboard & Statements**:
  - Real-time financial summary (`HomeSummary`) showcasing balances, recent transactions, and spending categories.
  - Comprehensive statement views (`StatementScreen`) with filtering and search capabilities.
- 🎯 **Goals & Budgeting**:
  - Set and track financial targets and savings goals (`GoalsScreen`, `NewGoalScreen`).
  - Categorize transactions (`CategoryTransaction`) for precise expense tracking.
- 🔔 **Notifications & Settings Center**:
  - Dedicated notification history and management (`NotificationsScreen`).
  - Bank selection preferences (`BankCatalog`, `GetSelectedBanksUseCase`) and profile settings.

---

## 🛠️ Tech Stack & Architecture

- **Architecture**: **Clean Architecture** (Separation of concerns across `data`, `domain`, and `presentation` layers) + **MVVM** (Model-View-ViewModel).
- **UI Toolkit**: **Jetpack Compose** & **Material 3** with custom themes and components.
- **Dependency Injection**: **Hilt (Dagger)**.
- **Local Persistence**: **Room Database** (for transactions, notifications, goals, categories, and user accounts) & **DataStore Preferences** (for auth session and user preferences).
- **Asynchronous Programming**: **Kotlin Coroutines** & **Flow**.
- **Security**: **AndroidX Biometric** & password hashing utilities.

---

## 📁 Project Structure

```text
com.example.finup/
├── data/
│   ├── local/        # Room Database DAOs, Entities, and DataStore
│   ├── mapper/       # Entity to Domain model mappers
│   └── repository/   # Repository implementations
├── di/               # Hilt dependency injection modules
├── domain/
│   ├── bank/         # Bank Catalog & rules
│   ├── model/        # Domain data classes
│   ├── repository/   # Repository interfaces
│   └── usecase/      # Business logic use cases
├── presentation/
│   ├── auth/         # Login, Sign Up, Forgot Password screens & ViewModels
│   ├── banks/        # Bank configuration screens
│   ├── components/   # Reusable Compose components & design system
│   ├── goals/        # Savings goals screens
│   ├── home/         # Dashboard & summary
│   ├── notifications/# Notifications center
│   ├── profile/      # User profile
│   ├── settings/     # App settings
│   ├── statement/    # Transaction statements
│   └── theme/        # Material 3 Theme & typography
├── service/          # Foreground / Notification listener services
└── util/             # BiometricHelper, Permission helpers, etc.
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** (Koala / Meerkat or later recommended)
- **Android SDK** (Compile SDK 37.1 / Target SDK 37, Min SDK 24)
- JDK 11 or higher

### Installation & Execution
1. Clone the repository:
   ```bash
   git clone https://github.com/Saullo-Programador/FinUp.git
   ```
2. Open the project in Android Studio.
3. Sync Gradle and build the project.
4. Run the app on an Android emulator or physical device (API 24+).

---

## 📄 License
This project is developed as a portfolio/demonstration project for personal finance management.
