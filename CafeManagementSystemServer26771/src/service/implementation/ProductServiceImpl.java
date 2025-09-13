/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service.implementation;

import dao.ProductDao;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import model.Admin;
import model.Product;
import model.ProductDTO;
import model.User;
import service.ProductService;

/**
 * Complete ProductService implementation with all methods
 * @author habiy
 */
public class ProductServiceImpl extends UnicastRemoteObject implements ProductService {
    
    private final ProductDao productDao;
    
    public ProductServiceImpl() throws RemoteException {
        this.productDao = new ProductDao();
    }
    
    // ========== ENTITY-BASED METHODS ==========
    
    @Override
    public Product createProduct(Product product) throws RemoteException {
        try {
            boolean success = productDao.createProduct(product);
            if (success) {
                return product;
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error in createProduct: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to create product", e);
        }
    }

    @Override
    public Product getProduct(Product product) throws RemoteException {
        try {
            return productDao.getProduct(product);
        } catch (Exception e) {
            System.err.println("Error in getProduct: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get product", e);
        }
    }
    
    @Override
    public Product getProductById(int id) throws RemoteException {
        try {
            return productDao.getProductById(id);
        } catch (Exception e) {
            System.err.println("Error in getProductById: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get product by ID", e);
        }
    }

    @Override
    public List<Product> getAllProducts() throws RemoteException {
        try {
            List<Product> products = productDao.getAllProducts();
            return products != null ? products : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getAllProducts: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get all products", e);
        }
    }

    @Override
    public boolean updateProduct(Product product) throws RemoteException {
        try {
            return productDao.updateProduct(product);
        } catch (Exception e) {
            System.err.println("Error in updateProduct: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to update product", e);
        }
    }

    @Override
    public boolean deleteProduct(int id) throws RemoteException {
        try {
            return productDao.deleteProduct(id);
        } catch (Exception e) {
            System.err.println("Error in deleteProduct: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to delete product", e);
        }
    }

    @Override
    public List<Product> searchProductByName(String key) throws RemoteException {
        try {
            List<Product> products = productDao.searchProductByName(key);
            return products != null ? products : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in searchProductByName: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to search products by name", e);
        }
    }
    
    @Override
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) throws RemoteException {
        try {
            List<Product> products = productDao.getProductsByPriceRange(minPrice, maxPrice);
            return products != null ? products : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getProductsByPriceRange: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get products by price range", e);
        }
    }
    
    @Override
    public List<Product> getProductsWithLowStock(int threshold) throws RemoteException {
        try {
            List<Product> products = productDao.getProductsWithLowStock(threshold);
            return products != null ? products : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getProductsWithLowStock: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get products with low stock", e);
        }
    }
    
    @Override
    public boolean updateProductQuantity(int productId, int newQuantity) throws RemoteException {
        try {
            return productDao.updateProductQuantity(productId, newQuantity);
        } catch (Exception e) {
            System.err.println("Error in updateProductQuantity: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to update product quantity", e);
        }
    }
    
    @Override
    public boolean updateProductPrice(int productId, BigDecimal newPrice) throws RemoteException {
        try {
            return productDao.updateProductPrice(productId, newPrice);
        } catch (Exception e) {
            System.err.println("Error in updateProductPrice: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to update product price", e);
        }
    }
    
    @Override
    public List<Admin> getProductAdmins(int productId) throws RemoteException {
        try {
            List<Admin> admins = productDao.getProductAdmins(productId);
            return admins != null ? admins : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getProductAdmins: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get product admins", e);
        }
    }
    
    @Override
    public boolean addUserToProduct(int productId, int userId) throws RemoteException {
        try {
            return productDao.addUserToProduct(productId, userId);
        } catch (Exception e) {
            System.err.println("Error in addUserToProduct: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to add user to product", e);
        }
    }
    
    @Override
    public boolean removeUserFromProduct(int productId, int userId) throws RemoteException {
        try {
            return productDao.removeUserFromProduct(productId, userId);
        } catch (Exception e) {
            System.err.println("Error in removeUserFromProduct: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to remove user from product", e);
        }
    }
    
