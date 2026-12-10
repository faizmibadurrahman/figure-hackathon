# FIGURE | FOP Hackathon 2026
Team HackATon · Universiti Malaya · Track 8: Fintech & Personal Finance · SDG 8.3

A responsive financial assistant for street vendors, with a Java 17 backend, plain object arrays, text-file persistence, Scanner console menu, inventory, sales, expenses, profit reports, XLSX export and an ILMU AI integration.

## See Our Report on `Figure_Project_Report_Public.docx` 

## Run locally
Install JDK 17 or newer. Copy `config.example.txt` to `config.txt` (optional for offline guidance). On Windows double-click `RUN_FIGURE.bat`; on Linux/macOS run `bash run.sh`. Open http://127.0.0.1:8080 and create a local account. Use `RUN_CONSOLE.bat` or `java -cp out Main --console` for the console menu.

## Public web demo (Render)
Create a Render Web Service using this public GitHub repository, select Docker runtime and free plan, then deploy. Render sets the PORT and external hostname. The Dockerfile starts the Java server and serves the real frontend and API together.

**Shared demonstration account:** `demo@example.com` / `FigureDemo2026`. The demo is seeded with fictional sample transactions and is shared by visitors. Do not enter real personal or financial information. Data may be reset on redeploy or instance replacement. Live AI is disabled in public demo mode to protect API keys; offline guidance is labelled. For live AI use the local installation and your own ILMU API key in config.txt. This is not a production multi-tenant service.

## Test
`javac --release 17 -encoding UTF-8 -d out src/*.java` then `java -cp out BackendTest` (with placeholder/no config only). See DEVELOPMENT_NOTES.md and V6_TEST_RESULTS.txt for original application details. The public hosting adaptation adds hostname validation, Docker configuration and a seeded demo account.

Original frontend design reference: https://github.com/ganasman/figure-fe

[![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https%3A%2F%2Fgithub.com%2Ffaizmibadurrahman%2Ffigure-hackathon)
