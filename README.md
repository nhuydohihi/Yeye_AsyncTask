# AsyncTask App

Ứng dụng Android cho Lab 5 môn Mobile Development, minh họa cách xử lý tác vụ nền bằng `AsyncTask`, `Service`, `Foreground Service` và `Bound Service`.
# Giao diện 

<img width="694" height="1484" alt="image" src="https://github.com/user-attachments/assets/57550898-68ae-4dc5-8809-3bd19baf42f6" />

<img width="696" height="1482" alt="image" src="https://github.com/user-attachments/assets/a0ab16c9-a3a1-4045-9c93-80487a09cee7" />

<img width="702" height="1490" alt="image" src="https://github.com/user-attachments/assets/be0a739b-521e-447f-91a8-0930f43dfac6" />

<img width="710" height="1486" alt="image" src="https://github.com/user-attachments/assets/cc1c7d99-680e-4eb1-bf63-d84ca7cfa18a" />

## Tính năng  

- Giao diện có các nút:
  - Start Background Task
  - Start Foreground Service
  - Bind to Service
  - Run AsyncTask Calculation
  - Run Async UI Task
- `BackgroundCountingService`: chạy tác vụ đếm số trong nền và ghi log tiến trình.
- `ForegroundCountingService`: chạy tác vụ đếm số kèm notification.
- `BoundCountingService`: cho phép Activity kết nối và lấy giá trị đếm hiện tại.
- `AsyncTask`: thực hiện tính toán nền và cập nhật progress bar.
- Tác vụ bất đồng bộ bằng `ExecutorService` để cập nhật UI.

## Công nghệ sử dụng

- Java
- Android SDK
- Gradle
- Android Service
- AsyncTask
- Notification Channel

## Cách mở project

1. Mở Android Studio.
2. Chọn **Open**.
3. Chọn thư mục project:

```sh
/Users/dothinhuy/Documents/Yeye_AsyncTask
```

4. Chờ Android Studio sync Gradle.
5. Chạy app bằng nút **Run**.

## Cách build bằng Terminal

```sh
cd /Users/dothinhuy/Documents/Yeye_AsyncTask
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew assembleDebug
```

APK debug sau khi build nằm tại:

```sh
app/build/outputs/apk/debug/app-debug.apk
```

## Cách push lên GitHub

```sh
cd /Users/dothinhuy/Documents/Yeye_AsyncTask
git remote add origin https://github.com/nhuydohihi/Yeye_AsyncTask.git
git add .
git commit -m "Build AsyncTask Android app"
git branch -M main
git push -u origin main
```

Nếu remote đã tồn tại:

```sh
git remote set-url origin https://github.com/nhuydohihi/Yeye_AsyncTask.git
git push -u origin main
```

## Ghi chú

`AsyncTask` hiện đã deprecated trong Android mới, nhưng vẫn được sử dụng trong project này để phục vụ mục tiêu học tập của bài lab.
