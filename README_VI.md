# Hệ Thống Bán Kính Mắt Trực Tuyến

## 1. Giới thiệu

**Hệ Thống Bán Kính Mắt Trực Tuyến** là một ứng dụng web full-stack được phát triển cho đồ án học thuật.  
Mục tiêu của hệ thống là hỗ trợ khách hàng mua kính mắt online một cách linh hoạt và thuận tiện hơn, đặc biệt trong các tình huống sau:

- mua kính có sẵn
- đặt trước các mẫu đang hết hàng
- đặt kính theo toa với tròng kính tùy chỉnh
- nhận hỗ trợ xử lý đơn hàng từ nhân viên
- quản lý đóng gói, lắp tròng và giao vận
- quản lý sản phẩm, quy định nghiệp vụ, giá bán, combo, khuyến mãi và người dùng

Hệ thống được thiết kế để **chạy local toàn bộ**, bao gồm:

- **Frontend** cho khách hàng và các vai trò nội bộ
- **Backend REST API**
- **Cơ sở dữ liệu PostgreSQL**
- **Hỗ trợ upload file local**
- **Phân quyền theo vai trò**
- **Quy trình xử lý đơn hàng đầu-cuối**

---

## Trạng thái triển khai (MVP so với phạm vi mục tiêu)

Repository hiện tại đang cung cấp **MVP backend chạy được** với các luồng cốt lõi đã hoàn thiện và build thành công.

- Đã triển khai và xác nhận build ở backend:
  - Auth, category, product listing/detail, address, prescription, cart, checkout, lịch sử đơn
  - Staff order processing endpoints
  - Manager promotion endpoints và dashboard endpoint
  - Admin user management endpoints
- Trạng thái frontend hiện tại:
  - Có các trang luồng khách hàng và staff cơ bản
  - Một số trang manager/admin vẫn ở mức scaffold UI và đang được nối API dần

Các phần mô tả bên dưới là **phạm vi mục tiêu của đồ án**, còn phần trạng thái MVP ở trên phản ánh đúng snapshot implementation hiện tại trong codebase.

---

## 2. Bài toán thực tế

Việc mua kính trực tiếp tại cửa hàng thường gây bất tiện vì khách hàng có thể phải:

- mất thời gian di chuyển
- chờ tư vấn và hỗ trợ
- gặp giới hạn về số lượng mẫu tại một cửa hàng
- khó so sánh gọng, loại tròng và giá giữa nhiều nơi
- gặp khó khăn khi bận rộn hoặc ở xa

Để giải quyết những vấn đề đó, project này xây dựng một nền tảng online cho phép khách hàng duyệt kính, so sánh lựa chọn, đặt nhiều loại đơn hàng khác nhau và nhận hỗ trợ đối với các đơn có toa kính hay yêu cầu xử lý đặc biệt.

---

## 3. Mục tiêu của project

Mục tiêu của ứng dụng là xây dựng một hệ thống bán kính mắt trực tuyến và quản lý đơn hàng hoàn chỉnh, hỗ trợ:

- duyệt sản phẩm kính, tròng và các dịch vụ liên quan
- xem chi tiết sản phẩm với nội dung trực quan
- giỏ hàng, checkout và thanh toán
- xử lý nhiều loại đơn hàng khác nhau
- gửi và xét duyệt toa kính
- hỗ trợ khách hàng và xử lý khiếu nại
- vận hành nội bộ cho đóng gói, cập nhật kho và lắp tròng
- quản trị kinh doanh cho sản phẩm, giá, khuyến mãi và quy định
- cấu hình và quản trị hệ thống

---

## 4. Vai trò nghiệp vụ

Hệ thống hỗ trợ các actor sau:

- **Khách hàng**
- **Nhân viên Sales / Hỗ trợ**
- **Nhân viên Vận hành**
- **Quản lý**
- **Quản trị hệ thống**

---

## 5. Phạm vi chức năng chính

## 5.1. Chức năng dành cho Khách hàng

Phía khách hàng của ứng dụng hỗ trợ:

- xem danh mục sản phẩm
- lọc và tìm kiếm kính mắt, lens và các dịch vụ liên quan
- xem chi tiết sản phẩm như:
  - kiểu gọng
  - kích thước
  - màu sắc
  - giá
  - hình ảnh sản phẩm
  - hiển thị 2D / 3D nếu có triển khai
