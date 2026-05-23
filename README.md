# ExAntiBotFillter

Bukkit/Spigot/Paper uchun **anti-bot filter plugini**. Server ga kirgan har bir o'yinchiga 54 xonalik chest menyusi ochiladi. Foydalanuvchi 5 ta cookie (pecheniya) ni topib, har biriga **o'ng tugma** bilan bosishi kerak. Faqat shundagina chatda yozish, command yuborish va serverda harakatlanish ruxsat etiladi.

- **Java**: 8 dan 25 gacha (bytecode `1.8`)
- **Minecraft API**: Spigot/Paper `1.13+`

## Funksional tavsifi

| Tafsilot | Qiymat |
|---|---|
| Menyu o'lchami | 54 slot (6 qator) |
| Cookie soni | 5 ta tasodifiy joyda |
| Yolg'on itemlar | bread, apple, carrot, potato, melon slice, pumpkin pie, cake va h.k. |
| Vaqt cheklovi | 60 soniya har bir urinish uchun |
| Urinishlar | 2 ta. Birinchisida xato bo'lsa, `(2/2)` menyusi ochiladi. Ikkinchisida xato bo'lsa, kick. |
| Tasdiqlandi xabari | `Siz bot emasligingiz tasdiqlandi!` |

Tasdiqlanmagan o'yinchi:
- chatda hech narsa yoza olmaydi (event jim qilingan, hech kimga ko'rinmaydi);
- biror buyruq (jumladan `/server`) ishga tushira olmaydi;
- block sindirib/qo'ya olmaydi, item drop qila olmaydi, NPC bilan ishlay olmaydi;
- urilmaydi, urilavermaydi (damage o'chirilgan);
- menyuni yopsa darhol qaytadan ochiladi.

## O'rnatish

1. JAR faylini yuklab oling (quyiroqdagi havoladan).
2. JAR ni serveringizning `plugins/` papkasiga tashlang.
3. Serverni qayta ishga tushiring.

## JAR ni yuklab olish

JAR har push da [GitHub Actions](../../actions) orqali avtomatik build qilinadi:

- **Eng oxirgi build (har push da yangilanadi):** [Latest release](../../releases/tag/latest)
- **Action artifacts:** [Workflow runs](../../actions/workflows/build.yml) sahifasiga kirib, oxirgi run ichidan `ExAntiBotFillter` artifaktini yuklab oling.

Lokal build qilish:

```bash
mvn clean package
# target/ExAntiBotFillter-1.0.0.jar
```

## Loyiha tuzilishi

```
src/main/java/uz/exant/exantibotfillter/
  ExAntiBotFillter.java        # asosiy plugin klassi
  manager/VerificationManager.java  # tasdiqlash holatini saqlaydi
  gui/CookieMenu.java          # 54 slotli chest menyu (1/2 va 2/2)
  listener/PlayerListener.java # bloklash hodisalari + menyu mantig'i
src/main/resources/plugin.yml  # Bukkit metadatasi
```

## Litsenziya

MIT.
