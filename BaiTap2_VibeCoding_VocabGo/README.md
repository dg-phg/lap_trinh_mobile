# BÀI TẬP VỀ NHÀ SỐ 2 — PHÁT TRIỂN ỨNG DỤNG TRÊN THIẾT BỊ DI ĐỘNG

- **Họ và tên:** Dương Thị Anh Phương
- **Mã sinh viên:** `K235480106056`
- **Lớp:** `K59KTP` (Nhóm học phần `59KMT`)
- **Trường:** Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên
- **Ứng dụng:** **VocabGo – Chinese Vocabulary Learning** (Học tiếng Trung Giản thể HSK 1–6)

Ứng dụng Android hỗ trợ người Việt học tiếng Trung Giản thể phổ thông (Mandarin) từ cơ bản đến nâng cao (HSK 1–6 chuẩn 3.0 với 5.667 từ vựng), kết hợp quản lý từ vựng, học bằng Flashcard 3D theo từng trình độ, kiểm tra trắc nghiệm 4 dạng theo HSK, dịch câu Trung – Việt kèm nhập giọng nói (Mic) & phân tích ngữ pháp, phát âm chuẩn Mandarin, tiện ích ghi chú từ mới ngoài màn hình chính và theo dõi tiến độ học tập.

---

## 1. Giới thiệu ứng dụng VocabGo

**VocabGo** được thiết kế với giao diện tiếng Việt thân thiện, phong cách tối giản màu pastel (xanh pastel, tím nhạt, trắng) lấy cảm hứng từ Brain Flashcards, hỗ trợ cả chế độ Sáng và Tối. Ứng dụng hoạt động hoàn toàn ngoại tuyến cho toàn bộ chức năng học từ vựng mà không yêu cầu đăng nhập.

## 2. Mục tiêu xây dựng

1. Lưu trữ và quản lý từ vựng tiếng Trung theo chủ đề và cấp độ HSK 1–6.
2. Ghi nhớ chữ Hán, Pinyin có dấu thanh và nghĩa tiếng Việt thông qua Flashcard lật 3D.
3. Luyện tập củng cố kiến thức với 4 dạng câu hỏi trắc nghiệm đa dạng.
4. Theo dõi thống kê học tập thực tế theo ngày, tuần và từng cấp độ HSK.
5. Nhắc nhở người học ôn tập từ vựng mỗi ngày qua thông báo Android.
6. Dịch câu hai chiều Trung – Việt, hiển thị Pinyin, phân tích từng từ và cấu trúc ngữ pháp.
7. Lưu lại các câu dịch quan trọng vào bộ sưu tập cá nhân để ôn tập lại.

## 3. Danh sách chức năng

