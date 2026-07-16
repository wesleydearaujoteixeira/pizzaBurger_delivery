package com.delivery.application.mapper;

import com.delivery.application.dto.catalog.CategoryResponse;
import com.delivery.application.dto.catalog.ProductResponse;
import com.delivery.domain.entity.Category;
import com.delivery.domain.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CatalogMapper {

    CategoryResponse toResponse(Category category);

    @Mapping(target = "categorySlug", source = "category.slug")
    ProductResponse toResponse(Product product);
}
