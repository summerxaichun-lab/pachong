package com.pachong.crawler.service;

import com.pachong.crawler.model.CrawledServerPrice;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ExcelExportService {

    public byte[] exportPrices(List<CrawledServerPrice> prices) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            XSSFSheet sheet = workbook.createSheet("AliCloud Server Prices");

            Row header = sheet.createRow(0);
            createCell(header, 0, "Server Name");
            createCell(header, 1, "Price");
            createCell(header, 2, "Currency");
            createCell(header, 3, "Billing Cycle");
            createCell(header, 4, "Source URL");

            int rowNum = 1;
            for (CrawledServerPrice price : prices) {
                Row row = sheet.createRow(rowNum++);
                createCell(row, 0, price.getServerName());
                createCell(row, 1, price.getPrice());
                createCell(row, 2, price.getCurrency());
                createCell(row, 3, price.getBillingCycle());
                createCell(row, 4, price.getSourceUrl());
            }

            for (int i = 0; i <= 4; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private void createCell(Row row, int columnIndex, String value) {
        Cell cell = row.createCell(columnIndex);
        cell.setCellValue(value);
    }
}
