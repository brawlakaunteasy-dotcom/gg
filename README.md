# ExAntiBotFillter

Minecraft (Spigot/Paper) anti-bot plugin. Kelgan har bir o'yinchidan
54 katakli **cookie (pecheniya) tanlash** captcha'sini yechishni so'raydi.

## Xususiyatlar

- O'yinchi serverga kirgani bilan menyu avtomatik ochiladi.
- 5 ta cookie tasodifiy slotlarga joylashtiriladi, qolgan 49 slot
  turli xil itemlar bilan to'ldiriladi.
- Sichqonchaning **ong tugmasi** bilan cookie ustiga bosiladi.
- Hammasi to'g'ri tanlansa: chatga `Siz bot emasligingiz tasdiqlandi` yoziladi.
- Captchani tugatmaguncha:
  - Hech qanday komanda ishlamaydi (`/server`, gamemode va h.k.).
  - Chatga hech narsa yozib bo'lmaydi.
  - O'yinchi joyidan jila olmaydi, blok sindira/qo'ya olmaydi.
  - Menyu yopilsa darhol qayta ochiladi.
- 1-marta xato item tanlasa: menyu (2/2) sahifasi bilan qayta ochiladi.
- 2-marta yana xato qilsa: o'yinchi kick qilinadi.
- Hammasi uchun **60 soniya** vaqt beriladi.
- Menyu sarlavhasida joriy urinish ko'rinib turadi: `(1/2)` yoki `(2/2)`.

## Yuklab olish

Tayyor `.jar` fayl: [`dist/ExAntiBotFillter-1.0.0.jar`](dist/ExAntiBotFillter-1.0.0.jar)

JAR Java 8 baytkodga compile qilingan, shuning uchun **Java 8 dan to Java 25
gacha** hamma versiyalarda ishlaydi (Spigot/Paper API 1.13+).

## O'rnatish

1. `dist/ExAntiBotFillter-1.0.0.jar` faylini server'ning `plugins/` papkasiga tashlang.
2. Server'ni qayta yoqing.
3. Tekshirish uchun yangi o'yinchi qiyofasida kiring: 54 katakli menyu ochilishi kerak.

## Build

Tarmoq cheklanmagan muhitda Maven bilan:

```bash
mvn clean package
```

Tarmoqsiz muhitda (proksi/oflayn) - shu repo'dagi tayyor stub'lar bilan:

```bash
./build.sh
```

Natija: `dist/ExAntiBotFillter-1.0.0.jar`.

## Loyiha tuzilishi

```
src/main/java/com/exantibot/filter/
  ExAntiBotFillter.java        # main plugin class
  VerificationManager.java     # session lifecycle, timeouts, kicks
  VerificationSession.java     # per-player captcha state
  MenuBuilder.java             # 54-slot inventory builder
  listeners/
    JoinQuitListener.java      # opens menu on join
    InventoryListener.java     # right-click cookie validation
    ChatCommandListener.java   # blocks chat & commands until verified
    PlayerActionListener.java  # blocks movement, blocks, damage, drops
src/main/resources/
  plugin.yml
stubs/                         # compile-only Bukkit stubs (no runtime usage)
build.sh                       # builds the jar without external dependencies
pom.xml                        # standard Maven build (online environments)
```
