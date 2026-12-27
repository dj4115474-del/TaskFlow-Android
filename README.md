# TaskFlow — Native Android To-do App

A small offline-first Android app built with Java, SQLite and Gradle.

## Features
- Add tasks (1–160 characters)
- Mark tasks complete / incomplete
- Delete tasks
- Persistent local SQLite storage
- Pending/completed count
- No account, network permission, or backend required

## Build requirements
- JDK 17
- Android SDK with API 35
- Gradle 8.9
- Android Gradle Plugin 8.7.3

The supplied GitHub Actions workflow builds and tests the APK in the cloud.
This avoids requiring a full Android SDK installation on a low-memory phone.

## Build in GitHub Actions
1. Create a new empty GitHub repository.
2. Upload/push the contents of this folder to the repository's `main` branch.
3. Open the repository's Actions tab.
4. Select **Build TaskFlow APK** and run the workflow, or wait for the push build.
5. Open the completed workflow run.
6. Under Artifacts, download `taskflow-debug-apk`.
7. Extract it and install `app-debug.apk` on your Android phone.

## Termux upload commands
After extracting this project into `~/TaskFlow-Android` and creating an empty GitHub repository:

```sh
pkg update
pkg install git -y
cd ~/TaskFlow-Android
git init
git add .
git commit -m "Build TaskFlow Android app"
git branch -M main
git remote add origin https://github.com/YOUR_GITHUB_USERNAME/YOUR_REPOSITORY.git
git push -u origin main
```

Replace the remote URL with your actual repository URL. GitHub may ask you to authenticate; use a Personal Access Token or GitHub's supported sign-in flow, not your account password.

## Local build (only if Android SDK is installed)
```sh
gradle testDebugUnitTest
gradle assembleDebug
```

APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Install on phone
After downloading the APK to `~/storage/shared/Download/`:

```sh
pkg install android-tools -y
adb install -r ~/storage/shared/Download/app-debug.apk
```

If ADB cannot connect to the phone itself, open the APK in the Android file manager and approve installation from that source.

## Tests
The Gradle unit test suite checks:
- whitespace normalization
- blank-task rejection
- normal task acceptance
- 160-character boundary
- rejection above 160 characters

The workflow runs `testDebugUnitTest` before building the APK.

## Notes
- Tasks are stored in the app's private SQLite database.
- Uninstalling the app normally deletes its private database.
- This is a learning project, not a cloud-synced task manager.
