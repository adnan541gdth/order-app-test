# Report

Student: 202310816

> Note: following the instructor's instruction, I implemented two test levels
> (unit and API). The UI level was not required.

## 1. Which defect did you find first, and which test exposed it? What was the fix?

By comparing the business rules in the README with the code of OrderService.checkout, I found two defects:

- Defect 1: the quantity check used "quantity < 0", so quantity 0 was accepted and an order with total 0 was created (HTTP 201) instead of being rejected with 400.
  Covered by the unit test quantityZeroIsRejected and the API test "quantity of zero returns 400".
  Fix: changed the check to "quantity <= 0".
- Defect 2: the discount used "subtotal >= 100", but the README says the discount applies only when the subtotal is greater than 100.
  Covered by the unit test subtotalOfExactly100GetsNoDiscount (an order of exactly 100 must not be discounted) and the API test "no discount at exactly 100".
  Fix: changed the check to "subtotal > 100".

Both defects are fixed in the final code, and all tests pass on the pipeline.

## 2. Which level gave feedback fastest? Which was slowest? Times you saw.

Unit tests: 25 seconds (from the Actions log, job unit-tests)
API tests: 27 seconds (from the Actions log, job api-tests)
Fastest: unit tests  Slowest: API tests  Why: API tests must start the whole Spring Boot application and wait about 14 seconds until it responds on port 8080, while unit tests need no running server.

## 3. Why do the UI tests run last, and what would happen if the order were reversed?

(UI tests are not implemented in my project, but the principle applies.) UI tests are the slowest
and most fragile: they need a running app and a real browser. They should run last, only after the cheaper
levels pass, so a simple logic bug is caught in seconds by a unit test instead of minutes later by a browser.
If the order were reversed, every small defect would waste pipeline time and produce a confusing UI failure
that hides the real cause.

## 4. What did you change so the tests could run on the pipeline and not only on your machine?

- The pipeline starts the backend itself (mvn spring-boot:run) and waits until port 8080 responds before the API tests run.
- Java 25 is installed with actions/setup-java (Temurin) and Node with actions/setup-node, so nothing depends on my laptop.
- The api-tests job runs only after unit-tests succeeds (needs: unit-tests).

## 5. One test that was flaky or failed for a reason you did not expect. What caused it?

After the intentional break, my fix commit failed with "unclosed string literal" in OrderController.java because I deleted a closing quote while editing the file by hand. The unit-tests job failed at compile time, so api-tests never started. I corrected the line and the pipeline turned green. Earlier, a command pasted into CMD failed with "No plugin found for prefix 'test'" and typing it by hand fixed it.

## Links

- GitHub repository: https://github.com/adnan541gdth/order-app-test
- Red run (intentional failure): https://github.com/adnan541gdth/order-app-test/actions/runs/50402094998
- Green run (latest): https://github.com/adnan541gdth/order-app-test/actions/runs/50408018282
- Merged Pull Request: https://github.com/adnan541gdth/order-app-test/pull/1
``