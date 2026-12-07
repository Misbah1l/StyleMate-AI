<div align="center">

# ✦ STYLEMATE AI

### Your Style. Your Story. Your Smart Wardrobe.

**An AI-Powered Fashion Styling & Digital Wardrobe Management Application**

<br/>

<img src="https://img.shields.io/badge/Platform-Android-6B5143?style=for-the-badge&logo=android&logoColor=white" />
<img src="https://img.shields.io/badge/Language-Java-E9DFD2?style=for-the-badge&logo=openjdk&logoColor=24211F" />
<img src="https://img.shields.io/badge/UI-XML-A58B78?style=for-the-badge" />
<img src="https://img.shields.io/badge/AI-Custom%20AI-49352D?style=for-the-badge" />
<img src="https://img.shields.io/badge/Backend-Python-24211F?style=for-the-badge&logo=python&logoColor=white" />
<img src="https://img.shields.io/badge/Database-Firebase-E9DFD2?style=for-the-badge&logo=firebase&logoColor=24211F" />

<br/><br/>

**Discover your style. Organize your wardrobe. Dress smarter.**

</div>

---

## ◈ About the Project

**StyleMate AI** is a fashion-focused Android application that brings digital wardrobe management, intelligent clothing recognition, and personalized fashion assistance together in one platform.

Designed to make everyday fashion decisions more organized and convenient, StyleMate allows users to manage their clothing collections, explore fashion inspiration, plan outfits, and interact with a wardrobe-aware fashion assistant.

The project combines Android application development, Firebase services, Python-based backend functionality, and custom deep learning research to create a connected digital fashion experience.

> *One wardrobe. Endless possibilities. A smarter way to style.*

---

## ✨ Key Features

### 01. Digital Wardrobe

A personalized space to organize and manage clothing collections.

- Add clothing items to a digital wardrobe.
- Store clothing information and images.
- Edit existing wardrobe entries.
- Delete unwanted clothing items.
- Browse clothing through organized categories.
- Search and filter wardrobe collections.
- Maintain a personalized digital clothing library.

### 02. AI Clothing Recognition

A custom clothing image classification system developed using deep learning.

- Custom CNN architecture developed from scratch.
- Clothing image classification across multiple categories.
- Dataset preparation and preprocessing.
- Model training and validation using TensorFlow/Keras.
- Planned TensorFlow Lite conversion for Android integration.
- Prediction labels and confidence-based results.

**Important:** The clothing classifier is based on a custom-trained model rather than a pretrained classification model.

### 03. AI Fashion Assistant

A Python-based conversational fashion assistant designed to provide wardrobe-aware styling support.

- Conversational fashion assistance.
- Personalized outfit suggestions.
- Recommendations using saved wardrobe items.
- Clothing and color-based outfit combinations.
- Fashion guidance for different occasions.
- Integration with the Android application through a backend API.

The assistant is designed to work with the project's own response and wardrobe-processing logic rather than relying on an external generative AI API.

### 04. Smart Outfit Planner

A dedicated section for organizing outfit ideas.

- Plan outfit combinations.
- Organize looks for different occasions.
- Use wardrobe items when creating outfit ideas.
- Manage planned fashion combinations.

### 05. Authentication & User Profiles

A personalized account experience powered by Firebase.

- User registration and login.
- Firebase Authentication.
- Password recovery.
- Cloud Firestore user profiles.
- Personal information management.
- Style preference management.
- Profile photo selection.

### 06. Fashion Discovery & Exploration

An interface for discovering clothing styles and fashion inspiration.

- Curated fashion content.
- Clothing category exploration.
- Search functionality.
- Visually organized fashion cards.
- A clean, editorial-inspired interface.

---

## 🧠 Artificial Intelligence Architecture

StyleMate AI includes two distinct intelligent components.

### A. Custom Clothing Classification

