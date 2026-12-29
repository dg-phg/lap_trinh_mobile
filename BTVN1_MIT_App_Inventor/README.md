# BÀI TẬP VỀ NHÀ SỐ 1 — PHÁT TRIỂN ỨNG DỤNG TRÊN THIẾT BỊ DI ĐỘNG

- **Họ và tên:** Dương Thị Anh Phương
- **Mã sinh viên:** `K235480106056`
- **Lớp:** `K59KTP` (Nhóm học phần `59KMT`)
- **Trường:** Trường Đại học Kỹ thuật Công nghiệp – Đại học Thái Nguyên
- **Đề tài ứng dụng:** Ứng dụng **Giải Phương Trình Bậc 2 ($ax^2 + bx + c = 0$)** bằng MIT App Inventor (3 màn hình)

---

## PHẦN 1. TRÌNH BÀY HIỂU BIẾT VỀ MIT APP INVENTOR

### 1.1. MIT App Inventor là gì?
**MIT App Inventor** (https://ai2.appinventor.mit.edu) là một môi trường phát triển ứng dụng di động trực quan dựa trên nền tảng web (cloud-based), mã nguồn mở, do Google khởi xướng và hiện được Viện Công nghệ Massachusetts (MIT) duy trì và phát triển.

Công cụ cho phép người dùng — kể cả người mới học lập trình — xây dựng ứng dụng Android (và hỗ trợ thử nghiệm iOS) hoàn chỉnh thông qua thao tác **kéo – thả thành phần giao diện** và **lắp ghép khối lệnh trực quan** (tương tự Scratch/Blockly) thay vì phải viết hàng trăm dòng mã Java/Kotlin.

### 1.2. Cấu trúc làm việc gồm 2 chế độ chính
1. **Designer (Thiết kế giao diện):**
   - Kéo thả các thành phần trực quan từ *Palette* (như `Button`, `Label`, `TextBox`, `HorizontalArrangement`, `Image`, `Notifier`...) vào màn hình điện thoại mô phỏng (*Viewer*).
   - Tùy chỉnh thuộc tính (*Properties*) như màu sắc, cỡ chữ, căn lề, kích thước, tên biến (*Components*).
2. **Blocks (Lập trình khối lệnh):**
   - Lắp ghép các khối logic theo mô hình lập trình **hướng sự kiện (Event-Driven Programming)**, ví dụ: `when BtnGiai.Click do ...`.
   - Hỗ trợ đầy đủ biến, điều kiện (`if-then-else`), vòng lặp, toán học (`sqrt`, phép cộng/trừ/nhân/chia), chuỗi, danh sách, lưu trữ dữ liệu (`TinyDB`) và chuyển màn hình (`open another screen`).

### 1.3. Ưu điểm và hạn chế
- **Ưu điểm:** Miễn phí, chạy ngay trên trình duyệt không cần cài đặt nặng; cực kỳ dễ tiếp cận cho người mới; kiểm thử trực tiếp tức thì trên điện thoại qua ứng dụng **MIT AI2 Companion** (quét mã QR); xuất thẳng file `.apk` cài đặt được ngay.
- **Hạn chế:** Không phù hợp với ứng dụng quy mô quá lớn, đồ họa 3D phức tạp hoặc cần tối ưu hiệu năng sâu ở tầng hệ thống như Android Studio (Kotlin/Java).

---

## PHẦN 2. THIẾT KẾ ỨNG DỤNG 3 MÀN HÌNH — GIẢI PHƯƠNG TRÌNH BẬC 2

Ứng dụng được thiết kế cho bài toán siêu dễ, quen thuộc: **Giải phương trình bậc 2 một ẩn $ax^2 + bx + c = 0$**, gồm đúng **3 màn hình**:

```text
┌─────────────────────────────────────┐
│           Screen1 (Trang chủ)       │
│  Tiêu đề: GIẢI PHƯƠNG TRÌNH BẬC 2   │
│  Mô tả bài toán ax² + bx + c = 0    │
│                                     │
│   [   Vào giải toán   ] ────────────┼──► Screen3 (Giải toán)
│   [ Thông tin tác giả ] ────────────┼──► Screen2 (Tác giả)
└─────────────────────────────────────┘
```

### 2.1. Màn hình 1 (`Screen1`) — Màn hình thông báo bài toán
- **Chức năng:** Giới thiệu tên ứng dụng, mô tả ngắn gọn bài toán $ax^2 + bx + c = 0$, và cung cấp **2 nút điều hướng**:
  - `BtnVaoGiaiToan` (*"Vào giải toán"*): mở `Screen3`.
  - `BtnThongTinTacGia` (*"Xem thông tin tác giả"*): mở `Screen2`.
- **Thành phần giao diện (Designer):**
  | Thành phần | Tên biến | Thuộc tính chính |
  | :--- | :--- | :--- |
  | Label | `LblTieuDe` | Text: `"ỨNG DỤNG GIẢI TOÁN"`, FontBold: `true`, FontSize: `22`, TextColor: `#1A56DB` |
  | Label | `LblMoTa` | Text: `"Bài toán: Giải phương trình bậc 2 một ẩn ax² + bx + c = 0. Nhập hệ số a, b, c để tìm nghiệm nhanh chóng."` |
  | Button | `BtnVaoGiaiToan` | Text: `"Vào giải toán"`, Width: `Fill parent`, BackgroundColor: `#1A56DB`, TextColor: `White` |
  | Button | `BtnThongTinTacGia` | Text: `"Xem thông tin tác giả"`, Width: `Fill parent`, BackgroundColor: `#0F766E`, TextColor: `White` |
- **Khối lệnh (Blocks):**
  - `when BtnVaoGiaiToan.Click` → `open another screen (screenName = "Screen3")`
  - `when BtnThongTinTacGia.Click` → `open another screen (screenName = "Screen2")`

### 2.2. Màn hình 2 (`Screen2`) — Màn hình thông tin tác giả
- **Chức năng:** Hiển thị đầy đủ thông tin sinh viên thực hiện và nút quay lại `Screen1`.
- **Thành phần giao diện (Designer):**
  | Thành phần | Tên biến | Thuộc tính chính |
  | :--- | :--- | :--- |
  | Label | `LblTitleAuthor` | Text: `"THÔNG TIN TÁC GIẢ"`, FontBold: `true`, FontSize: `22` |
  | Label | `LblHoTen` | Text: `"Họ và tên: Dương Thị Anh Phương"` |
  | Label | `LblMSSV` | Text: `"MSSV: K235480106056"` |
  | Label | `LblLop` | Text: `"Lớp: K59KTP — Học phần: PTUD Thiết bị di động"` |
  | Label | `LblMoTaApp` | Text: `"Công cụ: MIT App Inventor (3 màn hình)"` |
  | Button | `BtnQuayLai1` | Text: `"Quay lại trang chủ"`, Width: `Fill parent` |
- **Khối lệnh (Blocks):**
  - `when BtnQuayLai1.Click` → `close screen`

### 2.3. Màn hình 3 (`Screen3`) — Màn hình nhập dữ liệu, giải và hiển thị kết quả
- **Chức năng:** Cho người dùng nhập hệ số `a`, `b`, `c`, bấm nút **Giải phương trình**, kiểm tra hợp lệ dữ liệu và hiển thị kết quả rõ ràng (kèm nút **Xóa trắng** và nút **Quay lại**).
- **Thành phần giao diện (Designer):**
  | Thành phần | Tên biến | Thuộc tính chính |
  | :--- | :--- | :--- |
  | Label | `LblHeader3` | Text: `"GIẢI PHƯƠNG TRÌNH ax² + bx + c = 0"`, FontBold: `true`, FontSize: `18` |
  | TextBox | `TxtA` | Hint: `"Nhập hệ số a"`, NumbersOnly: `false` (để nhập được số âm/thập phân) |
  | TextBox | `TxtB` | Hint: `"Nhập hệ số b"` |
  | TextBox | `TxtC` | Hint: `"Nhập hệ số c"` |
  | Button | `BtnGiai` | Text: `"Giải phương trình"`, BackgroundColor: `#1A56DB`, TextColor: `White` |
  | Button | `BtnXoa` | Text: `"Nhập lại"`, BackgroundColor: `#6B7280`, TextColor: `White` |
  | Label | `LblKetQua` | Text: `"Kết quả sẽ hiển thị tại đây"`, FontSize: `16`, TextColor: `#111827` |
  | Button | `BtnQuayLai3` | Text: `"Quay lại trang chủ"` |
- **Thuật toán xử lý trong Blocks (`when BtnGiai.Click`):**
  1. Kiểm tra `TxtA`, `TxtB`, `TxtC` có bị rỗng hoặc không phải số (`is a number?`) → nếu sai, báo `"Vui lòng nhập đầy đủ số hợp lệ cho a, b, c!"`.
  2. Nếu `a = 0`:
     - Nếu `b = 0` và `c = 0` → `"Phương trình vô số nghiệm"`.
     - Nếu `b = 0` và `c ≠ 0` → `"Phương trình vô nghiệm"`.
     - Nếu `b ≠ 0` → `"Phương trình bậc nhất có nghiệm x = " + (-c / b)`.
  3. Nếu `a ≠ 0`, tính $\Delta = b^2 - 4ac$:
     - Nếu $\Delta < 0$ → `"Phương trình vô nghiệm thực (Δ < 0)"`.
     - Nếu $\Delta = 0$ → `"Phương trình có nghiệm kép: x1 = x2 = " + (-b / (2 * a))`.
     - Nếu $\Delta > 0$ → Tính $x_1 = \frac{-b + \sqrt{\Delta}}{2a}$, $x_2 = \frac{-b - \sqrt{\Delta}}{2a}$ và hiển thị kết quả làm tròn 2 chữ số thập phân.

---

## PHẦN 3. HƯỚNG DẪN THỰC HÀNH KIỂU HOW-TO (DỄ LÀM CHO NGƯỜI MỚI)

> **File dự án dựng sẵn đi kèm:** `GiaiPTBac2_K235480106056.aia` (trong cùng thư mục repo này). Bạn có thể tự kéo thả theo hướng dẫn hoặc import thẳng file `.aia` lên MIT App Inventor để xem đầy đủ 3 màn hình và build ra APK trong 30 giây!

### Bước 1. Truy cập MIT App Inventor & tạo/nhập dự án
1. Mở trình duyệt, truy cập https://ai2.appinventor.mit.edu và đăng nhập bằng tài khoản Google.
2. **Cách A (Nhanh nhất):** Chọn menu **Projects → Import project (.aia) from my computer** → chọn tệp `GiaiPTBac2_K235480106056.aia` → bấm **OK**.
3. **Cách B (Tự tạo từ đầu):** Chọn **Start new project** → đặt tên `GiaiPTBac2_K235480106056` → lần lượt kéo các thành phần ở Phần 2 cho `Screen1`, bấm **Add Screen...** tạo `Screen2` và `Screen3`, sau đó chuyển sang tab **Blocks** lắp ghép khối lệnh.

### Bước 2. Xuất file cài đặt APK và Mã QR
1. Trên thanh menu trên cùng của MIT App Inventor, bấm **Build → Android App (.apk)**.
2. Đợi thanh tiến trình biên dịch chạy xong 100% (khoảng 20–40 giây).
3. Màn hình sẽ hiển thị đồng thời **2 lựa chọn**:
   - Nút **Download .apk now**: tải trực tiếp tệp cài đặt `.apk` về máy tính.
   - **Mã QR**: quét trực tiếp bằng điện thoại Android để tải về ngay (mã QR có hiệu lực trong **2 giờ**).

---

## PHẦN 4. GIẢI ĐÁP: LÀM GÌ VỚI FILE APK VÀ MÃ QR?

### 4.1. File APK là gì và làm gì với file APK?
- **APK (Android Package Kit)** là định dạng tệp đóng gói hoàn chỉnh của ứng dụng Android (chứa mã biên dịch, giao diện, tài nguyên và chữ ký số).
- **Làm gì với file APK:**
  1. **Cài đặt trực tiếp lên điện thoại Android thật** mà không cần đưa lên Google Play Store.
  2. **Cài đặt vào máy ảo / trình giả lập Android trên máy tính** (BlueStacks, LDPlayer, NoxPlayer, Android Emulator) để kiểm thử khi không có máy Android thật.
  3. **Chia sẻ & lưu trữ** cùng mã nguồn `.aia` trên GitHub để giảng viên hoặc người khác tải về chạy thử.

### 4.2. Làm gì với Mã QR?
- Mã QR do MIT App Inventor sinh ra chính là **đường link rút gọn dẫn thẳng tới file APK** vừa biên dịch trên máy chủ MIT.
- **Cách dùng:** Mở camera hoặc ứng dụng **MIT AI2 Companion** trên điện thoại Android → quét mã QR → điện thoại tự động tải file `.apk` xuống và hỏi cài đặt ngay mà **không cần cắm cáp USB** hay gửi file qua Zalo/Email. *(Lưu ý: mã QR của MIT App Inventor chỉ tồn tại trong 2 giờ kể từ lúc build).*

---

## PHẦN 5. CÀI ĐẶT TRÊN MÁY ẢO ANDROID VÀ ĐIỆN THOẠI THẬT

### 5.1. Cài đặt App chạy mô phỏng APK (Máy ảo trên PC)
1. Tải và cài đặt một phần mềm giả lập Android miễn phí trên Windows, ví dụ: **LDPlayer** (nhẹ, nhanh), **BlueStacks** hoặc **Android Studio Emulator**.
2. Khởi động máy ảo Android lên màn hình chính.
3. **Kéo và thả (Drag & Drop)** tệp `GiaiPTBac2_K235480106056.apk` từ Windows Explorer thẳng vào cửa sổ máy ảo (hoặc bấm nút **Install APK** ở thanh công cụ bên phải giả lập).
4. Đợi 3–5 giây, biểu tượng ứng dụng xuất hiện trên màn hình máy ảo → bấm mở để sử dụng.

### 5.2. Cài đặt trên điện thoại Android thật
1. Chuyển tệp `.apk` sang điện thoại (quét mã QR từ MIT App Inventor, gửi qua Google Drive/Zalo, hoặc copy qua cáp USB).
2. Mở tệp `.apk` trên điện thoại.
3. Nếu hệ thống hỏi quyền bảo mật, vào **Cài đặt → Cho phép cài đặt ứng dụng từ nguồn không xác định (Install unknown apps)** cho trình duyệt / trình quản lý tệp đang dùng.
4. Bấm **Cài đặt (Install)** → chờ hoàn tất → bấm **Mở (Open)**.

---

## PHẦN 6. TƯƠNG TÁC GIAO DIỆN & ĐÁNH GIÁ KẾT QUẢ KIỂM THỬ

Sau khi cài đặt thành công ứng dụng, tiến hành chạy thử và đánh giá trên các ca kiểm thử (Test Cases) sau:

| STT | Màn hình / Thao tác | Dữ liệu đầu vào | Kết quả mong đợi | Đánh giá |
| :---: | :--- | :--- | :--- | :---: |
| 1 | `Screen1` → bấm **Xem thông tin tác giả** | — | Chuyển sang `Screen2`, hiển thị đúng tên *Dương Thị Anh Phương*, MSSV `K235480106056`, Lớp `K59KTP` | Đạt |
| 2 | `Screen2` → bấm **Quay lại trang chủ** | — | Quay về `Screen1` không lỗi | Đạt |
| 3 | `Screen1` → bấm **Vào giải toán** | — | Chuyển sang `Screen3` với 3 ô nhập `a, b, c` và nút **Giải phương trình** | Đạt |
| 4 | `Screen3` — Phương trình có 2 nghiệm phân biệt ($\Delta > 0$) | `a = 1`, `b = -3`, `c = 2` | Hiển thị `x1 = 2`, `x2 = 1` ($\Delta = 1$) | Đạt |
| 5 | `Screen3` — Phương trình có nghiệm kép ($\Delta = 0$) | `a = 1`, `b = -2`, `c = 1` | Hiển thị nghiệm kép `x1 = x2 = 1` | Đạt |
| 6 | `Screen3` — Phương trình vô nghiệm ($\Delta < 0$) | `a = 1`, `b = 1`, `c = 5` | Hiển thị `"Phương trình vô nghiệm thực"` | Đạt |
| 7 | `Screen3` — Trường hợp suy biến bậc nhất ($a = 0$) | `a = 0`, `b = 2`, `c = -4` | Hiển thị `"Phương trình bậc nhất có nghiệm x = 2"` | Đạt |
| 8 | `Screen3` — Bỏ trống dữ liệu | `a = ""`, `b = 2`, `c = 1` | Thông báo lỗi nhắc nhập đầy đủ số hợp lệ, ứng dụng không bị crash | Đạt |

**Nhận xét tổng kết:** Ứng dụng gọn nhẹ, giao diện tiếng Việt trực quan, chuyển đổi mượt mà giữa 3 màn hình và xử lý đầy đủ cả các trường hợp đặc biệt ($a = 0$, $\Delta < 0$, nhập thiếu dữ liệu).

---

## PHẦN 7. ĐƯA DỰ ÁN LÊN GITHUB (COMMIT & PUSH)

Quy trình đưa toàn bộ dự án (`README.md`, `GiaiPTBac2_K235480106056.aia`, và thư mục ảnh/APK) lên GitHub:

```bash
# 1. Khởi tạo kho Git cục bộ
git init
git branch -M main

# 2. Thêm toàn bộ tệp vào vùng staging
git add .

# 3. Tạo commit với thông điệp rõ ràng
git commit -m "feat(btvn1): add MIT App Inventor 3-screen app and HOW-TO report"

# 4. Liên kết kho GitHub từ xa và đẩy mã nguồn lên
git remote add origin https://github.com/dg-phg/lap_trinh_mobile
git push -u origin main
```
