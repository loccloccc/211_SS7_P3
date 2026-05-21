# PHÂN TÍCH KIẾN TRÚC XÁC THỰC OTP TRONG HỆ THỐNG FINTECH

## 1. Định nghĩa Input/Output của Hệ thống Xác thực

Để cấu trúc lại luồng xử lý bằng AOP, chúng ta cần định nghĩa tường minh ranh giới dữ liệu dịch chuyển qua Aspect:

**Input đầu vào (JoinPoint Context):**
* **Arguments:** Mảng các tham số của phương thức gốc (hàm `withdraw`, `transfer`). Aspect cần duyệt mảng này để tìm ra tham số đại diện cho mã `String otp`.
* **Metadata:** Thông tin về phương thức đang gọi (Tên hàm, Annotation đính kèm) để cá nhân hóa thông điệp lỗi trả về.

**Output đầu ra:**
* **Trường hợp Hợp lệ (Xác thực thành công):** Trả về kết quả thực thi của phương thức gốc (Chuỗi thông báo thành công "Rút tiền thành công", "Chuyển khoản thành công").
* **Trường hợp Bất hợp lệ (Trống hoặc Sai OTP):** Chặn đứng luồng chạy (Short-circuit execution) và ném ra ngoại lệ `IllegalArgumentException` hoặc `SecurityException` kèm thông báo lỗi cụ thể, ngăn không cho logic chuyển/rút tiền xảy ra.



---

## 2. Ưu thế tuyệt đối của Custom Annotation so với Pointcut Quét tên hàm

Việc sử dụng `@RequiresOTP` tối ưu hơn việc dùng Pointcut quét theo biểu thức tên hàm (ví dụ: `execution(* *..service.*.withdraw*(..))`) vì các lý do cốt lõi sau:

* **Tránh bẫy đặt tên (Loose Coupling với Name Convention):** Nếu quét theo tên hàm (ví dụ: các hàm bắt đầu bằng `withdraw` hoặc `transfer`), hệ thống sẽ bị vỡ cấu trúc nếu một lập trình viên khác đặt tên hàm là `sendMoney()`, `executeDisbursement()`, hoặc `makePayment()`. Việc bảo mật phụ thuộc vào "cách đặt tên" là cực kỳ lỏng lẻo và rủi ro.
* **Tường minh và Mang tính Tài liệu (Explicit Intent):** Custom Annotation đóng vai trò như một nhãn ký hiệu (marker). Nhìn vào hàm `@RequiresOTP public void transfer()`, bất kỳ ai đọc code cũng hiểu ngay hàm này bắt buộc phải qua bước kiểm tra an toàn, tăng tính tường minh (Readability).
* **Khả năng mở rộng linh hoạt (High Scalability):** Trong tương lai, nếu có thêm các nghiệp vụ nhạy cảm mới như `thay_doi_han_muc()`, `mua_bao_hiem()`, ta chỉ cần đính nhãn `@RequiresOTP` lên trên đầu hàm đó là xong. Không cần phải quay lại file Aspect để chỉnh sửa hay nối dài chuỗi Pointcut phức tạp.