<div align="center">

# ✦ STYLEMATE AI

### Your Style. Your Story. Your Smart Wardrobe.

**An AI-Powered Fashion Styling & Digital Wardrobe Management Application**

<br/>

<img src="https://img.shields.io/badge/Platform-Android-6B5143?style=for-the-badge&logo=android&logoColor=white" />
<img src="https://img.shields.io/badge/Language-Java-E9DFD2?style=for-the-badge&logo=openjdk&logoColor=24211F" />
<img src="https://img.shields.io/badge/UI-XML-A58B78?style=for-the-badge" />
<img src="https://img.shields.io/badge/AI-Custom%20AI-49352D?style=for-the-badge" />
<img src="https://img.shields.io/badge/ML-TensorFlow-24211F?style=for-the-badge&logo=tensorflow&logoColor=white" />
<img src="https://img.shields.io/badge/Database-Firebase-E9DFD2?style=for-the-badge&logo=firebase&logoColor=24211F" />

<br/><br/>

**Discover your style. Organize your wardrobe. Dress smarter.**

</div>

---

## ◈ About the Project

**StyleMate AI** is an AI-powered fashion styling and digital wardrobe management Android application designed to make everyday fashion decisions more organized, convenient, and personalized.

The application brings together digital wardrobe management, intelligent clothing recognition, outfit planning, fashion discovery, and a personalized AI fashion assistant.

Users can organize their clothing collections, explore fashion inspiration, manage personal style preferences, and receive outfit suggestions based on their available wardrobe items.

StyleMate combines native Android development, Firebase services, custom Natural Language Processing (NLP), and deep learning research to create a connected digital fashion experience.

> *One wardrobe. Endless possibilities. A smarter way to style.*

---

## ✨ Key Features

### 01. Digital Wardrobe

A personalized space to organize and manage clothing collections.

- Add clothing items to a digital wardrobe.
- Store clothing names, categories, colors, and images.
- Edit existing wardrobe entries.
- Delete unwanted clothing items.
- Browse clothing through organized categories.
- Search and filter wardrobe collections.
- Maintain a personalized digital clothing library.

### 02. AI Clothing Recognition

A custom clothing image classification system developed using deep learning.

- Custom Convolutional Neural Network (CNN) architecture.
- Model development from scratch without pretrained classification models.
- Clothing image dataset preparation and preprocessing.
- Model training and validation using TensorFlow/Keras.
- Multiple clothing categories.
- Prediction labels and confidence-based results.
- TensorFlow Lite deployment planned for on-device integration.

**Important:** The classification model is being developed using a custom-trained architecture rather than a pretrained classification model.

### 03. AI Fashion Assistant

A locally integrated, wardrobe-aware conversational fashion assistant.

- Conversational fashion assistance.
- Personalized outfit suggestions.
- Recommendations using saved wardrobe items.
- Clothing and color-based outfit combinations.
- Fashion guidance for different occasions.
- Style-aware responses.
- Natural language processing for fashion-related queries.
- Local response and wardrobe-processing engines.

The assistant uses the application's own NLP, response-generation, and wardrobe-processing logic instead of relying on an external generative AI API.

### 04. Smart Outfit Planner

A dedicated section for organizing outfit ideas.

- View available wardrobe items.
- Plan outfit combinations.
- Organize looks for different occasions.
- Use saved wardrobe items when creating outfit ideas.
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

StyleMate AI includes two distinct intelligent components with separate responsibilities.

### A. Custom Clothing Classification

| Component | Description |
|:---|:---|
| Framework | TensorFlow / Keras |
| Model Type | Custom Convolutional Neural Network |
| Training | From scratch |
| Dataset | Fashion clothing image dataset |
| Dataset Categories | 13 clothing categories |
| Image Dimensions | 224 × 224 (original dataset preparation) |
| Image Processing | Resizing and preprocessing |
| Deployment Target | TensorFlow Lite |

The clothing classification system is being developed using a dedicated fashion image dataset.

