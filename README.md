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
![Role Selection](screenshots/role_selection.png)  
This is the entry screen where users choose whether to continue as a parent or a babysitter.

---

### Parent Screens

#### Login
![Parent Login](screenshots/parent_login.png)  
Allows parents to log into their account using email and password.

#### Register
![Parent Register](screenshots/parent_register.png)  
Allows new parents to create an account by entering their personal details.

#### Home / Options
![Parent Home](screenshots/parent_home.png)  
Main menu where parents can navigate to search babysitters, view the map, check requests, or edit their profile.

#### Find a Babysitter
![Find Babysitter](screenshots/find_babysitter.png)  
Displays a list of available babysitters with filtering options by city and price.

#### Babysitter Profile
![Babysitter Profile](screenshots/babysitter_profile_view.png)  
Shows detailed information about a babysitter and allows sending a request.

#### Map
![Map](screenshots/map_parent.png)  
Displays babysitters on a map based on their location.

#### My Requests
![Parent Requests](screenshots/parent_requests.png)  
Shows all requests sent by the parent, including their status (pending, accepted, declined).

#### Edit Profile
![Parent Edit](screenshots/parent_edit_profile.png)  
Allows parents to update information about their children, including number and ages.

---

### Babysitter Screens

#### Login
![Babysitter Login](screenshots/babysitter_login.png)  
Allows babysitters to log into their account.

#### Register
![Babysitter Register](screenshots/babysitter_register.png)  
Allows new babysitters to create an account.

#### Options
![Babysitter Options](screenshots/babysitter_options.png)  
Main screen where babysitters can choose to view job requests or manage their profile.

#### Requests
![Babysitter Requests](screenshots/babysitter_requests.png)  
Displays incoming job requests and allows babysitters to approve or decline them.

#### Edit Profile
![Babysitter Edit](screenshots/babysitter_edit_profile.png)  
Allows babysitters to update their city, hourly rate, and personal description.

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
- Full request lifecycle (send → approve/decline → status)
- Map integration for location-based search

---

## Developed by

Maya Yakobi