# Security

## Reporting a vulnerability

Report it privately to contact@digitalprojects.dev. Please include the steps to reproduce, the affected commit and the impact you see. Do not open a public issue first. Reports are answered in good faith. There is no bug bounty program.

## Supported versions

Only the latest commit on `main` is maintained.

## Scope

In scope: The code in `src/` and `scripts/`.

Out of scope (documented limits, not vulnerabilities):

- Prices are typed by hand: there is no barcode or shelf label reader.
- It compares price per quantity only, not quality or expiry date.
- Changing the currency changes the symbol only; amounts are not converted.
- Clearing the browser data empties the cart.

## Design

No account, no server, no analytics. BigDecimal arithmetic, strict Content-Security-Policy, user text rendered as text only, damaged storage lines dropped.
