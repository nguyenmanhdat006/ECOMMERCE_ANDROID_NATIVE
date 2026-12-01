# ShopEase – Ứng dụng thương mại điện tử Android

Ứng dụng bán quần áo, phụ kiện trên Android, viết bằng **Java + XML**, kiến trúc **MVVM**.
Backend là dự án Spring Boot riêng: `Ecommerce_BE`.

- Khách hàng: xem sản phẩm, tìm kiếm và lọc, giỏ hàng, đặt hàng (thanh toán khi nhận hàng), theo dõi đơn, đánh giá.
- Quản trị viên (tài khoản ADMIN): quản lý sản phẩm, ảnh, biến thể, kiểm duyệt đánh giá. Các mảng khác đang làm.

## Mục lục
1. [Công nghệ](#1-công-nghệ)
2. [Chạy dự án](#2-chạy-dự-án)
3. [Dữ liệu giả và backend thật](#3-dữ-liệu-giả-và-backend-thật)
4. [Tài khoản thử](#4-tài-khoản-thử)
5. [Cấu trúc thư mục](#5-cấu-trúc-thư-mục)
6. [Kiến trúc MVVM](#6-kiến-trúc-mvvm)
7. [Màn hình quản trị](#7-màn-hình-quản-trị)
8. [Quy trình làm việc với Git](#8-quy-trình-làm-việc-với-git)
9. [Tài liệu](#9-tài-liệu)

## 1. Công nghệ

| Mục | Dùng |
|---|---|
| Ngôn ngữ | Java, giao diện XML |
| SDK | minSdk 24, targetSdk 36, compileSdk 37 |
| Giao diện | Material 3, ViewBinding, RecyclerView, ViewPager2, SwipeRefreshLayout |
| Điều hướng | 1 Activity (`MainActivity`) + nhiều Fragment, Navigation Component |
| Kiến trúc | MVVM: ViewModel + LiveData, Repository |
| Gọi API | Retrofit 2, OkHttp, Gson |
| Ảnh | Glide |
| Lưu đăng nhập | SharedPreferences (`SessionManager`) |

Không dùng dependency injection (Hilt, Dagger) để code dễ đọc.

## 2. Chạy dự án

**Cần có:** Android Studio bản mới, JDK 17 trở lên, một máy ảo Android (ví dụ Pixel 6a).

1. Mở thư mục `Ecommerce_android` bằng Android Studio, đợi **Gradle Sync** xong.
2. Chọn máy ảo, bấm **Run**.

Chạy bằng dòng lệnh (Windows):
```powershell
.\gradlew.bat assembleDebug
```
File cài đặt nằm ở `app/build/outputs/apk/debug/app-debug.apk`.

**Máy ảo bị treo, màn hình đen, menu không hiện?** Vào **Device Manager → ⋮ → Edit → Show Advanced Settings → Graphics: Software**, rồi **Cold Boot Now**.

## 3. Dữ liệu giả và backend thật

Cấu hình nằm trong `app/build.gradle.kts`:

```kotlin
buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/\"")
buildConfigField("boolean", "USE_MOCK_DATA", "false")
```

| `USE_MOCK_DATA` | Nghĩa |
|---|---|
| `"true"` | Dùng dữ liệu giả trong app, **không cần backend** (cần Internet để hiện ảnh sản phẩm) |
| `"false"` | Gọi backend thật tại `BASE_URL` |

Đổi xong: **Sync Now** → **Run** lại → nên đăng xuất và đăng nhập lại.

> ⚠️ Trên `develop` luôn để `false`. Đổi sang `true` để làm giao diện thì **đừng commit file này**.

**Địa chỉ backend:**
- Máy ảo: giữ `http://10.0.2.2:8080/` (10.0.2.2 là máy tính nhìn từ máy ảo).
- Điện thoại thật: đổi thành IP máy tính, ví dụ `http://192.168.1.10:8080/`, hai máy chung Wi-Fi.

**Chạy backend** (trong thư mục `Ecommerce_BE`):
```powershell
$env:JAVA_TOOL_OPTIONS = "-Djdk.net.unixdomain.tmpdir=C:/Temp"
.\mvnw.cmd spring-boot:run
```

**Dữ liệu giả** nằm ở:
- `repository/MockDataSource.java`: sản phẩm, danh mục, thao tác quản trị sản phẩm. Ảnh sản phẩm lấy từ kho ảnh mẫu DummyJSON.
- `repository/MockStore.java`: tài khoản, giỏ hàng, đơn hàng, địa chỉ, đánh giá.

Dữ liệu giả chỉ nằm trong bộ nhớ: tắt app là về như ban đầu.

## 4. Tài khoản thử

| Chế độ | Khách hàng | Quản trị viên | Mật khẩu |
|---|---|---|---|
| Dữ liệu giả | `lan@example.com` | `admin@example.com` | `Test@12345` (hiện ngay dưới nút Đăng nhập) |
| Backend thật | `user@shopease.test` | `admin@shopease.test` | Giá trị `SEED_PASSWORD` trong `Ecommerce_BE/.env` |

Không ghi mật khẩu backend thật vào code hay tài liệu.

## 5. Cấu trúc thư mục

```
app/src/main/java/com/example/ecommerce/
├── EcommerceApp.java      Khởi tạo app (SessionManager...)
├── model/                 Dữ liệu: Product, Order, User, AdminModels...
├── service/               ApiService (danh sách API), RetrofitClient
├── repository/            Lấy dữ liệu: gọi API hoặc dữ liệu giả
├── viewmodel/             Giữ dữ liệu và xử lý cho từng màn
├── ui/
│   ├── MainActivity.java  Activity duy nhất, chứa thanh tab dưới
│   ├── common/            Thành phần dùng chung (AppToolbar, StateView, SearchHeader...)
│   ├── home/ category/ search/ product/ review/      Mua sắm
│   ├── cart/ checkout/ address/ order/                Giỏ hàng, đặt hàng
│   ├── auth/ account/                                  Đăng nhập, tài khoản
│   └── admin/             Quản trị (admin/product: quản lý sản phẩm)
└── util/                  Constants, SessionManager, Formatters, Resource...

app/src/main/res/
├── layout/                Giao diện XML của từng màn và từng ô
├── navigation/nav_graph.xml   Bản đồ tất cả màn hình
├── menu/                  Thanh tab dưới, menu sắp xếp
└── values/                Màu, chữ, kiểu (colors, strings, styles, themes)
```

## 6. Kiến trúc MVVM

```
Fragment  ──gọi hàm──►  ViewModel  ──gọi hàm──►  Repository  ──►  API hoặc dữ liệu giả
   ▲                        │                          │
   └──── LiveData đổi ◄─────┴──── callback trả về ◄────┘
```

| Lớp | Việc | Ví dụ |
|---|---|---|
| Fragment | Chỉ hiển thị và nhận thao tác | `HomeFragment` |
| ViewModel | Giữ dữ liệu, xử lý, không biết giao diện | `ProductListViewModel` |
| Repository | Biết lấy dữ liệu từ đâu | `ProductRepository` |

- Kết quả tải dữ liệu bọc trong `Resource<T>`: `LOADING`, `SUCCESS`, `ERROR`.
- Repository trả kết quả qua `RepositoryCallback` (`onSuccess`, `onError`).
- Truyền dữ liệu giữa các màn bằng `Bundle`, khóa khai báo trong `util/Constants.java`.

**Khuôn chung của một màn hình** (đọc `HomeFragment` làm mẫu):
```
onViewCreated → setup... (chuẩn bị giao diện) → observe (đăng ký nhận dữ liệu) → viewModel.load/start
```

## 7. Màn hình quản trị

- Đăng nhập bằng tài khoản ADMIN thì app tự mở màn **Quản trị**. Hoặc vào **tab Tài khoản → Trang quản trị**.
- Kiểm tra vai trò: `SessionManager.isAdmin()`.

| Ô trong menu | Mục | Người phụ trách | Trạng thái |
|---|---|---|---|
| Sản phẩm | B4 | Người 2 | Đã xong, đã nối API |
| Đơn hàng | B3 | Người 3 | Màn chờ |
| Kho nhập | B6 | Người 3 | Màn chờ |
| Danh mục | B5 | Người 1 | Màn chờ |
| Người dùng | B7 | Người 1 | Màn chờ |
| Dashboard | B2 | Làm sau | Màn chờ |

Kiểm duyệt đánh giá (B8): admin vào **Chi tiết sản phẩm → Xem tất cả đánh giá**, sẽ thấy nút **Xóa** ở mọi đánh giá.

**Gắn màn của bạn vào khung quản trị:**
1. Tạo Fragment trong `ui/admin/<tên mảng>/`.
2. Trong `nav_graph.xml`, tìm id màn của mình (ví dụ `adminOrdersFragment`), đổi `android:name` từ `AdminPlaceholderFragment` sang Fragment của mình, xóa hai thẻ `<argument>`.
3. Lưu, xóa xong muốn màn trước tự tải lại thì dùng `AdminNav.backWithChange(this)` và `AdminNav.onDataChanged(this, R.id.<màn này>, ...)`. Xem cách dùng trong `ui/admin/product/`.

## 8. Quy trình làm việc với Git

- Nhánh chính để làm việc: **`develop`**. `master` chỉ cập nhật từ `develop`.
- Mỗi chức năng một nhánh, tách từ `develop` mới nhất:
  ```powershell
  git switch develop
  git pull
  git switch -c feat/ten-chuc-nang
  ```
- Mỗi phần nhỏ một commit, ví dụ `feat(admin): B4.1 danh sach san pham`.
- Tạo Pull Request vào **`develop`**. Trước khi bấm **Create pull request**, kiểm tra dòng trên cùng là `base: develop`, không phải `master`.
- Khi `pull --rebase` hoặc merge bị **conflict**: xem kỹ cả hai phía, đừng chọn bừa một bên.
- Không commit: `local.properties`, `app/build.gradle.kts` khi đang bật dữ liệu giả, file ghi chú cá nhân.

## 9. Tài liệu

| File | Nội dung |
|---|---|
| `docs/CONG_VIEC_TUNG_NGUOI.md` | Danh sách việc của từng người (đã làm, chưa làm) |
| `docs/PHAN_CONG.xlsx` | Bảng phân công theo module |
| `docs/THIET_KE_GIAO_DIEN.pptx` | Thiết kế giao diện tất cả màn hình (mở được bằng Canva, PowerPoint) |
| `docs/COMPONENTS.md` | Các thành phần giao diện dùng chung |
| `docs/ui-mockups.html` | Bản phác giao diện các màn khách hàng |
| `Ecommerce_BE/docs/API_CONTRACT.md` | Mô tả API của backend |