    @Override
    public List<User> getProductUsers(int productId) throws RemoteException {
        try {
            List<User> users = productDao.getProductUsers(productId);
            return users != null ? users : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getProductUsers: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get product users", e);
        }
    }
    
    @Override
    public List<Product> getRecentProducts(int limit) throws RemoteException {
        try {
            List<Product> products = productDao.getRecentProducts(limit);
            return products != null ? products : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getRecentProducts: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get recent products", e);
        }
    }
    
    @Override
    public boolean isProductNameTaken(String name) throws RemoteException {
        try {
            Product product = productDao.getProductByName(name);
            return product != null;
        } catch (Exception e) {
            System.err.println("Error in isProductNameTaken: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to check if product name is taken", e);
        }
    }

    @Override
    public int getTotalProductCount() throws RemoteException {
        try {
            List<Product> allProducts = productDao.getAllProducts();
            return allProducts != null ? allProducts.size() : 0;
        } catch (Exception e) {
            System.err.println("Error in getTotalProductCount: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get total product count", e);
        }
    }

    @Override
    public boolean isProductInStock(int productId) throws RemoteException {
        try {
            Product product = productDao.getProductById(productId);
            return product != null && product.getQuantity() > 0;
        } catch (Exception e) {
            System.err.println("Error in isProductInStock: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to check if product is in stock", e);
        }
    }

    @Override
    public List<Product> getLowStockProducts(int threshold) throws RemoteException {
        try {
            List<Product> products = productDao.getLowStockProducts(threshold);
            return products != null ? products : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getLowStockProducts: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get low stock products", e);
        }
    }
    
    // ========== DTO-BASED METHODS FOR SAFE RMI COMMUNICATION ==========
    
    @Override
    public ProductDTO createProductDTO(ProductDTO productDTO) throws RemoteException {
        try {
            System.out.println("=== SERVER: Creating Product from DTO ===");
            System.out.println("Received ProductDTO: " + productDTO);
            
            // Validate input
            if (productDTO == null) {
                throw new IllegalArgumentException("ProductDTO cannot be null");
            }
            
            // Convert DTO to entity
            Product product = convertDTOToEntity(productDTO);
            System.out.println("Converted to Product: " + product);
            
            // Save to database
            boolean success = productDao.createProduct(product);
            
            if (success) {
                System.out.println("Product created successfully with ID: " + product.getId());
                // Convert back to DTO and return
                ProductDTO resultDTO = convertEntityToDTO(product);
                System.out.println("Returning ProductDTO: " + resultDTO);
                return resultDTO;
            } else {
                System.out.println("Failed to create product");
                return null;
            }
        } catch (Exception e) {
            System.err.println("Error in createProductDTO: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to create product from DTO", e);
        }
    }
    
    @Override
    public ProductDTO getProductDTOById(int id) throws RemoteException {
        try {
            Product product = productDao.getProductById(id);
            return product != null ? convertEntityToDTO(product) : null;
        } catch (Exception e) {
            System.err.println("Error in getProductDTOById: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get product DTO by ID", e);
        }
    }
    
    @Override
    public ProductDTO getProductDTOByName(String name) throws RemoteException {
        try {
            Product product = productDao.getProductByName(name);
            return product != null ? convertEntityToDTO(product) : null;
        } catch (Exception e) {
            System.err.println("Error in getProductDTOByName: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get product DTO by name", e);
        }
    }
    
    @Override
    public List<ProductDTO> getAllProductsDTO() throws RemoteException {
        try {
            List<Product> products = productDao.getAllProducts();
            if (products != null && !products.isEmpty()) {
                return products.stream()
                        .map(this::convertEntityToDTO)
                        .collect(Collectors.toList());
            }
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getAllProductsDTO: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get all products DTO", e);
        }
    }
    
