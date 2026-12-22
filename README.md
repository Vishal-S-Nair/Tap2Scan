# Tap2Scan – Emergency Medical QR Android Application

Tap2Scan is an Android application developed using Kotlin that helps users store essential medical information and make it accessible through QR codes.

The application allows users to manage their medical details, generate a QR code associated with their medical profile, and retrieve information through QR scanning. It aims to make important medical information easier to access when needed.

## Features

- **Medical Information Management:** Enter and manage essential medical information.
- **QR Code Generation:** Generate QR codes containing the user's medical profile using ZXing.
- **QR Code Scanning:** Retrieve medical information by scanning the generated QR code.
- **Unique Medical ID:** Generate a deterministic medical identifier using SHA-256.
- **Local Data Storage:** Store medical information locally using Android SharedPreferences.
- **Data Serialization:** Use Gson to serialize and deserialize medical information.
- **ViewModel Architecture:** Manage application data and UI-related state using Android ViewModel.

## Technology Stack

| Category | Technology |
|---|---|
| Programming Language | Kotlin |
| Development Environment | Android Studio |
| QR Code Generation | ZXing |
| Data Serialization | Gson |
| Local Storage | SharedPreferences |
| Architecture Component | ViewModel |
| Identifier Generation | SHA-256 |

## How It Works

1. **Enter Medical Information:** The user enters essential medical details into the application.
2. **Store Information:** The application stores the medical profile locally using SharedPreferences.
3. **Generate Medical ID:** A deterministic identifier is generated using SHA-256.
4. **Generate QR Code:** The medical information is processed and used to generate a QR code through ZXing.
5. **Retrieve Information:** The QR code can be scanned to retrieve the associated medical information.

## Technical Implementation

### QR Code Generation
ZXing is used to generate QR codes from the medical profile information.

### Data Serialization
Gson converts medical information into a structured representation and supports converting it back into application data.

### Local Storage
SharedPreferences stores the user's medical information locally under the `medical_data` preference store.

### State Management
Android ViewModel is used to manage application-related data and UI state.

### Medical Identifier
The application generates a deterministic medical ID using SHA-256, with a `MED-` prefix.

## Installation and Setup

### Prerequisites

- Android Studio
- Android SDK
- Kotlin support
- Git

### Steps

1. Clone the repository:

   ```bash
   git clone https://github.com/Vishal-S-Nair/Tap2Scan.git
cd Tap2Scan
   ```

2. Open Android Studio.

3. Select **Open** and choose the cloned Tap2Scan project folder.

4. Allow Gradle to synchronize the project and download the required dependencies.

5. Connect an Android device with USB debugging enabled or start an Android emulator.

6. Build and run the application from Android Studio.

## Package Information

```text
com.example.emergencyqr
```

## Project Structure

The project is organized as an Android application with Kotlin source files, resources, and Gradle configuration.

```text
Tap2Scan/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/example/emergencyqr/
│           ├── res/
│           └── AndroidManifest.xml
│
├── build.gradle
├── settings.gradle
└── README.md
```

*Note: The exact source-file organization may differ depending on the project configuration.*

## Limitations and Privacy Considerations

- Medical information is stored locally on the device.
- QR codes containing medical information should be treated as sensitive data because anyone who can scan or read the encoded contents may access that information.
- The application is intended as an information-access tool and is not a replacement for professional medical care or emergency services.
- The availability of medical information depends on the accuracy of the details entered by the user.

## Future Improvements

- Secure medical data storage.
- Additional privacy and access-control mechanisms.
- Improved QR code sharing and export options.
- Enhanced user interface and accessibility.
- Additional medical profile management features.

## Author

**Vishal S Nair**

GitHub: https://github.com/Vishal-S-Nair

---

Developed as an Android application project exploring Kotlin, QR code technology, local data persistence, and Android application architecture.
