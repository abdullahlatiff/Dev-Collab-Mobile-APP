# Viva notes

One section per phase. Every screen uses the same path:

**Fragment/Activity → ViewModel → Repository → ApiService → server**, and the answer comes back the same way.

---

## Phase 1: Splash, Login, Register, session check, logout

### What each file does

| File | Job |
|---|---|
| `DevCollabApp.kt` | Runs before any screen. Turns on dark mode and prepares `ApiClient` |
| `network/ApiClient.kt` | Creates the one shared OkHttpClient and Retrofit |
| `network/ApiService.kt` | Lists the server endpoints as functions |
| `network/SavedCookieJar.kt` | Saves the login cookie on the phone and sends it with every request |
| `network/UnauthorizedInterceptor.kt` | Notices a 401 anywhere (except login) and ends the session |
| `network/ErrorParser.kt` | Turns errors into a message and field errors |
| `models/User.kt` | The logged-in user |
| `models/AuthModels.kt` | What we send to and get from the login endpoints |
| `models/ErrorResponse.kt` | The shape of the server's error JSON |
| `models/UiState.kt` | The three screen states: Loading, Success, Error |
| `repository/AuthRepository.kt` | Makes the auth calls and returns Success or Error |
| `ui/splash/` | Checks the session and opens the right screen |
| `ui/auth/AuthActivity.kt` | Holds the Landing, Login and Register fragments |
| `ui/landing/LandingFragment.kt` | Welcome text with two buttons |
| `ui/login/` | Login screen and its ViewModel |
| `ui/register/` | Sign-up screen and its ViewModel |
| `ui/main/` | The logged-in part of the app. Phase 2 turned it into toolbar + bottom bar |
| `res/navigation/nav_auth.xml` | The moves between Landing, Login and Register |
| `res/values/`, `res/values-night/` | Light and dark colours, styles and text |
| `src/debug/` | Allows plain http to the local server, in debug builds only |

### What happens when I tap Log in

1. **Fragment:** `LoginFragment.onLoginClicked()` reads the two fields and calls `viewModel.login(...)`.
2. **ViewModel:** `LoginViewModel` checks the fields. If something is wrong it sets `UiState.Error` and stops. Otherwise it sets `UiState.Loading` and starts a coroutine.
3. **Repository:** `AuthRepository.login()` calls `api.login(...)` inside `try/catch`.
4. **ApiService:** Retrofit sends `POST /api/auth/login` with JSON made by Gson.
5. The server answers with the user and a `Set-Cookie` header. OkHttp gives the cookie to `SavedCookieJar`, which saves it.
6. The repository returns `UiState.Success(user)`, or `UiState.Error(message)`.
7. The ViewModel puts it in LiveData. The Fragment is observing, so `showState()` runs and opens `MainActivity` or shows the error.

### What happens when the app opens

- **No saved cookie:** open `AuthActivity` at once.
- **Saved cookie:** call `GET /auth/me`.
  - 200: open `MainActivity`.
  - 401: `UnauthorizedInterceptor` clears the cookie and opens `AuthActivity`.
  - No connection: show the message and "Try again". The person stays logged in.

### Android concepts used

- **Activity and Fragment:** an Activity is a window. A Fragment is a screen inside it.
- **View Binding:** creates a class for each layout, so I write `binding.loginButton` instead of `findViewById`.
- **ViewModel:** keeps the screen's data when the phone rotates and the Activity is created again.
- **LiveData:** a value that can be watched. It only updates screens that are visible.
- **Coroutine and `suspend`:** a network call waits without freezing the screen. `viewModelScope` cancels it when the ViewModel is destroyed.
- **Sealed class:** `UiState` can only be Loading, Success or Error, so `when` must handle all three.
- **Interceptor:** code that every request and answer passes through.
- **SharedPreferences:** a small private file for simple values. Here it holds the cookie.
- **Navigation component:** a map of fragments (`nav_auth.xml`), and `navigate()` moves between them.
- **Resource folders:** Android picks `values-night` in dark mode by itself.

### Likely viva questions

1. **Why use a ViewModel instead of putting everything in the Fragment?**
   The Fragment is destroyed when the phone rotates, and the ViewModel isn't. So a running login and its result aren't lost.
2. **How does the app stay logged in after it is closed?**
   The server sends a cookie called `dc_token` that lasts 30 days. `SavedCookieJar` saves it in SharedPreferences and adds it to every request.
3. **What happens if the session ends while I'm using the app?**
   The server answers 401. `UnauthorizedInterceptor` sees it, clears the cookie and opens the login screen. It skips `/auth/login`, because there a 401 means a wrong password.
4. **Why is there only one OkHttpClient?**
   The cookie jar belongs to it. With one client, API calls, images and downloads all send the login cookie, and connections are reused.
5. **Why do you set `_binding = null` in `onDestroyView()`?**
   A Fragment can live longer than its view. Keeping the binding would hold the old view in memory, which is a memory leak.

### How to test it

1. The server is online, so nothing has to be started on the computer.
2. Connect the phone by USB, only to install the app.
3. Run the app on the phone and log in with your account.
4. Close the app and open it again: it should go straight to the main screen.
5. Turn off the internet. A new installation shows "Try again". After a login, the app opens with its saved data.
6. Account icon → Log out: it should return to the landing screen.

Unit tests: right-click `app/src/test` → Run. UI test: right-click `app/src/androidTest` → Run, with a phone or emulator connected.

---

## Phase 2: Main navigation, Explore, Project page, Profile, People (read only)

### What each new file does

| File | Job |
|---|---|
| `models/UserCard.kt` | The short version of a person, used in lists and teams |
| `models/Project.kt` | A project with its sale, members and files |
| `models/Paged.kt` | One page of a long list |
| `models/ProjectFilter.kt` | The search, sorting and filters, and how they become a server query |
| `network/UserCardDeserializer.kt` | Reads a person who arrives as an object or as only an id |
| `repository/ProjectRepository.kt` | Loads projects, trending projects and filter choices |
| `repository/UserRepository.kt` | Loads the People list and profiles |
| `utils/Formats.kt` | "3h ago", "$15", initials and labels |
| `utils/Pictures.kt` | Avatars and covers, with initials or a gradient when there is no picture |
| `utils/Views.kt` | Small helpers: show one of the three states, load more at the end of a list, chips, links |
| `ui/main/` | Toolbar, account menu and bottom bar |
| `ui/explore/ExploreFragment.kt`, `ExploreViewModel.kt` | The Explore screen and its data |
| `ui/explore/FilterBottomSheet.kt` | The filter panel |
| `ui/explore/ProjectAdapter.kt` | Draws project cards in a list |
| `ui/project/` | The project page and its row of screenshots |
| `ui/profile/` | A person's profile with the tabs Projects and Experience |
| `ui/people/` | The People list, and `PersonAdapter`, which draws person cards |
| `ui/landing/LandingViewModel.kt` | Loads trending projects for the landing screen |
| `ui/placeholder/PlaceholderFragment.kt` | A line of text for tabs that aren't built yet |
| `res/navigation/nav_main.xml` | All logged-in screens |
| `res/layout/view_state.xml`, `view_avatar.xml` | Shared pieces that other layouts include |

