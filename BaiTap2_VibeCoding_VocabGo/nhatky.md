# Nhật ký thực hiện dự án VocabGo – Chinese Vocabulary Learning

> **Hướng dẫn sử dụng file nhật ký:** Đây là mẫu nhật ký chi tiết phục vụ nộp bài tập lớn môn *Phát triển ứng dụng trên thiết bị di động*. Sinh viên hãy điền ngày thực hiện thực tế, ghi chú trải nghiệm cá nhân và bổ sung các ảnh chụp màn hình thật vào thư mục `images/` theo đúng tên file tương ứng.

- **Sinh viên thực hiện:** Dương Thị Anh Phương
- **Mã sinh viên:** `K235480106056`
- **Lớp:** `K59KTP` (Nhóm học phần `59KMT`)
- **Trường:** Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên
- **Ứng dụng:** VocabGo – Chinese Vocabulary Learning
- **Thời gian thực hiện:** [Điền ngày bắt đầu – ngày hoàn thành]
- **Link repository GitHub:** https://github.com/dg-phg/lap_trinh_mobile

---

## 1. Ý tưởng xây dựng ứng dụng VocabGo

Xuất phát từ nhu cầu tự học tiếng Trung phổ thông (HSK 1–6) của người Việt Nam, em lựa chọn xây dựng ứng dụng **VocabGo** giúp quản lý từ vựng có hệ thống (chữ Hán, Pinyin có dấu thanh, nghĩa tiếng Việt, câu ví dụ), ôn tập chủ động bằng thẻ Flashcard lật 3D, kiểm tra trắc nghiệm và hỗ trợ dịch câu Trung – Việt kèm phân tích ngữ pháp ngay trên điện thoại Android.

## 2. Mục tiêu và đối tượng sử dụng

- **Đối tượng sử dụng:** Người Việt Nam học tiếng Trung từ sơ cấp đến nâng cao (đặc biệt là người ôn thi HSK 1–6).
- **Mục tiêu:** Xây dựng sản phẩm Android hoàn chỉnh bằng Kotlin + Jetpack Compose + Material 3 + Room Database theo kiến trúc MVVM, có dữ liệu mẫu sẵn để dùng ngay khi cài đặt và hoạt động ngoại tuyến ổn định.

## 3. Các chức năng đã xác định

1. Màn hình khởi động (Splash Screen) và Trang chủ Dashboard thống kê dữ liệu thật từ Room.
2. Quản lý từ vựng (CRUD, tìm kiếm, lọc HSK 1–6, lọc chủ đề, yêu thích) và Quản lý chủ đề.
3. Học từ vựng bằng Flashcard 2 mặt lật 3D, ưu tiên từ chưa nhớ, lưu tiến độ vào Room.
4. Kiểm tra trắc nghiệm 4 dạng câu hỏi, giải thích đáp án và lưu lịch sử điểm số.
5. Dịch câu hai chiều Trung – Việt kèm phân tích từng từ, cấu trúc ngữ pháp và lưu câu dịch.
6. Phát âm tiếng Trung bằng Android `TextToSpeech` (Mandarin).
7. Thống kê học tập trực quan (biểu đồ Compose Canvas, tiến độ HSK) và Nhắc nhở học hằng ngày bằng `AlarmManager` + Notification.
8. Màn hình Cá nhân & Cài đặt (sửa tên, mục tiêu ngày, chọn HSK, âm thanh, chế độ Sáng/Tối).

## 4. Quá trình sử dụng AI để xây dựng prompt

- **Ngày thực hiện:** [Điền ngày]
- **Mô tả quá trình:** [Ghi lại quá trình trao đổi với AI để làm rõ ý tưởng, yêu cầu giao diện pastel, kiến trúc MVVM, 8 bảng Room Database và các chức năng chi tiết.]

![Xây dựng và tinh chỉnh prompt](images/01-y-tuong-prompt.png)

## 5. Quá trình tạo mã nguồn bằng Google AI Studio

- **Ngày thực hiện:** [Điền ngày]
- **Mô tả quá trình:** [Ghi lại cách đưa prompt hoàn chỉnh vào công cụ AI để sinh cấu trúc dự án Android, cấu hình Gradle, Room Database, ViewModel và các màn hình Compose.]

![Sinh mã nguồn bằng AI Studio](images/02-aistudio-sinh-code.png)

