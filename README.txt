JUMP RESET - Fabric 1.21.11 (client-side)

BUILD TREN DIEN THOAI (khong can may tinh):
  1. Tao tai khoan github.com, tao repo moi (New repository).
  2. Upload toan bo noi dung thu muc nay len repo (nho ca thu muc .github).
  3. Vao tab Actions -> chay "build" -> doi xong -> tai artifact "jumpreset" (file zip chua .jar).
     Dung file jumpreset-1.0.0.jar (khong phai file -sources).

BUILD TREN MAY TINH:
  JDK 21 + Gradle 9.2.1, chay: gradle build -> build/libs/jumpreset-1.0.0.jar

CAI: bo .jar + Fabric API 0.141.1+1.21.11 vao thu muc mods cua profile Fabric 1.21.11 (loader 0.18.4+).
Dung: phim J bat/tat (tren dien thoai can gan phim hoac bat luon mac dinh la BAT).
