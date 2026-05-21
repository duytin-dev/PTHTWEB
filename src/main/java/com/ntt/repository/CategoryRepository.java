package com.ntt.repository;

import java.util.List;

import com.ntt.pojo.Category;

public interface CategoryRepository {

    Category findById(Long id);

    List<Category> findAll();
}
