## V4 visual update

See `UI_V4_NOTES.txt` for the updated UI and test scope. Run `RUN_FIGURE.bat` on Windows. Preserve `data/` and `config.txt` when upgrading.

# FIGURE V2 — Financial Helper for Street Vendors

## UI refresh

V2 uses a responsive desktop sidebar, compact mobile menu, focused dashboard, and one transaction form at a time. Java source, data format, account system, API endpoints, and launchers are unchanged.

**Updating V1:** Stop Figure, back up your existing folder, and copy only the three files in the new `web/` folder into the original `web/` folder. Keep your original `data/` and `config.txt` (your business records and API key). Restart and refresh your browser. For a fresh installation, simply extract and run the new ZIP.


WIX1002 FOP Hackathon | Business & Productivity | SDG 8, target 8.3

## Quick start (Windows)

1. Extract the entire ZIP. Do not run from inside the ZIP.
2. Ensure JDK 17 or newer is installed and `javac` and `java` work in a terminal.
3. Double-click `RUN_FIGURE.bat`. Wait for `Figure: http://127.0.0.1:8080`.
4. Open http://127.0.0.1:8080 if your browser does not open automatically.
5. Create a local account with a business name, email and password (at least 6 characters). On the same computer, sign in with that account on later launches.
6. Keep the terminal open. Stop with Ctrl+C. Only run one instance per data folder.

No npm, Node.js, Maven, database, or installation of Java libraries required. The Java server serves the browser GUI and handles every calculation and record. An internet connection is only necessary for live AI.

