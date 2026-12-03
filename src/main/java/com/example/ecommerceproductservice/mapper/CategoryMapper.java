package com.example.ecommerceproductservice.mapper;

import com.example.ecommerceproductservice.dto.request.CategoryRequest;
import com.example.ecommerceproductservice.dto.response.CategoryResponse;
import com.example.ecommerceproductservice.entity.Category;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CategoryMapper {

    CategoryResponse toResponse(Category category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    Category toEntity(CategoryRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    void updateEntityFromRequest(CategoryRequest request, @MappingTarget Category category);
}
