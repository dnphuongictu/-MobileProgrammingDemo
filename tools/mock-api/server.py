"""API lớp học cho Chương 9 và dự án nhỏ ICTU Market.

Máy chủ chỉ dùng thư viện chuẩn Python để sinh viên có thể chạy ngay. Dữ liệu
được giữ trong bộ nhớ và trở về trạng thái ban đầu mỗi khi khởi động lại server.
"""

from __future__ import annotations

from http import HTTPStatus
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
from typing import Any
from urllib.parse import urlparse


POSTS = [
    {"userId": 1, "id": 1, "title": "Bắt đầu với Retrofit", "body": "Khai báo API bằng interface và annotation."},
    {"userId": 1, "id": 2, "title": "Ánh xạ JSON thành DTO", "body": "Mỗi trường JSON cần có kiểu dữ liệu rõ ràng."},
    {"userId": 2, "id": 3, "title": "Coroutine và dữ liệu mạng", "body": "Tác vụ mạng không chạy trên luồng giao diện."},
    {"userId": 2, "id": 4, "title": "Repository che giấu nguồn dữ liệu", "body": "UI không gọi Retrofit trực tiếp."},
    {"userId": 3, "id": 5, "title": "Loading, error và retry", "body": "UI state biểu diễn đầy đủ các tình huống."},
]

PRODUCTS = [
    {"id": 1, "remoteId": "api-android-kit", "name": "Bộ kit Android", "category": "Thiết bị", "price": 420_000, "rating": 4.8, "stock": 12},
    {"id": 2, "remoteId": "api-compose-book", "name": "Giáo trình Compose", "category": "Sách", "price": 180_000, "rating": 4.7, "stock": 30},
    {"id": 3, "remoteId": "api-online-headset", "name": "Tai nghe học online", "category": "Phụ kiện", "price": 350_000, "rating": 4.6, "stock": 8},
]

ORDERS: list[dict[str, Any]] = []


def reset_state() -> None:
    """Đưa dữ liệu ghi về trạng thái ban đầu; chủ yếu dùng trong kiểm thử."""

    ORDERS.clear()


def _find_by_id(items: list[dict[str, Any]], item_id: int) -> dict[str, Any] | None:
    return next((item for item in items if item["id"] == item_id), None)


