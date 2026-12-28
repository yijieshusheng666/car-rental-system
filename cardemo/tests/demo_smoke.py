"""Run against a fresh, isolated demo profile only. See README for setup."""
import os
import re

from playwright.sync_api import expect, sync_playwright


def check_demo(page, root):
    session = page.request.get(root + "api/user/session").json()["data"]
    if not session["demo"]:
        raise RuntimeError("This test only runs against the in-memory demo profile")
    page.goto(root)
    expect(page.locator("#grid a")).to_have_count(3)
    page.locator("#city").select_option(label="上海")
    page.locator("#store").select_option(index=1)
    page.locator("#quick button").click()
    expect(page.locator("#trip")).to_contain_text("上海")
    page.locator("#keyword").fill("无此车型")
    page.keyboard.press("Enter")
    page.locator("#clear").click()
    page.locator("#keyword").fill("卡罗拉")
    page.keyboard.press("Enter")
    page.locator("#grid a").click()
    page.locator(".plan").nth(1).click()
    expect(page.locator(".total strong")).to_have_text("¥336")
    page.locator("#submit").click()

    page.locator("#send").click()
    expect(page.locator("#hint")).to_contain_text("演示验证码")
    code = re.search(r"[0-9]{6}", page.locator("#hint").inner_text()).group()
    page.locator("#code").fill(code)
    page.locator(".agree input").check()
    page.locator("#submit").click()
    expect(page.locator("#store")).to_have_value("4")
    page.locator("#person").fill("测试租客")
    expect(page.locator(".total strong")).to_have_text("¥336")
    page.locator("#submit").click()
    page.locator("#pay").click()
    first = page.locator(".order").first
    expect(first).to_contain_text("¥336.00")
    first.locator("[data-do=cancel]").click()
    page.locator("#apply").click()
    expect(first).to_contain_text("已取消")

    page.set_viewport_size({"width": 390, "height": 844})
    page.locator("[data-do=review]").first.click()
    page.locator("#content").fill("演示还车评价")
    page.locator("#apply").click()
    expect(page.locator("[data-do=review]")).to_have_count(0)
    page.goto(root + "store.html")
    page.locator("#more").click()
    expect(page.locator(".store")).to_have_count(6)
    page.locator("#term").fill("杭州")
    page.keyboard.press("Enter")
    expect(page.locator(".store")).to_have_count(1)
    page.locator(".store button").click()
    page.locator("#in").click()
    page.locator(".pop a").last.click()
    expect(page.locator("#trip")).to_contain_text("杭州")
    page.locator('nav a[href="ai-assistant.html"]').click()
    page.locator("#prompts button").first.click()
    page.locator(".suggest").click()
    expect(page.locator("#reserve h2")).to_be_visible()
    page.goto(root + "profile.html")
    page.locator("#out").click()
    page.wait_for_url("**/index.html")

    page.goto(root + "login.html")
    page.get_by_role("button", name="密码登录").click()
    page.locator("#account").fill("admin")
    page.locator("#password").fill("AdminDemo2026!")
    page.locator(".agree input").check()
    page.locator("#submit").click()
    page.wait_for_url("**/admin.html")
    with page.expect_download() as download:
        page.locator("#export").click()
    assert "ORD-" in download.value.path().read_text(encoding="utf-8-sig")
    page.locator("[data-key=orders]").click()
    expect(page.locator("#title")).to_have_text("订单管理")
    page.locator("#find").fill("ORD-12")
    page.locator("[data-task=pickup]").click()
    page.locator("#apply").click()
    expect(page.locator("#rows")).to_contain_text("已取车")
    page.locator("[data-task=finish]").click()
    page.locator("#apply").click()
    expect(page.locator("#rows")).to_contain_text("已完成")
    page.locator("[data-key=reviews]").click()
    expect(page.locator("#title")).to_have_text("评论管理")
    page.locator("#find").fill("演示还车评价")
    page.locator("[data-task=delete]").click()
    page.locator("#apply").click()
    expect(page.locator("#rows")).to_contain_text("暂无记录")


if __name__ == "__main__":
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch(channel=os.getenv("BROWSER_CHANNEL"))
        page = browser.new_page(locale="zh-CN", viewport={"width": 1344, "height": 840})
        errors = []
        page.on("pageerror", lambda error: errors.append(str(error)))
        port = int(os.getenv("PORT", "8080"))
        check_demo(page, f"http://127.0.0.1:{port}/")
        assert not errors, errors
        browser.close()
        print("Demo booking and administration checks passed.")
