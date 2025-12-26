# 🚀 How to Run Music Tinder App Locally

## Prerequisites

1. **Java 21** - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/#java21) or [OpenJDK](https://openjdk.org/projects/jdk/21/)
   - Verify installation: `java -version` (should show version 21)

2. **Gradle** (Optional - project includes Gradle Wrapper)
   - The project includes `gradlew` (Linux/Mac) and `gradlew.bat` (Windows)
   - If you want to use system Gradle, install from [gradle.org](https://gradle.org/install/)

## Quick Start (3 Steps)

### Step 1: Navigate to Project Directory
```bash
cd music-tinder
```

### Step 2: Run the Application

**On Windows:**
```bash
gradlew.bat bootRun
```

**On Linux/Mac:**
```bash
./gradlew bootRun
```

**Or using system Gradle:**
```bash
gradle bootRun
```

### Step 3: Open in Browser
Once you see "Started MusicTinderApplication", open:
- **Main Page**: http://localhost:8080
- **Swipe Interface**: http://localhost:8080/swipe
- **Recommendations**: http://localhost:8080/recommendations

## Alternative: Run from IDE

### IntelliJ IDEA / Android Studio
1. Open the project folder
2. Wait for Gradle sync to complete
3. Find `MusicTinderApplication.java` in `src/main/java/am/iunetworks/musictinder/`
4. Right-click → Run 'MusicTinderApplication'
5. Or use the green play button next to the `main` method

### Eclipse
1. File → Import → Gradle → Existing Gradle Project
2. Select the project folder
3. Find `MusicTinderApplication.java`
4. Right-click → Run As → Java Application

### VS Code
1. Install Java Extension Pack
2. Open the project folder
3. Open `MusicTinderApplication.java`
4. Click "Run" above the `main` method

## Troubleshooting

### Issue: "Gradle sync failed" or "VersionNumber not found"
**Solution**: This happens when Android Studio tries to apply Android tooling to a non-Android project.

**Fix Options:**
1. **Use IntelliJ IDEA** instead of Android Studio (recommended for Spring Boot)
2. **Disable Android tooling**: The `gradle.properties` file should already disable this
3. **Invalidate caches**: File → Invalidate Caches → Invalidate and Restart

### Issue: "Java version mismatch"
**Error**: `java.lang.UnsupportedClassVersionError`

**Solution**: 
- Ensure Java 21 is installed: `java -version`
- Set JAVA_HOME to Java 21 installation
- In IDE: File → Project Structure → SDK → Set to Java 21

### Issue: "Port 8080 already in use"
**Solution**: 
1. Find the process: 
   - Windows: `netstat -ano | findstr :8080`
   - Linux/Mac: `lsof -i :8080`
2. Kill the process or change port in `application.properties`:
   ```properties
   server.port=8081
   ```

### Issue: "No music showing"
**Solution**: 
- The app auto-fetches songs from Deezer on first use
- Wait a few seconds after opening `/swipe`
- Check browser console for errors
- Verify internet connection (Deezer API requires internet)

### Issue: "Build fails"
**Solution**:
```bash
# Clean and rebuild
gradlew.bat clean build

# Or on Linux/Mac
./gradlew clean build
```

## Building and Running JAR

### Build JAR file:
```bash
# Windows
gradlew.bat bootJar

# Linux/Mac
./gradlew bootJar
```

### Run JAR:
```bash
java -jar build/libs/music-tinder-0.0.1-SNAPSHOT.jar
```

## Development Mode

### Enable Hot Reload (Spring DevTools - Optional)
Add to `build.gradle`:
```gradle
dependencies {
    developmentOnly 'org.springframework.boot:spring-boot-devtools'
}
```

Then restart the app. Changes to Java files will auto-reload.

### View Database (H2 Console)
1. App must be running
2. Go to: http://localhost:8080/h2-console
3. JDBC URL: `jdbc:h2:mem:musictinder`
4. Username: `sa`
5. Password: (leave empty)
6. Click "Connect"

## API Testing

### Using curl:
```bash
# Search songs
curl "http://localhost:8080/api/music/search?query=The%20Weeknd&limit=5"

# Get trending
curl "http://localhost:8080/api/music/trending?limit=10"

# Get next song (requires userId)
curl "http://localhost:8080/api/music/next/1"
```

### Using Browser:
Just open the URLs directly in your browser.

## Project Structure

```
music-tinder/
├── src/
│   ├── main/
│   │   ├── java/am/iunetworks/musictinder/
│   │   │   ├── MusicTinderApplication.java  ← Main class to run
│   │   │   ├── controller/                 ← REST endpoints
│   │   │   ├── service/                     ← Business logic
│   │   │   ├── model/                       ← Database entities
│   │   │   └── repository/                  ← Data access
│   │   └── resources/
│   │       ├── application.properties        ← Configuration
│   │       └── templates/                   ← HTML pages
│   └── test/                                ← Tests
├── build.gradle                             ← Dependencies
├── gradlew / gradlew.bat                    ← Gradle wrapper
└── README.md                                ← Project docs
```

## Next Steps After Running

1. **Visit the Swipe Page**: http://localhost:8080/swipe
   - Songs will auto-load from Deezer
   - Swipe right (❤️) to like, left (❌) to skip

2. **Check Recommendations**: http://localhost:8080/recommendations
   - Get personalized suggestions after swiping

3. **Explore API**: Use the endpoints listed in README.md

## Need Help?

- Check logs in the console output
- Enable debug logging in `application.properties`:
  ```properties
  logging.level.am.iunetworks.musictinder=DEBUG
  ```
- Review `FIXES_APPLIED.md` for known issues and solutions

