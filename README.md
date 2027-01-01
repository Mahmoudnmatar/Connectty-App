# Connectly – Mini Social Media App

Android Java starter implementation for the Mobile App Development 2 final project.

## Implemented in this source package
- Firebase Authentication: email/password registration, login, session check and logout.
- Cloud Firestore: user profile documents and text posts.
- Firebase Storage: profile photo upload and download URL saved to Firestore.
- Firebase Realtime Database: live community messages.
- Four tabs using TabLayout + ViewPager2 + Fragments.
- RecyclerView is used for the Firestore posts feed and the Realtime Database chat message list.

## Important setup (required before running)
1. Create a Firebase project at https://console.firebase.google.com/.
2. Add an Android app with package name `com.example.connectly`.
3. Download `google-services.json` and place it in the `app/` folder. Do not rename it.
4. In Firebase Authentication, enable Email/Password.
5. Create a Cloud Firestore database.
6. Create a Realtime Database.
7. Enable Firebase Storage.
8. Review and apply secure Firebase Rules. Do not use open public rules for a submitted app.
9. Open this folder in Android Studio and sync Gradle.
10. Run on an Android phone or emulator with Google Play services/network access.

## Firestore structure
- `users/{uid}`: `uid`, `name`, `email`, `bio`, `photoUrl`
- `posts/{postId}`: `text`, `authorId`, `authorName`, `createdAt`

## Realtime Database structure
- `messages/{messageId}`: `senderId`, `text`, `timestamp`

## Notes
- The project does not include `google-services.json` because it is unique to your Firebase project and must be downloaded from your own Firebase console.
- Firebase Storage may require a billing-enabled plan depending on Firebase's current policy and project configuration. Check the Firebase console.
- This is a functional starting source, not a verified final APK. Build, test, secure the database rules, and complete RecyclerView adapters before submission.
- Review and test the RecyclerView feed and chat on a real Firebase project before submission.
