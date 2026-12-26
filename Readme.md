<div align="center">

<!-- LOGO: add your logo here, e.g. docs/images/logo.png -->
<img src="" alt="Paradise logo" width="140" />

# Paradise

**An Android app for the owner and staff of a small coffee shop.**
Billing, menu, stock, credit ledger and daily reports in one place. Works offline too.

![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Realtime%20Database-FFCA28?logo=firebase&logoColor=black)
![License](https://img.shields.io/badge/license-MIT-green)

</div>

---

## Screenshots

| Billing | Menu | Stock |
|:---:|:---:|:---:|
| <img src="docs/images/biling.png" width="220" alt="Billing" /> | <img src="docs/images/menu.png" width="220" alt="Menu" /> | <img src="docs/images/stock.png" width="220" alt="Stock" /> |

| Udhaar (credit) | Report |
|:---:|:---:|
| <img src="docs/images/udhar.png" width="220" alt="Udhaar" /> | <img src="docs/images/report.png" width="220" alt="Report" /> |
---

## Features

- **Quick billing:** tap items to build a bill. Pay by Cash, UPI or Udhaar (credit).
- **Menu management:** add, edit and remove items, with category icons.
- **Stock:** track quantities, get low-stock warnings, and keep a log of every change.
- **Automatic stock deduction:** selling a hot coffee deducts coffee powder, milk and sugar automatically. Deleting the bill adds them back.
- **Udhaar (credit) ledger:** full history per customer (credit given, payments received, balance). Edit or delete a customer once the balance is zero.
- **Expenses:** log daily expenses by category.
- **Reports:** today, this week and this month: sales, expenses, profit, payment mix and item-wise sales.
- **Authentication:** email and password login, signup and password reset.
- **Offline first:** keeps working without internet and syncs automatically when the connection returns.
- **Two phones, one dataset:** the owner and staff can use separate phones at the same time.

---

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | Clean Architecture, MVVM |
| Dependency injection | Hilt (KSP) |
| Navigation | Navigation Compose (type-safe routes) |
| Auth | Firebase Authentication (Email/Password) |
| Database | Firebase Realtime Database (offline persistence enabled) |
| Icons | Tabler Icons |
| Async | Kotlin Coroutines, Flow |

---

## Project structure

A single `app` module, organized by feature:

```
com.example.paradise
├── core/                  # DatabaseModule, DayKey, Flow helpers
├── data/repository/       # Firebase Realtime Database repositories
├── modal/                 # Data classes (Bill, MenuItem, StockItem, Customer ...)
├── feature/auth/          # Login, Signup, Forgot password
├── presentation/
│   ├── navigation/        # Route, Controller (NavHost)
│   ├── screen/            # Billing, Menu, Stock, Udhaar, Report, Expense
│   ├── ui_component/      # Bottom bar, offline banner, shared composables
│   └── viewmodel/         # Hilt ViewModels
└── MainActivity.kt
```

---

## Database structure

```
menu/            {menuId}      -> name, category, price, active, isCoffee
stock/           {stockId}     -> name, unit, quantity, lowLimit
stockLogs/       {logId}       -> stockId, type (IN/OUT), quantity, cost, createdAt
bills/           {billId}      -> items, total, paymentType, customerId, dayKey, stockUsed
expenses/        {expenseId}   -> name, category, amount, dayKey
customers/       {customerId}  -> name, phone, balance
udhaarEntries/   {entryId}     -> customerId, type (GIVEN/RECEIVED), amount, billId
```

Design decisions:

- Bills cannot be edited, so the books never get out of sync. If there is a mistake, delete the bill and create a new one.
- Deleting a menu item only sets `active = false`, so old bills stay intact.
- Stock and customer balances change with `ServerValue.increment`, so two phones can update at the same time without overwriting each other.
- A bill, its credit entry, the customer balance and the stock changes are saved together in a single `updateChildren` call.

---

## Setup

### 1. Clone the project

```bash
git clone https://github.com/<your-username>/<repo-name>.git
cd <repo-name>
```

### 2. Create a Firebase project

1. Create a new project in the [Firebase Console](https://console.firebase.google.com).
2. Add an Android app with the package name `com.example.paradise`.
3. Download `google-services.json` and place it in the `app/` folder.
4. Enable **Email/Password** under **Authentication**.
5. Create a **Realtime Database**.

> Do not commit `google-services.json` to GitHub. Add it to `.gitignore`.

### 3. Database rules

Paste this into the **Rules** tab of your Realtime Database. Replace `YOUR_UID_1` and `YOUR_UID_2` with the UIDs of your users (you can find them under Authentication). This allows only those users to read or write data.

```json
{
  "rules": {
    ".read": "auth != null && (auth.uid === 'YOUR_UID_1' || auth.uid === 'YOUR_UID_2')",
    ".write": "auth != null && (auth.uid === 'YOUR_UID_1' || auth.uid === 'YOUR_UID_2')",
    "bills":         { ".indexOn": ["dayKey"] },
    "expenses":      { ".indexOn": ["dayKey"] },
    "stockLogs":     { ".indexOn": ["stockId"] },
    "udhaarEntries": { ".indexOn": ["customerId"] }
  }
}
```

### 4. Run the app

```bash
./gradlew installDebug
```

On Windows use `gradlew.bat installDebug`. You can also open the project in Android Studio and press **Run**.

---

## How automatic stock deduction works

1. In the Stock tab, create these three items (use exactly these names, with units in grams or millilitres): **Coffee powder** (g), **Doodh** (ml), **Chini** (g).
2. In the Menu, edit your coffee item and turn on the **"This is coffee"** switch.
3. Each coffee cup then deducts the following (you can change these numbers in `BillingViewModel.kt`):

| Item | Per cup |
|---|---|
| Coffee powder | 5 g |
| Milk (Doodh) | 150 ml |
| Sugar (Chini) | 10 g |

---

## Offline and sync

- Without internet, bills, stock and expenses are saved on the phone and the screens keep working normally.
- When the connection returns, Firebase uploads the pending changes automatically, even if the app was closed and reopened in between.
- A red banner appears at the top while the device is offline.
- If you are offline with changes still waiting to upload, do not clear the app data or uninstall the app.

---

## Roadmap

- [ ] Monthly PDF/Excel export
- [ ] Daily summaries for faster reports on large data
- [ ] WhatsApp/SMS reminders for credit customers
- [ ] Recipe-based stock deduction for tea and other items
- [ ] Google sign-in
- [ ] Print or share bills

---

## Contributing

This is a personal project, but suggestions and bug reports are welcome. Open an issue or send a pull request.

## License

[MIT](LICENSE)

<!-- Add your name and contact here if you like -->
<div align="center">
  <sub>Built for the Paradise coffee shop.</sub>
</div>