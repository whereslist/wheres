package com.whereslist.api.model;

public enum Role {
	ROLE_ADMIN("admin"),
	ROLE_USER("user");

	private final String key;

	private Role(String key) {
		this.key = key;
	}

	public String getRole() {
		return key;
	}

}
