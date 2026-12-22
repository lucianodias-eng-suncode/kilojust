# Kilojust: user guide

For anyone who compares prices in the supermarket aisle.

## Get the kit

1. Download [kilojust.zip](https://github.com/lucianodias-eng-suncode/kilojust/releases/latest/download/kilojust.zip) and unzip it.
2. You need JDK 17 or newer and Maven 3.9.

## Run it on your computer

Open a terminal in the unzipped folder:
```bash
mvn -B package
python3 scripts/serve.py
```
Open http://127.0.0.1:8080.

## Use it

For each offer type the shelf price, the package size and the unit. For 'take 3, pay 2' set `Take` to 3 and `Pay` to 2.
The answer shows which offer is cheaper and by how much.
In the cart set a budget, add items and watch the total.

## Install it

After publishing on an HTTPS address, choose `Install app` or `Add to Home Screen` in the browser menu.

## Publish (optional)

Run `mvn -B package` and upload the folder `target/webapp` to any static host, such as Cloudflare Pages.

## Help

Open an issue at https://github.com/lucianodias-eng-suncode/kilojust/issues or write to contact@digitalprojects.dev. Do not send personal data.
