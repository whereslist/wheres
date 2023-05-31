package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

}
