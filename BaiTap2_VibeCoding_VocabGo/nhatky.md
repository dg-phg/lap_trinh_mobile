# Nhật ký thực hiện dự án VocabGo – Chinese Vocabulary Learning

- **Sinh viên thực hiện:** Dương Thị Anh Phương
- **Mã sinh viên:** `K235480106056`
- **Lớp:** `K59KTP` (Nhóm học phần `59KMT`)
- **Trường:** Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên
- **Ứng dụng:** **VocabGo – Chinese Vocabulary Learning** (Học tiếng Trung Giản thể HSK 1–6)
- **Thời gian thực hiện:** 29/12/2026
- **Link repository GitHub:** https://github.com/dg-phg/lap_trinh_mobile

---

## 1. Ý tưởng xây dựng ứng dụng VocabGo

Xuất phát từ nhu cầu tự học tiếng Trung Giản thể phổ thông (HSK 1–6 chuẩn 3.0) của người Việt Nam, em lựa chọn xây dựng ứng dụng **VocabGo** giúp quản lý kho từ vựng đồ sộ (~5.600+ từ đầy đủ chữ Hán Giản thể, Pinyin có dấu thanh, nghĩa tiếng Việt, từ loại và câu ví dụ), học bằng Flashcard 3D theo từng trình độ, luyện trắc nghiệm theo HSK 1–6, dịch câu Trung – Việt kèm nhập giọng nói (Mic) & phân tích ngữ pháp, cùng tiện ích **Ghi chú từ mới chạy ngầm ngoài màn hình chính điện thoại**.

## 2. Mục tiêu và đối tượng sử dụng

- **Đối tượng sử dụng:** Người Việt Nam học tiếng Trung Giản thể từ cơ bản đến nâng cao (đặc biệt là người ôn thi HSK 1–6 chuẩn 3.0).
- **Mục tiêu:** Xây dựng ứng dụng Android chạy thực tế trên điện thoại bằng Kotlin + Jetpack Compose + Material 3 + Room Database theo kiến trúc MVVM, có dữ liệu học tập đầy đủ hoạt động ngoại tuyến không cần đăng nhập.

## 3. Các chức năng đã xác định và hoàn thiện

1. **Màn hình khởi động (Splash Screen)** và **Trang chủ (Dashboard)** thống kê số liệu thực tế từ Room Database, hiển thị lộ trình **HSK 1 – HSK 6** bấm vào học Flashcard ngay kèm biểu đồ học tập 7 ngày (Compose Canvas).
2. **Quản lý kho từ vựng (~5.667 từ Tiếng Trung Giản thể HSK 1–6):** thêm, sửa, xóa, tìm kiếm, lọc theo HSK/chủ đề/yêu thích, nghe phát âm và ghim từ ra màn hình chính.
3. **Học bằng Flashcard 3D:** lật thẻ 2 mặt mượt mà, lọc theo trình độ HSK hoặc chủ đề, ưu tiên từ chưa nhớ, lưu tiến độ vào Room Database.
4. **Kiểm tra từ vựng (Quiz):** chọn trình độ **HSK 1–6** hoặc **Trộn lẫn**, 4 dạng câu hỏi trắc nghiệm, giải thích đáp án và lưu lịch sử điểm số.
5. **Dịch thuật & Phân tích câu:** dịch hai chiều Trung ↔ Việt (hỗ trợ cả Dịch nhanh Online và Từ điển Offline thông minh), **nhập bằng giọng nói (Micro)**, tách từ & nhận diện ngữ pháp, lưu câu dịch.
6. **Tiện ích Ghi chú từ mới ngoài màn hình chính (Home Screen Widget):** chạy ngầm tự cập nhật từ mới Giản thể, cho phép bấm *Từ khác* hoặc *Đã nhớ* ngay ngoài màn hình chính không cần mở app.
7. **Cá nhân & Cài đặt:** tùy chỉnh tên hiển thị, mục tiêu từ/ngày, cấp độ HSK, nhắc nhở học hằng ngày bằng `AlarmManager` + Notification, bật/tắt âm thanh TTS và Chế độ tối (Dark Mode).

## 4. Quá trình sử dụng AI để xây dựng prompt

Em sử dụng ChatGPT để phân tích ý tưởng, hoàn thiện yêu cầu giao diện pastel, kiến trúc MVVM, cơ sở dữ liệu Room 8 bảng và cấu trúc prompt chi tiết dùng cho Google AI Studio.

![Xây dựng và tinh chỉnh prompt trên ChatGPT](images/01-y-tuong-prompt.png)

## 5. Quá trình tạo mã nguồn bằng Google AI Studio

Sau khi hoàn thiện prompt, em dán toàn bộ yêu cầu vào **Google AI Studio** (đăng nhập bằng tài khoản sinh viên `k235480106056@tnut.edu.vn`) để sinh cấu trúc thư mục, cấu hình Gradle và toàn bộ các module Kotlin (Room Database, ViewModel, Jetpack Compose UI, Translation, Speech, Notification).

![Đưa prompt hoàn chỉnh vào Google AI Studio](images/02-aistudio-prompt.png)

![Google AI Studio sinh cấu trúc thư mục và cấu hình Gradle](images/03-aistudio-sinh-code.png)

![Google AI Studio sinh các file mã nguồn Kotlin theo kiến trúc MVVM](images/04-aistudio-files.png)

## 6. Quá trình kiểm tra, nâng cấp và chỉnh sửa mã nguồn

