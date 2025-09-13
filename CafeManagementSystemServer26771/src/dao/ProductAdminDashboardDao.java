package dao;

import java.util.*;
import model.ProductAdminDashboard;
import model.Admin;
import model.Product;
import org.hibernate.*;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 *
 * @author habiy
 */
public class ProductAdminDashboardDao {
    
    public boolean createDashboardEntry(ProductAdminDashboard dashboard) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            // Set creation timestamp if not already set
            if (dashboard.getDate() == null) {
                dashboard.setDate(new Timestamp(System.currentTimeMillis()));
            }
            
            session.beginTransaction();
            session.save(dashboard);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception in createDashboardEntry: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public boolean createDashboardEntry(String productName, BigDecimal price, 
                                      int adminId, int productId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            Admin admin = (Admin) session.get(Admin.class, adminId);
            Product product = (Product) session.get(Product.class, productId);
            
            if (admin == null || product == null) {
                System.out.println("Admin or Product not found for IDs: " + adminId + ", " + productId);
                return false;
            }
            
            ProductAdminDashboard dashboard = new ProductAdminDashboard();
            dashboard.setProductName(productName);
            dashboard.setPrice(price);
            dashboard.setDate(new Timestamp(System.currentTimeMillis()));
            dashboard.setAdmin(admin);
            dashboard.setProduct(product);
            
            session.beginTransaction();
            session.save(dashboard);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception in createDashboardEntry: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public ProductAdminDashboard getDashboardEntry(int id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            System.out.println("getDashboardEntry called with ID: " + id);
            
            // Try direct get by ID with proper casting
            ProductAdminDashboard dashboard = (ProductAdminDashboard) session.get(ProductAdminDashboard.class, id);
            
            if (dashboard == null) {
                System.out.println("No dashboard entry found with ID: " + id + " using session.get");
                
                // Fallback to HQL query
                Query query = session.createQuery("FROM ProductAdminDashboard WHERE id = :id");
                query.setParameter("id", id);
                dashboard = (ProductAdminDashboard) query.uniqueResult();
                
                if (dashboard == null) {
                    System.out.println("No dashboard entry found with ID: " + id + " using HQL query");
                } else {
                    System.out.println("Found dashboard entry with HQL: " + dashboard.getProductName());
                }
            } else {
                System.out.println("Found dashboard entry with session.get: " + dashboard.getProductName());
            }
            
            return dashboard;
        } catch (Exception ex) {
            System.out.println("Exception in getDashboardEntry: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    @SuppressWarnings("unchecked")
    public List<ProductAdminDashboard> getAllDashboardEntries() {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            List<ProductAdminDashboard> dashboardList = session.createQuery("FROM ProductAdminDashboard").list();
            return new ArrayList<>(dashboardList);
        } catch (Exception ex) {
            System.out.println("Exception in getAllDashboardEntries: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    public boolean updateDashboardEntry(ProductAdminDashboard dashboard) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            session.beginTransaction();
            session.update(dashboard);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception in updateDashboardEntry: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public boolean updateDashboardEntry(int id, String productName, BigDecimal price) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            ProductAdminDashboard dashboard = (ProductAdminDashboard) session.get(ProductAdminDashboard.class, id);
            
            if (dashboard == null) {
                System.out.println("No dashboard entry found with ID: " + id);
                return false;
            }
            
            dashboard.setProductName(productName);
            dashboard.setPrice(price);
            
            session.beginTransaction();
            session.update(dashboard);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception in updateDashboardEntry: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public boolean deleteDashboardEntry(int id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            ProductAdminDashboard dashboard = (ProductAdminDashboard) session.get(ProductAdminDashboard.class, id);
            
            if (dashboard != null) {
                session.beginTransaction();
                session.delete(dashboard);
                session.getTransaction().commit();
                return true;
            } else {
                System.out.println("No dashboard entry found with ID: " + id);
            }
        } catch (Exception ex) {
            System.out.println("Exception in deleteDashboardEntry: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    @SuppressWarnings("unchecked")
    public List<ProductAdminDashboard> searchDashboardByProductName(String key) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM ProductAdminDashboard WHERE productName LIKE :key");
            query.setParameter("key", "%" + key + "%");
            return query.list();
        } catch (Exception ex) {
            System.out.println("Exception in searchDashboardByProductName: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    @SuppressWarnings("unchecked")
    public List<ProductAdminDashboard> getDashboardEntriesByAdmin(int adminId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM ProductAdminDashboard WHERE admin.id = :adminId");
            query.setParameter("adminId", adminId);
            return query.list();
        } catch (Exception ex) {
            System.out.println("Exception in getDashboardEntriesByAdmin: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    @SuppressWarnings("unchecked")
    public List<ProductAdminDashboard> getDashboardEntriesByProduct(int productId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM ProductAdminDashboard WHERE product.id = :productId");
            query.setParameter("productId", productId);
            return query.list();
        } catch (Exception ex) {
            System.out.println("Exception in getDashboardEntriesByProduct: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    @SuppressWarnings("unchecked")
    public List<ProductAdminDashboard> getRecentDashboardEntries(int limit) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM ProductAdminDashboard ORDER BY date DESC");
            query.setMaxResults(limit);
            return query.list();
        } catch (Exception ex) {
            System.out.println("Exception in getRecentDashboardEntries: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    @SuppressWarnings("unchecked")
    public List<ProductAdminDashboard> getDashboardEntriesByDateRange(Timestamp startDate, Timestamp endDate) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM ProductAdminDashboard WHERE date BETWEEN :startDate AND :endDate");
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            return query.list();
        } catch (Exception ex) {
            System.out.println("Exception in getDashboardEntriesByDateRange: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    @SuppressWarnings("unchecked")
    public List<ProductAdminDashboard> getDashboardEntriesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM ProductAdminDashboard WHERE price BETWEEN :minPrice AND :maxPrice");
            query.setParameter("minPrice", minPrice);
            query.setParameter("maxPrice", maxPrice);
            return query.list();
        } catch (Exception ex) {
            System.out.println("Exception in getDashboardEntriesByPriceRange: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    public boolean assignProductToAdmin(int productId, int adminId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            Product product = (Product) session.get(Product.class, productId);
            Admin admin = (Admin) session.get(Admin.class, adminId);
            
            if (product == null || admin == null) {
                System.out.println("Product or Admin not found for IDs: " + productId + ", " + adminId);
                return false;
            }
            
            // Create dashboard entry using product's current data
            ProductAdminDashboard dashboard = new ProductAdminDashboard();
            dashboard.setProductName(product.getProductName());
            dashboard.setPrice(product.getPrice());
            dashboard.setDate(new Timestamp(System.currentTimeMillis()));
            dashboard.setAdmin(admin);
            dashboard.setProduct(product);
            
            session.beginTransaction();
            session.save(dashboard);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception in assignProductToAdmin: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
}