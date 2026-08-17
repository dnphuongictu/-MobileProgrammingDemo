from __future__ import annotations

from http.client import HTTPConnection
import json
from threading import Thread
import unittest

from server import Handler, ThreadingHTTPServer, reset_state


class ClassroomApiTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.server = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
        cls.thread = Thread(target=cls.server.serve_forever, daemon=True)
        cls.thread.start()
        cls.port = cls.server.server_address[1]

    @classmethod
    def tearDownClass(cls) -> None:
        cls.server.shutdown()
        cls.server.server_close()
        cls.thread.join(timeout=2)

    def setUp(self) -> None:
        reset_state()

    def request(self, method: str, path: str, payload: dict | None = None) -> tuple[int, dict | list]:
        connection = HTTPConnection("127.0.0.1", self.port, timeout=2)
        body = None if payload is None else json.dumps(payload)
        headers = {} if body is None else {"Content-Type": "application/json"}
        connection.request(method, path, body=body, headers=headers)
        response = connection.getresponse()
        data = json.loads(response.read().decode("utf-8"))
        connection.close()
        return response.status, data

    def test_posts_contract_remains_compatible_with_chapter_nine(self) -> None:
        status, posts = self.request("GET", "/posts")
        self.assertEqual(200, status)
        self.assertEqual(5, len(posts))
        self.assertEqual({"userId", "id", "title", "body"}, set(posts[0]))

    def test_products_and_product_detail_use_the_same_contract(self) -> None:
        list_status, products = self.request("GET", "/products")
        detail_status, product = self.request("GET", "/products/2")
        self.assertEqual(200, list_status)
        self.assertEqual(3, len(products))
        self.assertEqual(200, detail_status)
        self.assertEqual("api-compose-book", product["remoteId"])

    def test_create_order_calculates_total_on_server(self) -> None:
        status, order = self.request(
            "POST",
            "/orders",
            {"clientOrderId": "local-001", "items": [{"productId": 1, "quantity": 2}, {"productId": 2, "quantity": 1}]},
        )
        self.assertEqual(201, status)
        self.assertEqual(1_020_000, order["total"])
        self.assertEqual("Đã đồng bộ", order["status"])

    def test_client_order_id_makes_retry_idempotent(self) -> None:
        payload = {"clientOrderId": "local-retry", "items": [{"productId": 3, "quantity": 1}]}
        first_status, first_order = self.request("POST", "/orders", payload)
        retry_status, retry_order = self.request("POST", "/orders", payload)
        list_status, orders = self.request("GET", "/orders")
        self.assertEqual(201, first_status)
        self.assertEqual(200, retry_status)
        self.assertEqual(first_order["id"], retry_order["id"])
        self.assertEqual(200, list_status)
        self.assertEqual(1, len(orders))

    def test_invalid_quantity_returns_structured_error(self) -> None:
        status, body = self.request(
            "POST",
            "/orders",
            {"clientOrderId": "local-invalid", "items": [{"productId": 1, "quantity": 0}]},
        )
        self.assertEqual(400, status)
        self.assertEqual("INVALID_ITEM", body["error"]["code"])


if __name__ == "__main__":
    unittest.main()
