@standing-orders
Feature: Standing orders
  A customer sets up recurring payments from an account; they are validated, listed and can be cancelled once.

  Scenario: A monthly standing order is set up as active
    When I set up a "MONTHLY" standing order of 1200.0 from "ACC-1001" to "ACC-2002" starting "2027-01-05"
    Then the response status is 201
    And the response matches the schema "standing-order.json"
    And the standing order id starts with "SO-"
    And the response contains the fields:
      | accountId  | ACC-1001   |
      | toAccount  | ACC-2002   |
      | amount     | 1200.0     |
      | frequency  | MONTHLY    |
      | status     | ACTIVE     |
      | nextRunOn  | 2027-01-05 |

  Scenario: A standing order with a zero amount is rejected
    When I set up a "MONTHLY" standing order of 0.0 from "ACC-1001" to "ACC-2002" starting "2027-01-05"
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"
    And the response contains the fields:
      | error.fields[0] | amount |

  Scenario: A standing order starting in the past is refused
    When I set up a "WEEKLY" standing order of 50.0 from "ACC-1001" to "ACC-2002" starting "2020-01-01"
    Then the response status is 422
    And the error code is "START_DATE_IN_PAST"
    And the error message is "firstRunOn 2020-01-01 is in the past"

  Scenario: An account's standing orders are listed
    When I list the standing orders of account "ACC-1001"
    Then the response status is 200
    And the standing order list has 2 entries all from account "ACC-1001"
    And every standing order has an id, an amount, a frequency and a status

  Scenario: Cancelling a standing order marks it cancelled
    Given I fetch standing order "SO-7001"
    And the response contains the fields:
      | status | ACTIVE |
    When I cancel standing order "SO-7001"
    Then the response status is 200
    And the response matches the schema "standing-order.json"
    And the response contains the fields:
      | status | CANCELLED |
    And the response has the fields:
      | cancelledOn |
    When I fetch standing order "SO-7001"
    Then the response contains the fields:
      | status | CANCELLED |

  Scenario: Cancelling the same standing order twice is a conflict
    Given I cancel standing order "SO-7001"
    When I cancel standing order "SO-7001"
    Then the response status is 409
    And the error code is "ALREADY_CANCELLED"

  Scenario: An unknown standing order returns 404
    When I fetch standing order "SO-0000"
    Then the response status is 404
    And the error code is "STANDING_ORDER_NOT_FOUND"
    And the error message is "Standing order SO-0000 not found"