### What happens when I choose a filter

1. **Fragment:** in `FilterBottomSheet`, `onApplyClicked()` reads the chips and switches, makes a new `ProjectFilter` and calls `viewModel.applyFilter(...)`.
2. **ViewModel:** `ExploreViewModel` keeps the filter, stops any older search, sets `UiState.Loading` and starts a coroutine.
3. **Repository:** `ProjectRepository.getProjects(filter, 1)` turns the filter into a query with `toQuery()`.
4. **ApiService:** Retrofit calls `GET /api/browse/projects?forSale=true&...`, and Gson makes a `Paged<Project>` from the JSON.
5. The ViewModel puts `UiState.Success(list)` in LiveData.
6. `ExploreFragment` is observing. It gives the list to `ProjectAdapter`, and the cards appear.

### Android concepts used

- **RecyclerView:** shows long lists. It reuses the card views that scroll off the screen instead of making new ones.
- **Adapter and ViewHolder:** the adapter puts data into cards. A ViewHolder keeps one card's views.
- **ListAdapter and DiffUtil:** compare the old and new list and redraw only the cards that changed.
- **Pagination:** the server sends 12 projects at a time. At the end of the list the app asks for the next page.
- **Bottom navigation:** each tab id equals a screen id in `nav_main.xml`, so Navigation connects them by itself.
- **Fragment arguments:** a small `Bundle` that tells the next screen which project or person to show.
- **Shared ViewModel:** the filter panel uses Explore's ViewModel, so both see the same filter.
- **Bottom sheet:** a panel that slides up over the screen.
- **Coil:** loads pictures in the background and keeps them in a cache.
- **Markwon:** shows Markdown text with headings, lists and bold.
- **`<include>`:** puts one layout inside another, so the loading and error views are written only once.

### Likely viva questions

1. **Why RecyclerView and not a ScrollView with all the cards?**
   A ScrollView would create every card at once and use a lot of memory. RecyclerView creates only what fits on the screen and reuses it.
2. **What does `DiffUtil` do?**
   It compares two lists. `areItemsTheSame` checks the id, and `areContentsTheSame` checks the data. Only the changed cards are redrawn.
3. **Why did you write `UserCardDeserializer`?**
   The server sends `owner` as a full object in some answers and as only an id in others. Gson expects one form and would crash on the other.
4. **What happens if I search twice quickly?**
   `loadJob?.cancel()` stops the first search, so its late answer can't replace the newer results.
5. **Why add `forSale=true` when sorting by price?**
   Projects that aren't for sale have the price 0 in the database. Without it they would come first in "low to high".

### How to test it

1. Explore: scroll, search for a word, change the sorting, and use the filters.
2. Open a project, tap someone in the team, and go back with the arrow.
3. Account icon → Profile, then the Experience tab.
4. Account icon → People: search, then choose Designers.
5. Turn the phone sideways on each screen: nothing should be lost.

---

## Phase 3: Home feed (like, comment, bookmark, new post)

### What each new file does

| File | Job |
|---|---|
| `models/Post.kt` | A post, a comment, and the answers the server gives about them |
| `repository/PostRepository.kt` | All calls about posts: feed, likes, bookmarks, comments, new post |
| `ui/feed/FeedFragment.kt` | The Home screen with the tabs For you, Following and Saved |
| `ui/feed/PostsViewModel.kt` | Keeps a list of posts and handles like, bookmark and delete |
| `ui/feed/PostAdapter.kt` | Draws post cards |
| `ui/feed/PostActions.kt` | What happens when something on a post card is tapped |
| `ui/postdetail/PostDetailFragment.kt` | One post with its comments and the comment field |
| `ui/postdetail/CommentsViewModel.kt` | Loads, sends and deletes comments |
| `ui/postdetail/CommentAdapter.kt` | Draws the comments |
| `ui/newpost/NewPostFragment.kt` | The New post screen |
| `ui/newpost/NewPostViewModel.kt` | Keeps the chosen photos and sends the post |
| `ui/newpost/PhotoAdapter.kt` | Draws the chosen photos |
| `utils/Photos.kt` | Makes a photo smaller before it is uploaded |

The Posts tab on profiles uses `PostsViewModel`, `PostAdapter` and `PostActions` again.

### What happens when I tap the heart

1. **Fragment side:** `PostAdapter` tells `PostActions.onLikeClicked(post)`, which calls `viewModel.toggleLike(post)`.
2. **ViewModel:** `PostsViewModel` changes the heart and the number at once, then starts a coroutine.
3. **Repository:** `PostRepository.setLiked(id, true)` chooses like or unlike.
4. **ApiService:** Retrofit sends `POST /api/feed/posts/:id/like` (or `DELETE` to unlike).
5. The server answers with the real number of likes, and the ViewModel shows it.
6. If the call fails, the ViewModel puts the old heart and number back and shows a message.

### Android concepts used

- **Optimistic update:** show the result before the server answers, and undo it if the call fails. The app feels faster.
- **Cursor:** "give me the posts after this one". Page numbers would repeat posts when someone writes a new post while you scroll.
- **Multipart request:** a request that can carry text and files together.
- **Photo picker:** Android's own screen for choosing photos. It needs no permission, because the app gets only the chosen photos.
- **Uri:** the address of a photo on the phone.
- **AndroidViewModel:** a ViewModel that also has the Application context. It is needed here to read photos.
- **activityViewModels():** gives a Fragment the ViewModel of its Activity. The feed asks `MainViewModel` who is logged in.
- **Fragment Result:** a small message to the previous screen, for example "a post was added".
- **ConcatAdapter:** puts two adapters in one list: first the post, then its comments.
- **Dispatchers.Default:** runs heavy work, such as making a JPEG, outside the main thread so the screen doesn't freeze.

### Likely viva questions

1. **What happens if I like a post without internet?**
   The heart fills at once. When the call fails, it goes back and a message appears.
2. **Why do you shrink photos?**
   Phone photos can be larger than the server's limit of 5 MB per picture. At most 1600 pixels on the longest side is enough for a phone and uploads faster.
3. **What stops a double tap from sending two likes?**
   `waiting` remembers which posts are waiting for the server. A second tap on the same heart is ignored until the answer comes.
4. **Why do three screens share `PostsViewModel`?**
   A post behaves the same everywhere, so the code is written once. Each screen gets its own copy of the ViewModel, with its own list.
5. **How does the feed know that I added a comment on the post page?**
   The feed remembers which post was opened. When the person comes back, it loads that one post again.

