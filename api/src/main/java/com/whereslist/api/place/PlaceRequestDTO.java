package com.whereslist.api.place;

import com.whereslist.api.address.Address;
import com.whereslist.api.category.Category;
import com.whereslist.api.shared.model.Filter;
import com.whereslist.api.shared.model.PhoneNumber;

public record PlaceRequestDTO(String alias, String name, byte[] photo, Address address, PhoneNumber phoneNumber, Category category, Filter filter) {

}
