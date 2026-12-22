"""Real browser check of the published app: Android (Chromium) and iPhone (WebKit), portrait and landscape."""
import subprocess
import sys
import time

from playwright.sync_api import expect, sync_playwright

BASE = "http://127.0.0.1:8080/"
TARGETS = (("chromium", "Pixel 7"), ("chromium", "Galaxy S9+"), ("webkit", "iPhone 13"), ("webkit", "iPhone SE"))
EXPECTED = {"en-US": ("en", "$9.00 per kg", "Offer A is 19% cheaper."),
            "pt-BR": ("pt", "R$ 9,00 por kg", "A oferta A é 19% mais barata."),
            "fr-FR": ("fr", "9,00\u00a0€ par kg", "L’offre A est 19 % moins chère.")}


def check(page, expected, offline_capable):
    unit_price, verdict = expected
    for field, value in (("#a-price", "9"), ("#a-size", "1"), ("#b-price", "5"), ("#b-size", "450")):
        page.fill(field, value)
    page.select_option("#a-unit", "kg")
    page.select_option("#b-unit", "g")
    expect(page.locator("#a-result")).to_have_text(unit_price)
    expect(page.locator("#verdict")).to_have_text(verdict)
    page.fill("#budget", "10")
    page.fill("#item-name", "<b>Rice</b>")
    page.fill("#item-total", "12,50")
    page.locator("#add").tap()
    expect(page.locator("#list li")).to_have_count(1)
    expect(page.locator("#list li span")).to_contain_text("<b>Rice</b>")
    expect(page.locator("#over")).to_be_visible()
    page.fill("#item-total", "abc")
    page.locator("#add").tap()
    expect(page.locator("#invalid")).to_be_visible()
    for box in [b.bounding_box() for b in page.locator("button:visible, select, input").all()]:
        assert box["height"] >= 43.5, f"tap target of {box['height']}px"
    wide = page.evaluate("document.documentElement.scrollWidth - document.documentElement.clientWidth")
    assert wide <= 0, f"horizontal scroll of {wide}px"
    page.reload()
    expect(page.locator("#list li")).to_have_count(1)
    if offline_capable:
        page.evaluate("navigator.serviceWorker.ready.then(() => true)")
        page.reload()
        page.context.set_offline(True)
        page.reload()
        expect(page.locator("#list li")).to_have_count(1)
        page.context.set_offline(False)
    page.locator("#list button").tap()
    expect(page.locator("#list li")).to_have_count(0)


def main(engines):
    server = subprocess.Popen([sys.executable, "scripts/serve.py"])
    failures = []
    try:
        time.sleep(1.5)
        with sync_playwright() as pw:
            for engine, device in TARGETS:
                if engine not in engines:
                    continue
                browser = getattr(pw, engine).launch()
                for suffix in ("", " landscape"):
                    for locale, (language, *expected) in EXPECTED.items():
                        name = f"{engine} {device}{suffix} {locale}"
                        context = browser.new_context(**pw.devices[device + suffix], locale=locale)
                        page = context.new_page()
                        errors = []
                        page.on("pageerror", lambda e, errors=errors: errors.append(str(e)))
                        page.on("console", lambda m, errors=errors: m.type == "error" and errors.append(m.text))
                        try:
                            page.goto(BASE)
                            expect(page.locator("body[data-ready]")).to_be_attached(timeout=30000)
                            assert page.evaluate("document.documentElement.lang") == language, "wrong language"
                            check(page, expected, engine == "chromium")
                            assert not errors, f"page errors: {errors}"
                            print("ok  ", name)
                        except Exception as error:  # report every device, then fail
                            failures.append(name)
                            print("FAIL", name, error, errors)
                        context.close()
                browser.close()
    finally:
        server.terminate()
    print(f"failures: {len(failures)}")
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:] or ["chromium", "webkit"]))