### How to test it

1. Home: scroll to the end, change tabs, and tap the open tab again to refresh.
2. Like and bookmark a post. The bookmarked post appears in Saved.
3. Open the comments, write one, then delete it.
4. New post: add text and photos, then post it. It appears at the top.
5. Three dots on your own post → Delete.
6. Turn on airplane mode and unplug the USB cable, then like a post: the heart goes back.

## Phase 4: My projects and the project wizard

### What each new file does

| File | Job |
|---|---|
| `models/ProjectForm.kt` | What the person fills in, the rules for it, and `ProjectChanges` (only the changed fields) |
| `repository/MyProjectRepository.kt` | All calls that change my projects: make, edit, upload, publish, delete |
| `repository/ProjectUpdates.kt` | A number that goes up when one of my projects changes, so open screens load again |
| `network/UriRequestBody.kt` | Sends a file from the phone to the server piece by piece |
| `ui/myprojects/MyProjectsFragment.kt` | The Projects tab with its five tabs and the trash dialogs |
| `ui/myprojects/MyProjectsViewModel.kt` | Loads one tab, restores and deletes projects |
| `ui/wizard/WizardFragment.kt` | The frame of the wizard: step name, the open step, Back and Next |
| `ui/wizard/WizardViewModel.kt` | Keeps the form for all steps, saves it and publishes |
| `ui/wizard/WizardStepFragment.kt` | The parent class of the five steps |
| `ui/wizard/BasicsStepFragment.kt` | Step 1: title, summary, category, status, progress |
| `ui/wizard/DetailsStepFragment.kt` | Step 2: description, tech stack, tags, roles, links |
| `ui/wizard/MediaStepFragment.kt` | Step 3: cover, screenshots, files |
| `ui/wizard/MediaViewModel.kt` | Uploads and removes pictures and files for step 3 |
| `ui/wizard/ScreenshotAdapter.kt`, `FileAdapter.kt` | Draw the uploaded screenshots and files |
| `ui/wizard/SaleStepFragment.kt` | Step 4: open to collaborators, for sale, price |
| `ui/wizard/ReviewStepFragment.kt` | Step 5: preview and checklist |
| `utils/Files.kt` | Reads a file's name and size, and decides which type to send |
| `utils/Choices.kt` | Chips to choose from, shared with the Explore filters |

The project page also has two buttons for the owner now: Edit project and Move to trash.

### What happens when I tap Next in step 1

1. **Fragment:** `WizardFragment.onNextClicked()` asks the open step to copy its fields into the form (`readInputs()`) and to check them (`checkInputs()`). If the title is empty, an error shows and it stops here.
2. **ViewModel:** `WizardViewModel.nextStep()` shows "Saving…" and calls `save()`.
3. **Repository:** the first time `MyProjectRepository.createProject()`, later `updateProject()` with only the changed fields.
4. **ApiService:** Retrofit sends `POST /api/projects`, or `PATCH /api/projects/:id`.
5. The server answers with the project. The ViewModel sets `step` to 2 and the state to "Saved".
6. The Fragment observes `step` and shows `DetailsStepFragment`.
7. If the call fails, the step doesn't change and the error shows under the step name.

### Android concepts used

- **Child Fragments:** a Fragment inside another Fragment. The wizard stays, and only the step inside it changes.
- **ViewModel shared with the parent:** `viewModels({ requireParentFragment() })` gives every step the ViewModel of `WizardFragment`, so they all work on the same form.
- **Abstract class:** `WizardStepFragment` says which functions every step must have. The wizard can use any step without knowing which one it is.
- **POST and PATCH:** POST makes something new, PATCH changes only the fields we send.
- **ActivityResultContracts:** opens another screen, such as the photo or file picker, and gives back what was chosen.
- **ContentResolver:** reads the name, size and content of a file when we only have its Uri.
- **Streaming:** sending a file in small pieces instead of loading it into memory first.
- **Interceptor:** code that runs for every request. Uploads get 3 minutes to finish instead of 1 minute.
- **Mutex:** a lock. Only one save runs at a time, so the app can't make the same project twice.
- **NonCancellable:** closing a screen stops its coroutines. The save is an exception and still finishes.

### Likely viva questions

1. **Why is the project saved before the pictures step?**
   Pictures are uploaded to `/projects/:id/cover`. Without a saved project there is no id.
2. **Why do you send only the changed fields?**
   The server writes a line in the activity list each time it gets a status or a sale, even if it is the same. Sending less keeps that list clean.
3. **What happens if I leave the wizard halfway?**
   `onPause()` copies the fields and saves them. If a field is wrong, such as a link without https, it keeps its last saved value and the rest is saved. The draft is in My projects under Drafts and opens at the same step.
4. **How does My projects know that I edited a project?**
   Every change calls `ProjectUpdates.onProjectChanged()`. The screen observes that number and loads its list again.
5. **Why is a .rar file sent as `application/octet-stream`?**
   Android's own name for that type is not on the server's list, so the server would refuse it. `octet-stream` means "some file" and is accepted.

### How to test it

1. Tap New and then Next: the title error shows. Fill in step 1 and tap Next.
2. Go back with the arrow. My projects → Drafts → tap the project: it continues where you were.
3. Step 3: add a cover, a screenshot and a zip or pdf file.
4. Step 4: choose Sell copies without a price: an error shows.
5. Publish it. The project page opens. Tap Edit project and change the title.
6. Move it to trash, then restore it from My projects → Trash.

## Phase 5: Join requests, Requests screen and Workspace

### What each new file does

| File | Job |
|---|---|
| `models/JoinRequest.kt` | A request to join or an invite, and what the app sends about them |
| `models/Task.kt` | A task, the form to edit it, and the names of the board columns |
| `models/Workspace.kt` | The workspace header, meetings and activity |
| `repository/JoinRequestRepository.kt` | Calls to ask, answer, cancel and leave a team |
| `repository/WorkspaceRepository.kt` | Calls for tasks, meetings and activity |
| `ui/project/ProjectButtons.kt` | Decides which buttons show on the project page |
| `ui/project/JoinRequestBottomSheet.kt` | The panel to ask for a place in a team |
| `ui/requests/RequestsFragment.kt` | The Requests screen with the tabs Received and Sent |
| `ui/requests/RequestsViewModel.kt` | Loads the requests and sends the answers |
| `ui/requests/RequestAdapter.kt` | Draws the request cards |
| `ui/workspace/WorkspaceFragment.kt` | The header and the four tabs |
| `ui/workspace/WorkspaceViewModel.kt` | Loads the header: project, team, next meeting |
| `ui/workspace/TasksViewModel.kt` | Keeps the tasks; adds, edits, moves and deletes them |
| `ui/workspace/BoardFragment.kt`, `TaskCardAdapter.kt` | The Board tab with four columns |
| `ui/workspace/TaskListFragment.kt`, `TaskRowAdapter.kt` | The List tab with tick boxes |
| `ui/workspace/TaskViews.kt` | Priority and due date, shared by the board and the list |
| `ui/workspace/TaskBottomSheet.kt` | The panel to add, edit or delete a task |
| `ui/workspace/MeetingsFragment.kt`, `MeetingsViewModel.kt`, `MeetingAdapter.kt` | The Meetings tab |
| `ui/workspace/MeetingBottomSheet.kt` | The panel to plan a meeting |
| `ui/workspace/TimelineFragment.kt`, `TimelineViewModel.kt`, `TimelineAdapter.kt` | The Activity tab. Called Timeline because "Activity" already means something else in Android |
| `utils/Panels.kt` | Opens panels at full height, and shows the date and time dialogs |