- đặt hàng theo nhiều loại đơn:
  - đơn có sẵn
  - đơn đặt trước
  - đơn kính theo toa
- quản lý giỏ hàng
- checkout và thanh toán
- quản lý tài khoản cá nhân
- xem lịch sử đơn hàng
- tạo yêu cầu đổi / trả

### Các loại đơn hàng hỗ trợ

#### 1. Đơn có sẵn
Khách hàng mua sản phẩm đang còn hàng trong kho.

#### 2. Đơn đặt trước
Khách hàng đặt mua sản phẩm đang hết hàng.

#### 3. Đơn kính theo toa
Khách hàng chọn gọng và yêu cầu lắp tròng theo thông tin toa kính.

Đối với đơn kính theo toa, khách hàng có thể:
- nhập thông số mắt thủ công
- upload file toa kính
- chọn đồng thời gọng và loại tròng

---

## 5.2. Chức năng dành cho Nhân viên Sales / Hỗ trợ

Phía Sales / Hỗ trợ hỗ trợ:

- tiếp nhận và xử lý đơn hàng của khách
- kiểm tra các đơn có liên quan đến toa kính
- liên hệ khách hàng để yêu cầu điều chỉnh hoặc bổ sung thông tin toa kính
- xác nhận đơn hàng
- chuyển đơn đã xác nhận cho Nhân viên Vận hành để:
  - giao vận
  - lắp tròng
  - gia công / xử lý
- xử lý đơn pre-order
- xử lý các vấn đề của khách như:
  - đổi hàng
  - trả hàng
  - bảo hành
  - hoàn tiền

---

## 5.3. Chức năng dành cho Nhân viên Vận hành

Phía Vận hành hỗ trợ:

- đóng gói đơn hàng
- tạo vận đơn
- cập nhật mã và thông tin tracking
- đối với đơn pre-order:
  - nhận hàng về kho
  - cập nhật tồn kho
  - đóng gói và giao hàng sau khi có hàng
- đối với đơn kính theo toa:
  - lắp tròng và xử lý gia công theo yêu cầu
  - hoàn tất các thao tác vận hành cho đơn prescription
- cập nhật trạng thái xử lý của từng loại đơn hàng

---

## 5.4. Chức năng dành cho Quản lý

Phía Quản lý hỗ trợ:

- quản lý các quy định và chính sách nghiệp vụ liên quan đến:
  - mua hàng
  - đổi hàng
  - trả hàng
  - bảo hành
- quản lý sản phẩm và các thuộc tính của sản phẩm
- quản lý gọng, tròng, dịch vụ và các gói kết hợp
- quản lý giá cho:
  - gọng
  - tròng
  - dịch vụ
  - combo gọng + tròng
- quản lý khuyến mãi
- quản lý người dùng nội bộ tham gia vận hành nghiệp vụ
- theo dõi doanh thu và hiệu quả vận hành

---

## 5.5. Chức năng dành cho Quản trị hệ thống

Phía Quản trị hệ thống hỗ trợ:

- cấu hình các thiết lập ở cấp hệ thống
- quản lý các chức năng quản trị cốt lõi
- kiểm soát truy cập và phân vai trò
- duy trì cấu hình hệ thống phục vụ vận hành

---

## 6. Công nghệ đề xuất

## 6.1. Frontend
- React
- TypeScript
- Vite
- React Router
- Axios
- React Hook Form
- Zod
- Tailwind CSS

## 6.2. Backend
- Java 21
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Bean Validation
- Lombok
- OpenAPI / Swagger

## 6.3. Database
- PostgreSQL

## 6.4. Xử lý file
- Lưu file local cho toa kính upload và hình ảnh sản phẩm

## 6.5. Kiến trúc
- Modular Monolith
- RESTful API
- Phân quyền theo vai trò

---

## 7. Kiến trúc hệ thống

```text
online-eyewear-system/
├── backend/
├── frontend/
├── database/
├── docs/
├── uploads/
├── README.md
└── .gitignore
```

### Luồng tổng quát

```text
Frontend (Khách hàng / Nhân viên / Quản lý / Admin)
                     |
                     v
            Spring Boot Backend API
                     |
                     v
              PostgreSQL Database
                     |
                     v
              Local Upload Storage
```

---

## 8. Các module cốt lõi

