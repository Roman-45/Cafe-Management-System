package dao;

import java.util.*;
import model.Product;
import model.Admin;
import model.User;
import org.hibernate.*;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Complete ProductDao with all required methods
 * @author habiy
 */
public class ProductDao {
    
    public boolean createProduct(Product product) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            // Set purchase date if not already set
            if (product.getPurchasedDate() == null) {
                product.setPurchasedDate(new Timestamp(System.currentTimeMillis()));
            }
            
            session.beginTransaction();
            session.save(product);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            System.err.println("Error creating product: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }

    public Product getProduct(Product product) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            System.out.println("getProduct called with ID: " + product.getId());
            
            Query query = session.createQuery("FROM Product WHERE id = :id");
            query.setParameter("id", product.getId());
            Product result = (Product) query.uniqueResult();
            
            if (result == null) {
                System.out.println("No product found with ID: " + product.getId());
            } else {
                System.out.println("Found product: " + result.getProductName() + " with ID: " + result.getId());
            }
            
            return result;
        } catch (Exception ex) {
            System.out.println("Exception in getProduct: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }

    public Product getProductById(int id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            System.out.println("getProductById called with ID: " + id);
            
            // Try direct get by ID with proper casting
            Product product = (Product) session.get(Product.class, id);
            
            if (product == null) {
                System.out.println("No product found with ID: " + id + " using session.get");
                
                // Fallback to HQL query
                Query query = session.createQuery("FROM Product WHERE id = :id");
                query.setParameter("id", id);
                product = (Product) query.uniqueResult();
                
                if (product == null) {
                    System.out.println("No product found with ID: " + id + " using HQL query");
                } else {
                    System.out.println("Found product with HQL: " + product.getProductName());
                }
            } else {
                System.out.println("Found product with session.get: " + product.getProductName());
            }
            
            return product;
        } catch (Exception ex) {
            System.out.println("Exception in getProductById: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }

    /**
     * Get product by name - FIXED to use AutoCloseableSessionWrapper
     */
    public Product getProductByName(String name) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            Query query = session.createQuery("FROM Product WHERE productName = :name");
            query.setParameter("name", name);
            
            Product result = (Product) query.uniqueResult();
            return result;
            
        } catch (Exception ex) {
            System.err.println("Error getting product by name: " + ex.getMessage());
            ex.printStackTrace();
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public List<Product> getAllProducts() {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            List<Product> productList = session.createQuery("FROM Product ORDER BY purchasedDate DESC").list();
            return new ArrayList<>(productList);
        } catch (Exception ex) {
            System.err.println("Error getting all products: " + ex.getMessage());
            ex.printStackTrace();
        }
        return new ArrayList<>(); // Return empty list instead of null
    }

    public boolean updateProduct(Product product) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            session.beginTransaction();
            session.update(product);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            System.err.println("Error updating product: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }

    public boolean deleteProduct(int id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Product product = (Product) session.get(Product.class, id);
            if (product != null) {
                session.beginTransaction();
                session.delete(product);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            System.err.println("Error deleting product: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public List<Product> searchProductByName(String key) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Product WHERE productName LIKE :key ORDER BY productName");
            query.setParameter("key", "%" + key + "%");
            return query.list();
        } catch (Exception ex) {
            System.err.println("Error searching products by name: " + ex.getMessage());
            ex.printStackTrace();
        }
        return new ArrayList<>(); // Return empty list instead of null
    }

    /**
     * Search products by name (plural version) - FIXED to use AutoCloseableSessionWrapper
     */
    @SuppressWarnings("unchecked")
    public List<Product> searchProductsByName(String name) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            Query query = session.createQuery("FROM Product WHERE productName LIKE :name ORDER BY productName");
            query.setParameter("name", "%" + name + "%");
            return query.list();
            
        } catch (Exception ex) {
            System.err.println("Error searching products by name: " + ex.getMessage());
            ex.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @SuppressWarnings("unchecked")
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Product WHERE price BETWEEN :minPrice AND :maxPrice ORDER BY price");
            query.setParameter("minPrice", minPrice);
            query.setParameter("maxPrice", maxPrice);
            return query.list();
        } catch (Exception ex) {
            System.err.println("Error getting products by price range: " + ex.getMessage());
            ex.printStackTrace();
        }
        return new ArrayList<>(); // Return empty list instead of null
    }

    /**
     * Get products by price range (double version for DTO service)
     */
    public List<Product> getProductsByPriceRange(double minPrice, double maxPrice) {
        return getProductsByPriceRange(new BigDecimal(minPrice), new BigDecimal(maxPrice));
    }
    
    @SuppressWarnings("unchecked")
    public List<Product> getProductsWithLowStock(int threshold) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Product WHERE quantity <= :threshold ORDER BY quantity ASC");
            query.setParameter("threshold", threshold);
            return query.list();
        } catch (Exception ex) {
            System.err.println("Error getting products with low stock: " + ex.getMessage());
            ex.printStackTrace();
        }
        return new ArrayList<>(); // Return empty list instead of null
    }

