# Budget Abroad

A desktop budgeting app for international students, built with Java Swing and Clean Architecture
for CSC207.

## Team Information

### Team Members
- Jinyeong Soul
- Kevin Liu
- Brian Yin
- Alexandra Nguyen

---

## Project Description

### Domain
**Personal Finance**

Moving abroad to study means managing money in a new currency, often on a fixed budget. Budget Abroad
lets a student record their expenses, set a spending limit for each month, see how much is left, and
view the same numbers in their home currency using a live exchange rate. Expenses and budgets are
entered in the local currency (CAD) and are saved to a local JSON file so they are still there the
next time the app is opened. Each student signs up for a local account and gets their own data file.

---

## User Stories

1. **Add an expense** — As an international student, I want to record an expense with its amount,
   category, description and date, so that I can keep track of where my money goes.
2. **Set a monthly budget** — As an international student, I want to set a spending limit for a month,
   so that I know how much I am allowed to spend.
3. **See my monthly summary** — As an international student, I want to see how much I have spent this
   month, how much is left in my budget, and how my spending is split across categories, so that I can
   adjust my spending before I run out of money.
4. **See my spending in my home currency** — As an international student, I want to see my budget and
   spending converted into my home currency, so that I can understand the amounts in terms I am used to
   (and explain them to my family).
5. **Fix a mistake in an expense** — As an international student, I want to correct the amount,
   category, description or date of an expense I already recorded, so that my totals stay accurate
   without deleting and re-entering it.
6. **Sign up** — As an international student, I want to create an account with a username and
   password, so that my budget is kept separate from other people who use the same computer.
7. **Log in** — As an international student, I want to log in with my username and password, so that
   I see my own expenses and budgets.
8. **Log out** — As an international student, I want to log out, so that someone else can log in on
   the same computer without seeing my data.

---

## Use Cases

### Use Case 1: Add Expense
- **Main flow:** The student enters an amount, chooses a category, optionally types a description, and
  enters the date. The expense is saved and the monthly summary updates to include it.
- **Alternative flows:**
  - The amount is not a number, or is not greater than zero → the student is told what is wrong and
    nothing is saved.
  - The category is not a valid category → the student is asked to choose a valid one.
  - The date is not a valid `YYYY-MM-DD` date → the student is told the expected format.

### Use Case 2: Set Monthly Budget
- **Main flow:** The student enters a month and a spending limit. The budget is saved (replacing any
  previous budget for that month) and the summary shows the new budget and remaining amount.
- **Alternative flows:**
  - The month is not in `YYYY-MM` format → the student is told the expected format.
  - The limit is not a number, or is not greater than zero → the student is told what is wrong.

### Use Case 3: View Monthly Summary
- **Main flow:** The student chooses a month. The app shows that month's expenses, the total spent, the
  budget, the money remaining, and the total for each category.
- **Alternative flows:**
  - No budget has been set for the month → spending is shown and the student is told no budget is set.
  - Spending is above the budget → the remaining amount is negative and highlighted in red.
  - The month is not in `YYYY-MM` format → the student is told the expected format.

### Use Case 4: View Spending in Home Currency
- **Main flow:** The student chooses their home currency. The app shows today's exchange rate and the
  month's budget, spending, remaining amount, and category totals in that currency.
- **Alternative flows:**
  - The exchange rate cannot be retrieved (for example no internet) → the student is told the
    conversion is unavailable.
  - The chosen currency is the same as the local currency → the student is told there is nothing to
    convert.

### Use Case 5: Edit Expense (extension beyond the MVP)
- **Main flow:** The student selects an expense in the monthly summary and chooses to edit it (or
  double-clicks it). A form shows the expense's current amount, category, description and date. The
  student corrects any of them and confirms. The expense is updated, and the summary and totals
  update to match.
- **Alternative flows:**
  - No expense is selected → the student is asked to select one first.
  - The amount is not a number, or is not greater than zero → the student is told what is wrong and
    the form reopens with what they typed.
  - The date is not a valid `YYYY-MM-DD` date → the student is told the expected format and the form
    reopens.
  - The new date is in a different month → the expense moves to that month.
  - The student cancels → nothing changes.

### Use Case 6: Sign Up
- **Main flow:** The app opens on the sign up screen. The student chooses a username, a password, and
  repeats the password. The account is saved and the log in screen opens with the username filled in.