- **Màn hình khởi động (Splash Screen):** Logo VocabGo, tên ứng dụng, khẩu hiệu *Learn Chinese Every Day* kèm hiệu ứng mở mượt mà.
- **Trang chủ (Dashboard):** Lời chào theo tên người học, tổng số từ, số từ đã nhớ/chưa nhớ, số từ cần ôn hôm nay, mục tiêu ngày + thanh tiến độ, biểu đồ học tập 7 ngày vẽ bằng Compose Canvas, danh sách chủ đề đang học và các nút truy cập nhanh.
- **Quản lý từ vựng:** Thêm, sửa, xóa, tìm kiếm (chữ Hán/Pinyin/nghĩa), lọc theo HSK 1–6, lọc theo chủ đề, đánh dấu yêu thích và xem chi tiết từ kèm câu ví dụ.
- **Quản lý chủ đề:** 10 chủ đề mẫu (*Chào hỏi, Gia đình, Trường học, Công việc, Ăn uống, Mua sắm, Du lịch, Thời gian, Giao thông, Bạn bè*), hỗ trợ thêm, sửa, xóa và đếm số từ thực tế.
- **Học bằng Flashcard:** Thẻ 2 mặt lật 3D, ưu tiên từ chưa nhớ, lọc theo chủ đề/HSK/yêu thích, xáo trộn thẻ, nghe phát âm, đánh dấu *Đã nhớ* / *Chưa nhớ* lưu vào Room Database.
- **Kiểm tra từ vựng (Quiz):** 4 dạng câu hỏi (*Chữ Hán → Nghĩa Việt*, *Nghĩa Việt → Chữ Hán*, *Pinyin → Chữ Hán*, *Điền từ vào chỗ trống*), 4 phương án không trùng lặp, giải thích đáp án ngay, màn hình tổng kết điểm số, tỷ lệ chính xác và danh sách câu trả lời sai.
- **Dịch thuật & Phân tích câu:** Hai chiều Tiếng Trung ↔ Tiếng Việt, nút đảo chiều, nghe phát âm, sao chép, lưu câu và phân tích từ vựng + cấu trúc ngữ pháp + ví dụ tương tự. Hỗ trợ 2 chế độ minh bạch: **Demo Offline** (12 câu mẫu chuẩn + kho từ vựng Room) và **Google Gemini AI** (tùy chọn cấu hình qua `local.properties`).
- **Câu dịch đã lưu:** Xem lại, tìm kiếm, đánh dấu yêu thích, nghe phát âm và xóa câu đã lưu.
- **Luyện phát âm:** Android `TextToSpeech` ưu tiên giọng Mandarin chuẩn (`zh-CN`), có nút phát và dừng, xử lý an toàn khi thiết bị chưa cài gói giọng nói.
- **Thống kê học tập:** Tổng quan số liệu từ Room, biểu đồ 7 ngày, tiến độ theo HSK 1–6 và lịch sử bài kiểm tra.
- **Nhắc nhở học tập:** Chọn giờ nhắc học, xin quyền `POST_NOTIFICATIONS` trên Android 13+, lập lịch với `AlarmManager`, khôi phục sau khi khởi động lại máy (`BootReceiver`) và nút thử thông báo.
- **Cá nhân & Cài đặt:** Sửa tên người học, mục tiêu từ/ngày, cấp độ HSK, bật/tắt âm thanh, bật/tắt thông báo, chế độ Sáng/Tối.

## 4. Công nghệ sử dụng & Phiên bản tương thích

| Thành phần | Công nghệ / Phiên bản |
| --- | --- |
| Ngôn ngữ | Kotlin `1.9.24` |
| Giao diện | Jetpack Compose (BOM `2024.06.00`) + Material 3 |
| Kiến trúc | MVVM (`ViewModel`, `StateFlow`, Repository) |
| Cơ sở dữ liệu | Room Database `2.6.1` + KSP `1.9.24-1.0.20` |
| Điều hướng | Navigation Compose `2.7.7` |
| Bất đồng bộ | Kotlin Coroutines `1.8.1` |
| Phát âm | Android `TextToSpeech` |
| Thông báo | `NotificationCompat` + `AlarmManager` + `BroadcastReceiver` |
| Biểu đồ | Jetpack Compose `Canvas` |
| SDK Android | `compileSdk = 34`, `targetSdk = 34`, `minSdk = 26` |
| Build tools | Android Gradle Plugin `8.5.2`, Gradle `8.7`, JDK `17` hoặc `21` |

## 5. Cấu trúc thư mục

```text
VocabGo/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── res/
│       └── java/com/vocabgo/app/
│           ├── MainActivity.kt
│           ├── VocabGoApplication.kt
│           ├── data/
│           │   ├── local/
│           │   │   ├── dao/
│           │   │   ├── database/
│           │   │   └── entity/
│           │   └── repository/
│           ├── notification/
│           ├── speech/
│           ├── translation/
│           ├── ui/
│           │   ├── components/
│           │   ├── navigation/
│           │   ├── screens/
│           │   └── theme/
│           └── viewmodel/
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── images/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .gitignore
├── README.md
└── nhatky.md
```

## 6. Thiết kế cơ sở dữ liệu (Room Database)

Cơ sở dữ liệu `vocabgo_database.db` gồm 8 bảng với đầy đủ khóa chính, khóa ngoại, chỉ mục tìm kiếm và hỗ trợ Migration:

