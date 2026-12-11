# OneUI Dynamic Island (Android App)

Dự án Android hoàn chỉnh sử dụng Kotlin + Jetpack Compose + WindowManager Overlay + NotificationListenerService.

## Cách 1: Build APK tự động bằng GitHub Actions (Không cần cài Android Studio)
1. Tạo 1 repository mới trên GitHub (để Private hoặc Public đều được).
2. Giải nén file zip này và upload toàn bộ thư mục lên repository đó.
3. Vào tab **Actions** trên GitHub -> chọn workflow **Build Android APK** -> bấm **Run workflow**.
4. Đợi khoảng 2-3 phút, tải file **OneUI-Dynamic-Island-APK** ở mục Artifacts về máy, giải nén ra file `app-debug.apk` và cài đặt lên điện thoại Samsung.

## Cách 2: Mở bằng Android Studio
1. Mở Android Studio -> chọn **Open** -> trỏ vào thư mục đã giải nén.
2. Đợi Gradle sync xong.
3. Cắm điện thoại Samsung (đã bật USB Debugging) -> bấm nút **Run** (hoặc vào **Build > Build Bundle(s) / APK(s) > Build APK(s)**).