- **Alternative flows:**
  - The username already exists → the student is told the user already exists.
  - The two passwords differ, or the password or username is empty → the student is told what is wrong.
  - The username has anything other than lowercase letters, numbers and underscores → the student is
    told which characters are allowed.
  - The password contains a comma → the student is told commas are not allowed (accounts are stored in
    a comma separated file).
  - The student presses **Go to Login** → the log in screen opens.

### Use Case 7: Log In
- **Main flow:** The student enters a username and password. The sign in window closes and the dashboard
  opens, loaded with that student's own `budget_data_<username>.json`.
- **Alternative flows:**
  - The account does not exist → the student is told the account does not exist.
  - The password is wrong → the student is told the password is incorrect.
  - The student presses **Create account** → the sign up screen opens.

### Use Case 8: Log Out
- **Main flow:** The student presses **Log out** in the dashboard header. The log in window opens (empty,
  ready for the next person) and the dashboard closes. Their data is already saved.
- **Alternative flows:** none. Closing a window ends the app.

---

## Minimal Viable Product (MVP)

All four budget use cases are part of the MVP. Each team member takes the lead on one: its interactor,
the interfaces it needs, its controller and presenter, and the part of the UI that triggers it. The
account use cases were added afterwards, so that each student has their own data.

| Team Member | Use Case |
|-------------|----------|
| Brian Yin | Add Expense |
| Kevin Liu | Set Monthly Budget |
| Jinyeong Soul | View Monthly Summary |
| Alexandra Nguyen | View Spending in Home Currency |
| Alexandra Nguyen | Sign Up, Log In, Log Out |

**Extension beyond the MVP:** Edit Expense (lead: Kevin Liu).

---

## Entities

All six entities are implemented and unit tested.

### Expense
- **Instance variables:** `id: String`, `amount: double`, `category: Category`, `description: String`,
  `date: LocalDate`
- **Methods:** getters; `isIn(YearMonth month): boolean`
- **Rule:** the amount must be positive.

### Category (enum)
- **Values:** `RENT`, `FOOD`, `TRANSPORTATION`, `TUITION`, `ENTERTAINMENT`, `OTHER`
- **Methods:** `getDisplayName()`, `fromDisplayName(String)`

### MonthlySpending
- **Instance variables:** `month: YearMonth`, `expenses: List<Expense>` (only the expenses in that month)
- **Methods:** `getTotal(): double`, `getTotalsByCategory(): Map<Category, Double>`

### MonthlyBudget
- **Instance variables:** `month: YearMonth`, `limit: double`
- **Methods:** `getRemaining(MonthlySpending): double`, `isOverBudget(MonthlySpending): boolean`
- **Rule:** the limit must be positive.

### ExchangeRate
- **Instance variables:** `fromCurrency: String`, `toCurrency: String`, `rate: double`
- **Methods:** `convert(double amount): double`
- **Rule:** the rate must be positive.

### User
- **Instance variables:** `name: String`, `password: String`
- **Methods:** getters; created through `UserFactory.create(name, password)`
- **Rule:** the name and the password must not be empty. (The stricter account rules, lowercase
  letters, numbers and underscores for usernames and no commas in passwords, are enforced by the Sign
  Up interactor.)

---

## API Usage

**API Name:** ExchangeRate-API, Open Access endpoint (no API key needed)

**Documentation:** https://www.exchangerate-api.com/docs/free

**How it is used in the program:**
- `GET https://open.er-api.com/v6/latest/CAD` returns today's rates from CAD to about 160 currencies.
- `ExchangeRateApiDataAccessObject` calls it with OkHttp, reads the rate for the student's home currency
  with org.json, and returns an `ExchangeRate` entity to the *View Spending in Home Currency* use case.
- No internet, an unknown currency, or an unexpected response becomes an
  `ExchangeRateUnavailableException`, so the use case can show a message instead of crashing.
- The use case depends only on `ExchangeRateDataAccessInterface`, so its tests can use a fake rate source.

**Successfully called from Java:** Yes. `ExchangeRateApiDataAccessObject.getRate("CAD", "KRW")` returned
a rate of about 937 on Nov 16, and an unknown currency code produced `ExchangeRateUnavailableException`.

---

## Design Diagrams

All diagrams are PlantUML. The `.puml` sources are in [`docs/`](docs) next to the rendered `.png` files.
To regenerate after a design change: `java -jar plantuml.jar -tpng docs/*.puml`.

### Layers and the Dependency Rule
![Layers](docs/architecture.png)

