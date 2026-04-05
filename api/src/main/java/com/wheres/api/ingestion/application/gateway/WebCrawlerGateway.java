package com.wheres.api.ingestion.application.gateway;

import java.util.Optional;

public interface WebCrawlerGateway {

    record CrawlResult(String html, String finalUrl, int statusCode) {}

    Optional<CrawlResult> fetch(String url);

    boolean isAllowedByRobotsTxt(String url);
}