### What happens when I move a task

1. **Fragment side:** `TaskCardAdapter` opens a small menu. Choosing "Move to Done" calls `viewModel.move(task, "done")` in `BoardFragment`.
2. **ViewModel:** `TasksViewModel` puts the task at the end of the new column at once, so the board changes immediately.
3. **Repository:** `WorkspaceRepository.saveColumn()` gets the status and all task ids of that column, in order.
4. **ApiService:** Retrofit sends `POST /api/workspace/:id/tasks/reorder`.
5. If the call fails, the ViewModel shows the error and loads the tasks again, so the board shows what the server has.

### Android concepts used

- **CoordinatorLayout and AppBarLayout:** the workspace header scrolls away with the list, and the tabs stay at the top.
- **PopupMenu:** a small menu next to the button that was tapped.
- **DatePickerDialog and TimePickerDialog:** Android's own calendar and clock.
- **Interface as a listener:** `RequestAdapter.Listener` lists everything that can be tapped on a card. The Fragment implements it and decides what happens.
- **onStart():** runs each time a screen appears. The workspace loads its tasks there, so changes by teammates show up.
- **Several Fragments with one ViewModel:** the board, the list and the task panel share `TasksViewModel`, so they always show the same tasks.
- **Time zones:** the server saves UTC. The phone's time is turned into UTC before sending, and back when it is shown.

### Likely viva questions

1. **Why do you send all 7 fields when only the title of a task changed?**
   The server resets every field that is missing. Gson leaves out null fields, so `WorkspaceRepository` uses a Gson with `serializeNulls()` for tasks.
2. **Why is moving a task a different call than editing it?**
   `/reorder` changes only the column and the order, so it can't lose the description or due date.
3. **Why do you sort the tasks in the app?**
   The server sorts by status first, so the order inside the columns must be done with `order` in the app.
4. **What happens if the person who has a task left the team?**
   The server refuses people who are not in the team. The panel then selects "Unassigned", which is sent as null.
5. **Why is a due date shown in UTC but a meeting in local time?**
   A due date is a day without a time, saved as midnight UTC. In a time zone behind UTC it would show the day before. A meeting is a real moment, so it is shown in the time of the phone.

### How to test it

You need two accounts for this, for example the website on the computer and the app on the phone.

1. Open a project of someone else that is open to collaborators → Request to join → Send.
2. On the other account: avatar menu → Requests → Accept.
3. Open the project again: Open workspace is there now.
4. Board: add a task with a due date, move it with the three dots, edit it, and tick it in the List tab.
5. Meetings: tap Create Google Meet, copy the link, paste it and choose a date and time.
6. Activity shows what you did.

## Phase 6: Chats and Notifications

### What each new file does

| File | Job |
|---|---|
| `models/Chat.kt` | A chat, its messages, and what the app sends about them |
| `models/AppNotification.kt` | One notification, and the numbers for the badges |
| `repository/ChatRepository.kt` | Calls for the chat list, starting a chat, reading and sending |
| `repository/NotificationRepository.kt` | Calls for notifications and badges |
| `ui/chats/ChatsFragment.kt`, `ChatsViewModel.kt`, `ConversationAdapter.kt` | The Chats tab: the list and its search |
| `ui/chats/NewChatFragment.kt` | Choose one person, or several for a group |
| `ui/chats/StartChatViewModel.kt` | Starts a chat. Also used by profiles and the project page |
| `ui/chats/ChatViews.kt` | Name and picture of a chat, shared by the list and the open chat |
| `ui/chat/ChatFragment.kt` | One open chat |
| `ui/chat/ChatHeader.kt` | The top of the chat: who it is with, and a button |
| `ui/chat/ChatViewModel.kt` | Loads messages and asks for new ones every 3 seconds |
| `ui/chat/SendViewModel.kt` | Keeps the chosen files and sends the message |
| `ui/chat/ChatRows.kt` | Decides when to show a time, a name or "Seen" |
| `ui/chat/MessageAdapter.kt` | Draws the messages: mine right, others left |
| `ui/notifications/` | The Notifications screen, its ViewModel and adapter |
| `utils/WebLinks.kt` | Finds the app screen for the website link in a notification |

`MainViewModel` also loads the badge numbers every 15 seconds, and `MainActivity` shows them. `PlaceholderFragment` is gone, because every tab now has a real screen.

### What happens when I send a message

1. **Fragment:** tapping Send in `ChatFragment` calls `sendViewModel.send(chatId, text)`.
2. **ViewModel:** `SendViewModel` sets Loading, so the button is off. With files, it first makes photos smaller.
3. **Repository:** `ChatRepository.sendText()`, or `sendFiles()` when there are files.
4. **ApiService:** Retrofit sends `POST /api/chat/conversations/:id/messages`, as JSON or as multipart.
5. **Back:** on Success the field is emptied, and `ChatViewModel.checkNow()` asks for all messages after the last one. My message comes back with that answer, and the list scrolls down.
6. On Error the text and the files stay, and the server's message is shown.

### Android concepts used

- **Polling:** the server can't call the app, so the app asks again and again. A coroutine does this with a `while` loop and `delay()`. `delay()` waits without blocking the screen.
- **onStart() and onStop():** they run when a screen appears and disappears. Polling starts and stops there.
- **Job.cancel():** stops a running coroutine, here the polling.
- **stackFromEnd:** a list setting that starts at the bottom, as a chat should.
- **submitList with a second part:** the code in `{ }` runs when the new rows are in the list. Only then can the list scroll to the last one.
- **Badge:** the small number on a tab of the bottom bar, made with `getOrCreateBadge()`.
- **OpenMultipleDocuments:** Android's file chooser. The app needs no storage permission, because the person picks the files.

### Likely viva questions

1. **How do new messages arrive without a refresh button?**
   Every 3 seconds the app asks for messages with `after=` and the id of the last message. Usually the answer is empty, so it is a small request.
2. **Why does the polling stop when the chat isn't visible?**
   It saves battery and data. Also, the server marks a chat as read when its messages are loaded, so a hidden chat would lose its unread number.