Ứng dụng được tổ chức theo các module chính sau:

- **Auth Module**
- **User Module**
- **Category Module**
- **Product Module**
- **Lens Module**
- **Prescription Module**
- **Cart Module**
- **Checkout Module**
- **Order Module**
- **Shipment Module**
- **Return / Warranty Module**
- **Promotion Module**
- **Dashboard Module**
- **Admin Module**

---

## 9. Mô tả chi tiết các module

## 9.1. Module Xác thực
Hỗ trợ:
- đăng ký
- đăng nhập
- JWT authentication
- lấy thông tin người dùng hiện tại
- phân quyền theo role

## 9.2. Module Danh mục sản phẩm
Hỗ trợ:
- danh sách danh mục
- danh sách sản phẩm
- tìm kiếm sản phẩm
- lọc theo các thuộc tính nghiệp vụ
- xem chi tiết sản phẩm
- hình ảnh sản phẩm
- chọn biến thể sản phẩm

## 9.3. Module Tròng kính và Dịch vụ
Hỗ trợ:
- danh sách tròng kính
- các tùy chọn lens
- giá lens
- các dịch vụ đi kèm liên quan đến đơn kính

## 9.4. Module Toa kính
Hỗ trợ:
- nhập thông số toa kính
- upload file toa kính
- nhân viên xét duyệt toa
- luồng chỉnh sửa / bổ sung thông tin

## 9.5. Module Giỏ hàng và Checkout
Hỗ trợ:
- thêm vào giỏ hàng
- cập nhật số lượng
- xóa khỏi giỏ
- checkout
- chọn phương thức thanh toán
- chọn địa chỉ giao hàng
- áp dụng khuyến mãi nếu có

## 9.6. Module Quản lý đơn hàng
Hỗ trợ:
- tạo đơn hàng
- quản lý đơn theo từng loại
- theo dõi trạng thái đơn
- lịch sử đơn hàng
- hủy đơn nếu được phép
- tạo yêu cầu đổi trả
- hỗ trợ xử lý khiếu nại

## 9.7. Module Xử lý của Nhân viên
Hỗ trợ:
- tiếp nhận đơn
- hỗ trợ xác thực toa kính
- liên hệ khách hàng
- xác nhận đơn
- chuyển cho bộ phận vận hành
- xử lý các vấn đề phát sinh

## 9.8. Module Vận hành
Hỗ trợ:
- đóng gói
- theo dõi giao hàng
- cập nhật kho cho pre-order
- quy trình lắp tròng
- cập nhật tiến độ xử lý đơn

## 9.9. Module Quản lý
Hỗ trợ:
- quản lý quy định nghiệp vụ
- quản lý sản phẩm và thuộc tính
- quản lý giá gọng / tròng / dịch vụ / combo
- quản lý khuyến mãi
- quản lý người dùng nội bộ phục vụ nghiệp vụ
- theo dõi doanh thu

## 9.10. Module Quản trị hệ thống
Hỗ trợ:
- cấu hình hệ thống
- thiết lập quản trị
- kiểm soát truy cập và vai trò

---

## 10. Các workflow nghiệp vụ chính

## 10.1. Workflow mua hàng có sẵn
1. Khách hàng duyệt danh mục và sản phẩm
2. Khách chọn biến thể phù hợp
3. Khách thêm vào giỏ hàng
4. Khách checkout và thanh toán
5. Nhân viên Sales / Hỗ trợ tiếp nhận và xác nhận đơn
6. Nhân viên Vận hành đóng gói và giao hàng
7. Khách theo dõi đơn và nhận sản phẩm

## 10.2. Workflow pre-order
1. Khách chọn sản phẩm đang hết hàng
2. Khách tạo đơn đặt trước
3. Nhân viên Sales / Hỗ trợ xem và xác nhận pre-order
4. Nhân viên Vận hành nhận hàng về kho
5. Hệ thống cập nhật tồn kho
6. Sản phẩm được đóng gói và giao đi
7. Khách nhận đơn hàng

## 10.3. Workflow đơn kính theo toa
1. Khách chọn gọng và loại tròng
2. Khách nhập thông số mắt hoặc upload file toa kính
3. Khách gửi đơn hàng
4. Nhân viên Sales / Hỗ trợ xét duyệt toa kính
5. Nếu cần, khách được liên hệ để chỉnh sửa / bổ sung
6. Đơn được xác nhận
7. Nhân viên Vận hành thực hiện lắp tròng / gia công
8. Đơn được đóng gói và giao đi
9. Khách nhận kính hoàn chỉnh

