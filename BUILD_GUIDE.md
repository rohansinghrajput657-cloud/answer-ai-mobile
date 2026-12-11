# APK Build Guide — Step by Step (Hinglish)

Tumhare paas 2 raste hain. Jo easy lage wo chuno.

---

## RASTA A — PC + Android Studio (Recommended, 15-20 min pehli baar)

### Step 0 — Kya chahiye
- PC/Laptop (Windows ya Mac) + internet
- Phone + USB cable (ya same Wi-Fi)
- Ye project ka zip (answer-ai-mobile.zip) — PC me extract karo

### Step 1 — Android Studio install karo
1. Jao: https://developer.android.com/studio
2. **Download Android Studio** dabao, install karo (Next > Next > Finish — default settings chhod do)
3. Pehli baar khulte hi **Standard** setup chuno, Finish dabao. Ye Android SDK download karega — 10-15 min lag sakte hain, wait karo. Ye ek hi baar hota hai.

### Step 2 — Project kholo
1. Android Studio kholo > **Open** dabao
2. Extract kiya hua `answer-ai-mobile` folder select karo > OK
3. Neeche **"Gradle sync"** chalega — 2-5 min wait karo. Upar right side me **"Sync Now"** dikhe to uspe click karo.
4. Agar ye error aaye: `SDK location not found` — to File > Settings > Appearance & Behavior > System Settings > Android SDK me jaake SDK install karo, phir dobara Sync dabao.

### Step 3 — APK banao
1. Upar menu me: **Build > Build App Bundle(s) / APK(s) > Build APK(s)**
2. Neeche right side me notification aayega: **"APK(s) generated successfully"** — usme **locate** pe click karo.
3. APK ka location ye hoga:
   `answer-ai-mobile/app/build/outputs/apk/debug/app-debug.apk`
4. Agar **Build** menu me error aaye (laal likha ho), to neeche **Build** tab kholo — pehli line me error likha hoga. Uska screenshot mujhe bhej dena, main bata dunga kya fix karna hai.

### Step 4 — Phone me install karo
**Tareeka 1 — USB se:**
1. Phone me Settings > About Phone > **Build Number pe 7 baar tap karo** — Developer Options ON ho jayega.
2. Settings > Developer Options > **USB Debugging ON** karo.
3. Phone ko USB se PC se connect karo, phone pe **Allow USB Debugging?** aaye to Allow dabao.
4. Android Studio me upar Run button (hara triangle) dabao — app seedha phone me install ho jayegi.

**Tareeka 2 — APK file bhej ke (easy):**
1. `app-debug.apk` ko WhatsApp / Telegram / Google Drive se apne phone pe bhejo.
2. Phone me us APK pe tap karo > **Install anyway / Install unknown apps > Allow** karo.
3. Agar **"Blocked by Play Protect"** aaye to **Install anyway** dabao — ye tumhara khud ka app hai, isliye Play Protect pehle baar rokta hai.

### Step 5 — Phone me pehli baar setup (zaroori, 2 min)
App kholo:
1. **Free Key Lo** dabao — aistudio.google.com/apikey khulega, Google login karo, **Create API key** karo, key copy karo, app me paste karo, **Save Key** dabao.
2. **Draw over other apps** dabao > wahan **Allow** ON karo, wapas aao.
3. **Accessibility** dabao > list me **Answer AI** dhoondho > ON karo.
4. **Battery Optimization** dabao > **Allow / Don't optimize** karo.
5. **Floating Bubble ON** karo — side corner me `?` bubble dikhega.
6. Test karo: Chrome me koi question select karo > menu me **Answer** dabao. Answer aana chahiye.

Bas. Ab app ready hai.

---

## RASTA B — Bina PC ke, sirf phone se (GitHub Actions, 10 min)

PC nahi hai to ye rasta use karo. GitHub tumhare liye APK banayega.

### Step 1 — GitHub account banao
1. Phone ke browser me jao: https://github.com/signup
2. Free account banao (email + password).

### Step 2 — Naya repo banao
1. GitHub me **+ (upar right) > New repository** dabao.
2. Name likho: `answer-ai` — **Private** rakho (kyunki isme tumhara code hai).
3. **Create repository** dabao.

### Step 3 — Project files upload karo
1. Repo khulne ke baad **"uploading an existing file"** wale link pe tap karo.
2. Apne phone me extract kiya hua `answer-ai-mobile` folder kholo, **saari files aur folders select karo** — khaas karke `.github` folder bhi (wo hidden ho sakta hai, file manager me "Show hidden files" ON karo).
3. **Commit changes** dabao. Upload hone me 1-2 min lagega.

### Step 4 — APK download karo
1. Repo me upar **Actions** tab kholo.
2. **Build APK** wala run dikhega — uspe tap karo, **green tick (✓)** aane ka wait karo (3-5 min).
3. Neeche **Artifacts** section me **app-debug** dikhega — uspe tap karo, zip download hogi.
4. Zip extract karo, andar `app-debug.apk` milega — uspe tap karke install karo.

### Step 5 — Wahi phone setup
Upar Rasta A ka **Step 5** waisa hi karo (API key + 3 permissions + bubble ON).

---

## Agar error aaye to — sabse common

| Error / Problem | Fix |
|---|---|
| Gradle sync fail / SDK not found | Android Studio me SDK install karo, phir Sync Now dabao |
| `API key not valid` | Nayi key banao aistudio.google.com/apikey se, purani delete karke |
| `Answer` option menu me nahi dikh raha | Select karne ke baad 3-dot / More me dekho; kuch apps me PROCESS_TEXT support nahi hota, tab bubble use karo |
| Bubble nahi dikh raha | Draw over other apps OFF hoga — dobara ON karo; Battery Optimization OFF karo; app ko Recent se swipe karke band mat karo |
| App install nahi ho rahi | Settings > Install unknown apps > jis app se APK khola (Chrome/Files) usko Allow karo |
| Answer nahi aa raha, error dikha raha | Internet check karo, phir API key dobara paste karo |
| Phone restart ke baad bubble gayab | App ek baar kholo, bubble switch OFF karke dobara ON karo |

Kisi bhi step pe atak jao to us screen ka screenshot bhej dena — main exact batata hun kya dabana hai.