    /**
     * Get low stock products - FIXED to use AutoCloseableSessionWrapper
     */
    @SuppressWarnings("unchecked")
    public List<Product> getLowStockProducts(int threshold) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            Query query = session.createQuery("FROM Product WHERE quantity <= :threshold ORDER BY quantity ASC");
            query.setParameter("threshold", threshold);
            return query.list();
            
        } catch (Exception ex) {
            System.err.println("Error getting low stock products: " + ex.getMessage());
            ex.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Get products in stock - FIXED to use AutoCloseableSessionWrapper
     */
    @SuppressWarnings("unchecked")
    public List<Product> getProductsInStock() {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            Query query = session.createQuery("FROM Product WHERE quantity > 0 ORDER BY productName");
            return query.list();
            
        } catch (Exception ex) {
            System.err.println("Error getting products in stock: " + ex.getMessage());
            ex.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    public boolean updateProductQuantity(int productId, int newQuantity) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Product product = (Product) session.get(Product.class, productId);
            
            if (product != null) {
                product.setQuantity(newQuantity);
                
                session.beginTransaction();
                session.update(product);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            System.err.println("Error updating product quantity: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public boolean updateProductPrice(int productId, BigDecimal newPrice) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Product product = (Product) session.get(Product.class, productId);
            
            if (product != null) {
                product.setPrice(newPrice);
                
                session.beginTransaction();
                session.update(product);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            System.err.println("Error updating product price: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    // Methods for handling relationships with admins
    
    @SuppressWarnings("unchecked")
    public List<Admin> getProductAdmins(int productId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Product product = (Product) session.get(Product.class, productId);
            
            if (product != null) {
                // Initialize the collection if it's lazy-loaded
                Hibernate.initialize(product.getAdmins());
                return new ArrayList<>(product.getAdmins());
            }
        } catch (Exception ex) {
            System.err.println("Error getting product admins: " + ex.getMessage());
            ex.printStackTrace();
        }
        return new ArrayList<>(); // Return empty list instead of null
    }
    
    // Methods for handling relationships with users
    
    public boolean addUserToProduct(int productId, int userId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Product product = (Product) session.get(Product.class, productId);
            User user = (User) session.get(User.class, userId);
            
            if (product != null && user != null) {
                product.getUsers().add(user);
                
                session.beginTransaction();
                session.update(product);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            System.err.println("Error adding user to product: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public boolean removeUserFromProduct(int productId, int userId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Product product = (Product) session.get(Product.class, productId);
            User user = (User) session.get(User.class, userId);
            
            if (product != null && user != null) {
                product.getUsers().remove(user);
                
                session.beginTransaction();
                session.update(product);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            System.err.println("Error removing user from product: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    @SuppressWarnings("unchecked")
    public List<User> getProductUsers(int productId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Product product = (Product) session.get(Product.class, productId);
            
            if (product != null) {
                // Initialize the collection if it's lazy-loaded
                Hibernate.initialize(product.getUsers());
                return new ArrayList<>(product.getUsers());
            }
        } catch (Exception ex) {
            System.err.println("Error getting product users: " + ex.getMessage());
            ex.printStackTrace();
        }
        return new ArrayList<>(); // Return empty list instead of null
    }
    
    @SuppressWarnings("unchecked")
    public List<Product> getRecentProducts(int limit) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Product ORDER BY purchasedDate DESC");
            query.setMaxResults(limit);
            return query.list();
        } catch (Exception ex) {
            System.err.println("Error getting recent products: " + ex.getMessage());
            ex.printStackTrace();
        }
        return new ArrayList<>(); // Return empty list instead of null
    }

    /**
     * Check if product name is already taken
     */
    public boolean isProductNameTaken(String name) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            Query query = session.createQuery("SELECT COUNT(*) FROM Product WHERE productName = :name");
            query.setParameter("name", name);
            
            Long count = (Long) query.uniqueResult();
            return count != null && count > 0;
            
        } catch (Exception ex) {
            System.err.println("Error checking if product name is taken: " + ex.getMessage());
            ex.printStackTrace();
            return false;
        }
    }

    /**
     * Get total product count
     */
    public int getTotalProductCount() {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            Query query = session.createQuery("SELECT COUNT(*) FROM Product");
            Long count = (Long) query.uniqueResult();
            return count != null ? count.intValue() : 0;
            
        } catch (Exception ex) {
            System.err.println("Error getting total product count: " + ex.getMessage());
            ex.printStackTrace();
            return 0;
        }
    }
}