Manual commands in the extracted Figure folder (PowerShell):

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac --release 17 -encoding UTF-8 -d out src/*.java
java -cp out Main
```

If 8080 is occupied, use `java -cp out Main 8081` and open http://127.0.0.1:8081. On macOS/Linux: `bash run.sh`, then open the displayed URL. Never open `web/index.html` directly; it needs the Java server.

## Demo sequence

Start on a new data folder and enter transactions in date order (backdating is supported only if on/after the last transaction date; for forecast demo, start at least three days before today). Use the same date for the following test if you want daily reports to match.

1. Expense tracker → Add capital: RM200.
2. Inventory → Add product: ID N1, Nasi Lemak, threshold 5.
3. Inventory → Purchase goods: N1, 20 units, RM2 per unit, invoice INV-001.
4. Input sales: N1, 15 units, RM5 per unit.
5. Expense tracker → Operating expense: Transport, RM10, description Fuel, invoice INV-002.
6. Dashboard → All: Revenue RM75; COGS RM30; gross profit RM45; net profit RM35; cash RM225; inventory value RM10, 5 units, low-stock warning.
7. Profit calculator: daily/weekly/monthly/yearly filters. Expense tracker: month selector and category breakdown. Profile: export XLSX (five sheets); inventory is a current snapshot, not historical inventory.
8. AI insights: Inspect, Expense tips, Prediction. Forecast uses up to seven completed calendar days and requires at least three completed days of history and a recorded sale. No invented estimates if history is insufficient.

## AI setup

Get an authorized ILMU API key and set `API_KEY=...` in `config.txt`; the default model in the provided config is `ilmu-nemo-nano`. Verify your API account can access that model, and change MODEL if necessary. Restart server if you want to refresh the session (AIHelper reads config on each call). Never commit a real key. The UI labels offline guidance when AI is unavailable. The backend sends business aggregates to the configured AI provider, not email/password. Live external API was not tested without a key.

## Console mode (required by FOP)

Stop the browser server first to avoid simultaneous writes. Double-click `RUN_CONSOLE.bat`, or `java -cp out Main --console` after compilation. The Scanner menu uses the same Java service and ledger. The single vendor is the only business role; console is local administrative access, not a second authenticated role.

## Course requirements and source design

Official rules: https://hackathon.ilmu.ai/competitions/3

- Java 17 standard-library backend, 19 Java source files (including the test class). Core objects are `Product[]` and `Transaction[]` with integer counters; no Java collection is used for object storage.
- `Transaction` abstract superclass, `Sale`, `Expense`, `Capital` subclasses, overridden `cashImpact`, `profitImpact`, `json` methods. Custom VendorException, StockException and AIServiceException.
- Scanner menu and browser GUI. Both use VendorService. Java owns financial calculations, validation, storage, period summaries, AI gateway and XLSX export. Browser JS only collects inputs and displays results.
- AIHelper.ask(String prompt), HttpURLConnection, manual JSON construction/parsing, config file, explicit failure/fallback, text logging.
- Text ledger reloaded at startup. Reports written to .txt files, workbook is an additional download format.
- SDG 8.3: help microbusiness owners understand sales, expenses, inventory and financial performance.

Frontend provenance: https://github.com/ganasman/figure-fe at commit 9f623ca42033946ba71f09d56c82f92130bc4acf. The original frontend is a Next.js/TypeScript/Tailwind mobile-first mock project. This package ports its Figure branding, original visual identity, dashboard cards, expense chart, inventory, profit calculator and profile; V2 replaces the dense mobile shell and dark sales screen with a consistent neutral workspace into dependency-free HTML/CSS/JS. It is a frontend port, not the original Next.js source tree. Actual forms, auth, history, AI and exports replace mock data. The connected repository was read-only and was not modified. Photo OCR was not implemented; manual sales entry replaces mock receipt scanning. Invoice numbers are stored as text references, not receipt image attachments. No external fonts required. Dashboard period comparison percentages from the original mock design are not shown rather than fabricating them.

## Files and data format

```
Figure/
  RUN_FIGURE.bat / RUN_CONSOLE.bat / run.sh
  src/             Java application and tests
  web/             Figure browser interface
  data/ledger.txt  append-only transaction records
  config.txt       placeholder AI key
  TEST_RESULTS.txt verified tests and limitations
```

UTF-8 `data/ledger.txt` uses pipe separators. The following are record layouts, not live sample data:

```
PRODUCT|id|name|lowStockThreshold
CAPITAL|YYYY-MM-DD|amountRM|note
PURCHASE|YYYY-MM-DD|productId|quantity|unitCostRM|invoice
SALE|YYYY-MM-DD|productId|quantity|unitPriceRM
EXPENSE|YYYY-MM-DD|amountRM|category|description|invoice
```

`data/account.txt`: business name, email, random salt and PBKDF2 password hash on separate lines. Never share real data files. Sessions are memory-only and reset when the server stops; sign in again afterward. `data/dashboard.txt`, `report_*.txt`, `expense_summary_*.txt`, `forecast.txt` contain JSON report text. `data/ai_log.txt` records AI responses and fallback messages. The Java ledger is the permanent source of truth. Do not edit ledger entries manually. Backup the whole data directory when the application is stopped. `.gitignore` excludes the real config, local data and compiled classes. Fresh demo data may be isolated by running `java -Dniaga.data=demo-data -cp out Main` (stop existing server first). The app is localhost-only, not a production cloud/multi-tenant service. It has no password reset, multi-user sharing, receipt OCR or transaction edit/delete. Keep records in chronological order to preserve inventory cost calculations.

## Testing and handoff

See TEST_RESULTS.txt. Run Java unit tests using `java -cp out BackendTest` with the placeholder config. The local server, real HTTP workflows and XLSX files were tested. V2 Java regression tests and frontend template rendering against real HTTP responses passed. Browser end-to-end automation could not run due to environment navigation restrictions; manually follow the demo sequence in your browser before recording the presentation. Windows launcher also requires local testing on Windows. No submission or GitHub push was performed. The group must still complete the report, presentation and official submission items and verify live AI with an authorized key. Check the deadline and instructor-specific instructions on the official portal.

## V5 screenshot-led UI update
See `UI_V5_NOTES.txt` for changes, verification and upgrade instructions. The AI endpoint accepts an optional `question` field (up to 500 characters), sent with the existing `mode` field. Live AI still requires configuration. The visible chat history is retained while signed in on the current page session; each AI request uses fresh business context rather than prior chat turns.

## V6: responsive Windows, web browser and phone access

Figure is a responsive browser application served by the same Java backend. It is not a separate native Android/iOS app. The visual identity of V5 remains intact.

### On Windows (this computer only)

1. Extract the ZIP and open the `Figure` folder.
2. Double-click `RUN_FIGURE.bat` (JDK 17+ required).
3. Open `http://127.0.0.1:8080` in Chrome, Edge or another browser. Resize the window freely.

### Use the same business on your phone

1. Stop any running Figure server (Ctrl+C in its terminal).
2. Connect your Windows PC and phone to the same **trusted private** Wi-Fi or personal hotspot.
3. Double-click `RUN_PHONE_MODE.bat`. If Windows Firewall asks, allow Java on Private networks only. Do not disable the firewall.
4. The terminal lists the computer's private IPv4 phone URLs, such as `http://192.168.1.10:8080`. Choose the address belonging to the active Wi-Fi adapter (check `ipconfig` if unsure).
5. Type that exact address into Safari or Chrome on the phone. Register once, or sign in with your existing local business account on both devices.
6. Keep the PC and Java terminal running. Both devices use the same Java ledger on the host PC. Use the refresh icon or navigate to another page to fetch the latest data. Each browser has an independent session; logging out affects only that browser. Up to 16 sessions are kept in memory, and restarting Java ends all sessions.

On macOS/Linux use `./run.sh --lan`, or `java -cp out Main --lan` after compiling. To choose a different port, use `java -cp out Main --lan 8081`.

If the phone cannot connect: verify that both devices are on the same network, the printed IPv4 address is correct, and Windows Firewall permits TCP 8080 on the private network. Some campus/guest Wi-Fi networks isolate devices; a trusted personal hotspot can avoid that limitation. VPN/virtual adapters may produce extra addresses that are not reachable by the phone.

**Security:** Phone mode is optional and uses plain HTTP, intended only for trusted private networks and demonstrations. It is not a public/cloud deployment, does not provide HTTPS, and is not suitable for sending sensitive financial data over public Wi-Fi. Do not forward the port through a router or expose the server to the Internet. Default `RUN_FIGURE.bat` remains loopback-only. The business remains a single local vendor account, not a multi-tenant system. Live AI still requires a valid ILMU API key.

### Upgrade from V5

Stop the existing Java server. Back up your existing `data/` directory and `config.txt`. Extract V6 in a new folder and copy the backed-up `data/` directory and `config.txt` into that folder, replacing the blank defaults. Run V6. All existing ledger formats and calculations remain compatible. There is no data migration. Do not run two servers against the same data folder simultaneously.

### Responsive behaviour

- Wide desktop: navigation sidebar and horizontally arranged key metrics.
- Tablet and narrow desktop window: adaptive metric grids and stacked forms where necessary.
- Mobile: full-width revenue card, compact financial cards, original action tiles and touch-friendly controls; inventory tables become cards.
- Chat: a dedicated scrolling message area, fixed-in-layout composer, landscape and safe-area support.
- Refresh icon: retrieve current shared business data without changing devices.

See `V6_TEST_RESULTS.txt` for exact verification and limitations.
