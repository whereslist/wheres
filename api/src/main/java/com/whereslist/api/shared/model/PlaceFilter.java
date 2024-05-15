package com.whereslist.api.shared.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 *
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public final class PlaceFilter {

	/** Indicates whether it is commercial or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isCommercial;

	/** Indicates whether it is mobile or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isMobile;

	/** Indicates whether it is a nature or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isNature;

	/** Indicates whether it is a residence or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isResidence;

	/** Indicates whether it is public a space or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isPublicSpace;

	public PlaceFilter() {
	}

	public PlaceFilter(boolean isCommercial, boolean isMobile, boolean isNature, boolean isResidence,
			boolean isPublicSpace) {
		this.isCommercial = isCommercial;
		this.isMobile = isMobile;
		this.isNature = isNature;
		this.isResidence = isResidence;
		this.isPublicSpace = isPublicSpace;
	}

	public boolean isCommercial() {
		return isCommercial;
	}

	public void setCommercial(boolean isCommercial) {
		this.isCommercial = isCommercial;
	}

	public boolean isMobile() {
		return isMobile;
	}

	public void setMobile(boolean isMobile) {
		if (!this.isNature) {
			this.isMobile = isMobile;
		}
	}

	public boolean isNature() {
		return isNature;
	}

	public void setNature(boolean isNature) {
		if (!this.isMobile) {
			this.isNature = isNature;
		}
	}

	public boolean isResidence() {
		return isResidence;
	}

	public void setResidence(boolean isResidence) {
		this.isResidence = isResidence;
	}

	public boolean isPublicSpace() {
		return isPublicSpace;
	}

	public void setPublicSpace(boolean isPublicSpace) {
		this.isPublicSpace = isPublicSpace;
	}

}