1. `topics` (`topicId`, `topicName`, `description`)
2. `vocabularies` (`vocabularyId`, `chineseWord`, `pinyin`, `vietnameseMeaning`, `wordType`, `exampleChinese`, `examplePinyin`, `exampleVietnamese`, `hskLevel`, `topicId` FK, `isFavorite`, `createdAt`)
3. `study_progress` (`progressId`, `vocabularyId` FK unique, `status`, `reviewCount`, `lastReviewDate`, `nextReviewDate`, `correctCount`, `incorrectCount`)
4. `quiz_results` (`resultId`, `totalQuestions`, `correctAnswers`, `incorrectAnswers`, `score`, `completedAt`)
5. `daily_goals` (`goalId`, `targetWords`, `completedWords`, `studyDate` unique)
6. `saved_sentences` (`sentenceId`, `sourceText`, `sourceLanguage`, `targetLanguage`, `chineseSentence`, `pinyin`, `vietnameseTranslation`, `grammarNote`, `createdAt`, `isFavorite`)
7. `sentence_vocabularies` (`id`, `sentenceId` FK, `vocabularyId` FK)
8. `app_settings` (`settingId`, `userName`, `reminderEnabled`, `reminderHour`, `reminderMinute`, `dailyWordGoal`, `selectedHskLevel`, `soundEnabled`, `darkModeEnabled`)

Dữ liệu được khởi tạo tự động **một lần duy nhất** từ `app/src/main/assets/vocab_seed.json` khi mở ứng dụng lần đầu gồm **10 chủ đề**, **5.667 từ vựng tiếng Trung Giản thể** phủ đầy đủ lộ trình chuẩn **HSK 3.0 (HSK 1–6)** (HSK 1: 523 từ, HSK 2: 787 từ, HSK 3: 962 từ, HSK 4: 1.207 từ, HSK 5: 1.053 từ, HSK 6: 1.135 từ) cùng **12 câu mẫu phân tích ngữ pháp**.

## 7. Hướng dẫn cài đặt Android Studio

1. Tải và cài đặt **Android Studio** phiên bản mới ổn định tại https://developer.android.com/studio.
2. Khi mở lần đầu, hoàn tất trình cài đặt để tải **Android SDK Platform 34** và **Android SDK Build-Tools**.
3. Kiểm tra JDK trong `Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK` (chọn JDK 17 hoặc JDK 21).

## 8. Hướng dẫn mở dự án

1. Clone hoặc tải thư mục dự án `VocabGo` về máy.
2. Mở Android Studio → chọn **File > Open...** → trỏ tới thư mục `VocabGo` → nhấn **OK**.

## 9. Hướng dẫn đồng bộ Gradle

1. Sau khi mở dự án, Android Studio sẽ tự động chạy **Gradle Sync**.
2. Nếu chưa tự động chạy, nhấn biểu tượng **Sync Project with Gradle Files** (hình con voi có mũi tên xanh) hoặc vào **File > Sync Project with Gradle Files**.
3. Đợi quá trình tải thư viện hoàn tất không có lỗi.

## 10. Hướng dẫn chạy ứng dụng trên Emulator

1. Mở **Device Manager** trong Android Studio.
2. Nhấn **Create Device** → chọn máy ảo (ví dụ: Pixel 7) → chọn ảnh hệ thống **API 34 (Android 14)**.
3. Chọn máy ảo trên thanh công cụ và nhấn nút **Run (Shift + F10)**.

## 11. Hướng dẫn chạy trên điện thoại thật

1. Trên điện thoại Android, vào **Cài đặt > Giới thiệu điện thoại** → chạm 7 lần vào **Số bản dựng (Build number)** để bật **Tùy chọn nhà phát triển**.
2. Vào **Tùy chọn nhà phát triển** → bật **Gỡ lỗi USB (USB debugging)**.
3. Kết nối điện thoại với máy tính bằng cáp USB và nhấn **Cho phép** trên hộp thoại xác nhận gỡ lỗi USB.
4. Chọn tên điện thoại trên thanh công cụ Android Studio và nhấn **Run**.

## 12. Hướng dẫn cấu hình dịch AI trực tuyến (Tùy chọn)

