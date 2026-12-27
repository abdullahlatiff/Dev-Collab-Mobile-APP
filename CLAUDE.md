# Dev-Collab Android (Mobile App Development project)

Android version of the Dev-Collab web app, using the SAME server and database.
Read WEB-APP-SUMMARY.md first, especially "Read this first", section 10 (Business rules),
section 11 (Known bugs and quirks) and section 13 (Suggested Android screens).
It is the source of truth for endpoints, JSON shapes, auth, uploads, rules and theme.
The web project is at D:\DEV-COLLAB-OG. Read it to check details, but NEVER modify it.

## Keep it simple for the viva (MOST IMPORTANT)
I must explain every line of this code in a viva. Simple and clear beats clever.
- Architecture is only 4 layers: Fragment/Activity -> ViewModel -> Repository -> ApiService (Retrofit)
- No Hilt/Dagger/Koin, no Paging library, no UseCase classes, no Flow operators, no reflection tricks
- Prefer simple Kotlin: if/when, for loops, plain classes. Avoid long chains like
  .map{}.filter{}.flatMap{} and scope-function nesting (let/also/apply inside each other)
- One clear job per file. Keep files under about 200 lines. Keep functions short with clear names
  (loadFeed(), onLikeClicked(), showError())
- Same pattern on every screen, so learning one screen teaches all of them
- Comments: a short header comment on every file saying what it does and how it fits;
  a one-line comment above each important function or tricky line. No obvious comments
- Use View Binding, not findViewById and not Data Binding
- Use LiveData only (not StateFlow) for UI state
- Every screen shows the same 3 states: loading (ProgressBar), content, error (message + Retry)
- Don't add features or libraries I didn't ask for

## Stack (do not change)
- Kotlin + XML layouts (View system, NO Jetpack Compose), View Binding
- Retrofit + OkHttp + Gson; ONE shared OkHttpClient (in an `ApiClient` object)
  for API, images and downloads
- Persistent CookieJar for the `dc_token` cookie, saved in app-private SharedPreferences
- ViewModel + LiveData + coroutines (viewModelScope), repository pattern
- RecyclerView + ListAdapter/DiffUtil, Coil for images, Material Components, Markwon for Markdown
- Navigation component; AuthActivity (Landing, Login, Register) + MainActivity
- MainActivity: toolbar (search, notifications bell, avatar menu) + bottom bar:
  Home, Explore, New (+), Chats, Projects
- Avatar menu: Profile, People, Requests, Orders, Settings, Admin (admins only), Log out

## Package structure (keep it like this)
com.devcollab.app
- network/  ApiClient, ApiService, CookieJar, ErrorParser
- models/   data classes (User, Project, Post, Task, ...)
- repository/ one repository per feature (AuthRepository, FeedRepository, ...)
- ui/<feature>/ Fragment + ViewModel + Adapter for each feature (ui/login, ui/feed, ...)
- utils/    small helpers (time ago, money, initials, avatar colours)

## Rules from the API (see WEB-APP-SUMMARY.md)
- Base URL (emulator): http://10.0.2.2:5000/api/ ; Retrofit paths have NO leading "/"
- Cleartext HTTP allowed in src/debug only
- Splash: call GET /auth/me -> MainActivity or AuthActivity; if offline, show "Try again"
- Always send `remember: true` on login
- Handle 401 in one place (clear cookie, go to login), except on /auth/login
- Show the server's error `message`; show `details` under form fields
- `_id` fields map with @SerializedName("_id"); linked users/projects are nullable
- Some endpoints return plain arrays (/users/suggested, /browse/trending, /feed/trending-tags)
- Feed uses a cursor (nextCursor): load more when the list reaches the end
- Chat: poll with `after=` every 3 s only while the chat screen is visible
- Uploads: exact field names from section 6; JPEG must be "image/jpeg"; shrink photos first

## Workarounds for known bugs (section 11)
- Tasks: move columns with POST /workspace/:id/tasks/reorder; a task PATCH must send all
  7 fields; send assignee = null if that person is no longer in project.members
- Sort each board column by `order` yourself
- Limit project titles to 80 characters
- Always add forSale=true when sorting or filtering by price
- Check price > 0 in the app when a project is for sale
- Format dueDate in UTC; send startsAt with a time zone (e.g. ...Z)

## Theme (section 8)
- Dark is the default; light theme too: values/colors.xml (light), values-night/colors.xml (dark)
- Dark: background #14181F, card #1C222C, text #F1F3F6, muted #A3ADBB
- Accent for text/icons #FB8A54; buttons #C2410C (pressed #973208)
- Status and priority colours, gradients and placeholder avatars as in section 8
- Font Inter; corners: cards 16dp, buttons and inputs 10dp

## Build order (finish and test each phase before the next)
1. Splash, Login, Register, session check, logout
2. Explore, Project detail, Profile, People (read only)
3. Home feed: like, comment, bookmark, new post
4. My projects + 5-step project wizard with uploads
5. Join requests + Requests screen + Workspace (board, list, meetings, activity)
6. Messages + Notifications
7. Checkout, Orders, file downloads
8. Settings, Ask AI, Admin (if time allows)

## After every phase
Update VIVA-NOTES.md with a section for that phase:
- what each new file does (one line each)
- the flow of one user action through all 4 layers (e.g. tap Login -> ... -> screen updates)
- the Android concepts used, in simple words
- 5 likely viva questions with short answers

## How to work with me
- Send full files, not diffs, and say where each file goes.
- After Gradle changes, tell me to press "Sync Now".
- Explain new Android concepts briefly; I'm learning.
- Never put secrets (Mongo URI, JWT secret, Gemini key) or demo logins in the app.

## Testing
- Unit: JUnit + MockWebServer (app/src/test), e.g. login parsing, 401 handling, error messages
- UI: Espresso (app/src/androidTest), e.g. login flow, feed list shows posts
- Manual testing: demo accounts from section 12 (start with `abdullah`)