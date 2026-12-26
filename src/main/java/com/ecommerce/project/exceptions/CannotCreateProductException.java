package com.ecommerce.project.exceptions;

public class CannotCreateProductException extends RuntimeException{
    String productName;
    String fieldName;
    String field;
    public  CannotCreateProductException(){}
    public  CannotCreateProductException(String field,String fieldName,String productName){
        super(String.format("%s cannot be created with %s : %s",field,fieldName,productName));
        this.productName=productName;
        this.field=field;
        this.fieldName=fieldName;
    }
}
