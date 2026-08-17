# ICTU Classroom API

API cục bộ dùng chung cho Chương 9 và dự án nhỏ ICTU Market. Máy chủ chỉ cần
Python 3, không dùng gói ngoài và giữ dữ liệu ghi trong bộ nhớ để mỗi buổi thực
hành có thể bắt đầu lại bằng cách khởi động lại tiến trình.

## Chạy server

Từ thư mục gốc `MobileProgrammingDemo`:

```powershell
python .\tools\mock-api\server.py
```

- Máy tính: `http://127.0.0.1:8766/`
- Android emulator: `http://10.0.2.2:8766/`

Kiểm tra nhanh:

```powershell
Invoke-RestMethod http://127.0.0.1:8766/health
Invoke-RestMethod http://127.0.0.1:8766/products
```

## Hợp đồng chính

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| `GET` | `/health` | Kiểm tra server sẵn sàng |
| `GET` | `/posts` | Danh sách DTO của bài Retrofit |
| `GET` | `/posts/{id}` | Chi tiết DTO của bài Retrofit |
| `GET` | `/products` | Danh mục ICTU Market |
| `GET` | `/products/{id}` | Chi tiết sản phẩm |
| `GET` | `/orders` | Các đơn đã nhận trong phiên server |
| `GET` | `/orders/{id}` | Chi tiết một đơn đã nhận |
| `POST` | `/orders` | Đồng bộ đơn cục bộ lên server |

Yêu cầu tạo đơn:

```json
{
  "clientOrderId": "local-001",
  "items": [
    { "productId": 1, "quantity": 2 },
    { "productId": 2, "quantity": 1 }
  ]
}
```

Server tra giá theo danh mục và tự tính `lineTotal` cùng `total`; ứng dụng không
được gửi tổng tiền để server tin trực tiếp. Gửi lại cùng `clientOrderId` trả về
đơn cũ thay vì tạo bản sao, minh họa cách thử lại an toàn khi kết nối không ổn
định.

Phản hồi lỗi có cùng cấu trúc:

```json
{
  "error": {
    "code": "INVALID_ITEM",
    "message": "productId và quantity phải là số nguyên hợp lệ"
  }
}
```

## Kiểm thử server

```powershell
python -m unittest discover -s .\tools\mock-api -p "test_*.py" -v
```

API này phục vụ lớp học, không phải cấu hình triển khai Internet. Sản phẩm thật
cần HTTPS, xác thực, cơ sở dữ liệu bền vững, giới hạn truy cập và quản lý bí mật.
