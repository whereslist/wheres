package com.wheres.api.service.application.dto;

import java.math.BigDecimal;

/**
 * DTO for service listing filters.
 */
public class ServiceListingFilter {
    private String q;
    private String categoryId;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String status;
    private String sort;

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public BigDecimal getPriceMin() { return priceMin; }
    public void setPriceMin(BigDecimal priceMin) { this.priceMin = priceMin; }

    public BigDecimal getPriceMax() { return priceMax; }
    public void setPriceMax(BigDecimal priceMax) { this.priceMax = priceMax; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
}
