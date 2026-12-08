# the-internet – Selenium + TestNG + Allure demo

Java 17, Maven, Selenium 4, TestNG, Allure 2, Page Object Model.  
Target: https://the-internet.herokuapp.com/

The suite intentionally produces all four Allure statuses in one run:

| Status  | Test                                                               | Allure category |
|---------|--------------------------------------------------------------------|-----------------|
| PASSED  | `LoginTests.validLoginAndLogoutShouldSucceed` (CRITICAL)           | –               |
| PASSED  | `JavaScriptAlertsTests`, `DynamicLoadingTests`                     | –               |
| FAILED  | `LoginTests.invalidPasswordMessageMismatchIntentionalFailure`      | Product defects |
| BROKEN  | `BrokenScenarioTests.clickingNonExistentElementIntentionallyBreaks`| Test defects    |
| SKIPPED | `LoginTests.loginPageStaysVisibleAfterInvalidLogin` (dependsOn the FAILED test) | –  |

Prerequisites: JDK 17, Maven 3.8+, Google Chrome (chromedriver is resolved by Selenium Manager, so internet access is needed),
and the Allure CLI (https://allurereport.org/docs/install/).

Results directory used everywhere: `target/allure-results`.

## 1. Run the suite
```bash
mvn clean test -Dheadless=true
```
- `-Dheadless=true` runs headless Chrome. Without it, Chrome runs headed (default for local debugging).
- The build ends with `BUILD FAILURE` and a non-zero exit code, because the suite contains one intentionally
  failing and one intentionally broken test. Add `-Dmaven.test.failure.ignore=true` if the build should end as
  successful or UNSTABLE.

## 2. View the report locally
```bash
allure serve target/allure-results
```
or build a static report:
```bash
allure generate target/allure-results --clean -o target/allure-report
allure open target/allure-report
```
Expected: 3 passed, 1 failed, 1 broken, 1 skipped; screenshots on passed, failed and broken tests; categories
"Product defects" and "Test defects"; the Environment widget filled from `environment.properties`.

## 3. Verify the raw results
PowerShell:
```powershell
Get-ChildItem target\allure-results\*-result.json | ForEach-Object { (Get-Content $_ -Raw | ConvertFrom-Json) | Select-Object name,status }
Get-ChildItem target\allure-results\*.png
Get-Content target\allure-results\environment.properties
```
bash (needs `jq`):
```bash
for f in target/allure-results/*-result.json; do jq -r '[.name,.status]|@tsv' "$f"; done
ls target/allure-results/*.png
cat target/allure-results/environment.properties
```

## 4. Jenkins Freestyle project (Windows)
Prerequisites (Manage Jenkins):
- Plugins: **Allure Jenkins Plugin** (and Maven Integration if you want the Maven build step).
- Global Tool Configuration: add a **JDK 17**, a **Maven** installation, and an **Allure Commandline** installation.

Job:
1. **New Item** -> name it, choose **Freestyle project** -> OK.
2. **Source Code Management**
   * Git: enter the repository URL and branch, or
   * None, and use a local workspace: *General -> Advanced -> Use custom workspace* with the project folder
     (e.g. `C:\work\the-internet-allure-tests`).
3. **Build Steps -> Add build step -> Invoke top-level Maven targets**
   * Maven Version: your installation (`MyMaven`)
   * Goals: `clean test -Dheadless=true`
   * Optional (Advanced): add `-Dmaven.test.failure.ignore=true` to Goals so test failures mark the build UNSTABLE
     instead of FAILED.
4. **Post-build Actions -> Add post-build action -> Allure Report**
   * Results -> Path: `target/allure-results`
   * Report build policy: *For all builds* (the default), so the report is published even when tests fail.
5. **Save** -> **Build Now**. The **Allure Report** link appears on the job page.

If the Allure Report step reports "no results", check that the path is relative to the workspace and that
the console log shows tests ran.
