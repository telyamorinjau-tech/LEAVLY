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
    d=webdriver.Remote(os.getenv("APPIUM_URL","http://127.0.0.1:4723"),options=options)
    yield d,ios
    d.quit()
def element(driver,ios,identifier):
    return WebDriverWait(driver,15).until(EC.presence_of_element_located((AppiumBy.ACCESSIBILITY_ID if ios else AppiumBy.ID,identifier)))
def enter_android_demo(d):
    # A clean v0.4 installation starts with the local sample-account flow.
    def click(identifier):
        WebDriverWait(d, 20).until(EC.element_to_be_clickable((AppiumBy.ID, identifier))).click()
    click("onboarding_btn_sign_in")
    click("auth_demo_employee_ava")
    click("auth_btn_continue")
    click("auth_checkbox_demo_consent")
    click("auth_btn_enter")

def test_dashboard(driver):
    d,ios=driver
    if not ios:
        enter_android_demo(d)
    assert "80" in element(d,ios,"dashboard_home_pto_balance").text
    assert element(d,ios,"dashboard_home_wallet_balance").is_displayed()

@pytest.mark.skipif(os.getenv('PLATFORM','android').lower()=='ios', reason='Android v0.4 only')
def test_premium_navigation(driver):
    d,ios=driver
    enter_android_demo(d)
    element(d,False,'dashboard_notifications').click()
    assert element(d,False,'notifications_mark_all').is_displayed()
    element(d,False,'notifications_filter_market').click()
    element(d,False,'navigation_main_tab_dashboard').click()
    def scroll_to(identifier):
        return d.find_element(AppiumBy.ANDROID_UIAUTOMATOR, 'new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().resourceId("'+identifier+'"))')
    scroll_to('dashboard_goals').click()
    field=element(d,False,'goals_target_input');field.send_keys('100')
    d.hide_keyboard()
    element(d,False,'goals_save').click()
    assert element(d,False,'goals_progress').is_displayed()
    element(d,False,'navigation_main_tab_dashboard').click()
    scroll_to('dashboard_analytics').click()
    element(d,False,'analytics_balance_wallet').click()
    assert element(d,False,'analytics_balance_sample_0').is_displayed()