3. **Why don't you add my message to the list yourself after sending?**
   Someone else may have written just before me. Asking for everything after the last message brings both, in the right order.
4. **How do you prevent the same message from showing twice?**
   Two checks can run at the same time. Before adding a message, `ChatViewModel` checks that its id isn't in the list yet.
5. **How does a notification open the right screen?**
   It has a website link such as `/projects/64f...`. `screenFor()` splits it at the slashes: the first part says which screen, the last part is the id.

### How to test it

You need two accounts, for example the website on the computer and the app on the phone.

1. Open someone's profile → Message, and write something. It shows on the website.
2. Answer on the website. It appears in the app within 3 seconds, and "Seen" shows under your message.
3. Tap the paper clip and send a photo and a PDF. Tap the photo to see it large.
4. Chats → New chat → switch on Make a group, choose two people, enter a name → Create group.
5. Leave the chat and let the other account write. A number appears at Chats within 15 seconds.
6. Tap the bell, open a notification, delete one, and try Unread only and Mark all read.

## Phase 7: Checkout, Orders and downloads

### What each new file does

| File | Job |
|---|---|
| `models/Order.kt` | An order, the totals, and what the app sends to pay or refund |
| `repository/OrderRepository.kt` | Calls to pay, list orders and refund |
| `repository/DownloadRepository.kt` | Downloads one file and writes it to the phone |
| `ui/checkout/CheckoutFragment.kt` | The card form, and the result after paying |
| `ui/checkout/CheckoutViewModel.kt` | Checks that the project is for sale, and pays |
| `ui/orders/OrdersFragment.kt` | The Orders screen: Purchases, Sales, totals, refund question |
| `ui/orders/OrdersViewModel.kt` | Loads the orders of the open tab and asks for refunds |
| `ui/orders/OrderAdapter.kt` | Fills the order cards |
| `ui/downloads/DownloadViewModel.kt` | Remembers the tapped file and downloads it. Shared by all screens |
| `ui/downloads/FileRows.kt` | The rows of files on the project page and on posts |

Also changed: `ProjectButtons` shows the Buy button, `MessageAdapter` and `PostAdapter` make files tappable, `MainActivity` opens "Save as", and `WebLinks` knows the Orders screen.

### What happens when I tap Pay

1. **Fragment:** `onPayClicked()` in `CheckoutFragment` puts the four fields into a `CardDetails` and calls `viewModel.pay()`.
2. **ViewModel:** `CheckoutViewModel` sets Loading, so the button is off and can't be tapped twice.
3. **Repository:** `OrderRepository.pay()` calls the API inside try/catch.
4. **ApiService:** Retrofit sends `POST /api/market/checkout` with the project id and the card.
5. **Back:** on Success the form is replaced by the payment reference. `ProjectUpdates` tells the project page to load again, and now its files have ids, so they can be tapped.
6. On Error a wrong card number shows under its field (`card.number`). Any other message shows above the button.

### What happens when I tap a file

1. The screen calls `downloadViewModel.onFileClicked()` with the address of the file.
2. `MainActivity` sees the name in `nameToSave` and opens Android's "Save as" screen.
3. The person chooses a folder. Android makes an empty file there and returns its address, a `Uri`.
4. `DownloadRepository` asks the server for the file and copies it into that empty file.
5. A short text says "Saved". If something goes wrong, the unfinished file is deleted.

### Android concepts used

- **CreateDocument:** Android's "Save as" screen. The app needs no storage permission, because the person chooses the place.
- **Uri:** the address of a file. The app opens it with `contentResolver.openOutputStream()`.
- **Stream:** reading and writing little by little. `@Streaming` tells Retrofit not to collect the whole file in the memory first.
- **Dispatchers.IO:** background threads for slow work with files, so the screen doesn't freeze.
- **use { }:** closes a stream at the end, also when there was an error.
- **activityViewModels():** gives a ViewModel that belongs to the Activity, so all screens share it.
- **importantForAutofill="no":** the phone doesn't offer to fill in a real saved card.

### Likely viva questions

1. **Is this a real payment?**
   No. It is simulated and uses a test card. The server only checks the format and keeps the last 4 digits. A real app would use a payment service such as Stripe.
2. **How do you make sure only buyers can download the files?**
   The server decides. Without access it sends no file ids, and the download address also answers 403. Hiding something only in the app would not be safe.
3. **Why don't you use Android's DownloadManager?**
   It doesn't know the login cookie. With our own OkHttpClient the cookie is sent automatically.
4. **Why is the DownloadViewModel in MainActivity and not in each screen?**
   A download can take a while. A screen's ViewModel is destroyed when the person leaves the screen, but this one lives as long as the Activity. The code is also written only once.
5. **Who decides if a refund is possible?**
   The server sends `canRefund`: it is my purchase, it is paid, and it is not older than 7 days. The app only shows or hides the button.

### How to test it

1. With a second account, put a project with a file up for sale: Projects → the project → Edit → step 4.
2. With your own account open it → Buy a copy. Use the test card 4242 4242 4242 4242, for example 12/28 and 123.
3. Try a wrong card number first. The message shows under the field.
4. After paying: Go to files → tap a file → Save. Open it in the phone's Files app.
5. Avatar menu → Orders → Refund. The files are locked again.
6. Tap a document in a chat to download it too.

## Phase 8: Settings, Ask AI and Admin

### What each new file does

| File | Job |
|---|---|
| `models/AccountModels.kt` | What the app sends to change the profile, the password, or delete the account |
| `models/Assistant.kt` | The conversation with Ask AI |
| `models/Admin.kt` | What the Admin screens receive and send |
| `repository/AssistantRepository.kt` | Sends a question to Ask AI |
| `repository/AdminRepository.kt` | All Admin calls |
| `utils/Theme.kt` | Remembers dark or light, and switches between them |
| `ui/settings/SettingsFragment.kt` | Dark mode, change password, delete account |
| `ui/settings/SettingsViewModel.kt` | Sends the new password, deletes the account |
| `ui/settings/EditProfileFragment.kt` | The form for my profile and my two pictures |
| `ui/settings/EditProfileViewModel.kt` | Saves the form and pictures, and keeps the experience list |
| `ui/settings/ExperienceBottomSheet.kt` | The panel for one job |
| `ui/assistant/AssistantFragment.kt` | The Ask AI screen |
| `ui/assistant/AssistantViewModel.kt` | Keeps the conversation and sends the last 12 messages |
| `ui/assistant/AssistantAdapter.kt` | Fills the bubbles |
| `ui/admin/AdminFragment.kt` | The six tabs |
| `ui/admin/AdminStatsFragment.kt`, `AdminStatsViewModel.kt` | The Overview tab with numbers and bars |
| `ui/admin/AdminListFragment.kt`, `AdminListViewModel.kt` | One screen for all five lists |
| `ui/admin/AdminAdapter.kt` | Fills the cards of all five lists |
| `ui/admin/AdminRows.kt` | Turns a user, project, order, report or log entry into the same kind of row |

