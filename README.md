# Alicloud 服务器价格爬虫（Java）

新增了一个 Spring Boot Controller，用于：

1. 爬取阿里云 ECS 价格页面中的价格信息
2. 生成 Excel 文件并下载

## 启动

```bash
mvn spring-boot:run
```

## 接口

- `GET /api/crawler/alicloud/prices/export`

调用后将返回一个 `.xlsx` 文件。
