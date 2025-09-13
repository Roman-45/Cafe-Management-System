/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service;

import java.math.BigDecimal;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import model.Admin;
import model.Product;
import model.ProductDTO;
import model.User;

/**
 *
 * @author JONATHAN
 */
public interface ProductService extends Remote {
    Product createProduct(Product product) throws RemoteException;
    Product getProduct(Product product) throws RemoteException;
    Product getProductById(int id) throws RemoteException;
    List<Product> getAllProducts() throws RemoteException;
    boolean updateProduct(Product product) throws RemoteException;
    boolean deleteProduct(int id) throws RemoteException;
    List<Product> searchProductByName(String key) throws RemoteException;
    
    List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) throws RemoteException;
    List<Product> getProductsWithLowStock(int threshold) throws RemoteException;
    boolean updateProductQuantity(int productId, int newQuantity) throws RemoteException;
    boolean updateProductPrice(int productId, BigDecimal newPrice) throws RemoteException;
    
    List<Admin> getProductAdmins(int productId) throws RemoteException;
    boolean addUserToProduct(int productId, int userId) throws RemoteException;
    boolean removeUserFromProduct(int productId, int userId) throws RemoteException;
    List<User> getProductUsers(int productId) throws RemoteException;
    List<Product> getRecentProducts(int limit) throws RemoteException;
    
    // DTO-based methods for RMI (USE THESE)
    ProductDTO createProductDTO(ProductDTO productDTO) throws RemoteException;
    ProductDTO getProductDTOById(int id) throws RemoteException;
    ProductDTO getProductDTOByName(String name) throws RemoteException;
    List<ProductDTO> getAllProductsDTO() throws RemoteException;
    boolean updateProductDTO(ProductDTO productDTO) throws RemoteException;
    boolean deleteProductDTO(int id) throws RemoteException;
    
    // Search and filter operations with DTO
    List<ProductDTO> searchProductsDTOByName(String name) throws RemoteException;
    List<ProductDTO> getProductsDTOByPriceRange(double minPrice, double maxPrice) throws RemoteException;
    List<ProductDTO> getProductsDTOInStock() throws RemoteException;
    List<ProductDTO> getRecentProductsDTO(int limit) throws RemoteException;
    List<ProductDTO> getLowStockProductsDTO(int threshold) throws RemoteException;
    
    // Basic operations (for internal server use - avoid in RMI)
    
    boolean isProductNameTaken(String name) throws RemoteException;
    int getTotalProductCount() throws RemoteException;
    
    // Business logic
    boolean isProductInStock(int productId) throws RemoteException;
    List<Product> getLowStockProducts(int threshold) throws RemoteException;
}