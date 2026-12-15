# ✈️ AI Travel Planner Offline

**An Offline-First AI-Powered Android Travel Planning Application**

AI Travel Planner Offline is a native Android application developed using **Java and XML**. It helps users create and manage travel itineraries with the power of on-device Artificial Intelligence, local data storage, and Firebase cloud synchronization.

The application follows an **Offline-First Architecture**, allowing users to plan trips, generate itineraries, and access saved travel plans even without an internet connection.

---

## 🌟 Key Features

- **Offline Trip Planning:** Create and manage travel plans without requiring an active internet connection.
- **AI-Powered Travel Style Prediction:** Uses TensorFlow Lite to predict suitable travel styles based on trip details.
- **Smart Itinerary Generation:** Generates day-by-day travel itineraries based on destination and trip duration.
- **Local Data Storage:** Saves trips using Android SharedPreferences for instant offline access.
- **Firebase Authentication:** Supports Firebase authentication, including anonymous sign-in where required.
- **Cloud Synchronization:** Stores travel records in Firebase Cloud Firestore and synchronizes pending writes when connectivity returns.
- **Splash Screen:** Includes a customized startup screen with application branding and logo.
- **Modern Android UI:** Designed with native Android layouts using Java and XML.

---

## 🧠 AI Integration – TensorFlow Lite

The application integrates a custom TensorFlow Lite model through the `TravelModelClassifier` component.

When users do not manually select a travel style, the application uses on-device model inference to predict a suitable category.

Supported travel styles include:

- Budget
- Adventure
- Relax
- Family
- Balanced

The prediction process considers trip duration, budget context, and destination indicators.

**Fallback Mechanism:** If the model is unavailable, the input is incomplete, or an inference error occurs, the application safely uses the default `Balanced` travel style.

---

## 🏗️ Offline-First Architecture

The application combines local storage and cloud synchronization to provide a reliable travel planning experience.

### 1. Local Processing
Trip information is processed on the device, and itinerary generation does not require an active internet connection.

### 2. Local Persistence
Saved trips are stored using Android SharedPreferences under `TravelPlannerPrefs` and `saved_trips_list`.

### 3. Cloud Synchronization
Firebase Cloud Firestore stores trip records in the `trips` collection. Pending offline writes synchronize automatically when internet connectivity becomes available.

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java | Android application development |
| XML | User interface design |
| Android Studio | Development environment |
| TensorFlow Lite | On-device AI predictions |
| Python / Google Colab | AI model training |
| SharedPreferences | Local data persistence |
| Firebase Authentication | User authentication |
| Firebase Cloud Firestore | Cloud storage and synchronization |
| Vector Drawables | Application logo and branding |

---

## 📱 Application Screens

The application includes the following main components:

| Screen / Component | Description |
|---|---|
| Splash Screen | Displays the application logo, title, and tagline. |
| Main Planning Screen | Allows users to enter destination, trip duration, and travel style. |
| AI Travel Style Prediction | Predicts a suitable travel category using TensorFlow Lite. |
| Itinerary Result Screen | Displays the generated day-by-day travel plan. |
| Saved Trips | Allows users to save and retrieve their travel plans. |

---

## ⚙️ System Architecture & Key Components

| Component | Responsibility |
|---|---|
| `SplashActivity` | Handles the application launch experience. |
| `MainActivity.java` | Manages trip inputs, itinerary generation, and saved trip actions. |
| `TravelModelClassifier` | Performs on-device AI travel style prediction. |
| `SharedPreferences` | Stores trip information locally. |
| `FirebaseAuth` | Handles authentication. |
| `FirebaseFirestore` | Stores and synchronizes travel records. |
| `ItineraryResultActivity` | Displays generated itinerary results. |
| `ic_travel_planner_logo.xml` | Provides scalable vector branding. |

---

## 🔄 Application Workflow

### Trip Planning Workflow

1. Enter the travel destination.
2. Specify the number of trip days.
3. Select a travel style or leave it empty for AI prediction.
4. TensorFlow Lite predicts a suitable travel style when needed.
5. Generate a day-by-day itinerary.
6. View the generated travel plan.
7. Save the itinerary for future access.

### Data Storage & Synchronization Workflow

1. The application saves trip details locally using SharedPreferences.
2. Trip records are also submitted to Firebase Firestore.
3. If the device is offline, Firestore queues supported writes locally.
4. When connectivity returns, pending writes synchronize automatically.
5. Users can continue accessing locally saved trips.

---

## 🚀 Getting Started

### Prerequisites

Make sure you have installed:

- Android Studio
- Android SDK
- Java Development Kit (JDK)
- Firebase project configuration

### Clone the Repository

```bash
git clone https://github.com/alinaziaa/AITravelPlannerOffline.git
```

### Open the Project

1. Open Android Studio.
2. Select **Open**.
3. Choose the cloned project folder.
4. Allow Gradle synchronization to complete.
5. Connect an Android device or start an emulator.
6. Click **Run** to launch the application.

### Firebase Configuration

Configure your Firebase project and add the required `google-services.json` file to the app module if it is not already included in the repository.

---

## 📌 Project Status

**Completed Components:**
- Core Android application interface.
- Local trip storage using SharedPreferences.
- TensorFlow Lite model integration.
- Firebase Authentication integration.
- Firestore trip storage and offline write synchronization.
- Custom application logo and splash screen.
- Itinerary generation and result screen.

**Future Improvements:**
- Complete end-to-end offline and online synchronization testing.
- Refine splash screen navigation and launcher icon.
- Improve itinerary personalization.
- Enhance application UI and user experience.

---

## 👩‍💻 Developer

**Alina Zia**

- GitHub: [alinaziaa](https://github.com/alinaziaa)
- Project Repository: [AITravelPlannerOffline](https://github.com/alinaziaa/AITravelPlannerOffline)
- LinkedIn: [Alina Zia](https://www.linkedin.com/in/alina-zia-93481b377)

---

⭐ **If you find this project interesting, don't forget to star the repository!**

*Built with Java, XML, TensorFlow Lite, and Firebase.*
