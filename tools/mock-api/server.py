from http.server import BaseHTTPRequestHandler, HTTPServer
import json

POSTS = [
    {"userId": 1, "id": 1, "title": "Bắt đầu với Retrofit", "body": "Khai báo API bằng interface và annotation."},
    {"userId": 1, "id": 2, "title": "Ánh xạ JSON thành DTO", "body": "Mỗi trường JSON cần có kiểu dữ liệu rõ ràng."},
    {"userId": 2, "id": 3, "title": "Coroutine và dữ liệu mạng", "body": "Tác vụ mạng không chạy trên luồng giao diện."},
    {"userId": 2, "id": 4, "title": "Repository che giấu nguồn dữ liệu", "body": "UI không gọi Retrofit trực tiếp."},
    {"userId": 3, "id": 5, "title": "Loading, error và retry", "body": "UI state biểu diễn đầy đủ các tình huống."},
]
class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        data = POSTS
        if self.path.startswith('/posts/'):
            try: data = next(p for p in POSTS if p['id'] == int(self.path.rsplit('/', 1)[1]))
            except (ValueError, StopIteration): self.send_error(404); return
        elif self.path != '/posts': self.send_error(404); return
        body = json.dumps(data, ensure_ascii=False).encode('utf-8')
        self.send_response(200); self.send_header('Content-Type', 'application/json; charset=utf-8'); self.send_header('Content-Length', len(body)); self.end_headers(); self.wfile.write(body)
if __name__ == '__main__': HTTPServer(('0.0.0.0', 8766), Handler).serve_forever()
