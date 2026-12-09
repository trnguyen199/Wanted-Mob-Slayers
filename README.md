<p align="center">
  <img src="common/src/main/resources/assets/wantedmobslayers/icon.png" alt="Wanted Mob Slayers icon" width="128">
</p>

<h1 align="center">Wanted Mob Slayers</h1>

<p align="center">
  <a href="https://www.minecraft.net/"><img src="https://img.shields.io/badge/Minecraft-1.21.1-green" alt="Minecraft 1.21.1"></a>
  <img src="https://img.shields.io/badge/Mod%20Loader-Fabric%20%7C%20Forge%20%7C%20NeoForge-orange" alt="Fabric, Forge and NeoForge">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="MIT License"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/%5BCURSEFORGE_SLUG%5D"><img src="https://img.shields.io/curseforge/dt/%5BCURSEFORGE_SLUG%5D?logo=curseforge&label=CurseForge%20downloads" alt="CurseForge downloads"></a>
  <a href="https://discord.gg/"><img src="https://img.shields.io/badge/Discord-Join%20the%20community-5865F2?logo=discord&logoColor=white" alt="Discord"></a>
</p>

**Wanted Mob Slayers** thêm hệ thống săn tiền thưởng kiểu RPG vào Minecraft. Nhận hợp đồng tại Bounty Board trong làng, truy tìm mục tiêu và Wanted Elite, rồi đổi Ancient Coin lấy vật phẩm thưởng. Mod hỗ trợ Fabric, Forge và NeoForge từ cùng một codebase dùng chung, đồng thời có cấu hình để điều chỉnh trải nghiệm.

> **Tùy chỉnh badge:** thay `[CURSEFORGE_SLUG]` bằng slug trang CurseForge của dự án và `https://discord.gg/` bằng link mời Discord của bạn.

| Thông tin | Giá trị |
| --- | --- |
| Mod ID | `wantedmobslayers` |
| Phiên bản mod | `1.0.0` |
| Minecraft | `1.21.1` |
| Java | `21` |
| Mod loader | Fabric, Forge, NeoForge |

## Showcase

<!-- Thay khung bên dưới bằng ảnh hoặc GIF đã tải lên repository, ví dụ: ![Gameplay showcase](docs/images/showcase.gif) -->

| Ảnh trong game | GIF gameplay |
| --- | --- |
| *Thêm ảnh chụp màn hình tại đây* | *Thêm GIF tại đây* |

## Tính năng

- Bounty Board được đặt gần chuông làng, cung cấp các hợp đồng săn tiền thưởng.
- Nhiệm vụ tiêu diệt mục tiêu và truy tìm Wanted Elite với chỉ số tăng cường.
- Bounty Contract theo dõi tiến độ; hoàn thành nhiệm vụ để nhận Ancient Coin, XP và phần thưởng cấu hình được.
- Cửa hàng trong Bounty Board có Slayer Talisman giúp tăng sát thương lên mục tiêu tiền thưởng.
- HUD, giao diện bảng tiền thưởng và thông báo âm thanh có thể cấu hình.
- Hỗ trợ Fabric, Forge và NeoForge trên Minecraft 1.21.1.

## Cài đặt

1. Cài **Minecraft 1.21.1** và Java 21.
2. Cài một mod loader tương ứng:
   - Fabric Loader **0.16.14 trở lên** — cần cài thêm **Fabric API** (bản tương thích Minecraft 1.21.1; dự án build với `0.116.18+1.21.1`).
   - Forge **52.1.0 trở lên** (phiên bản build hiện tại: `52.1.0`).
   - NeoForge **21.1 trở lên** (phiên bản build hiện tại: `21.1.267`).
3. Tải đúng file `.jar` cho loader bạn đang dùng từ trang phát hành và chép vào thư mục `mods`.
4. Với Fabric, đặt cả Fabric API trong `mods`. Forge và NeoForge không khai báo dependency mod bên ngoài.

Không cài nhiều bản loader của mod cùng lúc trong cùng một instance.

## Build từ mã nguồn

Cần JDK 21. Tại thư mục gốc dự án, chạy:

```bash
./gradlew build
```

Trên Windows PowerShell:

```powershell
.\gradlew.bat build
```

Để tạo và gom cả ba bản mod vào `releases/`:

```bash
./gradlew collectReleases
```

Mã nguồn dùng chung nằm trong `common/`; các adapter và metadata theo loader nằm trong `fabric/`, `forge/` và `neoforge/`. Các file JAR được tạo trong thư mục `build/libs/` của từng module.

## Phát hành

Tạo tag dạng `v*` (ví dụ `v1.0.0`) để GitHub Actions build ba bản loader, tạo GitHub Release và phát hành lên CurseForge. Cần cấu hình repository variable `CURSEFORGE_PROJECT_ID` và repository secret `CURSEFORGE_TOKEN` trong **Settings → Secrets and variables → Actions**.

## License

Phân phối theo giấy phép [MIT](LICENSE).