## 6. Quá trình kiểm tra và chỉnh sửa mã nguồn

- **Ngày thực hiện:** [Điền ngày]
- **Các hạng mục đã rà soát:**
  - Kiểm tra đầy đủ file cấu hình Gradle (`settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `libs.versions.toml`).
  - Kiểm tra 8 bảng Room Entity, DAO, Repository, dữ liệu mẫu 60 từ vựng + 12 câu mẫu khởi tạo 1 lần duy nhất.
  - Kiểm tra tách biệt `TranslationRepository` (chế độ Demo Offline minh bạch và `GeminiTranslationRepository` đọc key từ `local.properties`).
  - Kiểm tra quản lý vòng đời `TextToSpeech` và quyền thông báo `POST_NOTIFICATIONS`.
  - [Bổ sung các lỗi thực tế bạn đã gặp và cách sửa trong quá trình chạy thử.]

## 7. Quá trình đưa mã nguồn lên GitHub

- **Ngày thực hiện:** [Điền ngày]
- **Mô tả thao tác:** Tạo repository Public trên GitHub, kiểm tra `.gitignore` để không đẩy `local.properties` hay thư mục `build/`, thực hiện `git init`, `git add .`, `git commit`, `git push`.

![Đưa mã nguồn lên GitHub](images/03-push-github.png)

## 8. Quá trình clone dự án

- **Ngày thực hiện:** [Điền ngày]
- **Mô tả thao tác:** Thực hiện clone repository về máy bằng `git clone <link-repo>` hoặc trực tiếp qua tính năng *Get from VCS* của Android Studio.

## 9. Quá trình mở và chạy trên Android Studio

- **Ngày thực hiện:** [Điền ngày]
- **Mô tả thao tác:** Mở dự án `VocabGo` bằng Android Studio, đồng bộ Gradle Sync thành công và chạy thử trên Emulator / điện thoại thật.

![Mở và build dự án trên Android Studio](images/04-android-studio-build.png)

## 10. Quá trình build APK

- **Ngày thực hiện:** [Điền ngày]
- **Mô tả thao tác:** Chạy lệnh `.\gradlew.bat assembleDebug` hoặc chọn **Build > Build Bundle(s) / APK(s) > Build APK(s)** để xuất file `app/build/outputs/apk/debug/app-debug.apk`.

## 11. Kết quả chạy thử trên điện thoại

- **Ngày thực hiện:** [Điền ngày]
- **Thiết bị thử nghiệm:** [Điền tên điện thoại / máy ảo và phiên bản Android]
- **Kết quả kiểm thử:** [Ghi nhận kết quả thực tế sau khi kiểm thử từng màn hình.]

![Ứng dụng chạy trên điện thoại](images/05-app-chay-tren-dien-thoai.png)

### Ảnh chụp các màn hình chức năng chính

- **Trang chủ (Dashboard):**
  ![Giao diện Trang chủ](images/06-giao-dien-trang-chu.png)
- **Học bằng Flashcard:**
  ![Giao diện Flashcard](images/07-giao-dien-flashcard.png)
- **Dịch câu & Phân tích ngữ pháp:**
  ![Giao diện Dịch câu](images/08-giao-dien-dich-cau.png)
- **Kiểm tra từ vựng (Quiz):**
  ![Giao diện Kiểm tra](images/09-giao-dien-kiem-tra.png)
- **Thống kê học tập:**
  ![Giao diện Thống kê](images/10-giao-dien-thong-ke.png)

## 12. Những khó khăn và hướng phát triển

### Khó khăn gặp phải
- [Ghi lại khó khăn thực tế khi cấu hình Gradle/JDK, kiểm thử TTS tiếng Trung hoặc xin quyền thông báo trên thiết bị của bạn.]

### Hướng phát triển trong tương lai
- Bổ sung thuật toán lặp lại ngắt quãng (Spaced Repetition – SM-2) nâng cao cho Flashcard.
- Hỗ trợ luyện viết nét chữ Hán (Stroke Order) trực tiếp trên màn hình cảm ứng.
- Đồng bộ dữ liệu học tập đa thiết bị qua tài khoản đám mây.
- Mở rộng bộ dữ liệu đầy đủ theo danh mục HSK 3.0 chính thức và thêm bài luyện nghe.
