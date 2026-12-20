# Auto Printer — Mod Minecraft Fabric (1.21.11)

Mod client-side giúp bạn **tự động đặt block theo schematic** khi bước vào phạm vi **3.0 block**, tính đúng hướng **Piston, Sticky Piston, Observer, Dispenser, Dropper, Repeater, Hopper** và tích hợp **menu cài đặt mở bằng phím Shift phải (Right Shift)**.

> **Lưu ý sử dụng**: Mod này được thiết kế cho **singleplayer, creative** hoặc **server cho phép schematic printer / Carpet Accurate Placement**. Mod không bao gồm tính năng vượt hoặc né anti-cheat của máy chủ multiplayer.

## Cấu hình hiện tại trong gói tải xuống
- Mở menu cài đặt trong game: **Shift phải (`Right Shift`)** hoặc lệnh `/autoprinter menu`
- Bán kính tự đặt: `3.0 block`
- Chế độ đặt: `Vanilla Look (xoay hướng nhìn thật)`
- Độ trễ giữa mỗi lượt đặt: `4 tick`
- Xây từng lớp từ dưới lên: `Bật`
- Chỉ đặt khi ngồi xuống (Sneak / Shift): `Bật`
- Phím bật/tắt tự đặt: `B`
- Phím ẩn/hiện hologram: `G`

## Cách tạo file .jar (2 cách dễ nhất)

### Cách 1: Tự động trên GitHub (Không cần cài Java lên máy)
1. Giải nén file ZIP này.
2. Tạo 1 repository mới trên [GitHub](https://github.com/new) và tải toàn bộ các tệp bên trong thư mục giải nén lên (gồm cả thư mục ẩn `.github`).
3. Vào tab **Actions** trên GitHub → chọn workflow **Build Fabric Mod (.jar)** → bấm **Run workflow** (hoặc nó sẽ tự chạy ngay sau khi push).
4. Chờ ~2 phút, bấm vào lần chạy vừa xong và tải mục **autoprinter-jar** để nhận file `autoprinter-1.0.0.jar`.

### Cách 2: Chạy ngay trên máy tính (Windows / macOS / Linux)
- **Windows**: Cài JDK 21 & Gradle (hoặc script sẽ tự cài qua winget), sau đó nháy đúp **`BUILD_JAR_WINDOWS.bat`**. File `.jar` sẽ xuất hiện trong `build/libs/autoprinter-1.0.0.jar`.
- **macOS / Linux**: Mở Terminal tại thư mục mod và chạy `chmod +x build_jar.sh && ./build_jar.sh`.

## Cài vào Minecraft
1. Chép file `autoprinter-1.0.0.jar` và **Fabric API** vào thư mục `.minecraft/mods/`.
2. Đặt file `.json` (xuất từ web app) hoặc `.schem` (Sponge NBT) vào:
   `.minecraft/config/autoprinter/schematics/`
3. Đứng tại vị trí góc gốc muốn đặt công trình và gõ:
   `/autoprinter load flying_machine.json`
4. Nhấn **Shift phải** để mở menu cấu hình, hoặc nhấn `B` để bật/tắt nhanh.
5. Các lệnh phụ:
   - `/autoprinter menu` — mở menu cài đặt
   - `/autoprinter radius 3.0` — chỉnh bán kính (1.0 đến 6.0)
   - `/autoprinter mode vanilla` — xoay hướng nhìn thật (Vanilla)
   - `/autoprinter mode carpet` — giao thức Carpet Accurate Placement
