package com.wheres.api.event.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for event listing filters.
 */
public class EventListingFilter {
    private String q;
    private String status;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String sort;

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getDateFrom() { return dateFrom; }
    public void setDateFrom(LocalDate dateFrom) { this.dateFrom = dateFrom; }

    public LocalDate getDateTo() { return dateTo; }
    public void setDateTo(LocalDate dateTo) { this.dateTo = dateTo; }

    public BigDecimal getPriceMin() { return priceMin; }
    public void setPriceMin(BigDecimal priceMin) { this.priceMin = priceMin; }

    public BigDecimal getPriceMax() { return priceMax; }
    public void setPriceMax(BigDecimal priceMax) { this.priceMax = priceMax; }

    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
}