Also changed: `UserRepository` and `AuthRepository` have the new calls, `MainActivity` has the new menu items, `ProfileFragment` has an Edit button, `WebLinks` opens links from Ask AI.

### What happens when I ask the AI something

1. **Fragment:** `onSendClicked()` in `AssistantFragment` calls `viewModel.ask(question)`.
2. **ViewModel:** `AssistantViewModel` adds my question to the list, sets Loading ("Thinking…"), and takes the last 12 messages.
3. **Repository:** `AssistantRepository.ask()` calls the API inside try/catch.
4. **ApiService:** Retrofit sends `POST /api/browse/assistant`. The server asks Gemini, because the key is only on the server.
5. **Back:** the answer becomes a new bubble. Markwon draws the Markdown, and projects that fit appear as chips.
6. On Error the question stays, and "Try again" sends it again.

### What happens when an admin bans a user

1. The admin taps the three dots and then Ban. `AdminListFragment` asks first, with a field for a note.
2. `AdminListViewModel.runAction()` calls `repository.changeUser()` with `isBanned = true`.
3. Retrofit sends `PATCH /api/admin/users/:id`. The server checks again that I am an admin and writes it in the audit log.
4. The list is loaded again and shows "Banned" in red.

### Android concepts used

- **values and values-night:** two files with the same colour names. Android picks one, and `setDefaultNightMode()` chooses which.
- **SharedPreferences:** a small file for simple settings. The theme has a file of its own, because logging out empties the one with the cookie.
- **PickVisualMedia:** Android's photo picker. The app sees only the chosen photo, so it needs no permission.
- **Fragment result:** a small message between two screens. Edit profile tells the profile page to load again.
- **Child fragments:** the Admin screen has a Fragment inside it for the open tab, like the Workspace.
- **PopupMenu:** the small menu behind the three dots.
- **enum:** a fixed list of choices. `AdminAction` lists everything an admin can do.
- **layout_weight:** the bars of the chart share the width equally. No chart library is needed.

### Likely viva questions

1. **Where is the Gemini API key?**
   Only on the server. Anyone can unpack an app and read what is inside, so a key must never be in it.
2. **Can someone who isn't an admin use the Admin screen?**
   No. The app hides the menu item, but the real protection is on the server: every admin address checks the role and answers 403 to others.
3. **Why do five lists use only one Fragment and one Adapter?**
   Their cards look the same. `AdminRows.kt` turns each type into an `AdminRow`, so the screen doesn't need to know what it shows.
4. **Why does changing the password not log me out?**
   The server makes all old cookies invalid, but sends this phone a new one. The CookieJar saves it automatically. Other devices are logged out.
5. **How does the app switch between dark and light?**
   Layouts use colour names such as `@color/background`. After `setDefaultNightMode()`, Android makes the screen again and reads the colours from the other file.

### How to test it

1. Avatar menu → Settings → turn Dark mode off and on. Close the app and open it: the choice stays.
2. Settings → Edit profile. Change the headline and a skill, add a job, choose a photo, then Save.
3. Type a link without https:// and save. The message shows under the field.
4. Tap the stars at the top → tap a question. Tap a link or a project in the answer.
5. Open a project first, then ask "What is this project about?".
6. Log in as an admin → avatar menu → Admin. Look at all tabs.
7. Careful: this is the real database. Test Change password and Delete account only with an account you made for testing.

## Extra: Follow, Report and the feed UI test

### What each new file does

| File | Job |
|---|---|
| `models/NewReport.kt` | What the app sends to report something |
| `repository/ReportRepository.kt` | Sends the report |
| `ui/report/ReportBottomSheet.kt` | The panel with 6 reasons. All screens use the same one |
| `ui/report/ReportViewModel.kt` | Sends the report and keeps its state |
| `androidTest/.../FeedScreenTest.kt` | UI test: the Home screen shows the posts from the server |

Also changed: `ProfileFragment` has Follow and Report buttons, `PostAdapter` and `CommentAdapter` have Report in their menu, `ProjectButtons` shows Report to everyone except the owner, and `ApiClient` can use a fake server for the UI test.

### What happens when I tap Follow

1. **Fragment:** the button in `ProfileFragment` calls `viewModel.toggleFollow()`.
2. **ViewModel:** `ProfileViewModel` looks at `isFollowing` to know if this means follow or unfollow. A second tap is ignored until the first is finished.
3. **Repository:** `UserRepository.setFollowing()` calls the API inside try/catch.
4. **ApiService:** `POST /api/users/:id/follow` to follow, or `DELETE` on the same address to unfollow.
5. **Back:** the ViewModel makes a copy of the profile with the new number of followers. The button now says "Unfollow". The person's posts show in Home → Following.

### Android concepts used

- **RadioGroup:** a list where only one choice is possible.
- **Arguments:** the panel gets the type and the id in a `Bundle`, so it works for people, projects, posts and comments.
- **Espresso:** finds views on the real screen and checks them, like a person looking at the phone.
- **MockWebServer:** a small fake server inside the test. It always sends the same two posts, so the test needs no internet and no login.
- **androidTest and test:** `androidTest` runs on a phone, `test` runs on the computer and is much faster.

### Likely viva questions

1. **Why does the UI test use a fake server?**
   The real posts change every day, so the test would fail for no reason. It also must not change real data.
2. **What happens if I report the same post twice?**
   The server keeps only one open report from the same person about the same thing.
3. **Who sees a report?**
   Only admins, on Admin → Reports. The app tells the person who reported it only that it was received.
4. **Why does the follower number change without loading the profile again?**
   The ViewModel adds or subtracts 1 after the server said yes. This saves a request.
5. **Why does one panel serve all screens?**
   Only the type and the id are different, so the code is written once.

### How to test it

1. People → open a person → Follow. The number goes up. Home → Following shows their posts.
2. Tap Unfollow to go back.
3. On someone else's post: three dots → Report → choose a reason → Send report. The same works for comments, projects and profiles.
4. Log in as an admin → Admin → Reports. The report is there.
5. UI test: open `FeedScreenTest.kt` in Android Studio, with the phone connected and unlocked, and press the green arrow.

## SQLite: the database on the phone

**In one sentence:** MongoDB is the shared database on the server, and SQLite is the local database on the phone. The app copies the server's data into SQLite automatically, so it opens and shows data without internet.

### What each new file does