| Component | Description |
|:---|:---|
| Framework | TensorFlow / Keras |
| Model Type | Custom Convolutional Neural Network |
| Training | From scratch |
| Input Processing | Clothing image preprocessing |
| Image Dimensions | 224 × 224 (dataset preparation) |
| Classification | Multiple clothing categories |
| Deployment Target | TensorFlow Lite |

The classification model is being developed using a dedicated fashion image dataset. Its purpose is to recognize clothing categories from user-selected images.

### B. Wardrobe-Aware Fashion Assistant

| Component | Description |
|:---|:---|
| Language | Python |
| Architecture | Modular response and wardrobe engines |
| Wardrobe Data | JSON |
| Communication | Python backend API |
| Functionality | Outfit suggestions and fashion conversations |
| Integration | Android application |

The assistant processes fashion-related requests and uses available wardrobe information to generate relevant outfit suggestions.

**The two AI components have separate responsibilities:** the classifier identifies clothing, while the fashion assistant provides styling support.

---

## 🛠️ Technology Stack

| Technology | Purpose |
|:---|:---|
| Java | Android application development |
| XML | Android UI and layouts |
| Android Studio | Development environment |
| Gradle (Groovy DSL) | Build automation |
| Python | AI and backend development |
| TensorFlow | Deep learning framework |
| Keras | Custom CNN development |
| TensorFlow Lite | Planned on-device model deployment |
| Firebase Authentication | User authentication |
| Cloud Firestore | User profile and cloud data |
| REST API | Android and Python backend communication |
| JSON | Wardrobe and preference data management |
| Git & GitHub | Version control and collaboration |

---

## 🎨 Design System

StyleMate follows a premium fashion-editorial design direction inspired by elegant wardrobe aesthetics.

### Color Palette

| Color | Hex Code | Usage |
|:---|:---|:---|
| Cream | `#F8F5F0` | Primary background |
| Warm Beige | `#E9DFD2` | Secondary surfaces |
| Dark Brown | `#6B5143` | Primary accent |
| Soft Brown | `#A58B78` | Supporting accents |
| Deep Mocha | `#49352D` | Dark UI elements |
| Text Black | `#24211F` | Primary typography |

### Visual Identity

- Custom pentagon-inspired launcher icon.
- Integrated hanger and letter-based logo concept.
- Elegant serif-inspired headings.
- Rounded cards and refined components.
- Warm neutral color combinations.
- Consistent spacing and visual hierarchy.
- Fashion-focused layouts and imagery.

The design aims to create a cohesive experience across authentication, wardrobe management, fashion discovery, and user profile screens.

---

## 📱 Application Navigation

The application is structured around five primary sections.

| Section | Function |
|:---|:---|
| Home | Dashboard and personalized highlights |
| Explore | Discover fashion and clothing inspiration |
| Wardrobe | Manage personal clothing collections |
| Planner | Organize outfit combinations |
| Profile | Manage account information and preferences |

---

## 🏗️ Project Architecture

The repository combines the Android application with the Python-based StyleMate chatbot and AI development resources.

```text
StyleMate-AI/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/example/stylemate/
│           │       ├── MainActivity.java
│           │       ├── HomeActivity.java
│           │       ├── HomeFragment.java
│           │       ├── ExploreFragment.java
│           │       ├── WardrobeFragment.java
│           │       ├── PlannerFragment.java
│           │       ├── ProfileFragment.java
│           │       ├── ClothingItem.java
│           │       ├── WardrobeAdapter.java
│           │       └── StyleMateMessage.java
│           │
│           ├── res/
│           │   ├── drawable/
│           │   ├── layout/
│           │   ├── mipmap/
│           │   ├── menu/
│           │   └── values/
│           │
│           └── AndroidManifest.xml
│
├── StyleMate-Chatbot/
│   ├── api_server.py
│   ├── scripts/
│   │   ├── response_engine.py
│   │   └── wardrobe_engine.py
│   ├── model/
│   │   └── stylemate_nlp_model.pkl
│   ├── dataset/
│   │   └── fashion_training_data.csv
│   ├── wardrobe.json
│   └── user_preferences.json
│
├── docs/
│   └── StyleMate_Project_Proposal.pdf
│
├── gradle/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
└── README.md
```