Trong quá trình rà soát và kiểm thử thực tế, em đã kiểm tra và nâng cấp thêm các hạng mục quan trọng:
- Nạp trực tiếp kho từ vựng từ bộ giáo trình tiếng Trung cá nhân (HSK 1–4) kết hợp chuẩn **HSK 3.0 (HSK 1–6)** lên hơn **5.600 từ Tiếng Trung Giản thể** trong `app/src/main/assets/vocab_seed.json`, nạp 1 lần duy nhất trong transaction SQLite.
- Thêm danh sách 6 trình độ **HSK 1 – Hán ngữ 1** đến **HSK 6 – Hán ngữ 6** có vòng tròn tiến độ ngay trên Trang chủ để mở thẳng Flashcard theo từng trình độ.
- Nâng cấp chức năng Dịch câu linh hoạt (Dịch nhanh Online + Từ điển Offline tách từ tự động + nhận diện 15 mẫu ngữ pháp + nút **Micro nhập giọng nói**).
- Bổ sung lọc chọn **HSK 1–6 hoặc Trộn lẫn** trong Kiểm tra từ vựng (Quiz).
- Bổ sung **Tiện ích Ghi chú từ mới ngoài màn hình chính** (`VocabNoteWidgetProvider`) hoạt động chạy ngầm.
- Rà soát biên dịch Gradle (`assembleDebug`) và Android Lint (`lintDebug`) đạt **0 lỗi, 0 cảnh báo**.

## 7. Quá trình đưa mã nguồn lên GitHub

Tạo `.gitignore` chặn các file cục bộ (`local.properties`, `build/`, `.gradle/`, `.idea/`), cấu hình GitHub Actions tự build APK (`.github/workflows/build-apk.yml`) và đẩy toàn bộ mã nguồn lên repository Public: https://github.com/dg-phg/lap_trinh_mobile.

## 8. Quá trình clone và mở dự án trên Android Studio

Clone/mở dự án `VocabGo` trên **Android Studio**, thực hiện Gradle Sync thành công và biên dịch xuất file `app-debug.apk` (kích thước 16.6 MB).

![Mở dự án VocabGo và kiểm tra file app-debug.apk trên Android Studio](images/05-android-studio-apk.png)

## 9. Kết quả chạy thử thực tế trên điện thoại Android

Cài đặt file `app-debug.apk` trực tiếp lên điện thoại Android thật và kiểm thử toàn bộ các chức năng chính:

### 9.1. Tiện ích Ghi chú từ mới tiếng Trung Giản thể ngoài màn hình chính
Widget hiển thị trực tiếp từ vựng Giản thể (*过去 – guòqù – Quá khứ, đã qua*) kèm câu ví dụ và 2 nút *Từ khác* / *Đã nhớ* hoạt động ngay ngoài màn hình chính mà không cần mở app.

![Tiện ích ghi chú từ mới VocabGo ngoài màn hình chính](images/06-widget-man-hinh-chinh.jpg)

### 9.2. Trang chủ (Dashboard), Lộ trình HSK 1–6 & Biểu đồ học tập 7 ngày

![Giao diện Trang chủ Dashboard và lộ trình HSK 1-6](images/07-giao-dien-trang-chu.jpg)

![Biểu đồ học tập 7 ngày và danh sách chủ đề đang học](images/08-bieu-do-va-chu-de.jpg)

### 9.3. Kho từ vựng Tiếng Trung Giản thể & Học bằng Flashcard 3D

![Kho từ vựng Tiếng Trung Giản thể tìm kiếm và lọc HSK](images/09-kho-tu-vung.jpg)

![Học từ vựng bằng Flashcard lật 3D](images/10-giao-dien-flashcard.jpg)

### 9.4. Dịch thuật, Phân tích câu & Nhập giọng nói (Micro)

![Giao diện Dịch thuật và Phân tích câu hai chiều](images/11-giao-dien-dich-cau.jpg)

![Nhập câu tiếng Trung bằng giọng nói qua Micro](images/12-nhap-giong-noi-mic.jpg)

### 9.5. Cá nhân, Ghim tiện ích & Cài đặt nhắc nhở hằng ngày

![Màn hình Cá nhân và lối tắt ghim ghi chú ra màn hình chính](images/13-ca-nhan-tien-ich.jpg)

![Cài đặt cấp độ HSK, nhắc nhở hằng ngày, phát âm TTS và Dark Mode](images/14-cai-dat-nhac-nho.jpg)

## 10. Những khó khăn gặp phải và hướng phát triển

### Khó khăn gặp phải và cách khắc phục
- **Nhập giọng nói (Micro) trên điện thoại Android:** Khi thử nghiệm ban đầu, thiết bị chưa cài gói *Speech Recognition & Synthesis from Google* nên chưa mở được hộp thoại nhận dạng giọng nói. Em đã bổ sung khai báo `<queries>` cho Android 11+, thêm cơ chế dự phòng `SpeechRecognizer` trực tiếp trong app, đồng thời cài gói dịch vụ giọng nói của Google trên điện thoại để tính năng hoạt động ổn định.
- **Tối ưu hiệu năng nạp hơn 5.600 từ vựng:** Đã đóng gói dữ liệu thành `assets/vocab_seed.json` và nạp trong 1 transaction Room duy nhất để ứng dụng mở nhanh và mượt.

### Hướng phát triển trong tương lai
- Bổ sung thuật toán lặp lại ngắt quãng (Spaced Repetition – SM-2) nâng cao cho Flashcard.
- Hỗ trợ luyện viết thứ tự nét chữ Hán Giản thể (Stroke Order) trực tiếp trên màn hình cảm ứng.
- Đồng bộ tiến độ học tập qua tài khoản đám mây để học trên nhiều thiết bị.
