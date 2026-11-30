# Style Stars (Fabric, Minecraft 1.20.1 – 1.21.1)

Hiệu ứng ngôi sao lấp lánh quanh người chơi, mô phỏng cosmetic "Style Stars" của Essential.
Mod chạy phía client; phím **J** để bật/tắt (đổi trong Controls).

## Build
Cần JDK 21 và Gradle 8.8+ (hoặc dùng Gradle wrapper của Fabric template):

    gradle wrapper --gradle-version 8.8   # chỉ cần 1 lần
    ./gradlew build

File jar nằm ở `build/libs/stylestars-1.0.0.jar` (bỏ file `-sources`).

## Yêu cầu khi chơi
Fabric Loader >= 0.15, Fabric API, Java 17 (1.20.1) hoặc Java 21 (1.21.1).

## Chỉnh hiệu ứng
- Số lượng / vị trí / tốc độ sao: `StyleStarsMod.java` (hàm `onTick`)
- Kích thước, thời gian sống, hiệu ứng bật to / mờ dần: `StarParticle.java`
- Kiểu sao: sửa PNG trong `assets/stylestars/textures/particle/` và danh sách ở `particles/style_star.json`
