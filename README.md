# Stumble Guys — QA Automation Suite

Playwright + JUnit 5 automation covering the login flow and purchase flow for
[stumbleguys.com](https://www.stumbleguys.com/).

---

## Tech Stack

| Component | Version |
|-----------|---------|
| Java | 21 |
| Maven | 3.8+ |
| Playwright (Java) | 1.47.0 |
| JUnit Jupiter | 5.11.0 |
| Logback | 1.5.6 |

---

## Prerequisites

- Java 21 JDK (`java -version` should report `21.x`)
- Maven 3.8+ (`mvn -version`)

---

## Setup

### 1. Clone and enter the project

```bash
git clone <repo-url>
cd stumbleguys-automation
```

### 2. Create the `.env` file

```bash
cp .env.example .env
```

Then open `.env` and fill in the values. **The actual credentials (disposable
email address, password, and username) are sent alongside this assignment by
email** — use those values directly.

`.env` keys:

| Key | Description |
|-----|-------------|
| `BASE_URL` | Target URL — `https://www.stumbleguys.com/` |
| `TEMP_MAIL_INBOX` | Disposable mail.tm address provided by email |
| `TEMP_MAIL_PASSWORD` | Password for that mail.tm account |
| `TEMP_USERNAME` | In-game display name for the test account |

> `.env` is gitignored and must never be committed.

### 3. Install Playwright browsers (first run only)

```bash
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI \
  -D exec.args="install chromium" -f pom.xml
```

---

## Running the Tests

### Full suite (recommended — runs in correct order)

```bash
mvn test -f pom.xml
```

Test execution order is enforced via JUnit 5 `@Order`:

1. `LoginTest` — authenticates and saves browser state to `target/auth.json`
2. `ShopTest` — loads saved auth state, navigates to Shop, initiates a purchase

### Single test class

```bash
mvn test -Dtest=LoginTest -f pom.xml
mvn test -Dtest=ShopTest  -f pom.xml
```

> `ShopTest` depends on `target/auth.json` produced by `LoginTest`. Run the
> full suite, or run `LoginTest` first when executing individually.

---

## Project Structure

```
src/test/java/com/mirai/qa/
├── base/
│   ├── BaseTest.java          # Playwright lifecycle (setup/teardown), contextOptions hook
│   └── EnvConfig.java         # .env loader — fails fast on missing keys
├── pages/
│   ├── HomePage.java          # Login flow, logged-in user display, sub-menu navigation
│   └── ShopPage.java          # Item selection, buy button, Xsolla payment modal detection
├── tests/
│   ├── LoginTest.java         # TC-01: email OTP login, saves auth state
│   └── ShopTest.java          # TC-02: shop purchase flow (stops before payment)
└── utils/
    └── MailinatorClient.java  # mail.tm REST API client — polls inbox for OTP email

src/test/resources/
├── junit-platform.properties  # Enables ClassOrderer.OrderAnnotation globally
└── logback-test.xml           # DEBUG logging to stdout during test runs
```

---

## Test Cases

### TC-01 — Login (`LoginTest`)

1. Opens the home page (cookie consent auto-dismissed via `localStorage` injection)
2. Clicks the visitor settings panel → Connect → Email
3. Submits the disposable email address
4. Polls the mail.tm inbox for the Scopely OTP email (timeout: 60 s)
5. Extracts the numeric OTP and fills it into the code input fields
6. Asserts the logged-in display name contains the expected username
7. Saves browser storage state to `target/auth.json` for reuse

### TC-02 — Purchase flow (`ShopTest`)

1. Loads saved auth state — no re-login needed
2. Navigates to the Shop via the sub-menu
3. Selects an item by persona name (image `src` substring match)
4. Clicks the buy button on the item detail modal
5. Asserts the Xsolla payment iframe is injected into the page
6. **Stops here — no payment is initiated or completed**

---

## Supported Browsers / Devices

| Platform | Browser | Status |
|----------|---------|--------|
| Desktop | Chromium | Implemented |
| Mobile (Android/iOS) | — | Not yet implemented |

The browser runs in **headed mode** by default (visible window). To switch to
headless, set `.setHeadless(true)` in `BaseTest.java`.

---

## Design Decisions

- **Page Object Model**: all selectors and interactions live in `pages/`, tests
  contain only orchestration and assertions.
- **Auth state reuse**: `LoginTest` serialises the browser context to
  `target/auth.json`; subsequent tests load it via `contextOptions()` override
  in `BaseTest`, avoiding repeated OTP login cycles.
- **Disposable email**: OTP delivery is automated via the [mail.tm](https://mail.tm)
  REST API. No personal email address is used.
- **Payment iframe detection**: Xsolla injects the payment iframe dynamically.
  Playwright's locator-based wait was unreliable for cross-origin iframes, so
  detection falls back to `page.waitForFunction()` with
  `document.querySelectorAll('iframe[allowpaymentrequest]').length > 0`.
  The `allowpaymentrequest` attribute is used rather than a class name because
  class names on third-party widgets are not stable across deployments.

---

## Assumptions & Limitations

- A mail.tm account must be created manually before running the suite; account
  creation itself is not automated.
- `target/auth.json` is not committed (the whole `target/` directory is
  gitignored). It is regenerated on each full suite run.
- Tests assume a 1280×800 desktop viewport.
- The OTP polling timeout is 60 seconds. If mail.tm delivery is slow, the
  login test will fail with a clear error message.
- The Xsolla iframe detection timeout is 30 seconds. If the payment provider
  changes its iframe attributes, the selector in `ShopPage.PAYMENT_IFRAME`
  must be updated.
