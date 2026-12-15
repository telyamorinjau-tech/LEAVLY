import os
import pytest
from appium import webdriver
from appium.options.ios import XCUITestOptions
from appium.webdriver.common.appiumby import AppiumBy
from selenium.webdriver.support.ui import WebDriverWait

@pytest.mark.skipif(os.getenv("PLATFORM","android").lower()!="ios",reason="iOS only")
def test_first_launch_demo_flow():
    options=XCUITestOptions().load_capabilities({"platformName":"iOS","appium:automationName":"XCUITest","appium:app":os.environ["APP_PATH"],"appium:udid":os.environ["DEVICE_UDID"],"appium:noReset":False})
    d=webdriver.Remote(os.getenv("APPIUM_URL","http://127.0.0.1:4723"),options=options)
    try:
        def find(identifier):
            return WebDriverWait(d,20).until(lambda x:x.find_element(AppiumBy.ACCESSIBILITY_ID,identifier))
        find("onboarding_intro_btn_skip").click()
        find("account_demo_btn_guest").click()
        assert find("dashboard_home_pto_balance").is_displayed()
        find("dashboard_btn_notifications").click()
        assert find("notifications_btn_read_all").is_displayed()
    finally:
        d.quit()