Ứng dụng chạy sẵn chế độ **Demo Offline** mà không cần API key. Nếu muốn kích hoạt chế độ **Google Gemini AI** để dịch câu tự do:

1. Mở file `local.properties` ở thư mục gốc `VocabGo/` (file này đã nằm trong `.gitignore`, **không bao giờ đẩy lên GitHub**).
2. Thêm một trong hai dòng cấu hình sau:
   ```properties
   # Cách 1 (khuyến nghị cho sản phẩm thực tế): Dùng backend proxy riêng
   GEMINI_PROXY_URL=https://your-backend-proxy.example.com/translate

   # Cách 2 (dùng để thử nghiệm cá nhân trên máy): Dùng Gemini API Key
   GEMINI_API_KEY=your_gemini_api_key_here
   ```
3. Chạy lại **Gradle Sync** và build lại ứng dụng. Màn hình **Dịch câu** sẽ tự động nhận diện cấu hình Gemini AI.

## 13. Hướng dẫn build APK Debug (Từng bước)

### Cách 1: Build bằng giao diện Android Studio
- **Bước 1:** Cài đặt Android Studio và Android SDK API 34.
- **Bước 2:** Mở thư mục dự án `VocabGo`.
- **Bước 3:** Chờ Gradle Sync hoàn tất.
- **Bước 4:** Chọn Emulator hoặc kết nối điện thoại Android.
- **Bước 5:** Nhấn **Run** để chạy thử.
- **Bước 6:** Kiểm tra các chức năng chính (Dashboard, Từ vựng, Flashcard, Kiểm tra, Dịch câu, Nhắc nhở).
- **Bước 7:** Trên thanh menu chọn **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
- **Bước 8:** Tìm file APK trong thư mục `app/build/outputs/apk/debug/app-debug.apk`.
- **Bước 9:** Sao chép file APK sang điện thoại Android và cài đặt để chạy thử.
- **Bước 10:** Chụp ảnh minh chứng các màn hình thực tế và lưu vào thư mục `images/`.

### Cách 2: Build bằng lệnh Terminal (Gradle Wrapper)
- Trên **Windows (PowerShell / CMD)**:
  ```powershell
  .\gradlew.bat assembleDebug
  ```
- Trên **macOS / Linux**:
  ```bash
  ./gradlew assembleDebug
  ```

## 14. Vị trí file APK sau khi build

Sau khi build thành công, file APK Debug nằm tại:
```text
VocabGo/app/build/outputs/apk/debug/app-debug.apk
```

## 15. Hướng dẫn xử lý lỗi thường gặp

- **Lỗi phiên bản Java / Gradle không tương thích:** Vào `Settings > Build Tools > Gradle` và chọn **JDK 17** hoặc **JDK 21** (tránh dùng JDK quá mới chưa được Gradle 8.7 hỗ trợ).
- **Lỗi thiếu `sdk.dir` (`SDK location not found`):** Tạo file `local.properties` tại thư mục gốc với nội dung `sdk.dir=C\:\\Users\\<TenNguoiDung>\\AppData\\Local\\Android\\Sdk`.
- **Không nghe thấy phát âm tiếng Trung:** Trên điện thoại/Emulator vào **Cài đặt > Hệ thống > Ngôn ngữ & nhập liệu > Chuyển văn bản thành giọng nói (Text-to-Speech)** → tải gói giọng nói **Chinese (China / zh-CN)**. Ứng dụng vẫn hoạt động bình thường và hiển thị thông báo rõ nếu máy chưa cài gói giọng nói.
- **Không nhận thông báo trên Android 13+:** Vào **Cài đặt ứng dụng > VocabGo > Thông báo** và bật quyền gửi thông báo.
- **Lỗi `Demo Offline` không dịch được câu tự do:** Chế độ Demo Offline chỉ hỗ trợ các câu mẫu chuẩn và từ/ví dụ có trong Room Database. Để dịch mọi câu tự do, hãy cấu hình `GEMINI_API_KEY` hoặc `GEMINI_PROXY_URL` theo Mục 12.
