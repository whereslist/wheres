package com.wheres.api.review.application.dto;

import com.wheres.api.shared.enumerator.PriceRange;

import java.time.LocalDate;

/**
 * DTO for review listing filters.
 */
public class ReviewListingFilter {
    private String q;
    private Integer rating;
    private PriceRange priceRange;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private String sort;

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public PriceRange getPriceRange() { return priceRange; }
    public void setPriceRange(PriceRange priceRange) { this.priceRange = priceRange; }

    public LocalDate getDateFrom() { return dateFrom; }
    public void setDateFrom(LocalDate dateFrom) { this.dateFrom = dateFrom; }

    public LocalDate getDateTo() { return dateTo; }
    public void setDateTo(LocalDate dateTo) { this.dateTo = dateTo; }

    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
}