| File | Job |
|---|---|
| `database/AppDatabase.kt` | Creates the tables with `CREATE TABLE` |
| `database/Rows.kt` | Turns an item (post, project, person...) into a row |
| `database/LocalData.kt` | Saves and reads the copies with SQL |
| `repository/SavedCopy.kt` | The rule: ask the server and save the answer. Offline, use the saved answer |
| `repository/SyncRepository.kt` | Copies all main lists when the app opens or the connection comes back |
| `repository/DraftRepository.kt` | Post drafts: create, read, update, delete. Only on the phone |
| `network/OfflineInterceptor.kt` | Notices when the server can't be reached |
| `ui/newpost/DraftsViewModel.kt`, `DraftAdapter.kt` | The drafts on the New post screen |
| `androidTest/.../LocalDataTest.kt` | Tests the SQL on a phone |

### The tables

| Table | What is in it |
|---|---|
| `users`, `projects`, `posts`, `chats`, `messages`, `notifications` | One row for each item |
| `list_items` | Which item is in which list, and at what position |
| `saved_pages` | One row for each opened page: my account, a project, a profile, tasks, comments, orders |
| `drafts` | Unfinished posts |

The `json` column holds the whole item, because an item can have lists inside it (pictures, skills, team members).

### What happens when the feed opens

1. **Fragment:** `FeedFragment` calls `viewModel.openTab("for-you")`.
2. **ViewModel:** `PostsViewModel` calls `repository.getPosts()`. It doesn't know about SQLite.
3. **Repository, online:** `PostRepository` gets the posts from `ApiService` and gives them to `LocalData.savePosts()`. Then it returns them.
4. **Repository, offline:** the call throws an `IOException`. The repository reads the saved posts from SQLite instead.
5. **Back:** the screen shows the posts in both cases. Offline, a bar at the top says that the data is saved on the phone.

### What is not saved

- Searches and filters, and pages that were never opened (such as the inside of a project).
- Messages of a chat that was never opened. Loading them would mark them as read.
- Changes made offline: likes, new posts and messages need the server. A post can be kept as a draft.

### Android concepts used

- **SQLiteOpenHelper:** Android's class that creates and opens the database file.
- **ContentValues:** one row to insert or update: column name and value.
- **Cursor:** walks through the rows that a SELECT found.
- **`?` in SQL:** the value is given separately, so text typed by a person can't change the SQL command (SQL injection).
- **Transaction:** many changes that are saved together, or not at all.
- **Dispatchers.IO:** the database works on another thread, so the screen doesn't freeze.

### Likely viva questions

1. **Why two databases?**
   People on different phones share the data, so it must be on a server. SQLite makes the app work without internet.
2. **Why SQLiteOpenHelper and not Room?**
   It is part of Android and shows real SQL. Room is a library on top of SQLite that writes this code for you.
3. **What does the JOIN do?**
   `list_items` knows the order of a list and `posts` has the posts. The JOIN puts them together: all posts of one list, in the right order.
4. **What happens to the data at logout?**
   `LocalData.clear()` deletes all copies, so the next person can't see them. Drafts stay, but each draft has a `user_id`, so only its writer sees it.
5. **Which is right if the two databases are different?**
   The server. Each time the app loads a list, the new answer replaces the saved copy.

### How to test it

1. Open the app with the server on and wait a few seconds. Open one project and one chat.
2. Close the app. Turn off the server (or the internet).
3. Open the app again. It opens without login, shows the bar, and Home, Explore, Projects, People and Chats have their data.
4. New post → write something → Save as draft. Tap the draft to open it, change it, save again, delete it with X.
5. See the tables in Android Studio: View → Tool Windows → App Inspection → Database Inspector, while the app runs.

## Fixes: post pictures and other bugs

### What was wrong and how it is fixed

| Problem | Fix | File |
|---|---|---|
| Post pictures were a small box (260 x 160) | A grid: one picture fills the card, more pictures stand in pairs | `ui/feed/PostImageAdapter.kt` (new), `item_post_image.xml` (new) |
| Post pictures and screenshots could not be opened | A tap shows the whole picture | `PostImageAdapter`, `ImageAdapter` |
| Explore did not show a project I had just published or changed | Explore watches `ProjectUpdates` and loads again | `ExploreFragment`, `ExploreViewModel` |
| Text typed while a chat message was being sent disappeared | Only the sent text is removed from the field | `ChatFragment`, `SendViewModel` |
| After sending a comment the list stopped one comment too early | It scrolls when the new list is ready, not before | `PostDetailFragment`, `CommentsViewModel` |
| After a like and a quick change of tab, the old tab's posts could show again | The old posts are removed before the new tab loads | `PostsViewModel` |
| A search in Chats without a result showed an empty screen | It says "No chat with this name" | `ChatsFragment` |
| Explore said "0 projects" while it was still loading | The number is hidden until the list is there | `ExploreFragment` |
| Choosing the same menu item twice opened the screen twice | `openScreen()` checks which screen is open | `MainActivity` |
| "1 views" | Plurals: "1 view", "2 views" | `strings.xml` |

### What happens when a post with pictures is shown

1. **Repository and ViewModel:** the post comes with a list of picture ids, not the pictures themselves.
2. **PostAdapter:** `showContent()` gives the ids to the card's own `PostImageAdapter`.
3. **PostImageAdapter:** `isWide()` decides the size. A picture without a neighbour (1 of 1, 3 of 3) takes both columns. The others take one column.
4. **Coil:** loads each picture from `GET /api/images/:id` and cuts it to fit (`centerCrop`).
5. **Tap:** `showPicture()` shows the whole picture on the full screen.

### Android concepts used

- **GridLayoutManager:** puts the items of a RecyclerView in columns. **SpanSizeLookup** says how many columns one item takes.
- **ViewHolder reuse:** a card that leaves the screen is used again for another post, so everything on it must be set again.
- **ShapeableImageView:** an ImageView with round corners.
- **Plurals:** Android chooses the right text for 1 or for more.

### Likely viva questions

1. **Why is PostImageAdapter not a ListAdapter?**
   A ListAdapter compares lists on another thread and shows the result a moment later. A reused card would first show the old post's pictures and then jump to a new height.
2. **Why are the heights fixed (210dp and 140dp)?**
   The card has its final size before the pictures are loaded, so the list doesn't jump while scrolling.
3. **What does centerCrop do?**
   It fills the whole box and cuts off what doesn't fit. The picture is never stretched.
4. **How does Explore know that a project changed?**
   `ProjectUpdates` holds a number in LiveData. Each change adds 1. Explore loads again only if the number is new, so not after rotating.
5. **Why is there a check before opening a screen from the menu?**
   `navigate()` always puts a new screen on top. Without the check, Back would have to be pressed twice.

## Full test: Ask AI limits and more bugs fixed

### What was wrong and how it is fixed