Its purpose is to recognize clothing categories from user-selected images.

The model architecture and training process are developed independently without relying on pretrained classification models.

### B. Wardrobe-Aware Fashion Assistant

| Component | Description |
|:---|:---|
| Platform | Android |
| Programming Language | Java |
| NLP Component | StyleMateNlpEngine |
| Response Component | StyleMateResponseEngine |
| Wardrobe Component | StyleMateWardrobeEngine |
| UI Integration | AssistantFragment |
| Model Resource | stylemate_nlp_model.json |
| Data Storage | SharedPreferences and JSON |
| External AI APIs | Not required |

The fashion assistant processes user messages, identifies fashion-related requests, and generates responses using its local NLP and response-processing components.

The wardrobe engine accesses saved clothing information to provide relevant outfit recommendations.

**The two AI components have separate responsibilities:** the clothing classifier identifies clothing categories, while the fashion assistant provides conversational styling support.

---

## 🛠️ Technology Stack

| Technology | Purpose |
|:---|:---|
| Java | Native Android application development |
| XML | Android UI and layouts |
| Android Studio | Development environment |
| Gradle (Groovy DSL) | Build automation |
| Python | AI model development and training |
| TensorFlow | Deep learning framework |
| Keras | Custom CNN development |
| TensorFlow Lite | Planned on-device model deployment |
| Firebase Authentication | User authentication |
| Cloud Firestore | User profile and cloud data |
| NLP | Fashion-related language processing |
| JSON | NLP model resources and wardrobe data |
| SharedPreferences | Local application data storage |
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

The design aims to create a cohesive experience across authentication, wardrobe management, fashion discovery, outfit planning, and user profile screens.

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

The AI fashion assistant is integrated into the application as a conversational interface.

---

## 🏗️ Project Architecture

The Android application follows a modular structure, separating UI components, wardrobe management, AI processing, and application resources.

```text
StyleMate-AI/
│
├── app/
│   └── src/
│       └── main/
│           │
│           ├── java/
│           │   └── com/example/stylemate/
│           │       │
│           │       ├── MainActivity.java
│           │       ├── HomeActivity.java
│           │       │
│           │       ├── HomeFragment.java
│           │       ├── ExploreFragment.java
│           │       ├── WardrobeFragment.java
│           │       ├── PlannerFragment.java
│           │       ├── ProfileFragment.java
│           │       ├── AssistantFragment.java
│           │       │
│           │       ├── ClothingItem.java
│           │       ├── WardrobeAdapter.java
│           │       ├── PlannerExpandedRecyclerView.java
│           │       │
│           │       ├── StyleMateNlpEngine.java
│           │       ├── StyleMateResponseEngine.java
│           │       ├── StyleMateWardrobeEngine.java
│           │       │
│           │       └── StyleMateMessage.java
│           │
│           ├── assets/
│           │   └── stylemate_nlp_model.json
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

*The structure highlights the main Android application components. Additional AI training resources and datasets may be maintained separately during development.*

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

## 🤖 AI Fashion Assistant Implementation

The AI fashion assistant is integrated into the Android application using Java-based processing components.

Its implementation is divided into three main modules:

**1. StyleMateNlpEngine**

Processes user messages and handles natural language-related operations using the application's NLP resources.

**2. StyleMateResponseEngine**

Processes recognized requests and generates appropriate fashion-related responses.

**3. StyleMateWardrobeEngine**

Accesses saved wardrobe information and supports outfit recommendations based on available clothing items.

The `AssistantFragment` connects these components with the Android user interface.

This modular approach separates language processing, response generation, and wardrobe operations, making the assistant easier to maintain and extend.

---

## 🔐 Security & Privacy

Security and responsible data handling are important parts of StyleMate's architecture.

- Firebase Authentication is used for account management.
- Firestore access should be protected through authentication-based security rules.
- Private credentials and configuration files should remain outside version control.
- User-specific information should only be accessible to authorized accounts.
- Local application data is managed through Android storage mechanisms.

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