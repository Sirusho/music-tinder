# Music Tinder App - Project Plan

## 🎵 Project Overview
A Tinder-like music discovery app where users swipe through songs, get AI-powered recommendations, and build their music taste profile.

## 🚀 Features for Short-Term Project

### Core Features (MVP)
1. **Swipe Interface** - Like/Dislike songs with swipe gestures
2. **Music Discovery** - Fetch songs from Deezer API (free, no auth needed)
3. **AI Recommendations** - Use Spring AI with OpenAI/Ollama for personalized suggestions
4. **Liked Songs Playlist** - Save all liked songs
5. **User Profile** - Track preferences and listening history
6. **Genre Filtering** - Filter songs by genre

### Interesting Additions
- **Match Percentage** - Show compatibility score with songs
- **Daily Discovery** - New songs every day based on preferences
- **Similar Artists** - Use Last.fm API for artist recommendations
- **Music Mood** - Categorize songs by mood (happy, sad, energetic, etc.)

## 🔌 Free APIs Used

1. **Deezer API** (https://api.deezer.com)
   - Free, no authentication required for basic searches
   - Provides: songs, artists, albums, genres, previews
   - Rate limit: ~50 requests/second

2. **Last.fm API** (https://www.last.fm/api)
   - Free with API key (easy to get)
   - Provides: similar artists, top tracks, tags
   - Rate limit: 5 requests/second

3. **Spring AI** (OpenAI/Ollama)
   - OpenAI: Free tier available (limited)
   - Ollama: Completely free, runs locally
   - For: Music recommendations, descriptions, mood analysis

## 📁 Project Structure

```
src/main/java/am/iunetworks/musictinder/
├── MusicTinderApplication.java
├── controller/
│   ├── MusicController.java
│   ├── SwipeController.java
│   └── RecommendationController.java
├── service/
│   ├── DeezerService.java
│   ├── LastFmService.java
│   ├── RecommendationService.java
│   └── SwipeService.java
├── model/
│   ├── User.java
│   ├── Song.java
│   ├── Swipe.java
│   └── Playlist.java
├── repository/
│   ├── UserRepository.java
│   ├── SongRepository.java
│   ├── SwipeRepository.java
│   └── PlaylistRepository.java
└── dto/
    ├── SongDTO.java
    └── RecommendationDTO.java
```

## 🛠️ Tech Stack
- **Backend**: Java 21, Spring Boot 3.2
- **Database**: H2 (dev) / PostgreSQL (production)
- **Frontend**: Thymeleaf + Bootstrap
- **AI**: Spring AI (OpenAI/Ollama)
- **APIs**: Deezer, Last.fm

## ⏱️ Timeline (Short-term: 1-2 weeks)

**Week 1:**
- Day 1-2: Setup, models, repositories
- Day 3-4: Deezer API integration, basic swipe functionality
- Day 5: AI recommendation service

**Week 2:**
- Day 1-2: Frontend with Thymeleaf
- Day 3: Additional features (playlists, filters)
- Day 4-5: Testing and polish

## 🎯 Getting Started

1. **Deezer API**: No setup needed, just use endpoints
2. **Last.fm API**: Get free API key from https://www.last.fm/api/account/create
3. **Spring AI**: 
   - For OpenAI: Add API key to `application.properties`
   - For Ollama: Install locally (completely free)

## 💡 Future Enhancements
- Social features (share playlists)
- Music preview playback
- Advanced analytics
- Mobile app version

