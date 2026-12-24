# Kilojust

**Documents, English · Português · Français:** [Project brief](kilojust-dec-2026.pdf) · [User manual](docs/kilojust-manual-dec-2026.pdf) · [Quick guide](docs/kilojust-quick-guide-dec-2026.pdf)

**Which one is really cheaper? An offline unit price comparator and budget cart, written in Java and compiled to JavaScript.**

[![CI](https://github.com/lucianodias-eng-suncode/kilojust/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/lucianodias-eng-suncode/kilojust/actions/workflows/ci.yml) [![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

> **MVP kit:** [download the zip](https://github.com/lucianodias-eng-suncode/kilojust/releases/latest/download/kilojust.zip) · **[User guide](docs/USER-GUIDE.md)**

## Overview

- **Problem:** Shrinking packages and 'take 3, pay 2' offers make it hard to see which product is cheaper, often in a shop with no signal.
- **Solution:** Type two offers and see the price per kilo, litre, metre or unit with the promotion applied, then keep a cart with a budget limit. Works offline.
- **Evidence:** Core tests cover unit conversion, promotions, rounding, hostile input and damaged storage. A browser test runs the built app on Android (Chromium) and iPhone (WebKit) profiles.

## Architecture

```mermaid
flowchart LR
  J[Java core and UI] -- TeaVM --> JS[app.js]
  JS --> P[PWA page]
  P <--> S[(localStorage)]
  W[Service worker] -. offline .-> P
```

## Quick start

Requires JDK 17 or newer and Maven 3.9.

```bash
mvn -B package
python3 scripts/serve.py
```

## Languages

English (default), Brazilian Portuguese and French, picked from the browser language and changeable on screen. The Portuguese and French texts have not been reviewed by a second native speaker.

## Tests

```bash
bash test.sh
```

## Limits

- Prices are typed by hand: there is no barcode or shelf label reader.
- It compares price per quantity only, not quality or expiry date.
- Changing the currency changes the symbol only; amounts are not converted.
- Clearing the browser data empties the cart.

## Verify the download

```bash
gh attestation verify kilojust.zip --repo lucianodias-eng-suncode/kilojust
```

## About

SUN CODE .dev Solutions. A free, technological and educational project, open to dialogue: contact@digitalprojects.dev. Provided as is, under the MIT license.
