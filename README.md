# SunnyWeather

SunnyWeather is an Android weather application developed using Android Studio. The app provides weather information and location-related services through a clean and user-friendly mobile interface. It is designed as a practice project for Android development, API integration, map services, and mobile application architecture.

## Features

* Search weather information by city
* Display current weather conditions
* Show weather forecast information
* Support location-based weather query
* Integrate map/location service
* Provide a simple and intuitive Android user interface

## Tech Stack

* **Language:** Kotlin
* **IDE:** Android Studio
* **Platform:** Android
* **Map Service:** AMap SDK
* **Architecture:** MVVM-style Android project structure
* **Network Request:** API-based weather data retrieval
* **Version Control:** Git & GitHub

## Project Structure

```text
SunnyWeather/
├── app/                  # Main Android application module
├── gradle/               # Gradle wrapper files
├── build.gradle          # Project-level Gradle configuration
├── settings.gradle       # Project settings
└── README.md             # Project documentation
```

## Getting Started

### Prerequisites

Before running this project, make sure you have installed:

* Android Studio
* JDK
* Git
* Android SDK
* A valid map/weather API key if required

### Installation

1. Clone this repository:

```bash
git clone https://github.com/ceciliadxl/SunnyWeather.git
```

2. Open the project in Android Studio.

3. Sync Gradle files.

4. Configure your own API key if needed.

5. Run the application on an emulator or Android device.

## API Key Notice

This project may require third-party API keys for weather or map services.
For security reasons, API keys should not be uploaded directly to GitHub.

Recommended files to exclude from GitHub:

```gitignore
local.properties
*.jks
*.keystore
keystore.properties
```

## Screenshots

You can add screenshots here later:

```text
screenshots/home.png
screenshots/weather_detail.png
screenshots/map_page.png
```

Example:

```markdown
![Home Page](screenshots/home.png)
![Weather Detail](screenshots/weather_detail.png)
```

## What I Learned

Through this project, I practiced:

* Android application development with Kotlin
* UI design and layout implementation
* API integration and data parsing
* Location and map service integration
* Debugging Android runtime errors
* Using Git and GitHub for version control

## Future Improvements

* Improve UI design and user experience
* Add more detailed weather forecast information
* Support more cities and location search features
* Optimize map loading and permission handling
* Add error handling for network and location failures

## Author

**Xilei Du**
GitHub: [ceciliadxl](https://github.com/ceciliadxl)

## License

This project is for learning and portfolio demonstration purposes.
