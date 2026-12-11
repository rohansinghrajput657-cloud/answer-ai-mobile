# Answer AI — Mobile (Android)

Dono features ek hi app me hain — jo tumne manga tha:

**1. Select karke Answer (sabse fast, sabse reliable)**
Kisi bhi app me — WhatsApp, Chrome, PDF, Notes, exam app — question select karo,
jo copy/paste menu khulta hai usme **"Answer"** option aayega.
Uspe tap karte hi turant Gemini se answer aa jayega, ek chhote popup me.
Copy button bhi hai.

**2. Floating Bubble (side corner wala icon)**
Side corner me ek chhota gol bubble rahega, jise drag karke kahin bhi rakh sakte ho.
Bubble pe tap karo to:
- Screen pe jo text selected hai / screen pe dikh raha hai, wo khud uthayega, ya
- Agar kuch nahi mila to ek chhota box khulega — wahan question type/paste karo.
Answer turant usi popup me aayega.

Model: **Gemini 2.5 Flash-Lite** — Gemini ka sabse fast + free-tier model.
Isi liye "turat" answer aata hai (usually 1-3 second).

---

## 1. Gemini API Key FREE me lo (2 minute)

1. Phone/PC pe jao: https://aistudio.google.com/apikey
2. Google account se login karo (wahi account jo tumhara Google AI Pro wala hai, ya koi bhi)
3. **Create API key** pe tap karo > key copy karo
4. App kholo > key paste karo > Save

> Key sirf tumhare phone me save hoti hai (SharedPreferences), kahin upload nahi hoti.
> Free tier: Flash-Lite pe roz ke bahut saare requests free hain, normal use me paisa nahi lagta.

## 2. APK kaise banaye (Android Studio, 5 minute)

Mere paas yahan Android SDK nahi hai, isliye main APK compile nahi kar sakta —
lekin poora ready-made project de diya hai, tumhe sirf Build dabana hai:

1. PC/Laptop pe **Android Studio** install karo (free, developer.android.com/studio)
2. Android Studio me **Open** > ye `answer-ai-mobile` folder select karo
3. Upar **Sync** hone do (pehli baar 2-3 min internet lagega)
4. Phone ko USB se connect karo, phone me **Developer Options > USB Debugging ON** karo
   - Ya bina cable ke: **Build > Build App Bundle(s) / APK(s) > Build APK(s)**
   - APK milega: `app/build/outputs/apk/debug/app-debug.apk`
5. Wo APK phone me install karo

## 3. Phone me pehli baar setup (zaroori permissions)

App kholo, ek-ek karke ON karo:

1. **Draw over other apps** — bubble + answer popup dikhane ke liye. 
   App khud Settings page kholega, wahan "Allow display over other apps" ON karo.
2. **Accessibility Service — Answer AI** — bubble ko screen ka text padhne ke liye.
   Settings > Accessibility > Answer AI > ON karo.
   > Ye sirf screen ka text padhta hai, password field kabhi nahi padhta.
3. **Battery Optimization OFF** — warna Android background me app ko maar dega.
   App me button hai, ya Settings > Apps > Answer AI > Battery > Unrestricted.
4. **Floating Bubble ON** karo, aur **Hide from Home Screen** sirf tab ON karna jab sab set ho jaye.

Uske baad app background me chalega — notification me "Answer AI running" dikhega,
wo foreground service ka proof hai. Notification ko swipe karke hatao mat, warna bubble band ho sakta hai.

## 4. Home screen se hide kaise karega (aur wapas kaise khologe)

- App me **"Hide icon from home screen"** ON karo > icon gayab ho jayega.
- App tab bhi chalti rahegi: bubble + select-karke-Answer dono kaam karenge.
- **Wapas kholne ke liye:** Settings > Apps > Answer AI > **Open** dabao.
  Wahan se Hide OFF kar do, icon wapas aa jayega.
- Note: Kuch phones (Xiaomi / Samsung) me hide karne ke baad bhi App Drawer me dikh sakta hai —
  wo Android ka rule hai, koi bhi app launcher icon ko 100% invisible nahi kar sakti.
  Play Store wali "hidden app" jaisi koi official cheez Android me nahi hai.

## 5. Kaise use karein

**Select wala tareeka:**
Question select karo > menu me **⋮ / More** > **Answer** > popup me answer.
Agar "Answer" menu me na dikhe to "More" / 3-dot me hota hai.

**Bubble wala tareeka:**
Bubble pe tap karo > agar screen pe question hai to wo auto-fill hoga,
nahi to type/paste karo > **Ask** dabao > answer aayega > Copy dabao.

## 6. Fast answer ke liye settings

- App me model default **gemini-2.5-flash-lite** hai — ise change mat karo, ye sabse fast hai.
- Agar answer lamba aaye to prompt me "short answer do" pehle se set hai.
- Exam / MCQ ho to question ke saath options bhi select karo, answer sahi aayega.

## Files

- `app/src/main/AndroidManifest.xml` — permissions + Answer menu + services
- `MainActivity.kt` — settings screen, API key, bubble on/off, hide icon
- `GeminiClient.kt` — Gemini API call (Flash-Lite, no extra library)
- `AnswerActivity.kt` — select-text Answer popup + answer screen
- `FloatingBubbleService.kt` — side corner bubble, drag + tap
- `ScreenReaderService.kt` — Accessibility se screen/selected text uthana
- `BubbleStore.kt` — bubble aur last question ko services ke beech share karna
