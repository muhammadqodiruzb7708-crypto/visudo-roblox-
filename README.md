# VISUDO

Android uchun mustaqil Luau kod muharriri (0.1.0). APK hali build qilinmagan va telefonda sinalmagan. Ilova kodni tahrirlaydi, lekin ishga tushirmaydi va Roblox client bilan bog‘lanmaydi.

## Telefonga o‘rnatish (Android 8+)
1. GitHub'ga kiring, repozitoriyning **Actions** bo‘limida oxirgi muvaffaqiyatli **Android** run'ni oching.
2. **Artifacts** ostidan `visudo-debug-apk` (ZIP) faylini yuklab oling.
3. Files ilovasida ZIP'ni oching va `app-debug.apk` ustiga bosing.
4. So‘ralsa, noma’lum ilovalarni o‘rnatishga ruxsat bering va **Install** tugmasini bosing. Keyin ruxsatni o‘chirib qo‘ying.
5. Samsung Auto Blocker to‘sib qo‘ysa: Settings > Security and privacy orqali uni vaqtincha o‘chiring, o‘rnatgach qayta yoqing.

Har bir CI run boshqa debug key bilan imzolashi mumkin. Yangilashda “package conflict” chiqsa, avval skriptlarni export qiling, keyin ilovani o‘chirib qayta o‘rnating (o‘chirish skriptlarni ham o‘chiradi).

## Build
JDK 17, Android SDK 35, Gradle 8.9: `gradle testDebugUnitTest assembleDebug`
