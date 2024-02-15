package com.whereslist.api.model.enumerator;

public enum Role {
	ROLE_ADMIN("admin"), ROLE_USER("user");

	private final String value;

	private Role(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}

}
