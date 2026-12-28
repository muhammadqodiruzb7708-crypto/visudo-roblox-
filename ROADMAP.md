# VISUDO arxitekturasi va yo‘l xaritasi

VISUDO: mustaqil Luau development muhiti. Roblox client’ga ulanish, injection va anti-cheat bypass loyiha doirasiga kirmaydi.

## Audit (0.1.0)
Bitta `app` moduli; editor, autosave, tab, undo/redo, import/export. APK build bo‘ladi va telefonda ochiladi. Kamchiliklar: navigatsiya yo‘q, saqlash main thread’da, CI testlarni ishga tushirmaydi.

## Maqsad modullar
| Modul | Vazifa |
|---|---|
| `app` | navigatsiya, ekranlar |
| `core-ui` | Dark Glass komponentlari |
| `editor` | highlighting, search, autocomplete |
| `data` | Room (metadata, versiyalar), DataStore (sozlamalar), fayllar |
| `runtime-api` | Run/Stop interfeysi, Console hodisalari |
| `runtime-luau` | rasmiy Luau, NDK/JNI, alohida `isolatedProcess` servisi |

Modullar kerak bo‘lganda ajratiladi.

## Runtime xavfsizligi (reja)
Memory limit (maxsus allocator), timeout va bekor qilish (interrupt callback), cheklangan kutubxonalar, fayl va tarmoq yo‘q.

## Bosqichlar
1. Audit va arxitektura
2. Dark Glass interfeys va navigatsiya
3. Editor va Script Manager
4. Luau runtime
5. Console va Debugger
6. Script Hub
7. Test, optimizatsiya, APK
