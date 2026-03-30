# SitMatch

SitMatch is a mobile application that connects parents with babysitters in a simple, fast, and user-friendly way.

The app allows parents to find babysitters based on location and price, send requests, and manage them.  
Babysitters can receive job requests, approve or decline them, and manage their personal profile.

---

## Features

### Parent Features
- Register and login as a parent
- Search for babysitters by city and price
- View babysitter profiles
- Send babysitting requests
- View all sent requests and their status
- View babysitters on a map
- Edit personal parent profile (children information)

---

### Babysitter Features
- Register and login as a babysitter
- View incoming job requests
- Approve or decline requests
- View request details (date, hours, children, etc.)
- Edit personal profile (city, price, bio)

---

## Screens

---

### Role Selection Screen
<img src="screenshots/role_selection.png" width="250"/>  
This is the entry screen where users choose whether to continue as a parent or a babysitter.

---

### Parent Screens

#### Login
<img src="screenshots/login_parent.png" width="250"/>  
Allows parents to log into their account using email and password.

#### Register
<img src="screenshots/register_parent.png" width="250"/>  
Allows new parents to create an account by entering their personal details.

#### Home / Options
<img src="screenshots/parent_options.png" width="250"/>  
Main menu where parents can navigate to search babysitters, view the map, check requests, or edit their profile.

#### Find a Babysitter
<img src="screenshots/find_babysitter.png" width="250"/>  
Displays a list of available babysitters with filtering options by city and price.

#### Babysitter Profile
<img src="screenshots/babysitter_profile_view.png" width="250"/>  
Shows detailed information about a babysitter and allows sending a request.

#### Map
<img src="screenshots/map_parent.png" width="250"/>  
Displays babysitters on a map based on their location.

#### My Requests
<img src="screenshots/parent_requests.png" width="250"/>  
Shows all requests sent by the parent, including their status.

#### Edit Profile
<img src="screenshots/parent_edit_profile.png" width="250"/>  
Allows parents to update information about their children.

---

### Babysitter Screens

#### Login
<img src="screenshots/babysitter_login.png" width="250"/>  
Allows babysitters to log into their account.

#### Register
<img src="screenshots/babysitter_register.png" width="250"/>  
Allows new babysitters to create an account.

#### Options
<img src="screenshots/babysitter_options.png" width="250"/>  
Main screen where babysitters can choose actions.

#### Requests
<img src="screenshots/babysitter_requests.png" width="250"/>  
Displays incoming job requests.

#### Edit Profile
<img src="screenshots/babysitter_edit_profile.png" width="250"/>  
Allows babysitters to update their profile.

---

## Technologies Used

- Kotlin
- Android Studio
- Firebase Authentication
- Firebase Firestore
- Google Maps API
- RecyclerView
- ConstraintLayout

---

## App Flow

### Parent Flow
1. Choose role (Parent)
2. Register or login
3. Search for babysitters
4. View babysitter profile
5. Send request
6. Track request status

### Babysitter Flow
1. Choose role (Babysitter)
2. Register or login
3. Receive requests
4. Approve or decline
5. Manage profile

---

## Project Highlights

- Role-based system (Parent and Babysitter)
- Real-time data using Firebase
- Multiple interactive screens
- Full request lifecycle
- Map integration

---

## Developed by

Maya Yakobi