### UML Class Diagrams

**Entities**

![Entities](docs/entities.png)

**Clean Architecture, one diagram per use case**

| Use case | Lead | Diagram |
|---|---|---|
| Add Expense | Brian Yin | [ca-add-expense.png](docs/ca-add-expense.png) |
| Set Monthly Budget | Kevin Liu | [ca-set-budget.png](docs/ca-set-budget.png) |
| View Monthly Summary | Jinyeong Soul | [ca-view-summary.png](docs/ca-view-summary.png) |
| View Spending in Home Currency | Alexandra Nguyen | [ca-convert-currency.png](docs/ca-convert-currency.png) |
| Edit Expense (extension) | Kevin Liu | [ca-edit-expense.png](docs/ca-edit-expense.png) |

### Sequence Diagrams

| Use case | Lead | Diagram |
|---|---|---|
| Add Expense | Brian Yin | [seq-add-expense.png](docs/seq-add-expense.png) |
| Set Monthly Budget | Kevin Liu | [seq-set-budget.png](docs/seq-set-budget.png) |
| View Monthly Summary | Jinyeong Soul | [seq-view-summary.png](docs/seq-view-summary.png) |
| View Spending in Home Currency | Alexandra Nguyen | [seq-convert-currency.png](docs/seq-convert-currency.png) |
| Edit Expense (extension) | Kevin Liu | [seq-edit-expense.png](docs/seq-edit-expense.png) |

---

## Design

### Clean Architecture

```
src/main/java
├── entity/             Expense, Category, MonthlySpending, MonthlyBudget, ExchangeRate,
│                       User, UserFactory
├── use_case/           one package per use case, each with InputBoundary, InputData, Interactor,
│                       OutputBoundary, OutputData and a DataAccessInterface
│                       (add_expense, set_budget, view_summary, convert_currency,
│                       edit_expense, signup, login, logout)
├── interface_adapter/  a Controller and Presenter per use case, plus the dashboard
│                       ViewModel and State, the sign up and log in ViewModels and States,
│                       and the ViewManagerModel (which screen of the sign in window is shown)
├── data_access/        FileBudgetDataAccessObject, InMemoryBudgetDataAccessObject,
│                       ExchangeRateApiDataAccessObject,
│                       FileUserDataAccessObject (users.csv), InMemoryUserDataAccessObject
├── view/               DashboardView and one panel per use case, e.g. AddExpensePanel (Swing);
│                       SignupView, LoginView, ViewManager
└── app/                Main, AuthBuilder (sign in window), AppBuilder (dashboard)
```

Dependencies point inward: interactors only know about entities and the interfaces in their own
package, never about Swing, OkHttp or files. Presenters update the `DashboardViewModel`, and
`DashboardView` listens to it (Observer). `AppBuilder` assembles the app one use case at a time
(Builder) and chooses which data access implementations to plug in (Dependency Inversion).

### Design pattern we introduced: Decorator (exchange rate cache)
The exchange rate API only updates once a day, yet every **Convert** click called it over the internet:
slow (~0.7 s) and broken without Wi-Fi. `CachingExchangeRateDataAccessObject` implements the same
`ExchangeRateDataAccessInterface` as `ExchangeRateApiDataAccessObject` and **wraps** it. The first
request for a currency pair each day goes to the wrapped API; later requests that day come from the
cache (~0.1 ms) and work offline. The cache is saved to `exchange_rate_cache.json` so it survives
restarts, and only same-day rates are reused, so "today's exchange rate" stays true.

Neither `ConvertCurrencyInteractor` nor the API class changed: `AppBuilder` simply plugs in
`new CachingExchangeRateDataAccessObject(new ExchangeRateApiDataAccessObject(), ...)`
(Open/Closed Principle). Tests use a fake rate source to check caching, the next day, separate
currency pairs, restarting offline, and a damaged cache file.

![Decorator](docs/decorator.png)

### Window flow (accounts)
1. `Main` creates one `FileUserDataAccessObject` (`users.csv`) and shows the sign in window built by
   `AuthBuilder`, starting on the sign up screen.
2. The log in presenter only updates `LoginState` (`loggedInUsername`). `AuthBuilder` listens, calls
   back into `Main` with the username and closes the sign in window.
3. `Main` builds a brand-new `AppBuilder` for `budget_data_<username>.json`, so nothing is shared
   between users, and shows the dashboard.
