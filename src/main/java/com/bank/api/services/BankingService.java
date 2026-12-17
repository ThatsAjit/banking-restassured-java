package com.bank.api.services;

import com.bank.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** Core banking API: accounts, deposits, withdrawals, transfers, standing orders and transaction history. */
public class BankingService {

    private final ApiClient client;

    public BankingService(ApiClient client) {
        this.client = client;
    }

    public Response account(String accountId) {
        return given().spec(client.spec()).get("/api/accounts/{id}", accountId);
    }

    public Response customerAccounts(String customerId) {
        return given().spec(client.spec()).get("/api/customers/{id}/accounts", customerId);
    }

    public Response deposit(String accountId, double amount, String memo) {
        return given().spec(client.spec())
                .body(Map.of("amount", amount, "memo", memo))
                .post("/api/accounts/{id}/deposits", accountId);
    }

    public Response withdraw(String accountId, double amount) {
        return given().spec(client.spec())
                .body(Map.of("amount", amount))
                .post("/api/accounts/{id}/withdrawals", accountId);
    }

    public Response transfer(String from, String to, double amount) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("fromAccount", from);
        if (to != null) {
            body.put("toAccount", to);
        }
        body.put("amount", amount);
        return given().spec(client.spec()).body(body).post("/api/transfers");
    }

    public Response createStandingOrder(String accountId, String toAccount, double amount, String frequency, String firstRunOn) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("toAccount", toAccount);
        body.put("amount", amount);
        body.put("frequency", frequency);
        body.put("firstRunOn", firstRunOn);
        return given().spec(client.spec()).body(body).post("/api/accounts/{id}/standing-orders", accountId);
    }

    public Response standingOrders(String accountId) {
        return given().spec(client.spec()).get("/api/accounts/{id}/standing-orders", accountId);
    }

    public Response standingOrder(String standingOrderId) {
        return given().spec(client.spec()).get("/api/standing-orders/{id}", standingOrderId);
    }

    public Response cancelStandingOrder(String standingOrderId) {
        return given().spec(client.spec()).delete("/api/standing-orders/{id}", standingOrderId);
    }

    public Response transactions(String accountId, String type) {
        var spec = given().spec(client.spec());
        if (type != null) {
            spec.queryParam("type", type);
        }
        return spec.get("/api/accounts/{id}/transactions", accountId);
    }
}
