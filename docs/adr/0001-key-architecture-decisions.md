# ADR 0001: key architecture decisions

Status: accepted (December 2026)

## Context

Shrinking packages and 'take 3, pay 2' offers make it hard to see which product is cheaper, often in a shop with no signal.

## Decisions

- **Java core, TeaVM output.** One language, tested on a plain JDK, shipped as a small script.
- **No framework and no npm.** Fewer moving parts and dependencies.
- **Cache first.** Instant start in a shop with weak signal; updates apply on the next visit.

## Consequences

- Prices are typed by hand: there is no barcode or shelf label reader.
- It compares price per quantity only, not quality or expiry date.
- Changing the currency changes the symbol only; amounts are not converted.
- Clearing the browser data empties the cart.