## 10.4. Workflow đổi / trả / bảo hành
1. Khách gửi yêu cầu hoặc phản hồi vấn đề
2. Nhân viên Sales / Hỗ trợ tiếp nhận
3. Nhân viên quyết định hướng xử lý: đổi / trả / bảo hành / hoàn tiền
4. Các bộ phận liên quan tiếp tục xử lý theo chính sách

---

## 11. Vai trò và phân quyền

### KHÁCH HÀNG
- duyệt và tìm kiếm sản phẩm
- xem chi tiết sản phẩm
- quản lý tài khoản
- quản lý giỏ hàng
- checkout
- gửi toa kính
- theo dõi lịch sử đơn
- gửi yêu cầu đổi / trả

### SALES_STAFF
- tiếp nhận đơn
- xét duyệt đơn có toa kính
- liên hệ khách hàng để làm rõ thông tin
- xác nhận đơn
- xử lý pre-order
- hỗ trợ khiếu nại / đổi trả / hoàn tiền

### OPERATIONS_STAFF
- đóng gói đơn hàng
- tạo vận đơn
- cập nhật tracking
- nhận hàng cho pre-order
- cập nhật tồn kho
- lắp tròng / gia công theo toa
- cập nhật trạng thái vận hành

### MANAGER
- quản lý chính sách nghiệp vụ
- quản lý sản phẩm và thuộc tính
- quản lý giá, dịch vụ, combo, khuyến mãi
- quản lý người dùng phục vụ nghiệp vụ
- xem doanh thu

### SYSTEM_ADMIN
- quản lý cấu hình hệ thống
- quản trị các chức năng hệ thống
- duy trì phân quyền truy cập

---

## 12. Phạm vi database đề xuất

Các bảng chính:

- `roles`
- `users`
- `addresses`
- `categories`
- `products`
- `product_images`
- `product_variants`
- `lenses`
- `prescriptions`
- `carts`
- `cart_items`
- `orders`
- `order_items`
- `payments`
- `shipments`
- `promotions`
- `return_requests`
- `warranty_requests` (tùy chọn nếu tách riêng)
- `system_settings` (tùy chọn)

---

## 13. Phạm vi API đề xuất

Các nhóm API chính:

- `/auth`
- `/categories`
- `/products`
- `/lenses`
- `/prescriptions`
- `/cart`
- `/addresses`
- `/orders`
- `/staff/orders`
- `/operations/orders`
- `/manager/products`
- `/manager/promotions`
- `/manager/dashboard`
- `/admin/users`
- `/admin/system-settings`

---

## 14. Yêu cầu phi chức năng

Ứng dụng cần:

- chạy local như một hệ thống full-stack hoàn chỉnh
- hỗ trợ nhiều vai trò trong cùng một ứng dụng tích hợp
- có UI rõ ràng và dễ dùng cho cả khách hàng và người dùng nội bộ
- hỗ trợ đầy đủ vòng đời của đơn hàng
- xử lý các quy tắc nghiệp vụ khác nhau cho từng loại đơn
- lưu trữ và truy xuất file toa kính upload
- dễ demo và đánh giá trong môi trường học thuật

---

## 15. Thiết lập môi trường local

## 15.1. Yêu cầu
- Java 21
- Maven 3.9+
- Node.js 20 hoặc 22
- npm
- Podman Desktop (bản mới nhất)
- PostgreSQL 14+
- Git
- IntelliJ IDEA / VS Code

## 15.2. Cài đặt lần đầu (chạy một lần sau khi clone / giải nén)

```powershell
# Cài đặt cơ bản (chỉ schema)
powershell -ExecutionPolicy Bypass -File .\scripts\setup.ps1

# Cài đặt + dữ liệu mẫu (tài khoản demo và sản phẩm)
powershell -ExecutionPolicy Bypass -File .\scripts\setup.ps1 -SeedData
```

`setup.ps1` kiểm tra toàn bộ prerequisites (podman, java, mvn, node, npm), khởi động Podman machine,
khởi tạo database PostgreSQL, build backend và cài dependencies frontend.

