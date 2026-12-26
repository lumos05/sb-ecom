package com.ecommerce.project.service;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.CannotCreateProductException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.payload.ProductDTO;
import com.ecommerce.project.payload.ProductResponse;
import com.ecommerce.project.repositories.CategoryRepository;
import com.ecommerce.project.repositories.ProductRepository;
import com.ecommerce.project.model.Product;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService{
     @Autowired
     private ProductRepository productRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private FileService fileService;

    //this path var is used for updateProductImage service
    @Value("${project.image}")
    private String path;

    public ProductDTO addProduct(ProductDTO productDTO, Long categoryId){

        Category category = categoryRepository.findById(categoryId).
                orElseThrow( ()->
                        new ResourceNotFoundException("category","categoryId",categoryId));

        List<Product> productList = category.getProducts();


        Product product = modelMapper.map(productDTO,Product.class);
        for(Product p : productList){
            if(p.getProductName().equals(product.getProductName()))
                 throw new CannotCreateProductException("Product","productName",p.getProductName());
        }



           product.setCategory(category);
           product.setImage("default.png");

           double price = product.getPrice();
           double discount = product.getDiscount();
           Double specialPrice =price - ((discount*0.01)*price);
            product.setSpecialPrice(specialPrice);
           Product savedProduct = productRepository.save(product);

        return modelMapper.map(savedProduct, ProductDTO.class);
    }

    public ProductResponse getAllProducts(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder){
        //validate if product size is not 0
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Product> productPage =productRepository.findAll(pageDetails);
        List<Product> products = productPage.getContent();

        if(products.isEmpty())
            throw new APIException("product list is empty");
            List<ProductDTO> productDTOList = products.stream()
                .map(product-> modelMapper.map(product, ProductDTO.class))
                .toList();

        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOList);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
       return productResponse;
    }

    public ProductResponse searchByCategory(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder, Long categoryId){
        Category category = categoryRepository.findById(categoryId).
                orElseThrow( ()->
                        new ResourceNotFoundException("category","categoryId",categoryId));

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Product> productPage =productRepository.findByCategoryOrderByPriceAsc(category,pageDetails);
        List<Product> products = productPage.getContent();

        if(products.isEmpty())
            throw new APIException("product list is empty of category name:"+category.getCategoryName());

        List<ProductDTO> productDTOS = products.stream().map(
          product -> modelMapper.map(product, ProductDTO.class)
        ).toList();

        ProductResponse productResponse =new ProductResponse();
        productResponse.setContent(productDTOS);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        return productResponse;
    }

   public ProductResponse searchProductsByKeyword(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,String keyword){



       Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
               ? Sort.by(sortBy).ascending()
               : Sort.by(sortBy).descending();

       Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
       Page<Product> productPage =productRepository.findByProductNameLikeIgnoreCase('%'+keyword+'%',pageDetails);
       List<Product> products = productPage.getContent();

       if(products.isEmpty())
           throw new APIException("Products is not available with keyword:"+keyword);

       List<ProductDTO> productDTOS = products.stream().map(
               product -> modelMapper.map(product, ProductDTO.class)
       ).toList();


        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
       productResponse.setPageNumber(productPage.getNumber());
       productResponse.setPageSize(productPage.getSize());
       productResponse.setTotalElements(productPage.getTotalElements());
       productResponse.setTotalPages(productPage.getTotalPages());
       productResponse.setLastPage(productPage.isLast());


        return productResponse;
   }

   public ProductDTO updateProduct(ProductDTO productDTO, Long productId){

        Product product = modelMapper.map(productDTO,Product.class);
        //Get the existing product from DB

        Product productFromDB = productRepository.findById(productId).orElseThrow(
                ()->new ResourceNotFoundException("Product","productId",productId)
        );

        //Update the product info with the one in request body

       productFromDB.setProductName(product.getProductName());
       productFromDB.setDescription(product.getDescription());
       productFromDB.setQuantity(product.getQuantity());
       productFromDB.setPrice(product.getPrice());
       productFromDB.setDiscount(product.getDiscount());
       productFromDB.setSpecialPrice(product.getSpecialPrice());

       //save to database
       Product savedProduct=productRepository.save(productFromDB);
       ProductDTO updatedProductDTO = modelMapper.map(savedProduct, ProductDTO.class);
       return updatedProductDTO;
   }

   public ProductDTO deleteProduct(Long productId){

        Product product = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("product","productId",productId));

          productRepository.delete(product);

          ProductDTO deletedProductDTO = modelMapper.map(product, ProductDTO.class);
          return deletedProductDTO;
   }

   public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {
        //get the product from the DB

       Product productfromDB = productRepository.findById(productId).orElseThrow(
               ()->new ResourceNotFoundException("Product","productId",productId));
       //upload image to the server
       //get file name of the uploaded image

       String fileName = fileService.uploadImage(path,image);

       //updated the new image file name to the product
       productfromDB.setImage(fileName);
       //save updated product
       Product updatedProduct = productRepository.save(productfromDB);
       // return ProductDTO
       return modelMapper.map(updatedProduct,ProductDTO.class);


   }



}
