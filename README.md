# KodableKids - Educational Programming Game for Children

## Project Overview
KodableKids is an educational Android application designed to teach young children basic programming concepts through interactive, game-based learning. Similar to Kodable, this app uses a visual programming approach where kids drag and drop commands to guide a character through various puzzles and challenges.

## Features Implemented

### ✅ Core Requirements
- **User Authentication System**
  - Separate registration and login for Kids and Parents
  - Email verification support
  - Secure password storage (Note: In production, use proper hashing)

- **Parent-Child Account Linking**
  - Parents receive unique invite codes
  - Children can link to parent accounts using invite codes
  - Parents can view all linked children's progress

- **Two Difficulty Levels**
  - **Level 1 (Easy)**: 4x4 grid with simple navigation
  - **Level 2 (Hard)**: 5x5 grid with more obstacles and complex paths

- **Three Games Per Level**
  - Each level contains 3 unique games with increasing difficulty
  - Total of 6 games across both levels

- **Programming Commands**
  - Move Up ⬆️
  - Move Down ⬇️
  - Move Left ⬅️
  - Move Right ➡️
  - (More commands can be easily added)

- **Drag and Drop Interface**
  - Intuitive command selection
  - Visual command queue
  - Remove and clear commands functionality

- **Success and Retry Scenarios**
  - Animated success dialogs
  - Helpful error messages
  - Retry functionality with attempt tracking

- **Game Controls**
  - Start Game button
  - Reset button
  - Exit navigation
  - Clear commands option

- **Progress Logging**
  - All game sessions saved to Room database
  - Tracks: score, attempts, completion status, time spent
  - View recent activity and best scores

### ✅ Extra Features
- **Progress Charts (5 points)**
  - Parent dashboard includes bar charts showing children's progress
  - Uses MPAndroidChart library for professional visualizations

- **Device Compatibility**
  - Responsive design using Jetpack Compose
  - Adapts to phones and tablets
  - Minimum SDK 26 (Android 8.0) for wide compatibility
  - Target SDK 35 (Android 15)

### 🎨 Additional Features
- **Animations**
  - Character movement animations
  - Success/failure animations
  - Smooth transitions between screens

- **Audio Support Framework**
  - AudioPlayer utility class created
  - Ready for sound effects (audio files need to be added to res/raw)

- **Settings Screen**
  - User profile information
  - Sound toggle
  - Logout functionality

## Technical Architecture

### MVVM (Model-View-ViewModel) Pattern

#### Model Layer (Data)
- **Entities**
  - `User`: Stores user account information
  - `GameProgress`: Tracks game session data

- **DAOs (Data Access Objects)**
  - `UserDao`: Database operations for users
  - `GameProgressDao`: Database operations for game progress

- **Database**
  - `AppDatabase`: Room database configuration
  - `Converters`: Type converters for enum values

- **Repositories**
  - `UserRepository`: User data management
  - `GameProgressRepository`: Game progress data management

#### ViewModel Layer
- `AuthViewModel`: Handles login and registration logic
- `GameViewModel`: Manages game state and logic
- `ProfileViewModel`: Manages user profiles and progress
- `ViewModelFactory`: Creates ViewModels with dependencies

#### View Layer (UI)
- **Screens** (Jetpack Compose)
  - `WelcomeScreen`: App entry point
  - `LoginScreen`: User authentication
  - `SignUpScreen`: New user registration
  - `KidHomeScreen`: Child dashboard with progress
  - `ParentHomeScreen`: Parent dashboard with charts
  - `GameSelectionScreen`: Level and game selection
  - `GameScreen`: Main gameplay with drag-and-drop
  - `SettingsScreen`: User preferences

- **Theme**
  - `Color.kt`: Color palette
  - `Type.kt`: Typography definitions
  - `Theme.kt`: Material 3 theme setup

- **Navigation**
  - Type-safe navigation with sealed classes
  - Jetpack Compose Navigation

### Technologies Used
- **Kotlin**: Primary programming language
- **Jetpack Compose**: Modern declarative UI framework
- **Room Database**: Local data persistence
- **Kotlin Coroutines & Flow**: Asynchronous programming
- **Material 3**: Modern Material Design components
- **MPAndroidChart**: Chart library for progress visualization
- **ViewModel & LiveData**: Lifecycle-aware components