class Handler(BaseHTTPRequestHandler):
    server_version = "ICTUClassroomApi/1.0"

    def log_message(self, format: str, *args: Any) -> None:
        """Không ghi access log để server nền không phụ thuộc console của tiến trình gọi."""

        return

    def do_GET(self) -> None:  # noqa: N802 - tên hàm do BaseHTTPRequestHandler quy định
        path = urlparse(self.path).path.rstrip("/") or "/"

        if path == "/health":
            self._send_json(HTTPStatus.OK, {"status": "ok", "service": "ictu-classroom-api", "version": 1})
            return
        if path == "/posts":
            self._send_json(HTTPStatus.OK, POSTS)
            return
        if path.startswith("/posts/"):
            self._send_item(POSTS, path.removeprefix("/posts/"), "Bài viết")
            return
        if path == "/products":
            self._send_json(HTTPStatus.OK, PRODUCTS)
            return
        if path.startswith("/products/"):
            self._send_item(PRODUCTS, path.removeprefix("/products/"), "Sản phẩm")
            return
        if path == "/orders":
            self._send_json(HTTPStatus.OK, ORDERS)
            return
        if path.startswith("/orders/"):
            order_id = path.removeprefix("/orders/")
            order = next((item for item in ORDERS if item["id"] == order_id), None)
            if order is None:
                self._send_error_json(HTTPStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Không tìm thấy đơn hàng")
            else:
                self._send_json(HTTPStatus.OK, order)
            return

        self._send_error_json(HTTPStatus.NOT_FOUND, "ROUTE_NOT_FOUND", "Điểm truy cập API không tồn tại")

    def do_POST(self) -> None:  # noqa: N802 - tên hàm do BaseHTTPRequestHandler quy định
        path = urlparse(self.path).path.rstrip("/") or "/"
        if path != "/orders":
            self._send_error_json(HTTPStatus.NOT_FOUND, "ROUTE_NOT_FOUND", "Điểm truy cập API không tồn tại")
            return

        payload = self._read_json_body()
        if payload is None:
            return

        client_order_id = payload.get("clientOrderId")
        raw_items = payload.get("items")
        if not isinstance(client_order_id, str) or not client_order_id.strip():
            self._send_error_json(HTTPStatus.BAD_REQUEST, "INVALID_CLIENT_ORDER_ID", "clientOrderId phải là chuỗi khác rỗng")
            return
        if not isinstance(raw_items, list) or not raw_items:
            self._send_error_json(HTTPStatus.BAD_REQUEST, "EMPTY_ORDER", "Đơn hàng phải có ít nhất một sản phẩm")
            return

        existing = next((order for order in ORDERS if order["clientOrderId"] == client_order_id), None)
        if existing is not None:
            self._send_json(HTTPStatus.OK, existing)
            return

        normalized_items: list[dict[str, Any]] = []
        for raw_item in raw_items:
            if not isinstance(raw_item, dict):
                self._send_error_json(HTTPStatus.BAD_REQUEST, "INVALID_ITEM", "Mỗi dòng đơn hàng phải là một đối tượng JSON")
                return
            product_id = raw_item.get("productId")
            quantity = raw_item.get("quantity")
            if not isinstance(product_id, int) or not isinstance(quantity, int) or quantity <= 0:
                self._send_error_json(HTTPStatus.BAD_REQUEST, "INVALID_ITEM", "productId và quantity phải là số nguyên hợp lệ")
                return
            product = _find_by_id(PRODUCTS, product_id)
            if product is None:
                self._send_error_json(HTTPStatus.BAD_REQUEST, "UNKNOWN_PRODUCT", f"Không tìm thấy sản phẩm id={product_id}")
                return
            if quantity > product["stock"]:
                self._send_error_json(HTTPStatus.CONFLICT, "OUT_OF_STOCK", f"Sản phẩm id={product_id} không đủ tồn kho")
                return
            normalized_items.append(
                {
                    "productId": product_id,
                    "name": product["name"],
                    "quantity": quantity,
                    "unitPrice": product["price"],
                    "lineTotal": product["price"] * quantity,
                }
            )

        order = {
            "id": f"ICTU-API-{len(ORDERS) + 1:03d}",
            "clientOrderId": client_order_id,
            "items": normalized_items,
            "total": sum(item["lineTotal"] for item in normalized_items),
            "status": "Đã đồng bộ",
        }
        ORDERS.append(order)
        self._send_json(HTTPStatus.CREATED, order)

    def _send_item(self, items: list[dict[str, Any]], raw_id: str, label: str) -> None:
        try:
            item_id = int(raw_id)
        except ValueError:
            self._send_error_json(HTTPStatus.BAD_REQUEST, "INVALID_ID", "Id phải là số nguyên")
            return
        item = _find_by_id(items, item_id)
        if item is None:
            self._send_error_json(HTTPStatus.NOT_FOUND, "ITEM_NOT_FOUND", f"{label} không tồn tại")
        else:
            self._send_json(HTTPStatus.OK, item)

    def _read_json_body(self) -> dict[str, Any] | None:
        try:
            content_length = int(self.headers.get("Content-Length", "0"))
        except ValueError:
            content_length = 0
        if content_length <= 0 or content_length > 64 * 1024:
            self._send_error_json(HTTPStatus.BAD_REQUEST, "INVALID_BODY", "Nội dung JSON không hợp lệ")
            return None
        try:
            payload = json.loads(self.rfile.read(content_length).decode("utf-8"))
        except (UnicodeDecodeError, json.JSONDecodeError):
            self._send_error_json(HTTPStatus.BAD_REQUEST, "INVALID_JSON", "Không đọc được nội dung JSON")
            return None
        if not isinstance(payload, dict):
            self._send_error_json(HTTPStatus.BAD_REQUEST, "INVALID_BODY", "Nội dung gốc phải là một đối tượng JSON")
            return None
        return payload

    def _send_error_json(self, status: HTTPStatus, code: str, message: str) -> None:
        self._send_json(status, {"error": {"code": code, "message": message}})

    def _send_json(self, status: HTTPStatus, data: Any) -> None:
        body = json.dumps(data, ensure_ascii=False).encode("utf-8")
        self.send_response(status.value)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)


def run(host: str = "0.0.0.0", port: int = 8766) -> None:
    server = ThreadingHTTPServer((host, port), Handler)
    print(f"ICTU classroom API: http://127.0.0.1:{port}")
    print("Android emulator base URL: http://10.0.2.2:8766/")
    server.serve_forever()


if __name__ == "__main__":
    run()
