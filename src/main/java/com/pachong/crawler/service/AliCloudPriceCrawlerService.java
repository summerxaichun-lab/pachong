package com.pachong.crawler.service;

import com.pachong.crawler.model.CrawledServerPrice;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AliCloudPriceCrawlerService {

    private static final String ECS_PRICE_URL = "https://www.alibabacloud.com/product/ecs/pricing";
    private static final Pattern PRICE_PATTERN = Pattern.compile("((US\\$|USD|\\$|¥|CNY)\\s?\\d+(\\.\\d+)?)|(\\d+(\\.\\d+)?\\s?(USD|US\\$|CNY|¥))", Pattern.CASE_INSENSITIVE);

    public List<CrawledServerPrice> crawlPrices() throws IOException {
        Document document = Jsoup.connect(ECS_PRICE_URL)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .timeout(15_000)
                .get();

        List<CrawledServerPrice> prices = parseTableRows(document);
        if (prices.isEmpty()) {
            prices = parsePriceLikeBlocks(document);
        }

        return prices;
    }

    private List<CrawledServerPrice> parseTableRows(Document document) {
        List<CrawledServerPrice> prices = new ArrayList<>();
        Elements rows = document.select("table tr");

        for (Element row : rows) {
            Elements columns = row.select("th, td");
            if (columns.size() < 2) {
                continue;
            }

            String rowText = row.text();
            Matcher matcher = PRICE_PATTERN.matcher(rowText);
            if (!matcher.find()) {
                continue;
            }

            String serverName = columns.getFirst().text();
            String detectedPrice = matcher.group();
            prices.add(new CrawledServerPrice(serverName, detectedPrice, resolveCurrency(detectedPrice), resolveBillingCycle(rowText), ECS_PRICE_URL));
        }

        return deduplicate(prices);
    }

    private List<CrawledServerPrice> parsePriceLikeBlocks(Document document) {
        List<CrawledServerPrice> prices = new ArrayList<>();
        Elements candidates = document.select("li, p, div, span");

        for (Element candidate : candidates) {
            String text = candidate.text();
            if (text == null || text.isBlank()) {
                continue;
            }

            Matcher matcher = PRICE_PATTERN.matcher(text);
            if (!matcher.find()) {
                continue;
            }

            String detectedPrice = matcher.group();
            String serverName = normalizeServerName(text.replace(detectedPrice, "").trim());
            if (serverName.isBlank()) {
                serverName = "Alibaba Cloud ECS";
            }

            prices.add(new CrawledServerPrice(serverName, detectedPrice, resolveCurrency(detectedPrice), resolveBillingCycle(text), ECS_PRICE_URL));
        }

        return deduplicate(prices);
    }

    private List<CrawledServerPrice> deduplicate(List<CrawledServerPrice> raw) {
        Set<String> fingerprints = new LinkedHashSet<>();
        List<CrawledServerPrice> cleaned = new ArrayList<>();

        for (CrawledServerPrice item : raw) {
            String fingerprint = item.getServerName() + "|" + item.getPrice();
            if (fingerprints.add(fingerprint)) {
                cleaned.add(item);
            }
        }

        return cleaned;
    }

    private String normalizeServerName(String text) {
        String name = text.replaceAll("\\s+", " ").trim();
        if (name.length() > 80) {
            return name.substring(0, 80);
        }
        return name;
    }

    private String resolveCurrency(String rawPrice) {
        String price = rawPrice.toUpperCase();
        if (price.contains("USD") || price.contains("US$") || price.contains("$")) {
            return "USD";
        }
        if (price.contains("CNY") || price.contains("¥")) {
            return "CNY";
        }
        return "UNKNOWN";
    }

    private String resolveBillingCycle(String text) {
        String lower = text.toLowerCase();
        if (lower.contains("hour")) {
            return "Hourly";
        }
        if (lower.contains("month")) {
            return "Monthly";
        }
        if (lower.contains("year")) {
            return "Yearly";
        }
        return "Unknown";
    }
}
