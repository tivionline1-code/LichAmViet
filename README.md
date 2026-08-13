# Lịch Âm Việt v3.0

Ứng dụng Android lịch âm Việt Nam chạy offline, múi giờ UTC+7.

## Tính năng v3
- Lịch tháng: ngày dương + ngày âm.
- Trang ngày kiểu lịch bloc: ngày lớn, âm lịch, Can Chi, lễ/Tết, giờ hoàng đạo.
- Tiết khí 24 tiết khí, tính offline theo vị trí Mặt Trời.
- Đổi Dương → Âm và Âm → Dương, hỗ trợ tháng nhuận.
- Widget màn hình chính co giãn; widget rộng hiện thêm tiết khí.
- Theme sáng/tối bằng công tắc trong ứng dụng.
- Nhắc mùng 1 và ngày rằm lúc khoảng 7:00 sáng.
- Tự khôi phục lịch nhắc sau khi điện thoại khởi động lại.
- Không cần Internet, không thu thập dữ liệu.

## Quyền sử dụng
- POST_NOTIFICATIONS (Android 13+): chỉ dùng khi người dùng bật nhắc mùng 1/rằm.
- RECEIVE_BOOT_COMPLETED: để đăng ký lại lịch nhắc sau khi khởi động máy.

## Build
1. Mở thư mục `LichAmViet` bằng Android Studio.
2. Chờ Gradle Sync hoàn tất.
3. Chọn Build > Build App Bundle(s) / APK(s) > Build APK(s).
4. APK debug thường nằm tại `app/build/outputs/apk/debug/app-debug.apk`.

Yêu cầu: Android Studio có Android SDK 35. minSdk 23, targetSdk 35.

## Kiểm tra thuật toán
Đã kiểm tra round-trip Dương ↔ Âm với:
- 10/02/2024 ↔ 01/01/2024 âm.
- 29/01/2025 ↔ 01/01/2025 âm.
- 17/02/2026 ↔ 01/01/2026 âm.
- 13/08/2026 ↔ 01/07/2026 âm.

Lưu ý: giờ nhắc dùng AlarmManager dạng inexact để không yêu cầu quyền báo thức chính xác; Android có thể dịch thời điểm chạy một chút để tiết kiệm pin.
