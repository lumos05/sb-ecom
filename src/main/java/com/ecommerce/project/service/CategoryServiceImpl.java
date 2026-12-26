package com.ecommerce.project.service;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.payload.CategoryResponse;
import com.ecommerce.project.repositories.CategoryRepository;
import org.apache.coyote.http2.Http2Protocol;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService{
    //private List<Category> categories= new ArrayList<>();

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder) {

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Category> categoryPage =categoryRepository.findAll(pageDetails);
        List<Category> categories = categoryPage.getContent();
         if(categoryRepository.count()==0)
              throw new APIException("No category created till now!!");

         List<CategoryDTO> categoryDTOS = categories.stream().map(
                 category->modelMapper.map(category, CategoryDTO.class)
         ).toList();

         CategoryResponse categoryResponse = new CategoryResponse();
         categoryResponse.setContent(categoryDTOS);
         categoryResponse.setPageNumber(categoryPage.getNumber());
         categoryResponse.setPageSize(categoryPage.getSize());
         categoryResponse.setTotalElements(categoryPage.getTotalElements());
         categoryResponse.setTotalPages(categoryPage.getTotalPages());
         categoryResponse.setLastPage(categoryPage.isLast());
        return  categoryResponse;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category = modelMapper.map(categoryDTO,Category.class);
        Category categoryFromDB = categoryRepository.findByCategoryName(category.getCategoryName());

        if(categoryFromDB!=null)
            throw new APIException("category with the name "+category.getCategoryName() +" is already present!!");

        Category savedCategory = categoryRepository.save(category);
        CategoryDTO savedCategoryDTO = modelMapper.map(savedCategory,CategoryDTO.class);

        return savedCategoryDTO;
    }
    @Override
    public CategoryDTO  deleteCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(
                        ()-> new ResourceNotFoundException("Category","categoryId",categoryId));


        // checking if request category id is present, if not exception is thrown
         // category is deleted if categoryId is present
        CategoryDTO categoryDTO = modelMapper.map(category,CategoryDTO.class);
        categoryRepository.delete(category);

        return categoryDTO;
    }
    @Override
    public CategoryDTO  updateCategory(CategoryDTO categoryDTO,Long categoryId) {

         Category category = modelMapper.map(categoryDTO, Category.class);
        Optional<Category> savedCategoryOptional = categoryRepository.findById(categoryId);
        Category updatedCategory = savedCategoryOptional.orElseThrow(
                () -> new  ResourceNotFoundException("Category","categoryId",categoryId));

          Category checkCategory = categoryRepository.findByCategoryName(category.getCategoryName());
          if(checkCategory!=null)
            throw new APIException("category name "+category.getCategoryName() + " is already present!!");

        category.setCategoryId(categoryId);
        updatedCategory=categoryRepository.save(category);
        CategoryDTO updatedCategoryDTO = modelMapper.map(updatedCategory, CategoryDTO.class);
        return updatedCategoryDTO;

    }
}

