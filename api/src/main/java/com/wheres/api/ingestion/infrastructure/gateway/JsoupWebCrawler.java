package com.wheres.api.ingestion.infrastructure.gateway;

import com.wheres.api.ingestion.application.gateway.WebCrawlerGateway;
import crawlercommons.robots.BaseRobotRules;
import crawlercommons.robots.SimpleRobotRulesParser;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JsoupWebCrawler implements WebCrawlerGateway {

    private static final Logger logger = LoggerFactory.getLogger(JsoupWebCrawler.class);
    private static final String USER_AGENT = "WheresBot/1.0 (+https://wheres.app/bot)";
    private static final int TIMEOUT_MS = 15_000;
    private static final int MAX_BODY_SIZE = 2 * 1024 * 1024; // 2MB

    private final Map<String, BaseRobotRules> robotsCache = new ConcurrentHashMap<>();
    private final SimpleRobotRulesParser robotsParser = new SimpleRobotRulesParser();

    @Override
    public Optional<CrawlResult> fetch(String url) {
        try {
            if (!isAllowedByRobotsTxt(url)) {
                logger.debug("Blocked by robots.txt: {}", url);
                return Optional.empty();
            }

            Connection.Response response = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(TIMEOUT_MS)
                    .maxBodySize(MAX_BODY_SIZE)
                    .followRedirects(true)
                    .ignoreHttpErrors(true)
                    .execute();

            int statusCode = response.statusCode();
            if (statusCode >= 400) {
                logger.debug("HTTP {} for URL: {}", statusCode, url);
                return Optional.empty();
            }

            String contentType = response.contentType();
            if (contentType != null && !contentType.contains("text/html")) {
                logger.debug("Non-HTML content type {} for URL: {}", contentType, url);
                return Optional.empty();
            }

            return Optional.of(new CrawlResult(
                    response.body(),
                    response.url().toString(),
                    statusCode
            ));

        } catch (Exception e) {
            logger.debug("Failed to fetch {}: {}", url, e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public boolean isAllowedByRobotsTxt(String url) {
        try {
            URI uri = URI.create(url);
            String robotsUrl = uri.getScheme() + "://" + uri.getHost() + "/robots.txt";

            BaseRobotRules rules = robotsCache.computeIfAbsent(uri.getHost(), host -> {
                try {
                    byte[] robotsContent = Jsoup.connect(robotsUrl)
                            .userAgent(USER_AGENT)
                            .timeout(5_000)
                            .ignoreContentType(true)
                            .ignoreHttpErrors(true)
                            .execute()
                            .bodyAsBytes();
                    return robotsParser.parseContent(robotsUrl, robotsContent, "text/plain", USER_AGENT);
                } catch (Exception e) {
                    // If robots.txt can't be fetched, assume allowed
                    return robotsParser.parseContent(robotsUrl, new byte[0], "text/plain", USER_AGENT);
                }
            });

            return rules.isAllowed(url);
        } catch (Exception e) {
            return true; // If parsing fails, assume allowed
        }
    }
}
