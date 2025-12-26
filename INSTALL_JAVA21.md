# Installing Java 21 on Windows

## Quick Installation Guide

### Option 1: Download from Oracle (Recommended)

1. **Download Java 21:**
   - Visit: https://www.oracle.com/java/technologies/downloads/#java21-windows
   - Download: **Windows x64 Installer** (`.msi` file)
   - File size: ~200MB

2. **Run the Installer:**
   - Double-click the downloaded `.msi` file
   - Follow the installation wizard
   - **Important**: Check "Set JAVA_HOME variable" during installation
   - Complete the installation

3. **Verify Installation:**
   ```powershell
   java -version
   ```
   Should show: `openjdk version "21"` or `java version "21"`

### Option 2: Download from OpenJDK (Free, Open Source)

1. **Download Java 21:**
   - Visit: https://adoptium.net/temurin/releases/?version=21
   - Select: **Windows x64** → **JDK** → **21** → **Latest**
   - Download the `.msi` installer

2. **Install:**
   - Run the installer
   - Check "Set JAVA_HOME variable"
   - Complete installation

3. **Verify:**
   ```powershell
   java -version
   ```

### Option 3: Using Chocolatey (If you have it)

```powershell
choco install openjdk21
```

### Option 4: Manual Installation (Advanced)

1. **Download ZIP:**
   - Get Java 21 from https://adoptium.net/
   - Download: **Windows x64 ZIP** (not installer)

2. **Extract:**
   - Extract to: `C:\Program Files\Java\jdk-21`

3. **Set Environment Variables:**
   - Open System Properties → Environment Variables
   - Add/Update `JAVA_HOME`: `C:\Program Files\Java\jdk-21`
   - Update `Path`: Add `%JAVA_HOME%\bin`

4. **Verify:**
   - Close and reopen PowerShell/CMD
   - Run: `java -version`

## After Installation

### 1. Verify Java 21 is Installed
```powershell
java -version
```
Should show version 21.x.x

### 2. Set JAVA_HOME (if not set automatically)
```powershell
# Check current JAVA_HOME
echo $env:JAVA_HOME

# If empty or pointing to Java 17, set it manually:
# Find Java 21 installation (usually):
# C:\Program Files\Java\jdk-21
# or
# C:\Program Files\Eclipse Adoptium\jdk-21.x.x.x-hotspot

# Set temporarily (current session):
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"

# Set permanently (requires admin):
[System.Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Program Files\Java\jdk-21", "Machine")
```

### 3. Update PATH
Make sure Java 21's `bin` folder is in PATH:
```powershell
# Check PATH
$env:PATH -split ';' | Select-String -Pattern "java"

# Should include: C:\Program Files\Java\jdk-21\bin
```

### 4. Restart Your IDE/Terminal
- Close all terminals
- Restart your IDE (IntelliJ/Android Studio)
- Reopen terminal and verify: `java -version`

## Verify Installation

Run these commands:
```powershell
java -version
javac -version
echo $env:JAVA_HOME
```

All should show Java 21.

## Troubleshooting

### Issue: Still shows Java 17
**Solution:**
1. Check which Java is being used:
   ```powershell
   where.exe java
   ```
2. Update PATH to prioritize Java 21:
   - System Properties → Environment Variables
   - Edit "Path" variable
   - Move Java 21's bin folder to the top
   - Remove or move Java 17's path lower

### Issue: JAVA_HOME not set
**Solution:**
```powershell
# Find Java 21 installation
Get-ChildItem "C:\Program Files\Java\" | Where-Object {$_.Name -like "*21*"}

# Set JAVA_HOME
[System.Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Program Files\Java\jdk-21", "User")
```

### Issue: Multiple Java versions
**Solution:** Use `jenv` or manually manage PATH to prioritize Java 21.

## Quick Download Links

- **Oracle JDK 21**: https://www.oracle.com/java/technologies/downloads/#java21-windows
- **Eclipse Temurin (OpenJDK) 21**: https://adoptium.net/temurin/releases/?version=21
- **Microsoft OpenJDK 21**: https://learn.microsoft.com/en-us/java/openjdk/download#openjdk-21

## After Installing Java 21

1. **Restart your terminal/IDE**
2. **Verify**: `java -version` shows 21
3. **Run the app**: `gradlew.bat bootRun`

The Music Tinder app will now use Java 21! 🎉