*The structure above highlights the main application and chatbot components. Additional resources, model files, and configuration files are maintained in their respective project directories.*

---

## 🚀 Getting Started

### Prerequisites

Before running the Android application, make sure you have:

- Android Studio.
- Compatible Java Development Kit (JDK).
- Android SDK.
- Git.
- An Android device or emulator.
- Firebase project configuration.

### 1. Clone the Repository

```bash
git clone https://github.com/Misbah1l/StyleMate-AI.git
```

### 2. Open in Android Studio

Open Android Studio and select the cloned `StyleMate-AI` project directory.

### 3. Configure Firebase

Add your own Firebase Android configuration file:

```text
app/google-services.json
```

Ensure Firebase Authentication and Cloud Firestore are configured for your Firebase project.

**Note:** Firebase configuration files and private credentials should not be committed to public repositories.

### 4. Sync Gradle

Allow Android Studio to synchronize Gradle and download the required dependencies.

### 5. Run the Android Application

Connect an Android device with USB debugging enabled or launch an emulator.

Select the application configuration and click **Run**.

---

## 🔌 Python Chatbot Backend

The chatbot backend is maintained inside:

```text
StyleMate-Chatbot/
```

Its main API entry point is:

```text
api_server.py
```

The backend contains separate modules for conversational responses and wardrobe-related processing.

For local Android testing, the backend must be running and the Android application must be configured to communicate with the computer's reachable local network address.

**Important:** An Android emulator or physical device cannot automatically access the computer's `localhost` through the same address. Use the appropriate host or LAN address for your testing environment.

---

## 🗺️ Development Progress

| Component | Status |
|:---|:---|
| Project Setup & Configuration | Completed |
| Android Application Structure | Completed |
| Premium UI Theme | Implemented |
| Custom Launcher Icon | Implemented |
| Splash Screen | Implemented |
| Home Screen & Navigation | Implemented |
| User Authentication | Implemented |
| Firebase User Profiles | Implemented |
| Digital Wardrobe | Implemented |
| Wardrobe CRUD Operations | Implemented |
| Wardrobe Search & Filtering | Implemented |
| Python Chatbot Backend | Implemented |
| Wardrobe-Aware Outfit Suggestions | Implemented |
| Android Chatbot Integration | Implemented |
| Smart Outfit Planner | In Development |
| Custom CNN Model Training | In Development |
| TensorFlow Lite Deployment | Planned |
| Final Testing & Optimization | In Progress |

*Development status reflects the current project implementation and may change as additional features are completed.*

---

## 🔐 Security & Privacy

Security and responsible data handling are important parts of StyleMate's architecture.

- Firebase Authentication is used for account management.
- Firestore access is protected through authentication-based security rules.
- Private credentials and configuration files should remain outside version control.
- Backend communication should use appropriate network security.
- User-specific information should only be accessible to authorized accounts.

---

## 🎯 Project Vision

StyleMate AI aims to make fashion organization more intelligent, accessible, and personalized.

By combining a digital wardrobe, custom clothing recognition, and wardrobe-aware fashion assistance, the project explores how artificial intelligence can support everyday fashion decisions.

The long-term vision is to create a unified platform where users can understand their wardrobe, discover styling possibilities, and organize their personal fashion choices in one place.

---

## 👩‍💻 Developer

<div align="center">

### Misbah Saeed

**BS Computer Science**

Mobile Application Development Project

<br/>

[![GitHub](https://img.shields.io/badge/GitHub-Misbah1l-24211F?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Misbah1l)

</div>

---

<div align="center">

# ✦ STYLEMATE AI

### Discover Your Style. Organize Your Wardrobe. Dress Smarter.

*Where fashion meets intelligent technology.*

<br/>

**Made with creativity, dedication, and code.**

</div>
