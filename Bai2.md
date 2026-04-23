# Bài tập 2 - Hoàn kho khi hủy đơn (Transaction Hibernate)

## 1) Phân tích vấn đề khi không có Transaction

Khi không dùng Transaction, các lệnh SQL có thể được ghi từng phần xuống DB.

Ví dụ luồng lỗi:
1. Đổi trạng thái đơn sang `CANCELLED` thành công.
2. Sang bước hoàn kho thì lỗi (vd: `order.getProductId()` bị `null`).
3. Hệ thống dừng tại lỗi, nhưng trạng thái đơn đã đổi trước đó không tự quay lui.

Hậu quả nghiệp vụ:
- Đơn bị hủy nhưng kho **không được cộng lại**.
- Tồn kho bị thiếu ảo, sai lệch số liệu.
- Dễ dẫn tới từ chối đơn mới vì tưởng hết hàng.

## 2) Giải pháp đã triển khai

- Dùng `@Transactional` tại hàm `cancelOrder(Long orderId)` trong `OrderService`.
- Toàn bộ 2 bước (đổi trạng thái đơn + hoàn kho) chạy trong **một transaction**.
- Nếu phát sinh lỗi bất kỳ bước nào, Spring/Hibernate sẽ `rollback` toàn bộ.

Pseudo luồng thực tế:
1. Tìm đơn theo `orderId`, không có thì báo lỗi thân thiện.
2. Kiểm tra trạng thái/ dữ liệu (`productId`, `quantity`) hợp lệ.
3. Cập nhật `status = CANCELLED`.
4. Cộng lại tồn kho sản phẩm.
5. Commit khi mọi bước thành công.
