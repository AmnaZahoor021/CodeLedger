import time
import unittest
import os
from selenium import webdriver
from selenium.webdriver.chrome.options import Options
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC


class CodeLedgerTest(unittest.TestCase):

    def setUp(self):
        options = Options()
        options.add_argument("--start-maximized")

        self.driver = webdriver.Chrome(options=options)
        self.driver.get("http://localhost:5500")

        os.makedirs("selenium_tests/screenshots", exist_ok=True)

    # TC-01: Homepage loads
    def test_TC01_homepage_load(self):
        self.assertIn("CodeLedger", self.driver.title)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC01_homepage.png"
        )

    # TC-02: Homepage title
    def test_TC02_homepage_title(self):
        self.assertEqual(
            "CodeLedger",
            self.driver.title.split("|")[0].strip()
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC02_homepage_title.png"
        )

    # TC-03: Signup navigation
    def test_TC03_signup_navigation(self):
        signup_button = WebDriverWait(self.driver, 10).until(
            EC.element_to_be_clickable((By.LINK_TEXT, "Get Started"))
        )

        signup_button.click()

        WebDriverWait(self.driver, 10).until(
            EC.title_contains("Sign Up")
        )

        self.assertEqual("Sign Up | CodeLedger", self.driver.title)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC03_signup_page.png"
        )

    # TC-04: Enter valid signup details
    def test_TC04_signup_enter_data(self):
        self.driver.get("http://localhost:5500/signup.html")

        self.driver.find_element(By.ID, "fullName").send_keys("Hamna Test")
        self.driver.find_element(By.ID, "signupEmail").send_keys(
            "hamna.test@example.com"
        )
        self.driver.find_element(By.ID, "signupPassword").send_keys(
            "Test@12345"
        )
        self.driver.find_element(By.ID, "confirmPassword").send_keys(
            "Test@12345"
        )
        self.driver.find_element(By.ID, "terms").click()

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC04_signup_entered_data.png"
        )

    def test_TC05_invalid_email(self):
        self.driver.get("http://localhost:5500/signup.html")

        self.driver.find_element(By.ID, "fullName").send_keys("Hamna Test")
        self.driver.find_element(By.ID, "signupEmail").send_keys("hamna123")
        self.driver.find_element(By.ID, "signupPassword").send_keys("Test@12345")
        self.driver.find_element(By.ID, "confirmPassword").send_keys("Test@12345")
        self.driver.find_element(By.ID, "terms").click()

        # Screenshot showing entered invalid data
        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC05_invalid_email_entered.png"
        )

        self.driver.find_element(
            By.CSS_SELECTOR, "button[type='submit']"
        ).click()

        # Wait briefly for validation notification
        import time
        time.sleep(2)

        # Screenshot showing validation notification
        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC05_invalid_email_notification.png"
        )
    def test_TC06_password_mismatch(self):
        self.driver.get("http://localhost:5500/signup.html")

        self.driver.find_element(By.ID, "fullName").send_keys("Hamna Test")
        self.driver.find_element(By.ID, "signupEmail").send_keys("hamna.test2@example.com")
        self.driver.find_element(By.ID, "signupPassword").send_keys("Test@12345")
        self.driver.find_element(By.ID, "confirmPassword").send_keys("Different@123")
        self.driver.find_element(By.ID, "terms").click()

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC06_password_mismatch_entered.png"
        )

        self.driver.find_element(
            By.CSS_SELECTOR, "button[type='submit']"
        ).click()

        import time
        time.sleep(2)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC06_password_mismatch_notification.png"
        )
    def test_TC07_login_navigation(self):
        self.driver.find_element(By.LINK_TEXT, "Login").click()

        WebDriverWait(self.driver, 10).until(
            EC.title_contains("Login")
        )

        self.assertEqual("Login | CodeLedger", self.driver.title)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC07_login_page.png"
        )
    def test_TC08_login_enter_data(self):
        self.driver.get("http://localhost:5500/login.html")

        self.driver.find_element(By.ID, "email").send_keys(
            "hamna.test@example.com"
        )
        self.driver.find_element(By.ID, "password").send_keys(
            "Test@12345"
        )

        self.driver.find_element(
            By.CSS_SELECTOR, "button[type='submit']"
        ).click()

        import time
        time.sleep(3)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC08_login_after_click.png"
        )
    def test_TC09_invalid_login(self):
        self.driver.get("http://localhost:5500/login.html")

        self.driver.find_element(By.ID, "email").send_keys(
            "wronguser@example.com"
        )
        self.driver.find_element(By.ID, "password").send_keys(
            "Wrong@12345"
        )

        self.driver.find_element(
            By.CSS_SELECTOR, "button[type='submit']"
        ).click()

        import time
        time.sleep(3)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC09_invalid_login.png"
        )
    def test_TC10_empty_login(self):
        self.driver.get("http://localhost:5500/login.html")

        self.driver.find_element(
            By.CSS_SELECTOR, "button[type='submit']"
        ).click()

        time.sleep(2)

        message = self.driver.find_element(
            By.CSS_SELECTOR, "#loginForm .auth-message"
        )

        self.assertTrue(message.is_displayed())
        self.assertIn(
            "Please enter your email and password.",
            message.text
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC10_empty_login_notification.png"
        )
    def test_TC11_password_visibility(self):
        self.driver.get("http://localhost:5500/login.html")

        password = self.driver.find_element(By.ID, "password")
        password.send_keys("Test@12345")

        toggle = self.driver.find_element(By.ID, "togglePassword")
        toggle.click()

        self.assertEqual("text", password.get_attribute("type"))

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC11_password_visible.png"
        )

        toggle.click()

        self.assertEqual("password", password.get_attribute("type"))

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC11_password_hidden.png"
        )
    def test_TC12_remember_me(self):
        self.driver.get("http://localhost:5500/login.html")

        remember = self.driver.find_element(By.ID, "remember")
        remember.click()

        self.assertTrue(remember.is_selected())

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC12_remember_me_selected.png"
        )
    def test_TC13_password_required(self):
        self.driver.get("http://localhost:5500/login.html")

        self.driver.find_element(By.ID, "email").send_keys(
            "hamna.test@example.com"
        )

        self.driver.find_element(
            By.CSS_SELECTOR, "button[type='submit']"
        ).click()

        time.sleep(2)

        message = self.driver.find_element(
            By.CSS_SELECTOR, "#loginForm .auth-message"
        )

        self.assertTrue(message.is_displayed())
        self.assertIn(
            "Please enter your email and password.",
            message.text
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC13_password_required.png"
        )
    def test_TC14_email_required(self):
        self.driver.get("http://localhost:5500/login.html")

        self.driver.find_element(By.ID, "password").send_keys("Test@12345")

        self.driver.find_element(
            By.CSS_SELECTOR, "button[type='submit']"
        ).click()

        time.sleep(2)

        message = self.driver.find_element(
            By.CSS_SELECTOR, "#loginForm .auth-message"
        )

        self.assertTrue(message.is_displayed())
        self.assertIn(
            "Please enter your email and password.",
            message.text
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC14_email_required.png"
        )
    def test_TC15_signup_password_visibility(self):
        self.driver.get("http://localhost:5500/signup.html")

        password = self.driver.find_element(By.ID, "signupPassword")
        password.send_keys("Test@12345")

        toggle = self.driver.find_element(
            By.CSS_SELECTOR, 'button[data-target="signupPassword"]'
        )

        toggle.click()
        self.assertEqual("text", password.get_attribute("type"))

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC15_signup_password_visible.png"
        )

        toggle.click()
        self.assertEqual("password", password.get_attribute("type"))

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC15_signup_password_hidden.png"
        )
    def test_TC16_confirm_password_visibility(self):
        self.driver.get("http://localhost:5500/signup.html")

        password = self.driver.find_element(By.ID, "confirmPassword")
        password.send_keys("Test@12345")

        toggle = self.driver.find_element(
            By.CSS_SELECTOR, 'button[data-target="confirmPassword"]'
        )

        toggle.click()
        self.assertEqual("text", password.get_attribute("type"))

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC16_confirm_password_visible.png"
        )

        toggle.click()
        self.assertEqual("password", password.get_attribute("type"))

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC16_confirm_password_hidden.png"
        )
    def test_TC17_successful_login(self):
        self.driver.get("http://localhost:5500/login.html")

        self.driver.find_element(By.ID, "email").send_keys(
            "hamna123@gmail.com"
        )
        
        self.driver.find_element(By.ID, "password").send_keys(
            "hamna123"
        )
        self.driver.find_element(
            By.CSS_SELECTOR, "button[type='submit']"
        ).click()

        time.sleep(5)

        print("Current URL:", self.driver.current_url)

        messages = self.driver.find_elements(
            By.CSS_SELECTOR, "#loginForm .auth-message"
        )

        if messages:
            print("Login message:", messages[0].text)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC17_login_result.png"
        )

        self.assertIn("dashboard.html", self.driver.current_url)

    # TC18: Dashboard blocks unauthenticated users
    def test_TC18_dashboard_blocks_unauthenticated_user(self):
        self.driver.execute_script(
            "localStorage.clear(); sessionStorage.clear();"
        )

        self.driver.get("http://localhost:5500/dashboard.html")

        WebDriverWait(self.driver, 10).until(
            EC.url_contains("login.html")
        )

        self.assertIn("login.html", self.driver.current_url)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC18_unauthenticated_redirect.png"
        )

    # TC19: Dashboard displays logged-in user's name
    def test_TC19_dashboard_displays_logged_in_user(self):
        self.driver.get("http://localhost:5500/login.html")

        self.driver.find_element(By.ID, "email").send_keys(
            "hamna123@gmail.com"
        )

        self.driver.find_element(By.ID, "password").send_keys(
            "hamna123"
        )

        self.driver.find_element(
            By.CSS_SELECTOR, "button[type='submit']"
        ).click()

        WebDriverWait(self.driver, 15).until(
            EC.url_contains("dashboard.html")
        )

        user_name = WebDriverWait(self.driver, 10).until(
            EC.visibility_of_element_located(
                (By.CSS_SELECTOR, ".dashboard-user h6")
            )
        )

        self.assertEqual("hamna", user_name.text.strip().lower())

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC19_dashboard_user_name.png"
        )

    # TC20: Dashboard displays logged-in user's avatar initial
    def test_TC20_dashboard_displays_user_avatar_initial(self):
        self.driver.get("http://localhost:5500/login.html")

        self.driver.find_element(By.ID, "email").send_keys(
            "hamna123@gmail.com"
        )

        self.driver.find_element(By.ID, "password").send_keys(
            "hamna123"
        )

        self.driver.find_element(
            By.CSS_SELECTOR, "button[type='submit']"
        ).click()

        WebDriverWait(self.driver, 15).until(
            EC.url_contains("dashboard.html")
        )

        avatar = WebDriverWait(self.driver, 10).until(
            EC.visibility_of_element_located(
                (By.CSS_SELECTOR, ".dashboard-user .user-avatar")
            )
        )

        WebDriverWait(self.driver, 10).until(
            lambda driver: avatar.text.strip() == "H"
        )

        self.assertEqual("H", avatar.text.strip())

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC20_dashboard_user_avatar.png"
        )

    # Helper: Login before testing dashboard
    def _login_to_dashboard(self):
        self.driver.get("http://localhost:5500/login.html")

        self.driver.find_element(By.ID, "email").send_keys(
            "hamna123@gmail.com"
        )
        self.driver.find_element(By.ID, "password").send_keys(
            "hamna123"
        )
        self.driver.find_element(
            By.CSS_SELECTOR, "button[type='submit']"
        ).click()

        WebDriverWait(self.driver, 15).until(
            EC.url_contains("dashboard.html")
        )

        WebDriverWait(self.driver, 10).until(
            EC.visibility_of_element_located(
                (By.CSS_SELECTOR, ".dashboard-topbar")
            )
        )

    # TC21: Dashboard loads successfully
    def test_TC21_dashboard_loads_successfully(self):
        self._login_to_dashboard()

        self.assertIn("dashboard.html", self.driver.current_url)
        self.assertTrue(
            self.driver.find_element(
                By.CSS_SELECTOR, ".dashboard-main"
            ).is_displayed()
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC21_dashboard_load.png"
        )

    # TC22: Welcome banner displays correctly
    def test_TC22_dashboard_welcome_banner(self):
        self._login_to_dashboard()

        banner = self.driver.find_element(
            By.CSS_SELECTOR, ".dashboard-welcome"
        )

        self.assertTrue(banner.is_displayed())
        self.assertIn(
            "Your development workspace",
            banner.text
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC22_welcome_banner.png"
        )

    # TC23: Sidebar navigation is visible
    def test_TC23_dashboard_sidebar_navigation(self):
        self._login_to_dashboard()

        sidebar = self.driver.find_element(
            By.CSS_SELECTOR, ".dashboard-sidebar"
        )

        links = sidebar.find_elements(
            By.CSS_SELECTOR, ".sidebar-nav a"
        )

        self.assertTrue(sidebar.is_displayed())
        self.assertGreaterEqual(len(links), 8)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC23_sidebar_navigation.png"
        )

    # TC24: All eight dashboard statistics cards render
    def test_TC24_dashboard_statistics_cards(self):
        self._login_to_dashboard()

        WebDriverWait(self.driver, 15).until(
            lambda driver: len(
                driver.find_elements(
                    By.CSS_SELECTOR, ".dashboard-stats .stat-card"
                )
            ) == 8
        )

        cards = self.driver.find_elements(
            By.CSS_SELECTOR, ".dashboard-stats .stat-card"
        )

        labels = [
            card.find_element(By.TAG_NAME, "p").text.strip()
            for card in cards
        ]

        expected = [
            "Projects",
            "Code Submissions",
            "Completed Reviews",
            "Total Findings",
            "Critical Findings",
            "High Findings",
            "Medium Findings",
            "Low Findings"
        ]

        self.assertEqual(expected, labels)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC24_dashboard_statistics.png"
        )

    # TC25: Recent Code Reviews section displays
    def test_TC25_recent_code_reviews_section(self):
        self._login_to_dashboard()

        heading = self.driver.find_element(
            By.XPATH,
            "//h3[normalize-space()='Recent Code Reviews']"
        )

        self.assertTrue(heading.is_displayed())

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC25_recent_code_reviews.png"
        )

    # TC26: Priority Findings section displays
    def test_TC26_priority_findings_section(self):
        self._login_to_dashboard()

        panel = self.driver.find_element(
            By.CSS_SELECTOR, ".priority-panel"
        )

        self.assertTrue(panel.is_displayed())
        self.assertIn("Fix These Bugs First", panel.text)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC26_priority_findings.png"
        )

    # TC27: Code Health section displays
    def test_TC27_code_health_section(self):
        self._login_to_dashboard()

        panel = self.driver.find_element(
            By.CSS_SELECTOR, ".dashboard-health-grid"
        )

        self.assertTrue(panel.is_displayed())
        self.assertIn("Code Health Overview", panel.text)
        self.assertIn("Overall Code Quality", panel.text)
        self.assertIn("Technical debt", panel.text)
        self.assertIn("Overall debt level", panel.text)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC27_code_health.png"
        )

    # TC28: Sidebar collapses successfully
    def test_TC28_sidebar_collapse(self):
        self._login_to_dashboard()

        toggle = WebDriverWait(self.driver, 10).until(
            EC.element_to_be_clickable(
                (By.CSS_SELECTOR, ".sidebar-collapse-toggle")
            )
        )

        toggle.click()

        WebDriverWait(self.driver, 5).until(
            EC.presence_of_element_located(
                (By.CSS_SELECTOR, "body.sidebar-collapsed")
            )
        )

        self.assertEqual(
            "false",
            toggle.get_attribute("aria-expanded")
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC28_sidebar_collapse.png"
        )

    # TC29: Sidebar expands successfully
    def test_TC29_sidebar_expand(self):
        self._login_to_dashboard()

        toggle = WebDriverWait(self.driver, 10).until(
            EC.element_to_be_clickable(
                (By.CSS_SELECTOR, ".sidebar-collapse-toggle")
            )
        )

        # Collapse sidebar first
        toggle.click()

        WebDriverWait(self.driver, 5).until(
            EC.presence_of_element_located(
                (By.CSS_SELECTOR, "body.sidebar-collapsed")
            )
        )

        # Expand sidebar
        toggle = self.driver.find_element(
            By.CSS_SELECTOR, ".sidebar-collapse-toggle"
        )
        toggle.click()

        WebDriverWait(self.driver, 5).until(
            lambda driver: "sidebar-collapsed" not in
            driver.find_element(By.TAG_NAME, "body").get_attribute("class")
        )

        self.assertEqual(
            "true",
            toggle.get_attribute("aria-expanded")
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC29_sidebar_expand.png"
        )

    # TC30: Dashboard project count matches backend
    def test_TC30_project_statistics_match_backend(self):
        self._login_to_dashboard()

        WebDriverWait(self.driver, 15).until(
            lambda driver: len(
                driver.find_elements(
                    By.CSS_SELECTOR, ".dashboard-stats .stat-card"
                )
            ) == 8
        )

        result = self.driver.execute_async_script("""
            const done = arguments[arguments.length - 1];

            window.CodeLedgerAPI.request("/projects")
                .then(projects => {
                    done({
                        success: true,
                        count: projects.length
                    });
                })
                .catch(error => {
                    done({
                        success: false,
                        message: error.message
                    });
                });
        """)

        self.assertTrue(
            result["success"],
            result.get("message", "Backend request failed")
        )

        project_card = next(
            card for card in self.driver.find_elements(
                By.CSS_SELECTOR, ".dashboard-stats .stat-card"
            )
            if card.find_element(By.TAG_NAME, "p").text.strip() == "Projects"
        )

        displayed_count = int(
            project_card.find_element(By.TAG_NAME, "h3").text
        )

        self.assertEqual(result["count"], displayed_count)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC30_project_statistics.png"
        )

    # TC31: Dashboard submission count matches backend
    def test_TC31_submission_statistics_match_backend(self):
        self._login_to_dashboard()

        result = self.driver.execute_async_script("""
            const done = arguments[arguments.length - 1];
            const API = window.CodeLedgerAPI;

            API.request("/projects")
                .then(projects => Promise.all(
                    projects.map(project =>
                        API.request(`/projects/${project.id}/submissions`)
                    )
                ))
                .then(groups => {
                    const count = groups.reduce(
                        (total, submissions) => total + submissions.length, 0
                    );
                    done({success: true, count});
                })
                .catch(error => done({
                    success: false,
                    message: error.message
                }));
        """)

        self.assertTrue(
            result["success"],
            result.get("message", "Backend request failed")
        )

        card = next(
            card for card in self.driver.find_elements(
                By.CSS_SELECTOR, ".dashboard-stats .stat-card"
            )
            if card.find_element(By.TAG_NAME, "p").text.strip()
            == "Code Submissions"
        )

        displayed_count = int(
            card.find_element(By.TAG_NAME, "h3").text
        )

        self.assertEqual(result["count"], displayed_count)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC31_submission_statistics.png"
        )

    # TC32: Completed review count matches backend
    def test_TC32_review_statistics_match_backend(self):
        self._login_to_dashboard()

        result = self.driver.execute_async_script("""
            const done = arguments[arguments.length - 1];
            const API = window.CodeLedgerAPI;

            API.request("/projects")
                .then(projects => Promise.all(
                    projects.map(async project => {
                        const submissions = await API.request(
                            `/projects/${project.id}/submissions`
                        );

                        const reviewGroups = await Promise.all(
                            submissions.map(submission =>
                                API.request(
                                    `/projects/${project.id}/submissions/${submission.id}/reviews`
                                )
                            )
                        );

                        return reviewGroups.reduce(
                            (total, reviews) => total + reviews.length, 0
                        );
                    })
                ))
                .then(counts => done({
                    success: true,
                    count: counts.reduce((total, count) => total + count, 0)
                }))
                .catch(error => done({
                    success: false,
                    message: error.message
                }));
        """)

        self.assertTrue(
            result["success"],
            result.get("message", "Backend request failed")
        )

        card = next(
            card for card in self.driver.find_elements(
                By.CSS_SELECTOR, ".dashboard-stats .stat-card"
            )
            if card.find_element(By.TAG_NAME, "p").text.strip()
            == "Completed Reviews"
        )

        displayed_count = int(
            card.find_element(By.TAG_NAME, "h3").text
        )

        self.assertEqual(result["count"], displayed_count)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC32_review_statistics.png"
        )

    # TC33: Total findings count matches backend
    def test_TC33_findings_statistics_match_backend(self):
        self._login_to_dashboard()

        result = self.driver.execute_async_script("""
            const done = arguments[arguments.length - 1];
            const API = window.CodeLedgerAPI;

            API.request("/projects")
                .then(projects => Promise.all(
                    projects.map(async project => {
                        const submissions = await API.request(
                            `/projects/${project.id}/submissions`
                        );

                        const reviewGroups = await Promise.all(
                            submissions.map(submission =>
                                API.request(
                                    `/projects/${project.id}/submissions/${submission.id}/reviews`
                                )
                            )
                        );

                        return reviewGroups.reduce(
                            (total, reviews) =>
                                total + reviews.reduce(
                                    (sum, review) =>
                                        sum + (review.findings || []).length,
                                    0
                                ),
                            0
                        );
                    })
                ))
                .then(counts => done({
                    success: true,
                    count: counts.reduce((total, count) => total + count, 0)
                }))
                .catch(error => done({
                    success: false,
                    message: error.message
                }));
        """)

        self.assertTrue(
            result["success"],
            result.get("message", "Backend request failed")
        )

        card = next(
            card for card in self.driver.find_elements(
                By.CSS_SELECTOR, ".dashboard-stats .stat-card"
            )
            if card.find_element(By.TAG_NAME, "p").text.strip()
            == "Total Findings"
        )

        displayed_count = int(
            card.find_element(By.TAG_NAME, "h3").text
        )

        self.assertEqual(result["count"], displayed_count)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC33_findings_statistics.png"
        )

    # TC34: Findings are displayed in severity order
    def test_TC34_findings_severity_prioritization(self):
        self._login_to_dashboard()

        result = self.driver.execute_async_script("""
            const done = arguments[arguments.length - 1];

            (async () => {
                try {
                    const API = window.CodeLedgerAPI;
                    const projects = await API.request("/projects");
                    const findings = [];

                    for (const project of projects) {
                        const submissions = await API.request(
                            `/projects/${project.id}/submissions`
                        );

                        for (const submission of submissions) {
                            const reviews = await API.request(
                                `/projects/${project.id}/submissions/${submission.id}/reviews`
                            );

                            for (const review of reviews) {
                                (review.findings || []).forEach(finding => {
                                    findings.push({
                                        ...finding,
                                        projectName: project.name
                                    });
                                });
                            }
                        }
                    }

                    const rank = {
                        CRITICAL: 1,
                        HIGH: 2,
                        MEDIUM: 3,
                        LOW: 4
                    };

                    findings.sort((a, b) =>
                        (rank[String(a.severity || "LOW").toUpperCase()] || 5)
                        -
                        (rank[String(b.severity || "LOW").toUpperCase()] || 5)
                    );

                    done({
                        success: true,
                        findings: findings.slice(0, 10).map((f, index) => [
                            String(index + 1),
                            f.title || f.description || "—",
                            f.projectName || "—",
                            String(f.severity || "LOW").toUpperCase(),
                            f.ruleCode || "—",
                            String(f.lineNumber ?? "—")
                        ])
                    });

                } catch (error) {
                    done({
                        success: false,
                        message: error.message
                    });
                }
            })();
        """)

        self.assertTrue(
            result["success"],
            result.get("message", "Backend request failed")
        )

        table = self.driver.find_element(
            By.CSS_SELECTOR, ".priority-panel table tbody"
        )

        if not result["findings"]:
            self.assertIn("No findings yet", table.text)
        else:
            rows = table.find_elements(By.TAG_NAME, "tr")

            displayed = [
                [cell.text.strip() for cell in row.find_elements(By.TAG_NAME, "td")]
                for row in rows
            ]

            self.assertEqual(result["findings"], displayed)

            severity_order = {
                "CRITICAL": 1,
                "HIGH": 2,
                "MEDIUM": 3,
                "LOW": 4
            }

            severities = [row[3] for row in displayed]

            ranks = [
                severity_order.get(value, 5)
                for value in severities
            ]

            self.assertEqual(sorted(ranks), ranks)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC34_findings_severity_order.png"
        )

    # TC35: Create project, upload Python file and generate code review
    def test_TC35_complete_code_submission_workflow(self):
        # Login
        self._login_to_dashboard()

        # Open Submit Code page
        self.driver.get("http://localhost:5500/submit_code.html")

        project_select = WebDriverWait(self.driver, 15).until(
            EC.presence_of_element_located((By.ID, "projectId"))
        )

        # Create a new project
        project_name = f"Selenium Upload Test {int(time.time())}"

        self.driver.find_element(
            By.ID, "newProjectName"
        ).send_keys(project_name)

        self.driver.find_element(
            By.ID, "newProjectDescription"
        ).send_keys("Automated Selenium code submission testing")

        self.driver.find_element(
            By.ID, "createProjectButton"
        ).click()

        create_button = self.driver.find_element(
            By.ID, "createProjectButton"
        )

        try:
            WebDriverWait(self.driver, 20).until(
                lambda driver: driver.find_element(
                    By.ID, "projectStatus"
                ).get_attribute("textContent").strip() != ""
            )
        except Exception:
            print("PROJECT NAME:",
                  self.driver.find_element(By.ID, "newProjectName").get_attribute("value"))
            print("CREATE BUTTON TEXT:", create_button.text)
            print("CREATE BUTTON DISABLED:", create_button.get_attribute("disabled"))
            print("PROJECT STATUS HTML:",
                  self.driver.find_element(By.ID, "projectStatus").get_attribute("outerHTML"))
            print("CURRENT URL:", self.driver.current_url)

            self.driver.save_screenshot(
                "selenium_tests/screenshots/TC35_project_creation_debug.png"
            )
            raise

        status_text = self.driver.find_element(
            By.ID, "projectStatus"
        ).text.strip()

        print("PROJECT CREATION STATUS:", status_text)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC35_project_creation_debug.png"
        )

        self.assertIn(
            "created successfully",
            status_text.lower(),
            f"Project creation failed: {status_text}"
        )

        WebDriverWait(self.driver, 10).until(
            lambda driver: project_select.get_attribute("value") != ""
        )

        self.assertEqual(
            project_name,
            project_select.find_element(
                By.CSS_SELECTOR, "option:checked"
            ).text
        )

        # Save project creation evidence
        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC35_project_created.png"
        )

        # Upload sample Python file
        file_input = self.driver.find_element(By.ID, "codeFile")

        self.driver.execute_script("""
            arguments[0].removeAttribute('hidden');
            arguments[0].style.display = 'block';
        """, file_input)

        file_path = os.path.abspath(
            "selenium_tests/sample_code.py"
        )

        file_input.send_keys(file_path)

        # Verify file and automatic language detection
        WebDriverWait(self.driver, 10).until(
            EC.visibility_of_element_located(
                (By.CLASS_NAME, "selected-file-item")
            )
        )

        WebDriverWait(self.driver, 10).until(
            lambda driver:
                driver.find_element(By.ID, "language").get_attribute("value")
                == "python"
        )

        WebDriverWait(self.driver, 10).until(
            lambda driver:
                "calculate_total" in
                driver.find_element(By.ID, "sourceCode").get_attribute("value")
        )

        self.assertIn(
            "sample_code.py",
            self.driver.find_element(By.ID, "selectedFiles").text
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC35_python_file_selected.png"
        )

        # Submit code and generate review
        self.driver.find_element(
            By.CSS_SELECTOR, "#codeReviewForm button[type='submit']"
        ).click()

        WebDriverWait(self.driver, 30).until(
            lambda driver: driver.execute_script(
                "return document.getElementById('reviewResult').open;"
            )
        )

        WebDriverWait(self.driver, 60).until(
            lambda driver:
                "Successfully completed 1 code review"
                in driver.find_element(
                    By.ID, "reviewResultContent"
                ).text
        )

        review_text = self.driver.find_element(
            By.ID, "reviewResultContent"
        ).text

        self.assertIn("sample_code.py", review_text)
        self.assertIn("Quality score", review_text)
        self.assertIn("Findings detected", review_text)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC35_code_review_results.png"
        )


    # TC36: Upload Python file and detect programming language
    def test_TC36_python_file_upload_and_language_detection(self):
        self._login_to_dashboard()

        self.driver.get("http://localhost:5500/submit_code.html")

        file_input = WebDriverWait(self.driver, 15).until(
            EC.presence_of_element_located((By.ID, "codeFile"))
        )

        self.driver.execute_script("""
            arguments[0].removeAttribute('hidden');
            arguments[0].style.display = 'block';
        """, file_input)

        file_path = os.path.abspath(
            "selenium_tests/sample_code.py"
        )

        file_input.send_keys(file_path)

        WebDriverWait(self.driver, 15).until(
            lambda driver:
                "sample_code.py" in
                driver.find_element(By.ID, "selectedFiles").text
        )

        WebDriverWait(self.driver, 15).until(
            lambda driver:
                driver.find_element(By.ID, "language").get_attribute("value")
                == "python"
        )

        source = self.driver.find_element(
            By.ID, "sourceCode"
        ).get_attribute("value")

        self.assertTrue(source.strip())
        self.assertEqual(
            "python",
            self.driver.find_element(By.ID, "language").get_attribute("value")
        )

        self.assertIn("sample_code.py",
                      self.driver.find_element(By.ID, "selectedFiles").text)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC36_python_file_upload.png"
        )

    # TC37: Submit Python file and generate code review
    def test_TC37_submit_python_file_and_generate_review(self):
        self._login_to_dashboard()

        self.driver.get("http://localhost:5500/submit_code.html")

        # Create an independent project for this submission test
        result = self.driver.execute_async_script("""
            const done = arguments[arguments.length - 1];

            window.CodeLedgerAPI.request("/projects", {
                method: "POST",
                body: JSON.stringify({
                    name: "Selenium Review Project " + Date.now(),
                    description: "Automated code submission testing"
                })
            })
            .then(project => done({
                success: true,
                id: project.id
            }))
            .catch(error => done({
                success: false,
                message: error.message
            }));
        """)

        self.assertTrue(
            result["success"],
            result.get("message", "Project creation failed")
        )

        project_id = str(result["id"])

        self.driver.get(
            "http://localhost:5500/submit_code.html?projectId=" + project_id
        )

        project_select = WebDriverWait(self.driver, 15).until(
            lambda driver: driver.find_element(By.ID, "projectId")
            if driver.find_element(By.ID, "projectId").get_attribute("value")
            == project_id else False
        )

        file_input = self.driver.find_element(By.ID, "codeFile")

        self.driver.execute_script("""
            arguments[0].removeAttribute("hidden");
            arguments[0].style.display = "block";
        """, file_input)

        file_input.send_keys(
            os.path.abspath("selenium_tests/sample_code.py")
        )

        WebDriverWait(self.driver, 15).until(
            lambda driver:
                driver.find_element(By.ID, "language").get_attribute("value")
                == "python"
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC37_file_ready_for_review.png"
        )

        submit_button = WebDriverWait(self.driver, 10).until(
            EC.presence_of_element_located(
                (By.CSS_SELECTOR, "#codeReviewForm button[type='submit']")
            )
        )

        self.driver.execute_script(
            "arguments[0].scrollIntoView({block: 'center'});",
            submit_button
        )

        WebDriverWait(self.driver, 10).until(
            EC.element_to_be_clickable(
                (By.CSS_SELECTOR, "#codeReviewForm button[type='submit']")
            )
        )

        review_form = self.driver.find_element(
            By.ID, "codeReviewForm"
        )

        self.driver.execute_script(
            "arguments[0].requestSubmit();",
            review_form
        )

        WebDriverWait(self.driver, 60).until(
            lambda driver: driver.execute_script(
                "return document.getElementById('reviewResult').open;"
            )
        )

        WebDriverWait(self.driver, 90).until(
            lambda driver:
                "Successfully completed 1 code review(s)." in
                driver.find_element(
                    By.ID, "reviewResultContent"
                ).text
        )

        review_text = self.driver.find_element(
            By.ID, "reviewResultContent"
        ).text

        self.assertIn("sample_code.py", review_text)
        self.assertIn("Quality score", review_text)
        self.assertIn("Findings detected", review_text)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC37_code_review_generated.png"
        )

    # TC38: Verify code submission persists in backend
    def test_TC38_submission_persisted_in_backend(self):
        self._login_to_dashboard()

        # Create a dedicated test project
        project = self.driver.execute_async_script("""
            const done = arguments[arguments.length - 1];

            window.CodeLedgerAPI.request("/projects", {
                method: "POST",
                body: JSON.stringify({
                    name: "Submission Persistence Test " + Date.now(),
                    description: "Backend persistence verification"
                })
            })
            .then(data => done({success: true, id: data.id}))
            .catch(error => done({
                success: false,
                message: error.message
            }));
        """)

        self.assertTrue(
            project["success"],
            project.get("message", "Project creation failed")
        )

        project_id = str(project["id"])

        self.driver.get(
            "http://localhost:5500/submit_code.html?projectId="
            + project_id
        )

        file_input = WebDriverWait(self.driver, 15).until(
            EC.presence_of_element_located((By.ID, "codeFile"))
        )

        self.driver.execute_script("""
            arguments[0].removeAttribute("hidden");
            arguments[0].style.display = "block";
        """, file_input)

        file_input.send_keys(
            os.path.abspath("selenium_tests/sample_code.py")
        )

        WebDriverWait(self.driver, 15).until(
            lambda driver:
                driver.find_element(By.ID, "language").get_attribute("value")
                == "python"
        )

        self.driver.execute_script(
            "document.getElementById('codeReviewForm').requestSubmit();"
        )

        WebDriverWait(self.driver, 60).until(
            lambda driver:
                "Successfully completed 1 code review(s)." in
                driver.find_element(
                    By.ID, "reviewResultContent"
                ).text
        )

        # Verify submission exists in backend
        submissions = self.driver.execute_async_script("""
            const done = arguments[arguments.length - 1];

            window.CodeLedgerAPI.request(
                `/projects/${arguments[0]}/submissions`
            )
            .then(data => done({
                success: true,
                submissions: data
            }))
            .catch(error => done({
                success: false,
                message: error.message
            }));
        """, project_id)

        self.assertTrue(
            submissions["success"],
            submissions.get("message", "Could not retrieve submissions")
        )

        saved_files = [
            item["fileName"]
            for item in submissions["submissions"]
        ]

        self.assertIn("sample_code.py", saved_files)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC38_submission_persisted_backend.png"
        )

    # TC39: Reject unsupported file formats
    def test_TC39_reject_unsupported_file_format(self):
        self._login_to_dashboard()

        self.driver.get("http://localhost:5500/submit_code.html")

        file_input = WebDriverWait(self.driver, 15).until(
            EC.presence_of_element_located((By.ID, "codeFile"))
        )

        self.driver.execute_script("""
            arguments[0].removeAttribute("hidden");
            arguments[0].style.display = "block";
        """, file_input)

        file_input.send_keys(
            os.path.abspath("selenium_tests/invalid_file.txt")
        )

        status = WebDriverWait(self.driver, 10).until(
            EC.visibility_of_element_located((By.ID, "projectStatus"))
        )

        self.assertIn(
            "not a supported file",
            status.text.lower()
        )

        selected_files = self.driver.find_element(
            By.ID, "selectedFiles"
        )

        self.assertNotIn(
            "invalid_file.txt",
            selected_files.text
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC39_invalid_file_rejected.png"
        )

    # TC40: Remove selected uploaded file
    def test_TC40_remove_uploaded_file(self):
        self._login_to_dashboard()

        self.driver.get("http://localhost:5500/submit_code.html")

        file_input = WebDriverWait(self.driver, 15).until(
            EC.presence_of_element_located((By.ID, "codeFile"))
        )

        self.driver.execute_script("""
            arguments[0].removeAttribute("hidden");
            arguments[0].style.display = "block";
        """, file_input)

        file_input.send_keys(
            os.path.abspath("selenium_tests/sample_code.py")
        )

        WebDriverWait(self.driver, 10).until(
            EC.visibility_of_element_located(
                (By.CLASS_NAME, "selected-file-item")
            )
        )

        self.assertIn(
            "sample_code.py",
            self.driver.find_element(By.ID, "selectedFiles").text
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC40_file_selected.png"
        )

        remove_button = self.driver.find_element(
            By.CSS_SELECTOR, ".file-remove-btn"
        )

        self.driver.execute_script(
            "arguments[0].scrollIntoView({block: 'center'});",
            remove_button
        )

        self.driver.execute_script(
            "arguments[0].click();",
            remove_button
        )

        WebDriverWait(self.driver, 10).until(
            lambda driver: len(
                driver.find_elements(
                    By.CLASS_NAME, "selected-file-item"
                )
            ) == 0
        )

        remaining_files = self.driver.execute_script(
            "return document.getElementById('codeFile').files.length;"
        )

        self.assertEqual(0, remaining_files)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC40_file_removed.png"
        )

    # TC41: Upload multiple Python files and generate reviews
    def test_TC41_multiple_file_upload_and_review(self):
        self._login_to_dashboard()

        project = self.driver.execute_async_script("""
            const done = arguments[arguments.length - 1];

            window.CodeLedgerAPI.request("/projects", {
                method: "POST",
                body: JSON.stringify({
                    name: "Multiple Upload Test " + Date.now(),
                    description: "Multiple file upload testing"
                })
            })
            .then(data => done({success: true, id: data.id}))
            .catch(error => done({
                success: false,
                message: error.message
            }));
        """)

        self.assertTrue(project["success"])
        project_id = str(project["id"])

        self.driver.get(
            "http://localhost:5500/submit_code.html?projectId="
            + project_id
        )

        file_input = WebDriverWait(self.driver, 15).until(
            EC.presence_of_element_located((By.ID, "codeFile"))
        )

        self.driver.execute_script("""
            arguments[0].removeAttribute("hidden");
            arguments[0].style.display = "block";
        """, file_input)

        first_file = os.path.abspath(
            "selenium_tests/sample_code.py"
        )
        second_file = os.path.abspath(
            "selenium_tests/sample_code_second.py"
        )

        file_input.send_keys(first_file + "\n" + second_file)

        WebDriverWait(self.driver, 15).until(
            lambda driver: len(
                driver.find_elements(
                    By.CLASS_NAME, "selected-file-item"
                )
            ) == 2
        )

        selected_text = self.driver.find_element(
            By.ID, "selectedFiles"
        ).text

        self.assertIn("sample_code.py", selected_text)
        self.assertIn("sample_code_second.py", selected_text)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC41_multiple_files_selected.png"
        )

        self.driver.execute_script(
            "document.getElementById('codeReviewForm').requestSubmit();"
        )

        WebDriverWait(self.driver, 90).until(
            lambda driver:
                "Successfully completed 2 code review(s)." in
                driver.find_element(
                    By.ID, "reviewResultContent"
                ).text
        )

        review_text = self.driver.find_element(
            By.ID, "reviewResultContent"
        ).text

        self.assertIn("sample_code.py", review_text)
        self.assertIn("sample_code_second.py", review_text)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC41_multiple_file_reviews.png"
        )

    # TC42: Manual code entry and automatic review
    def test_TC42_manual_code_submission(self):
        self._login_to_dashboard()

        project = self.driver.execute_async_script("""
            const done = arguments[arguments.length - 1];

            window.CodeLedgerAPI.request("/projects", {
                method: "POST",
                body: JSON.stringify({
                    name: "Manual Code Test " + Date.now(),
                    description: "Manual editor testing"
                })
            })
            .then(data => done({success: true, id: data.id}))
            .catch(error => done({
                success: false,
                message: error.message
            }));
        """)

        self.assertTrue(
            project["success"],
            project.get("message", "Project creation failed")
        )

        project_id = str(project["id"])

        self.driver.get(
            "http://localhost:5500/submit_code.html?projectId="
            + project_id
        )

        WebDriverWait(self.driver, 20).until(
            lambda driver:
                "no saved code submissions yet" in
                driver.find_element(By.ID, "projectStatus")
                .get_attribute("textContent").lower()
        )

        code = """def multiply(a, b):
    result = a * b
    return result

print(multiply(5, 10))
"""

        # Set language, filename and source code
        self.driver.execute_script("""
            const language = document.getElementById("language");
            language.value = "python";
            language.dispatchEvent(
                new Event("change", {bubbles: true})
            );

            const filename = document.getElementById("manualFileName");
            filename.value = "manual_test.py";
            filename.dispatchEvent(
                new Event("input", {bubbles: true})
            );

            const source = document.getElementById("sourceCode");
            source.value = arguments[0];
            source.dispatchEvent(
                new Event("input", {bubbles: true})
            );
        """, code)

        # Verify entered values
        filename_value = self.driver.find_element(
            By.ID, "manualFileName"
        ).get_attribute("value")

        source_value = self.driver.find_element(
            By.ID, "sourceCode"
        ).get_attribute("value")

        self.assertEqual("manual_test.py", filename_value)
        self.assertEqual(code, source_value)
        self.assertEqual(
            "python",
            self.driver.find_element(By.ID, "language")
            .get_attribute("value")
        )

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC42_manual_code_entered.png"
        )

        # Submit code through the actual form handler
        self.driver.execute_script(
            "document.getElementById('codeReviewForm').requestSubmit();"
        )

        WebDriverWait(self.driver, 90).until(
            lambda driver:
                "Successfully completed 1 code review(s)." in
                driver.find_element(
                    By.ID, "reviewResultContent"
                ).text
        )

        result = self.driver.find_element(
            By.ID, "reviewResultContent"
        ).text

        self.assertIn("manual_test.py", result)
        self.assertIn("Quality score", result)
        self.assertIn("Findings detected", result)

        self.driver.save_screenshot(
            "selenium_tests/screenshots/TC42_manual_code_review.png"
        )
