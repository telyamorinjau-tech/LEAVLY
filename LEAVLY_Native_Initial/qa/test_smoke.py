import os
import pytest
from appium import webdriver
from appium.options.android import UiAutomator2Options
from appium.options.ios import XCUITestOptions
from appium.webdriver.common.appiumby import AppiumBy
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
@pytest.fixture
def driver():
    ios=os.getenv("PLATFORM", "android").lower()=="ios"
    options=(XCUITestOptions() if ios else UiAutomator2Options()).load_capabilities({"platformName":"iOS" if ios else "Android", "appium:automationName":"XCUITest" if ios else "UiAutomator2", "appium:app":os.environ["APP_PATH"], "appium:udid":os.environ["DEVICE_UDID"], "appium:noReset":False})
    if ios:
        options.set_capability("appium:processArguments", {"args":["--leavly-ui-test"],"env":{}})
    d=webdriver.Remote(os.getenv("APPIUM_URL","http://127.0.0.1:4723"),options=options)
    yield d,ios
    d.quit()
def element(driver,ios,identifier):
    return WebDriverWait(driver,15).until(EC.presence_of_element_located((AppiumBy.ACCESSIBILITY_ID if ios else AppiumBy.ID,identifier)))
def test_dashboard(driver):
    d,ios=driver
    assert "80" in element(d,ios,"dashboard_home_pto_balance").text
    assert element(d,ios,"dashboard_home_wallet_balance").is_displayed()
