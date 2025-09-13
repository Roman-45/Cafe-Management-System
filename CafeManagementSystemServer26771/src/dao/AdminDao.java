package dao;

import java.util.*;
import model.Admin;
import model.Product;
import org.hibernate.*;
import java.sql.Timestamp;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AdminDao with built-in password hashing using SHA-256 + salt
 * @author habiy
 */
public class AdminDao {
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16;
    
    /**
     * Generate a random salt
     */
    private String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    /**
     * Hash password with salt using SHA-256
     */
    private String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            md.update(Base64.getDecoder().decode(salt));
            byte[] hashedPassword = md.digest(password.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(hashedPassword);
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }
    
    /**
     * Create complete hashed password with salt
     */
    private String createHashedPassword(String password) {
        String salt = generateSalt();
        String hash = hashPassword(password, salt);
        return salt + ":" + hash;
    }
    
    /**
     * Verify password against stored hash
     */
    private boolean verifyPassword(String password, String storedHash) {
        try {
            String[] parts = storedHash.split(":");
            if (parts.length != 2) {
                return false;
            }
            String salt = parts[0];
            String hash = parts[1];
            String computedHash = hashPassword(password, salt);
            return hash.equals(computedHash);
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean createAdmin(Admin admin) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            admin.setPassword(createHashedPassword(admin.getPassword()));
            
            // Set creation timestamp if not already set
            if (admin.getDate() == null) {
                admin.setDate(new Timestamp(System.currentTimeMillis()));
            }
            
            session.beginTransaction();
            session.save(admin);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public Admin login(String email, String pass) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Admin WHERE email = :email");
            query.setParameter("email", email);
            Admin admin = (Admin) query.uniqueResult();

            if (admin != null && verifyPassword(pass, admin.getPassword())) {
                return admin;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public boolean isEmailTaken(String email) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Admin WHERE email = :email");
            query.setParameter("email", email);
            return query.uniqueResult() != null;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public boolean isEmailTakenWhileUpdate(String email, int id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Admin WHERE email = :email AND id <> :id");
            query.setParameter("email", email);
            query.setParameter("id", id);
            return query.uniqueResult() != null;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public Admin getAdmin(Admin admin) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            System.out.println("getAdmin called with ID: " + admin.getId());
            
            Query query = session.createQuery("FROM Admin WHERE id = :id");
            query.setParameter("id", admin.getId());
            Admin result = (Admin) query.uniqueResult();
            
            if (result == null) {
                System.out.println("No admin found with ID: " + admin.getId());
            } else {
                System.out.println("Found admin: " + result.getName() + " with ID: " + result.getId());
            }
            
            return result;
        } catch (Exception ex) {
            System.out.println("Exception in getAdmin: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }

    public Admin getAdminById(int id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            System.out.println("getAdminById called with ID: " + id);
            
            // Try direct get by ID with proper casting
            Admin admin = (Admin) session.get(Admin.class, id);
            
            if (admin == null) {
                System.out.println("No admin found with ID: " + id + " using session.get");
                
                // Fallback to HQL query
                Query query = session.createQuery("FROM Admin WHERE id = :id");
                query.setParameter("id", id);
                admin = (Admin) query.uniqueResult();
                
                if (admin == null) {
                    System.out.println("No admin found with ID: " + id + " using HQL query");
                } else {
                    System.out.println("Found admin with HQL: " + admin.getName());
                }
            } else {
                System.out.println("Found admin with session.get: " + admin.getName());
            }
            
            return admin;
        } catch (Exception ex) {
            System.out.println("Exception in getAdminById: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public List<Admin> getAllAdmins() {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            List<Admin> adminList = session.createQuery("FROM Admin").list();
            return new ArrayList<>(adminList);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public boolean updateAdmin(Admin admin) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            // Check if the password needs to be hashed
            // If it doesn't contain ":", it's a plain password and needs hashing
            if (!admin.getPassword().contains(":")) {
                admin.setPassword(createHashedPassword(admin.getPassword()));
            }
            
            session.beginTransaction();
            session.update(admin);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public boolean updateAdminWithPasswordOption(int id, String name, String email, 
                                           String password, boolean updatePassword) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            // Get existing admin directly with proper casting
            Admin admin = (Admin) session.get(Admin.class, id);
            if (admin == null) {
                System.out.println("updateAdminWithPasswordOption: Admin not found with ID: " + id);
                return false;
            }
            
            // Update fields
            admin.setName(name);
            admin.setEmail(email);
            
            // Only update password if requested
            if (updatePassword) {
                admin.setPassword(createHashedPassword(password));
            }
            
            session.beginTransaction();
            session.update(admin);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception in updateAdminWithPasswordOption: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }

    public boolean deleteAdmin(int id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Admin admin = (Admin) session.get(Admin.class, id);
            if (admin != null) {
                session.beginTransaction();
                session.delete(admin);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public List<Admin> searchAdmin(String key) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Admin WHERE name LIKE :key");
            query.setParameter("key", "%" + key + "%");
            return query.list();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
    
    // Methods for handling relationships with products
    
    public boolean addProductToAdmin(int adminId, int productId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Admin admin = (Admin) session.get(Admin.class, adminId);
            Product product = (Product) session.get(Product.class, productId);
            
            if (admin != null && product != null) {
                admin.getManagedProducts().add(product);
                
                session.beginTransaction();
                session.update(admin);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    
    public boolean removeProductFromAdmin(int adminId, int productId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Admin admin = (Admin) session.get(Admin.class, adminId);
            Product product = (Product) session.get(Product.class, productId);
            
            if (admin != null && product != null) {
                admin.getManagedProducts().remove(product);
                
                session.beginTransaction();
                session.update(admin);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    
    @SuppressWarnings("unchecked")
    public List<Product> getAdminManagedProducts(int adminId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Admin admin = (Admin) session.get(Admin.class, adminId);
            
            if (admin != null) {
                // Initialize the collection if it's lazy-loaded
                Hibernate.initialize(admin.getManagedProducts());
                return new ArrayList<>(admin.getManagedProducts());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
}