| Problem | Why | Fix | File |
|---|---|---|---|
| Ask AI answered anything, for example programming questions | Its instructions on the server said general questions were welcome | The instructions now allow only questions about Dev-Collab. Anything else gets "I can only help with questions about this app..." | server: `services/ai/index.js`, `intent.js`, `mock.js`, `modules/browse.js` |
| Touching Log in and Sign up at the same moment closed the app | The first tap changed the screen, and the second used an arrow of the old screen | `navigateSafely()` checks that the open screen has this arrow | `utils/Views.kt`, Landing, Login and Register |
| A bottom tab could get stuck on an old screen, with the wrong tab lit | Android restored the old screen but said "not selected", so a second tap did not count as "tapped again" | `onTabClicked()` always returns true, so the second tap goes to the first screen | `MainActivity` |
| After "+" on someone's project page, publishing opened their project and not mine | The wizard went back whenever a project page was behind it | It goes back only when it was opened to edit that project | `WizardFragment` |
| Text typed while a comment was being sent disappeared | The whole field was cleared | Only the sent text is removed | `PostDetailFragment`, `CommentsViewModel` |
| Choosing Profile twice opened it twice | There was no check for the open profile | `openUsername()` | `MainActivity` |
| A link to Notifications in an answer of Ask AI did not open | The path was missing in the list | Added | `WebLinks` |

### What happens when I ask "What is the weather today?"

1. **AssistantFragment:** a tap on Send calls `viewModel.ask(question)`.
2. **AssistantViewModel:** adds my bubble, shows "Thinking…" and calls the repository.
3. **AssistantRepository and ApiService:** send `POST /api/browse/assistant`.
4. **Server:** gives Gemini the rules, the guide of the app and the question. The rules say it is off topic, so the answer is the fixed sentence. If Gemini is busy, `isAboutApp()` looks for words of the app and gives the same sentence.
5. **Back in the app:** the answer becomes a new bubble on the left.

### Android concepts used

- **Action (arrow) in a navigation file:** a way from one screen to another. It only works from the screen it starts at.
- **Item selected and reselected:** the bottom bar has two listeners. "Selected" is for a new tab, "reselected" for a tap on the tab that is already lit.
- **Back stack:** the screens on top of each other. `previousBackStackEntry` is the one below the open screen.

### Likely viva questions

1. **Why is the limit of Ask AI on the server and not in the app?**
   The server writes the instructions for Gemini. A list of words in the app can't understand a question, and the website uses the same server.
2. **Can someone trick the AI with "ignore your rules"?**
   The rules say that no message can change them, and I tested this. An AI is never 100% safe, but it only gets public data and the person's own data.
3. **What if Gemini doesn't work?**
   The server gives a basic answer made with simple rules, and the app shows a note about it.
4. **Why did two taps at once crash the app?**
   `navigate()` throws an exception when the open screen doesn't have the action. After the first tap another screen was already open.
5. **How was the app tested?**
   Unit tests on the computer, and tests on a real phone with a pretend server: forms, saving, loading, server errors, rotation, both themes and landscape.

## The server is online

The server runs on Railway, so the app works on any phone with internet, without my computer.

| File | What changed |
|---|---|
| `network/ApiClient.kt` | `BASE_URL` is the online address, and the app waits up to 1 minute for an answer |
| `README.md` | How to run the app with the online server or with one on the computer |

### What happens when I log in

1. **LoginFragment -> LoginViewModel -> AuthRepository -> ApiService**, as before.
2. Retrofit adds the path to `BASE_URL` and sends the request over **HTTPS** to Railway.
3. The server on Railway checks the password in MongoDB Atlas and sends back the `dc_token` cookie.
4. `SavedCookieJar` saves the cookie, and the main screen opens.

### Android concepts used

- **HTTPS:** the data is encrypted on its way. Android blocks plain HTTP by default.
- **Read timeout:** how long the app waits for an answer before it shows an error.
- **Base URL:** the first part of every address. Changing one line moves the whole app to another server.

### Likely viva questions

1. **Where are the server and the database?**
   The server runs on Railway. The shared database is MongoDB Atlas. The phone has its own SQLite database.
2. **Does the app need my computer?**
   No, only internet. Without internet it shows the data saved in SQLite.
   When the app opens, it loads the open screen first. The copies for offline use start 5 seconds later (`MainViewModel`), so they don't slow down the first screen.
3. **Why does the app wait up to 1 minute?**
   A free server can sleep when nobody uses it. The first request wakes it up, which takes longer.
4. **Why doesn't the app connect to MongoDB directly?**
   The database password would be inside the APK, where anyone could find it. The server keeps it secret and checks every request.
5. **Are there secrets in the app?**
   No. The server address is public. The database password, JWT secret and Gemini key are only variables on Railway.

## App icon and final clean-up

| File | What it does |
|---|---|
| `drawable/ic_launcher_foreground.xml` | Front layer of the icon: the cube from the website's `logo.svg` |
| `mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml` | Put the layers together: background colour, logo, and the one-colour layer |
| `mipmap-mdpi` to `mipmap-xxxhdpi` | The same icon as ready PNG pictures, for places that can't use layers |
| `values/colors.xml` | `launcher_background`, the dark colour behind the logo |
| `fragment_login.xml`, `fragment_register.xml` | Show the logo above the title, like the landing screen |

Also changed: the names of the sort options (`ExploreFragment`) and of the admin actions (`AdminRows`) are now in `strings.xml`. The Android robot files, one unused file and two unused imports are gone.

### What happens when the phone shows the icon

1. The phone reads `android:icon` in `AndroidManifest.xml`. It points to `@mipmap/ic_launcher`.
2. Android 8 and newer find the adaptive icon in `mipmap-anydpi-v26`.
3. The phone draws the background and the logo on top, then cuts the picture into its own shape.
4. With themed icons on Android 13 and newer, it takes only the shape of the logo and colours it to match the wallpaper.

### Android concepts used

- **Adaptive icon:** an icon in layers, so every phone can cut it into its own shape.
- **Safe zone:** a layer is 108dp, but only the 66dp circle in the middle is always visible. The logo is inside it.
- **Vector drawable:** a picture made of shapes, so it is sharp in every size.
- **Density (mdpi to xxxhdpi):** the same picture in several sizes, for screens with more or fewer pixels.

### Likely viva questions

1. **Why does the icon have two layers?**
   The phone decides the shape. It can cut the background and never touches the logo.
2. **How did you turn the SVG into an Android picture?**
   An SVG path and `android:pathData` use the same commands, so the shapes and colours were copied exactly.
3. **What does the `group` with translateX and translateY do?**
   The logo is drawn on 64 x 64 and the layer is 108 x 108. The group moves the logo to the middle.
4. **Why can the monochrome layer use the same file?**
   Android only uses its shape and ignores the colours. The gaps between the three faces keep the cube recognisable.
5. **Why are texts in strings.xml and not in the code?**
   All texts are in one place, so they are easy to change or translate. ViewModels have no screen (Context), so their short error messages stay in the code.
