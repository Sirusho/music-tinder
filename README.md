# 🎵 Music Tinder App

A Tinder-like music discovery application built with Java Spring Boot, featuring AI-powered recommendations and free music APIs.

## ✨ Features

- **Swipe Interface**: Like/dislike songs with a Tinder-like interface
- **AI Recommendations**: Get personalized song suggestions powered by Spring AI
- **Music Discovery**: Search and discover songs using Deezer API (free, no auth needed)
- **Match Percentage**: See compatibility scores for each song
- **Playlist Management**: Save your liked songs
- **Genre Filtering**: Discover music by genre
- **Similar Artists**: Get recommendations based on Last.fm API

## 🚀 Quick Start

### Prerequisites
- Java 21
- Gradle (or use included Gradle Wrapper)
- (Optional) Last.fm API key for enhanced features
- (Optional) OpenAI API key or Ollama for AI recommendations

> 📖 **Detailed instructions**: See [HOW_TO_RUN.md](HOW_TO_RUN.md) for complete setup guide and troubleshooting

### Quick Run

**Windows:**
```bash
gradlew.bat bootRun
```

**Linux/Mac:**
```bash
./gradlew bootRun
```

Then open: http://localhost:8080

### Setup

1. **Navigate to the project**
   ```bash
   cd music-tinder
   ```

2. **Configure API Keys** (Optional)
   
   Edit `src/main/resources/application.properties`:
   
   - **Last.fm API**: Get a free key from https://www.last.fm/api/account/create
     ```properties
     lastfm.api.key=your-api-key-here
     ```
   
   - **Spring AI** (choose one):
     - **OpenAI**: Add your API key
       ```properties
       spring.ai.openai.api-key=your-openai-api-key
       ```
     - **Ollama** (Free, local): Install from https://ollama.ai
       ```properties
       spring.ai.ollama.base-url=http://localhost:11434
       spring.ai.ollama.chat.options.model=llama2
       ```

3. **Run the application**
   ```bash
   ./gradlew bootRun
   ```
   Or on Windows:
   ```bash
   gradlew.bat bootRun
   ```

4. **Access the app**
   - Main page: http://localhost:8080
   - Swipe interface: http://localhost:8080/swipe
   - Recommendations: http://localhost:8080/recommendations
   - H2 Console: http://localhost:8080/h2-console

## 📡 API Endpoints

### Music
- `GET /api/music/search?query={query}&limit={limit}` - Search songs
- `GET /api/music/genre/{genre}?limit={limit}` - Get songs by genre
- `GET /api/music/trending?limit={limit}` - Get trending songs
- `GET /api/music/next/{userId}` - Get next song to swipe

### Swipe
- `POST /api/swipe?userId={userId}&songId={songId}&liked={true/false}` - Record a swipe

### Recommendations
- `GET /api/recommendations/user/{userId}` - Get AI-powered recommendations

## 🛠️ Tech Stack

- **Backend**: Java 21, Spring Boot 3.2
- **Database**: H2 (in-memory, can switch to PostgreSQL)
- **Frontend**: Thymeleaf + Bootstrap 5
- **APIs**: 
  - Deezer API (free, no auth)
  - Last.fm API (free with API key)
- **AI**: Spring AI (OpenAI or Ollama)

## 📁 Project Structure

```
src/main/java/am/iunetworks/musictinder/
├── controller/     # REST and Web controllers
├── service/        # Business logic and API integrations
├── model/          # JPA entities
├── repository/     # Data access layer
├── dto/            # Data transfer objects
└── config/         # Configuration classes
```

## 🎯 Usage

1. **Start Swiping**: Go to `/swipe` and start liking/disliking songs
2. **Get Recommendations**: After swiping a few songs, visit `/recommendations` for AI-powered suggestions
3. **Search Music**: Use the API endpoints to search for specific songs or genres

## 🔧 Configuration

The app works out of the box with Deezer API (no setup needed). For enhanced features:

- **Last.fm API**: Enables similar artist recommendations
- **Spring AI**: Enables intelligent recommendations and mood detection

## 📝 Notes

- The app uses H2 in-memory database by default (data resets on restart)
- For production, switch to PostgreSQL in `application.properties`
- Demo user is created automatically on first visit
- All APIs used are free tier (Deezer has generous rate limits)

## 🚧 Future Enhancements

- User authentication
- Persistent playlists
- Social features
- Music preview playback
- Advanced analytics
- Mobile app version

## 📄 License

This is a demo project for educational purposes.