    @Override
    public boolean updateProductDTO(ProductDTO productDTO) throws RemoteException {
        try {
            if (productDTO == null) {
                throw new IllegalArgumentException("ProductDTO cannot be null");
            }
            
            Product product = convertDTOToEntity(productDTO);
            return productDao.updateProduct(product);
        } catch (Exception e) {
            System.err.println("Error in updateProductDTO: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to update product from DTO", e);
        }
    }
    
    @Override
    public boolean deleteProductDTO(int id) throws RemoteException {
        try {
            return productDao.deleteProduct(id);
        } catch (Exception e) {
            System.err.println("Error in deleteProductDTO: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to delete product DTO", e);
        }
    }
    
    @Override
    public List<ProductDTO> searchProductsDTOByName(String name) throws RemoteException {
        try {
            List<Product> products = productDao.searchProductsByName(name);
            if (products != null && !products.isEmpty()) {
                return products.stream()
                        .map(this::convertEntityToDTO)
                        .collect(Collectors.toList());
            }
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in searchProductsDTOByName: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to search products DTO by name", e);
        }
    }
    
    @Override
    public List<ProductDTO> getProductsDTOByPriceRange(double minPrice, double maxPrice) throws RemoteException {
        try {
            List<Product> products = productDao.getProductsByPriceRange(minPrice, maxPrice);
            if (products != null && !products.isEmpty()) {
                return products.stream()
                        .map(this::convertEntityToDTO)
                        .collect(Collectors.toList());
            }
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getProductsDTOByPriceRange: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get products DTO by price range", e);
        }
    }
    
    @Override
    public List<ProductDTO> getProductsDTOInStock() throws RemoteException {
        try {
            List<Product> products = productDao.getProductsInStock();
            if (products != null && !products.isEmpty()) {
                return products.stream()
                        .map(this::convertEntityToDTO)
                        .collect(Collectors.toList());
            }
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getProductsDTOInStock: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get products DTO in stock", e);
        }
    }
    
    @Override
    public List<ProductDTO> getRecentProductsDTO(int limit) throws RemoteException {
        try {
            List<Product> products = productDao.getRecentProducts(limit);
            if (products != null && !products.isEmpty()) {
                return products.stream()
                        .map(this::convertEntityToDTO)
                        .collect(Collectors.toList());
            }
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getRecentProductsDTO: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get recent products DTO", e);
        }
    }
    
    @Override
    public List<ProductDTO> getLowStockProductsDTO(int threshold) throws RemoteException {
        try {
            List<Product> products = productDao.getLowStockProducts(threshold);
            if (products != null && !products.isEmpty()) {
                return products.stream()
                        .map(this::convertEntityToDTO)
                        .collect(Collectors.toList());
            }
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error in getLowStockProductsDTO: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get low stock products DTO", e);
        }
    }
    
    // ========== HELPER METHODS FOR CONVERSION ==========
    
    /**
     * Convert Product entity to ProductDTO for safe RMI transfer
     */
    private ProductDTO convertEntityToDTO(Product product) {
        if (product == null) {
            return null;
        }
        
        try {
            ProductDTO dto = new ProductDTO();
            dto.setId(product.getId());
            dto.setProductName(product.getProductName());
            dto.setQuantity(product.getQuantity());
            dto.setPurchasedDate(product.getPurchasedDate());
            dto.setPrice(product.getPrice());
            
            // Note: We skip relationship collections to avoid Hibernate serialization issues
            // If needed, relationships can be handled with separate service calls
            
            return dto;
        } catch (Exception e) {
            System.err.println("Error converting entity to DTO: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Convert ProductDTO to Product entity for database operations
     */
    private Product convertDTOToEntity(ProductDTO dto) {
        if (dto == null) {
            return null;
        }
        
        try {
            Product product = new Product();
            product.setId(dto.getId());
            product.setProductName(dto.getProductName());
            product.setQuantity(dto.getQuantity());
            product.setPurchasedDate(dto.getPurchasedDate());
            product.setPrice(dto.getPrice());
            
            // Note: Relationships would be handled separately if needed
            // to avoid complex object graph issues
            
            return product;
        } catch (Exception e) {
            System.err.println("Error converting DTO to entity: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}