4. The logout presenter sets `loggedOut` on `DashboardState`. The dashboard listener opens a new sign
   in window on the log in screen first, then disposes of the dashboard.

### Known limitation: plain text passwords
Passwords are stored as plain text in `users.csv`. This is fine for a course project that keeps all data
on one local computer, but it is **not secure**: anyone who can open the file can read every password.
A real app would store a salted hash instead, and should never ask people to reuse a real password.

---

## Current Progress

| Part | Status |
|------|--------|
| App skeleton: Maven project, `Main`, `AppBuilder`, dashboard view model, `DashboardView` with four placeholder panels | Merged (PR 1) |
| Expense entities: `Category`, `Expense` | Merged (PR 2) |
| `ExchangeRate` entity, exchange rate interface and API data access object | Merged (PR 3) |
| Budget entities: `MonthlyBudget`, `MonthlySpending` | Merged (PR 4) |
| Data storage: in-memory and JSON file data access objects | Merged (PR 5) |
| Use case: Add Expense (interactor, controller, presenter, `AddExpensePanel`, interactor tests) | Merged (PR 6) |
| Use case: Set Monthly Budget (interactor, controller, presenter, `BudgetPanel`, interactor tests) | Merged (PR 7) |
| Use case: View Monthly Summary (interactor, controller, presenter, `SummaryPanel`, interactor tests) | Merged (PR 8) |
| Use case: View Spending in Home Currency (interactor, controller, presenter, `CurrencyPanel`, interactor tests) | Merged (PR 9) |
| Refresh the summary after adding an expense / setting a budget | Merged (PRs 10, 11) |
| Unit tests for every interactor, 100% line coverage of entities and use cases | Done: every entity and use case class at 100% line coverage (JaCoCo) |
| UML class diagrams, sequence diagrams, demo data | Merged (PR 13) |
| Checkstyle fixes (everything except indentation and package names) | Merged |
| Extension: Edit Expense (interactor, controller, presenter, `EditExpenseDialog`, interactor tests) | Merged |
| Design pattern: Decorator caching exchange rates (`CachingExchangeRateDataAccessObject`, tests, diagram) | This PR |
| Accounts: `User` entity, Sign Up / Log In / Log Out use cases, `users.csv` storage, sign in window, per-user budget data, Log out button | Merged (adapted from the course's `ca-login` example) |

---

## How to Run

Requires Java 8 or newer and Maven (or open the project in IntelliJ and run `app.Main`).

```bash
mvn compile exec:java      # start the app
mvn test                   # run the unit tests
```

The app opens on the **Sign Up** screen (choose a username with lowercase letters, numbers and
underscores, and a password without commas). Use **Go to Login** if you already have an account, and
**Create account** on the log in screen to go back. After logging in, the dashboard opens. **Log out**
in its header closes the dashboard and opens a fresh log in window. Accounts are saved in `users.csv`
in the folder you start the app from.

Add Expense and Set Monthly Budget save to `budget_data_<username>.json` (one file per account) and
show a confirmation at the bottom of the window. Invalid input shows an error there instead. View Monthly Summary loads the current
month at startup. Type a month and press **Show month** to see that month's expenses, budget, remaining
amount, and category totals. The remaining amount is red when spending is over the budget. Choose a
home currency and press **Convert** to see the shown month's budget, spending, and category totals in
that currency (needs internet for the live exchange rate). To fix a mistake, select an expense in
the table and press **Edit selected expense** (or double-click it).

The app takes no program arguments. An old `budget_data.json` from before accounts is not picked up
automatically: copy it to `budget_data_<username>.json` for the account that should own it.

### Demo data
`demo-data/sample_budget_data.json` has a believable November and December (rent, TTC pass, groceries,
etc.) with a budget for each month. Copy it to `budget_data_demo.json` before the demo so the sample
file itself stays unchanged, then start the app and **sign up as `demo`** (any password without a
comma). Log in as `demo` to see the data:

```bash
cp demo-data/sample_budget_data.json budget_data_demo.json
mvn compile exec:java
```

---

## Notes
- Amounts are entered in CAD (the local currency); home currency conversion is display-only.
- Each pull request should update the relevant section of this README.
- Credit: the sign up, log in and log out design follows the course's login example,
  [CSC207-2026F-UofT/ca-login](https://github.com/CSC207-2026F-UofT/ca-login) (`db-user` branch),
  adapted here to use a local `users.csv` instead of the course server, with extra username and
  password rules, and a finished Logout use case.
