package com.pachong.crawler.controller;

import com.pachong.crawler.model.CrawledServerPrice;
import com.pachong.crawler.service.AliCloudPriceCrawlerService;
import com.pachong.crawler.service.ExcelExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/crawler/alicloud")
public class CrawlerController {

    private final AliCloudPriceCrawlerService crawlerService;
    private final ExcelExportService excelExportService;

    public CrawlerController(AliCloudPriceCrawlerService crawlerService, ExcelExportService excelExportService) {
        this.crawlerService = crawlerService;
        this.excelExportService = excelExportService;
    }

    @GetMapping("/prices/export")
    public ResponseEntity<byte[]> exportAliCloudPricesExcel() throws IOException {
        List<CrawledServerPrice> prices = crawlerService.crawlPrices();
        byte[] excelBytes = excelExportService.exportPrices(prices);

        String filename = "alicloud-server-prices-" + LocalDate.now() + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelBytes);
    }
}
