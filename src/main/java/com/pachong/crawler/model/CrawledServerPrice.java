package com.pachong.crawler.model;

public class CrawledServerPrice {
    private String serverName;
    private String price;
    private String currency;
    private String billingCycle;
    private String sourceUrl;

    public CrawledServerPrice(String serverName, String price, String currency, String billingCycle, String sourceUrl) {
        this.serverName = serverName;
        this.price = price;
        this.currency = currency;
        this.billingCycle = billingCycle;
        this.sourceUrl = sourceUrl;
    }

    public String getServerName() {
        return serverName;
    }

    public String getPrice() {
        return price;
    }

    public String getCurrency() {
        return currency;
    }

    public String getBillingCycle() {
        return billingCycle;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }
}
