package com.smartretail.pos.model;
import java.math.*;import java.time.*;import java.util.*;
public final class Models {private Models(){}
 public enum Role{ADMIN,MANAGER,CASHIER} public enum Status{ACTIVE,INACTIVE} public enum PaymentMethod{CASH,CARD,QR}
 public record User(long id,long employeeId,String username,String name,Role role,Status status){}
 public record Category(long id,String name,String description,Status status){}
 public record Supplier(long id,String name,String contact,String phone,String email,String address,Status status){}
 public record Customer(long id,String name,String phone,String email,String address,LocalDateTime createdAt){}
 public record Product(long id,long categoryId,Long supplierId,String name,String barcode,BigDecimal buyingPrice,BigDecimal sellingPrice,int quantity,int minimumStock,LocalDate expiryDate,Status status){}
 public record CartItem(Product product,int quantity,BigDecimal unitPrice){public BigDecimal total(){return unitPrice.multiply(BigDecimal.valueOf(quantity));}}
 public record SaleRequest(Long customerId,long employeeId,List<CartItem> items,BigDecimal discount,PaymentMethod method,BigDecimal received){}
 public record SaleResult(long saleId,String invoice,BigDecimal subtotal,BigDecimal total,BigDecimal change){}
 public record PurchaseItem(long productId,int quantity,BigDecimal buyingPrice){}
}
