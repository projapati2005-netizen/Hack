# Kali Linux Toolkit – Unofficial (Android)

এটি Kali Linux-এর অফিসিয়াল অ্যাপ নয়; Kali Linux-অনুপ্রাণিত একটি শিক্ষামূলক Android cybersecurity toolkit।

## অন্তর্ভুক্ত
- DNS lookup
- HTTPS connection ও কয়েকটি security-header check
- শুধুমাত্র private IPv4 address-এ সীমিত TCP port reachability check
- ডিভাইসেই password strength check
- কোনো password server-এ পাঠানো হয় না

## Android Studio দিয়ে চালানো
1. Android Studio ইনস্টল করুন।
2. Repository clone বা ZIP download করে project folder খুলুন।
3. Gradle sync শেষ হতে দিন।
4. Android ফোনে Developer options ও USB debugging চালু করে USB দিয়ে যুক্ত করুন, অথবা emulator চালান।
5. Run চাপুন।
6. APK বানাতে: Build > Build Bundle(s) / APK(s) > Build APK(s)।

## প্রয়োজনীয়তা
- Android Studio (সাম্প্রতিক stable)
- JDK 17
- Android SDK 35
- Internet permission শুধু DNS ও HTTPS test-এর জন্য।

## সীমাবদ্ধতা
এটি একটি starter project, production-grade pentest suite নয়। Wi-Fi password extraction, credential theft, exploit automation, stealth বা অননুমোদিত scanning নেই। Port check কেবল RFC1918 private IPv4 address-এ সীমিত।
