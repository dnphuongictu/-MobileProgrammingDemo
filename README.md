# MobileProgrammingDemo

Ứng dụng Android đồng hành với giáo trình **Lập trình cho thiết bị di động**. Project được tổ chức theo từng chương để người học có thể đọc mã, chạy từng màn hình và đối chiếu với hình ảnh cùng phần giải thích trong giáo trình.

## Thông tin kỹ thuật

- Package: `vn.ictu.mobile`
- Min SDK: 24
- Target SDK: 36
- JDK: 21
- Giao diện: XML/View ở phần nhập môn; Jetpack Compose từ Chương 4
- Màn hình khởi động: `DemoHubActivity`
- Dữ liệu: Room ở Chương 7, Retrofit và mock API ở Chương 9

## Bắt đầu nhanh

1. Clone repository và mở thư mục gốc bằng Android Studio.
2. Chờ Gradle đồng bộ và chọn một emulator hoặc thiết bị Android.
3. Chạy cấu hình `app`; Demo Hub cho phép mở từng màn hình của giáo trình.

Có thể build và chạy local unit test từ PowerShell:

```powershell
.\scripts\build.ps1
```

Hoặc gọi Gradle trực tiếp:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

## Mã nguồn theo chương

<a id="chuong-1"></a>
### Chương 1 — Project Android đầu tiên

- [`Chapter1FirstAppActivity.kt`](app/src/main/java/vn/ictu/mobile/chapter1/Chapter1FirstAppActivity.kt)
- [`Chapter1GreetingTest.kt`](app/src/test/java/vn/ictu/mobile/chapter1/Chapter1GreetingTest.kt)

<a id="chuong-2"></a>
### Chương 2 — Giao diện View và XML

- [`activity_main.xml`](app/src/main/res/layout/activity_main.xml)
- [`MainActivity.kt`](app/src/main/java/vn/ictu/mobile/MainActivity.kt)
- [`Chapter2ProfileFormTest.kt`](app/src/androidTest/java/vn/ictu/mobile/Chapter2ProfileFormTest.kt)

<a id="chuong-3"></a>
### Chương 3 — Kotlin trong Android

- [`ProfileModels.kt`](app/src/main/java/vn/ictu/mobile/chapter3/ProfileModels.kt)
- [`Chapter3ProfileActivity.kt`](app/src/main/java/vn/ictu/mobile/chapter3/Chapter3ProfileActivity.kt)
- [`ProfileModelsTest.kt`](app/src/test/java/vn/ictu/mobile/chapter3/ProfileModelsTest.kt)

<a id="chuong-4"></a>
### Chương 4 — Jetpack Compose

- [`Chapter4ComposeActivity.kt`](app/src/main/java/vn/ictu/mobile/chapter4/Chapter4ComposeActivity.kt)
- [`Chapter4ComposeScreenTest.kt`](app/src/androidTest/java/vn/ictu/mobile/chapter4/Chapter4ComposeScreenTest.kt)

<a id="chuong-5"></a>
### Chương 5 — State và tương tác trong Compose

- [`Chapter5StateActivity.kt`](app/src/main/java/vn/ictu/mobile/chapter5/Chapter5StateActivity.kt)
- [`Chapter5StateScreenTest.kt`](app/src/androidTest/java/vn/ictu/mobile/chapter5/Chapter5StateScreenTest.kt)

<a id="chuong-6"></a>
### Chương 6 — Danh sách và điều hướng

- [`Chapter6ListNavigationActivity.kt`](app/src/main/java/vn/ictu/mobile/chapter6/Chapter6ListNavigationActivity.kt)
- [`CourseProfilesTest.kt`](app/src/test/java/vn/ictu/mobile/chapter6/CourseProfilesTest.kt)
- [`Chapter6ListNavigationTest.kt`](app/src/androidTest/java/vn/ictu/mobile/chapter6/Chapter6ListNavigationTest.kt)

<a id="chuong-7"></a>
### Chương 7 — Room và dữ liệu cục bộ

- [`Chapter7RoomActivity.kt`](app/src/main/java/vn/ictu/mobile/chapter7/Chapter7RoomActivity.kt)
- [`Chapter7RoomModelsTest.kt`](app/src/test/java/vn/ictu/mobile/chapter7/Chapter7RoomModelsTest.kt)
- [`PracticeNoteDaoTest.kt`](app/src/androidTest/java/vn/ictu/mobile/chapter7/PracticeNoteDaoTest.kt)

<a id="chuong-8"></a>
### Chương 8 — Lifecycle, ViewModel và MVVM

- [`Chapter8ViewModelActivity.kt`](app/src/main/java/vn/ictu/mobile/chapter8/Chapter8ViewModelActivity.kt)
- [`Chapter8ViewModelModelsTest.kt`](app/src/test/java/vn/ictu/mobile/chapter8/Chapter8ViewModelModelsTest.kt)
- [`Chapter8ViewModelTest.kt`](app/src/test/java/vn/ictu/mobile/chapter8/Chapter8ViewModelTest.kt)

<a id="chuong-9"></a>
### Chương 9 — Network và mini project

- [`Chapter9NetworkActivity.kt`](app/src/main/java/vn/ictu/mobile/chapter9/Chapter9NetworkActivity.kt)
- [`Chapter9ModelsTest.kt`](app/src/test/java/vn/ictu/mobile/chapter9/Chapter9ModelsTest.kt)
- [`Chapter9NetworkTest.kt`](app/src/test/java/vn/ictu/mobile/chapter9/Chapter9NetworkTest.kt)
- [`IctuMarketDemoActivity.kt`](app/src/main/java/vn/ictu/mobile/capstone/IctuMarketDemoActivity.kt)
- [`IctuMarketModelsTest.kt`](app/src/test/java/vn/ictu/mobile/capstone/IctuMarketModelsTest.kt)

## Chạy API lớp học của Chương 9 và ICTU Market

Khởi động API lớp học dùng chung cho bài Retrofit và ICTU Market trên máy phát triển:

```powershell
python .\tools\mock-api\server.py
```

Emulator truy cập máy host qua `http://10.0.2.2:8766/`. Đây là HTTP cục bộ phục vụ học tập; ứng dụng triển khai thực tế cần HTTPS, xác thực, kiểm tra dữ liệu đầu vào và cơ chế quản lý bí mật phù hợp.

Hợp đồng gồm `/posts`, `/products`, `/orders`, quy tắc thử lại đơn hàng và lệnh
kiểm thử server được mô tả tại
[`tools/mock-api/README.md`](tools/mock-api/README.md).

## Kiểm thử

Local unit test:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Instrumented test trên emulator hoặc thiết bị:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Một test chỉ chứng minh đúng phạm vi mà nó thực thi. Local test không thay thế việc quan sát giao diện, vòng đời Android, Room thật hoặc kết nối Retrofit trên emulator.

## Nguyên tắc học tập

Mỗi màn hình giữ đúng mức kiến thức của chương tương ứng. Demo Hub chỉ giúp mở các bài nhanh hơn; không chuyển sớm toàn bộ project sang kiến trúc của chương sau. Người học nên đọc phần giải thích trong giáo trình, chạy lại mã và tự đối chiếu kết quả thay vì chỉ sao chép project.

Repository không chứa API key hoặc secret. Không đưa khóa dịch vụ vào source code, APK hay lịch sử Git.
