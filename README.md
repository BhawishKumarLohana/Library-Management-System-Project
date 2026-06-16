# Introduction

This repository contains the Android mobile application built using Kotlin and Jetpack Compose, consuming the existing backend REST APIs and providing an experience focused on authentication, browsing, searching, and borrowing books.

---

## Tech Stack

- **Language:** Kotlin  
- **UI:** Jetpack Compose  
- **Networking:** Ktor  
- **State Management:** ViewModel + Compose State  

---

## Setup Instruction

```bash
git clone <your-repo-url>
cd <project-folder>
```

Make sure that you sync all the Gradle files before running the project.

### Emulator used throughout project development:
- Google Pixel 9 as mobile device  
- Google Pixel Tablet for tablet device testing  

You may use any other emulator as per your preference and then run the application.

---

## Architecture

The project follows the MVVM pattern and is structured around three main concerns: UI, networking, and data persistence.

### Project Structure

```
com.example.assignment_03
│
├── ui.theme/                     # Material Design 3 theming, color schemes, and typography
│
├── UI Layer
│   ├── MainActivity.kt           # App entry point, NavHost, bottom navigation, auth routing
│   ├── LoginScreen.kt            # Authentication screen with form validation
│   ├── HomeScreen.kt             # Highlighted, latest, trending, and hot book sections
│   ├── BooksScreen.kt            # Paginated book list with search and filtering
│   ├── SearchScreen.kt           # Full-text search with sort and category filters
│   ├── BookDetailScreenUI.kt     # Book details, borrow/return actions
│   └── ProfileScreen.kt          # User profile and logout
│
├── Network Layer
│   └── KtorClient.kt             # Singleton Ktor HTTP client, all API calls, ApiResult wrapper
│
├── Data Layer
│   ├── LoginRequest.kt           # Login request/response and User data models
│   ├── BooksResponse.kt          # Book and paginated books response models
│   ├── BorrowResponse.kt         # Borrow request/response models
│   └── ReturnResponse.kt         # Return request/response models
│
└── Persistence
    └── DataStoreInstance.kt      # Singleton DataStore, token and user session storage
```

---

### UI

UI screens suggested in the assignment requirements are built using Jetpack Compose:

- HomeScreen  
- BooksScreen  
- SearchScreen  
- BookDetailUIScreen  

---

### Networking (Ktor) — Design Pattern: Singleton

All APIs used in the project are stored under `KtorClient.kt`, supporting pagination, filtering, sorting, and authentication.

---

### Data Management

We use structured responses such as:

- BooksResponse  
- BorrowResponse  
- ReturnResponse  

---

### DataStore — Design Pattern: Singleton

DataStore is used to persist user session data locally on the device. Upon a successful login, the JWT token along with the user's first name, last name, email, and role are saved to DataStore.

---

## Screen Recording of Major User Flows

>  **Video walkthrough:** [ https://youtu.be/mqiS0v5vF64 ]

---

## Error Handling

The app handles errors gracefully across all screens, displaying user-friendly messages via snackbars or inline text rather than crashing or showing raw exceptions.

### Login Screen


![Login failed](screenshots/loginFailed.png)


---

### Home Screen

When any book category (Highlighted, Latest, Trending, Hot) fails to load, an inline red message.

![Home screen error handling](screenshots/HomeScreenErrorHandling.png)

---

### Books Screen

If the books list fails to load, a snackbar is shown at the bottom of the screen with the message "Something went wrong while fetching books".

![Books screen error handling](screenshots/BookScreenErrorHandling.png)

---

### Search Screen

Similarly, if the search results fail to fetch, a snackbar appears at the bottom with "Something went wrong while fetching books".

![Search screen error handling](screenshots/SearchScreenErrorHandling.png)

---

### Book Detail Screen

If book details cannot be retrieved, the screen displays "Unable to load book details" with a corresponding snackbar message.

![Book detail screen error handling](screenshots/BookDetailScreenErrorHandling.png)

---

### Borrow Screen

If a borrow action fails, the error is surfaced to the user via a snackbar notification.

![Borrow error handling](screenshots/BorrowScreenErrorHandling.png)

---

### Return Screen

If a return action fails, a "Return failed" snackbar is shown at the bottom of the Book Detail screen.

![Return error handling](screenshots/BookReturnScreenErrorHandling.png)

---

## Evidence of API integration with the provided backend
All API calls are centralized in `KtorClient.kt` as a Singleton object using the Ktor HTTP client. Every protected endpoint attaches the JWT token from DataStore as a `Bearer` Authorization header automatically.

### Base URL
`https://book-api-2026-ea.azurewebsites.net`

### Authentication

| Endpoint | Method | Function | Description |
|---|---|---|---|
| `/api/auth/login` | POST | `login()` | Authenticates the user with email and password, returns a JWT token and user profile |

### Books

| Endpoint | Method | Function | Description |
|---|---|---|---|
| `/api/books` | GET | `getBooks()` | Fetches a paginated list of books; supports optional `keyword`, `category`, `location`, `isHighlighted`, `sortBy`, `sortOrder`, `page`, and `limit` query parameters |
| `/api/books/{id}` | GET | `getBookById()` | Fetches full details of a single book by ID, including borrow status |
| `/api/books/latest` | GET | `getLatestBooks()` | Fetches the latest books for the Home screen (default: page 1, limit 6) |
| `/api/books/trending` | GET | `getTrendingBooks()` | Fetches trending books for the Home screen (default: page 1, limit 6) |
| `/api/books/hot` | GET | `getHotBooks()` | Fetches hot books for the Home screen (default: page 1, limit 6) |

### Borrowing & Returning

| Endpoint | Method | Function | Description |
|---|---|---|---|
| `/api/books/{id}/borrow` | POST | `borrowBook()` | Borrows a book for the authenticated user; sends a `returnDate` in ISO 8601 format in the request body |
| `/api/books/{id}/return` | POST | `returnBook()` | Returns a previously borrowed book; sends a default comment in the request body |

---

## A short explanation of authentication handling and protected screen logic

![Auth Workflow](screenshots/AuthFlow.png)

When the application starts, MainActivity.kt checks whether the authourization token exists in the DataStore. If it is doesn't exist, then LoginScreen is displayed.Incase it does exist, then HomeScreen is displayed.

This means unauthenticated users can never reach any protected screen. The startDestination of the NavHost is set conditionally based on the token value, ensuring the correct screen is shown even before the LaunchedEffect fires.



When the user submits the credentails on LoginScreen, input validation takes places before sending the request. Once checked, POST request is made to the login API endpoint and upon successful response, the JWT token and user profile fields (email, first name, last name, and role) are all stored locally on to the DataStore via DataStoreInstance.

Upon Logout, the DataStore is cleared completely and user is redirected to LoginScreen, protecting all the routes. 


## BONUS

### DARK MODE 
![dark mode ](screenshots/darkmode.png)

The application support dark mode which can be enabled through the ProfileScreen as shown in the above screenshot.
The user's dark mode preference is also persisted locally via DataStore, so the chosen theme is restored on the next app launch without requiring the user to reconfigure it. Upon logout of the user account, the dark mode preference will also be deleted. 



### Tablet Support 
![tablet support ](screenshots/tab_support.png)


The application is also tested on the Pixel Tablet as shown above. 
