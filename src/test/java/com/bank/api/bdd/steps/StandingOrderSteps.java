package com.bank.api.bdd.steps;

import com.bank.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class StandingOrderSteps {
    private final ScenarioContext ctx;

    public StandingOrderSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I set up a {string} standing order of {double} from {string} to {string} starting {string}")
    public void iSetUpAStandingOrder(String frequency, double amount, String from, String to, String firstRunOn) {
        ctx.lastResponse(ctx.api().createStandingOrder(from, to, amount, frequency, firstRunOn));
    }

    @When("I list the standing orders of account {string}")
    public void iListTheStandingOrdersOfAccount(String accountId) {
        ctx.lastResponse(ctx.api().standingOrders(accountId));
    }

    @When("I fetch standing order {string}")
    public void iFetchStandingOrder(String id) {
        ctx.lastResponse(ctx.api().standingOrder(id));
    }

    @When("I cancel standing order {string}")
    public void iCancelStandingOrder(String id) {
        ctx.lastResponse(ctx.api().cancelStandingOrder(id));
    }

    @Then("the standing order id starts with {string}")
    public void theStandingOrderIdStartsWith(String prefix) {
        String id = ctx.lastResponse().path("standingOrderId");
        assertTrue(id != null && id.startsWith(prefix), "standingOrderId was " + id);
    }

    @Then("the standing order list has {int} entries all from account {string}")
    public void theStandingOrderListHasEntriesAllFromAccount(int count, String accountId) {
        List<String> accounts = ctx.lastResponse().path("standingOrders.accountId");
        assertEquals(accounts.size(), count, "standingOrders.size");
        assertTrue(accounts.stream().allMatch(accountId::equals), "accounts: " + accounts);
    }

    @Then("every standing order has an id, an amount, a frequency and a status")
    public void everyStandingOrderHasIdAmountFrequencyStatus() {
        List<Object> ids = ctx.lastResponse().path("standingOrders.standingOrderId");
        List<Object> amounts = ctx.lastResponse().path("standingOrders.amount");
        List<Object> frequencies = ctx.lastResponse().path("standingOrders.frequency");
        List<Object> statuses = ctx.lastResponse().path("standingOrders.status");
        assertFalse(ids.isEmpty(), "No standing orders");
        assertTrue(ids.stream().noneMatch(v -> v == null) && amounts.stream().noneMatch(v -> v == null)
                && frequencies.stream().noneMatch(v -> v == null) && statuses.stream().noneMatch(v -> v == null),
                "Incomplete standing order in " + ctx.lastResponse().asString());
    }
}