## 15.3. Hàng ngày — chạy toàn bộ stack

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 start
```

Lệnh bổ sung:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 restart
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 status
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 logs
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 stop
```

Dự án đã thêm cấu hình chống lỗi timezone cho Windows + Podman trong `backend/src/main/java/com/eyewear/EyewearApplication.java` (ép timezone JVM về `UTC`) để tránh lỗi PostgreSQL `Asia/Saigon`.

## 15.4. Chạy thủ công (nếu không dùng script)

**Database:**

```powershell
podman machine start
podman compose -f .\compose.podman.yml up -d
Get-Content .\database\data.sql | podman exec -i eyewear-postgres psql -U postgres -d eyewear_db
Get-Content .\database\sample_data.sql | podman exec -i eyewear-postgres psql -U postgres -d eyewear_db
```

**Backend:**

```bash
cd backend
mvn clean package -DskipTests
mvn spring-boot:run
```

**Frontend:**

```bash
cd frontend
npm install
npm run dev
```

Chi tiết đầy đủ và xử lý lỗi xem tại `docs/PROJECT_SETUP.md`.

Kiểm tra nhanh:
- Nếu backend lỗi `TimeZone: "Asia/Saigon"`, pull code mới nhất rồi restart backend.
- Nếu preview báo thiếu `dist`, chạy lại `npm run preview` (đã tự build trước khi preview).

---

## 16. Tài khoản demo

Các tài khoản demo nên có:

- `admin@eyewear.local / 123456`
- `manager@eyewear.local / 123456`
- `staff@eyewear.local / 123456`
- `customer1@eyewear.local / 123456`

---

## 17. Checklist kiểm thử

### Phía Khách hàng
- duyệt sản phẩm
- lọc sản phẩm
- xem trang chi tiết
- thêm vào giỏ
- checkout
- tạo pre-order
- tạo prescription order
- xem lịch sử đơn
- gửi yêu cầu đổi trả

### Phía Nhân viên
- tiếp nhận đơn
- xét duyệt toa kính
- xác nhận đơn
- xử lý khiếu nại / đổi trả / hoàn tiền

### Phía Vận hành
- đóng gói đơn
- tạo bản ghi giao hàng
- cập nhật tracking
- nhận hàng pre-order
- xử lý lắp tròng

### Phía Quản lý
- quản lý sản phẩm
- quản lý giá
- quản lý combo
- quản lý khuyến mãi
- xem chính sách và doanh thu

### Phía Admin
- cấu hình hệ thống
- quản lý role và quyền truy cập

---

## 18. Định vị sản phẩm cuối cùng

Project này được xây dựng để thể hiện một quy trình nghiệp vụ hoàn chỉnh cho bán kính mắt online, bao gồm:

- luồng mua hàng của khách
- luồng hỗ trợ của nhân viên
- luồng thực thi của bộ phận vận hành
- luồng quản lý và kiểm soát kinh doanh
- luồng quản trị hệ thống

Nó không chỉ là một website thương mại điện tử cơ bản, mà là một **ứng dụng quy trình nghiệp vụ đầy đủ** cho bán kính online, xử lý pre-order và các đơn hàng kính theo toa.

---

## 19. Ý tưởng mở rộng trong tương lai

Nếu muốn mở rộng sau này, hệ thống có thể bổ sung:

- virtual try-on
- xem trước sản phẩm 3D
- tính năng gợi ý tự động
- dashboard phân tích nâng cao
- tích hợp cổng thanh toán online
- thông báo email / SMS
- theo dõi bảo hành chi tiết hơn

---

## 20. Kết luận

**Hệ Thống Bán Kính Mắt Trực Tuyến** là một ứng dụng full-stack học thuật hoàn chỉnh, bao phủ đầy đủ vòng đời bán hàng và vận hành trong lĩnh vực kính mắt online.  
Hệ thống được thiết kế để đáp ứng phạm vi đề bài bằng cách hỗ trợ:

- khám phá và tìm kiếm sản phẩm
- nhiều loại đơn hàng kính khác nhau
- xử lý toa kính
- quy trình hỗ trợ đơn hàng
- quy trình vận hành nội bộ
- quản lý giá và khuyến mãi
- quản lý doanh thu và nghiệp vụ
- quản trị hệ thống

Điều đó giúp project phù hợp để triển khai, demo và đánh giá như một ứng dụng phần mềm thực tế ở bậc đại học.
