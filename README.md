# 📱 Teilen IT – Android Application

**Teilen IT** is an Android application designed to provide students with a centralized platform for accessing and sharing educational resources such as **books, notes, projects, tutorials, and technical learning materials**.

The application provides user authentication, content browsing, file uploading/downloading, user profiles, feedback, and support features.

---

## 🚀 Features

* 🔐 **User Authentication**

  * User registration
  * Login
  * Forgot password
  * Password reset

* 📚 **Educational Resources**

  * Browse books
  * Access notes
  * View projects
  * Explore technical content

* 📤 **File Upload**

  * Upload educational resources
  * Share files with other users

* 📥 **File Download**

  * Browse available resources
  * Download files

* 👤 **User Profile**

  * View user information
  * Manage profile

* 💬 **Feedback & Support**

  * Submit feedback
  * Contact support

* ℹ️ **Information Sections**

  * About Us
  * Developers
  * Overview
  * Help
  * Terms & Conditions

* 🎨 **User-Friendly Interface**

  * Material-style Android UI
  * Custom layouts and icons
  * Responsive layouts for different screen sizes

---

## 🛠️ Technologies Used

| Technology         | Purpose                           |
| ------------------ | --------------------------------- |
| **Java**           | Application development           |
| **Kotlin**         | Application development           |
| **XML**            | UI layouts                        |
| **Android Studio** | Development environment           |
| **Firebase**       | Backend services / authentication |
| **Gradle**         | Build automation                  |
| **Git & GitHub**   | Version control                   |

---

## 🏗️ Project Structure

```text
TeilenIT/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/teilenit/teilenit/
│   │   │   │       ├── MainActivity.java
│   │   │   │       ├── DashboardActivity.java
│   │   │   │       ├── DownloadActivity.java
│   │   │   │       ├── UploadFragment.java
│   │   │   │       ├── HomeFragment.java
│   │   │   │       ├── SettingsFragment.java
│   │   │   │       └── ...
│   │   │   │
│   │   │   ├── res/
│   │   │   │   ├── drawable/
│   │   │   │   ├── layout/
│   │   │   │   ├── menu/
│   │   │   │   ├── mipmap/
│   │   │   │   ├── values/
│   │   │   │   └── xml/
│   │   │   │
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   └── test/
│   │
│   ├── build.gradle
│   └── proguard-rules.pro
│
├── gradle/
├── build.gradle
├── gradle.properties
├── settings.gradle
├── gradlew
├── gradlew.bat
└── .gitignore
```

---

## 🔑 Main Application Flow

```text
Splash Screen
      ↓
   Login
      ↓
   Sign Up
      ↓
  Dashboard
      ↓
 ┌────┼───────────────┐
 ↓    ↓       ↓       ↓
Books Notes Projects Profile
 ↓    ↓       ↓
      Resources
          ↓
    Download / Upload
```

---

## 📱 Application Modules

### 🔐 Authentication

Users can create an account and securely access the application through the login system.

The application also provides:

* Sign Up
* Login
* Forgot Password
* Reset Password

### 📚 Books & Notes

Students can browse educational resources and access relevant study materials.

### 💻 Projects

The application provides a section for sharing and accessing academic projects.

### 📤 Upload

Users can upload educational files and share resources through the platform.

### 📥 Download

Users can browse available files and download resources for offline use.

### 👤 Profile

Users can view and manage their profile information.

### ⚙️ Settings

The settings section provides application-related options and user controls.

---

## ⚙️ How to Run the Project

### 1. Clone the repository

```bash
git clone https://github.com/Ashitsarkar/TeilenIT.git
```

### 2. Open in Android Studio

Open the cloned project in **Android Studio**.

### 3. Sync Gradle

Allow Android Studio to download and configure the required Gradle dependencies.

### 4. Configure Firebase

This project uses Firebase services.

If `google-services.json` is not available in your local project, create/configure the corresponding Firebase Android application and place the downloaded file inside:

```text
app/google-services.json
```

### 5. Build the project

From Android Studio:

```text
Build → Make Project
```

### 6. Run the application

Connect an Android device or start an Android Emulator and press:

```text
Run ▶
```

---

## 📋 Requirements

Before running the project, make sure you have:

* Android Studio
* Android SDK
* JDK
* Gradle support
* Android device or emulator
* Firebase configuration

---

## 🔒 Firebase Configuration

The application uses Firebase for backend functionality such as authentication and other cloud services.

For security and deployment purposes, Firebase configuration and backend security rules should be reviewed before using the application in production.

---

## 🧪 Testing

The project includes Android instrumentation tests and unit tests:

```text
app/src/androidTest/
app/src/test/
```

Tests can be executed from Android Studio or using Gradle.

---

## 🎯 Purpose of the Project

The main goal of **Teilen IT** is to create a centralized educational platform where students can:

* Access learning materials
* Share notes
* Share academic projects
* Download useful resources
* Upload educational files
* Communicate feedback
* Access technical learning content

---

## 👨‍💻 Development

**Teilen IT** was developed as an Android application using a combination of **Java, Kotlin, XML, Firebase, and Android development tools**.

The project demonstrates practical knowledge of:

* Android application development
* Activity & Fragment architecture
* UI development with XML
* Firebase integration
* File upload/download functionality
* Authentication
* RecyclerView-based interfaces
* Resource management
* Gradle-based Android builds
* Git and GitHub

---

## 📂 Repository

**GitHub Repository:**

https://github.com/Ashitsarkar/TeilenIT

---

## 📌 Future Improvements

Possible future improvements include:

* Push notifications
* Advanced search and filtering
* Improved file management
* Admin dashboard
* Resource categorization
* Cloud storage optimization
* Improved security rules
* In-app messaging
* Dark/light theme improvements

---

## ⭐ Project Status

**Status:** Completed ✅

The project is maintained as an Android application and can be extended with additional educational and collaboration features.

---

## 📄 License

This project is available for educational and portfolio purposes.

---

### ⭐ If you find this project useful, consider giving the repository a star!