## File Structure
```
Project3/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/project3/
│   │   │   │   ├── data/
│   │   │   │   │   ├── entities/
│   │   │   │   │   │   ├── User.kt
│   │   │   │   │   │   └── GameProgress.kt
│   │   │   │   │   ├── dao/
│   │   │   │   │   │   ├── UserDao.kt
│   │   │   │   │   │   └── GameProgressDao.kt
│   │   │   │   │   ├── database/
│   │   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   │   └── Converters.kt
│   │   │   │   │   └── repository/
│   │   │   │   │       ├── UserRepository.kt
│   │   │   │   │       └── GameProgressRepository.kt
│   │   │   │   ├── viewmodels/
│   │   │   │   │   ├── AuthViewModel.kt
│   │   │   │   │   ├── GameViewModel.kt
│   │   │   │   │   ├── ProfileViewModel.kt
│   │   │   │   │   └── ViewModelFactory.kt
│   │   │   │   ├── ui/
│   │   │   │   │   ├── screens/
│   │   │   │   │   │   ├── WelcomeScreen.kt
│   │   │   │   │   │   ├── LoginScreen.kt
│   │   │   │   │   │   ├── SignUpScreen.kt
│   │   │   │   │   │   ├── KidHomeScreen.kt
│   │   │   │   │   │   ├── ParentHomeScreen.kt
│   │   │   │   │   │   ├── GameSelectionScreen.kt
│   │   │   │   │   │   ├── GameScreen.kt
│   │   │   │   │   │   └── SettingsScreen.kt
│   │   │   │   │   ├── theme/
│   │   │   │   │   │   ├── Color.kt
│   │   │   │   │   │   ├── Type.kt
│   │   │   │   │   │   └── Theme.kt
│   │   │   │   │   └── navigation/
│   │   │   │   │       └── NavGraph.kt
│   │   │   │   ├── utils/
│   │   │   │   │   └── AudioPlayer.kt
│   │   │   │   └── MainActivity.kt
│   │   │   ├── res/
│   │   │   │   ├── values/
│   │   │   │   │   ├── strings.xml
│   │   │   │   │   ├── colors.xml
│   │   │   │   │   └── themes.xml
│   │   │   │   └── raw/ (add audio files here)
│   │   │   └── AndroidManifest.xml
│   │   └── test/ & androidTest/ (test files)
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md (this file)
```

## How to Build and Run

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 11 or higher
- Android SDK with minimum API 26

### Steps
1. **Open Project**
   ```
   File → Open → Select /Users/michaelcatalanotti/AndroidStudioProjects/Project3
   ```

2. **Sync Gradle**
   - Android Studio will automatically sync Gradle files
   - Wait for dependencies to download

3. **Build Project**
   ```
   Build → Make Project (Ctrl+F9 / Cmd+F9)
   ```

4. **Run on Emulator or Device**
   ```
   Run → Run 'app' (Shift+F10 / Ctrl+R)
   ```

## How to Use the App

### For Parents:
1. Sign up with account type "Parent"
2. After registration, you'll receive a unique invite code on your dashboard
3. Share this code with your children
4. View all linked children's progress
5. See charts showing games completed and performance

### For Kids:
1. Sign up with account type "Kid"
2. (Optional) Link to parent account using their invite code
3. Select a level (Easy or Hard)
4. Choose a game (1, 2, or 3)
5. Drag and drop commands to guide the robot 🤖 to the target 🎯
6. Avoid obstacles ❌
7. Click "Run" to execute your program
8. View your progress and scores on the home screen

## Game Mechanics

### Objective
Guide the robot character from its starting position to the target position using programming commands while avoiding obstacles.

### Commands
- **Move Up**: Moves the character one cell up
- **Move Down**: Moves the character one cell down
- **Move Left**: Moves the character one cell left
- **Move Right**: Moves the character one cell right

### Scoring
- Base score: 100 points
- Penalty: -5 points per command used
- Penalty: -10 points per additional attempt
- Minimum score: 0

### Levels

#### Level 1 (Easy) - 4x4 Grid
- **Game 1**: Simple right movement
- **Game 2**: Down and right with few obstacles
- **Game 3**: More complex path with multiple obstacles

#### Level 2 (Hard) - 5x5 Grid
- **Game 1**: Larger grid with scattered obstacles
- **Game 2**: Zigzag pattern navigation
- **Game 3**: Complex maze with multiple obstacles

## Code Comments
All code files include comprehensive comments explaining:
- Class and function purposes
- Parameter descriptions
- Return value explanations
- Implementation details

## Future Enhancements
- Add actual audio files to res/raw folder
- Implement more command types (Jump, Turn, Loops, Conditionals)
- Add more levels and games
- Implement achievements and badges
- Add multiplayer challenges
- Include tutorial/onboarding flow
- Add password reset functionality
- Implement proper password hashing
- Add unit and integration tests

## Testing
- Manual testing has been done on the architecture and code structure
- Recommended: Add unit tests for ViewModels
- Recommended: Add instrumentation tests for database operations
- Recommended: Add UI tests for critical user flows

## Known Limitations
- Audio files are not included (framework is in place)
- Password storage is plain text (use hashing in production)
- No network connectivity (fully offline app)
- Limited to 2 levels and 6 games (easily extensible)

## Credits
- Developed by: [Your Name]
- Course: [Course Name]
- Inspired by: Kodable (https://www.kodable.com/)
- Chart Library: MPAndroidChart by PhilJay

## License
This is an educational project created for academic purposes.

---
© 2025 KodableKids - Educational Programming Game
