from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.chrome.options import Options
import time

options = Options()
driver = webdriver.Chrome(options=options)

try:
    # Check registration page
    print("=" * 80)
    print("CHECKING REGISTRATION PAGE")
    print("=" * 80)
    driver.get("https://acoustic-union.com/en-ww/account/register")
    time.sleep(3)
    
    print(f"\nCurrent URL: {driver.current_url}")
    print(f"Page title: {driver.title}")
    
    # Find all input fields
    inputs = driver.find_elements(By.TAG_NAME, "input")
    print(f"\n{len(inputs)} input fields found:")
    for i, inp in enumerate(inputs, 1):
        print(f"{i}. Type: {inp.get_attribute('type')}, Name: {inp.get_attribute('name')}, ID: {inp.get_attribute('id')}, Placeholder: {inp.get_attribute('placeholder')}")
    
    # Find forms
    forms = driver.find_elements(By.TAG_NAME, "form")
    print(f"\n{len(forms)} forms found")
    
    # Check login page
    print("\n" + "=" * 80)
    print("CHECKING LOGIN PAGE")
    print("=" * 80)
    driver.get("https://acoustic-union.com/en-ww/account/login")
    time.sleep(3)
    
    print(f"\nCurrent URL: {driver.current_url}")
    
    inputs = driver.find_elements(By.TAG_NAME, "input")
    print(f"\n{len(inputs)} input fields found:")
    for i, inp in enumerate(inputs, 1):
        print(f"{i}. Type: {inp.get_attribute('type')}, Name: {inp.get_attribute('name')}, ID: {inp.get_attribute('id')}, Placeholder: {inp.get_attribute('placeholder')}")
    
    input("\nPress Enter to close browser...")
    
finally:
    driver.quit()
