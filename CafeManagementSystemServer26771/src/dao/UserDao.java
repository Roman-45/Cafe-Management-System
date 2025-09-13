package dao;

import java.util.*;
import model.User;
import model.Product;
import org.hibernate.*;
import java.sql.Timestamp;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * UserDao with built-in password hashing using SHA-256 + salt
 * @author habiy
 */
public class UserDao {
    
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
    
    public User login(String email, String pass) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM User WHERE email = :email");
            query.setParameter("email", email);
            User user = (User) query.uniqueResult();

            if (user != null && verifyPassword(pass, user.getPassword())) {
                // Create a detached, clean User object to avoid Hibernate lazy loading issues
                User cleanUser = new User();
                cleanUser.setId(user.getId());
                cleanUser.setName(user.getName());
                cleanUser.setEmail(user.getEmail());
                cleanUser.setPassword(user.getPassword());
                cleanUser.setRole(user.getRole());
                cleanUser.setDate(user.getDate());
                
                // IMPORTANT: Do NOT set the products collection
                // This prevents Hibernate PersistentSet serialization issues
                // cleanUser.setProducts(user.getProducts()); // REMOVE THIS LINE
                
                System.out.println("Login successful for: " + email + " with role: " + user.getRole());
                return cleanUser;
            } else {
                System.out.println("Login failed for: " + email);
            }
        } catch (Exception ex) {
            System.out.println("Exception in login: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }

    public User getUserById(int id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            User user = (User) session.get(User.class, id);
            
            if (user != null) {
                // Create clean detached object
                User cleanUser = new User();
                cleanUser.setId(user.getId());
                cleanUser.setName(user.getName());
                cleanUser.setEmail(user.getEmail());
                cleanUser.setPassword(user.getPassword());
                cleanUser.setRole(user.getRole());
                cleanUser.setDate(user.getDate());
                
                System.out.println("Found user: " + user.getName() + " with ID: " + id);
                return cleanUser;
            } else {
                System.out.println("No user found with ID: " + id);
            }
        } catch (Exception ex) {
            System.out.println("Exception in getUserById: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }

    public User getUserByEmail(String email) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM User WHERE email = :email");
            query.setParameter("email", email);
            
            User user = (User) query.uniqueResult();
            
            if (user != null) {
                // Create clean detached object
                User cleanUser = new User();
                cleanUser.setId(user.getId());
                cleanUser.setName(user.getName());
                cleanUser.setEmail(user.getEmail());
                cleanUser.setPassword(user.getPassword());
                cleanUser.setRole(user.getRole());
                cleanUser.setDate(user.getDate());
                
                System.out.println("Found user: " + user.getName() + " with email: " + email);
                return cleanUser;
            } else {
                System.out.println("No user found with email: " + email);
            }
        } catch (Exception ex) {
            System.out.println("Exception in getUserByEmail: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public List<User> getAllUsers() {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            List<User> users = session.createQuery("FROM User").list();
            
            // Create clean list of detached objects
            List<User> cleanUsers = new ArrayList<>();
            for (User user : users) {
                User cleanUser = new User();
                cleanUser.setId(user.getId());
                cleanUser.setName(user.getName());
                cleanUser.setEmail(user.getEmail());
                cleanUser.setPassword(user.getPassword());
                cleanUser.setRole(user.getRole());
                cleanUser.setDate(user.getDate());
                cleanUsers.add(cleanUser);
            }
            
            return cleanUsers;
        } catch (Exception ex) {
            System.out.println("Exception in getAllUsers: " + ex.getMessage());
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }
    
    public boolean createUser(User user) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            // Hash the password before storing
            user.setPassword(createHashedPassword(user.getPassword()));
            
            // Set creation timestamp if not already set
            if (user.getDate() == null) {
                user.setDate(new Timestamp(System.currentTimeMillis()));
            }
            
            session.beginTransaction();
            session.save(user);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception in createUser: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public boolean isEmailTaken(String email) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM User WHERE email = :email");
            query.setParameter("email", email);
            return query.uniqueResult() != null;
        } catch (Exception ex) {
            System.out.println("Exception in isEmailTaken: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public boolean isEmailTakenWhileUpdate(String email, int id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM User WHERE email = :email AND id <> :id");
            query.setParameter("email", email);
            query.setParameter("id", id);
            return query.uniqueResult() != null;
        } catch (Exception ex) {
            System.out.println("Exception in isEmailTakenWhileUpdate: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public User getUser(User user) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            System.out.println("getUser called with ID: " + user.getId());
            
            Query query = session.createQuery("FROM User WHERE id = :id");
            query.setParameter("id", user.getId());
            User result = (User) query.uniqueResult();
            
            if (result == null) {
                System.out.println("No user found with ID: " + user.getId());
            } else {
                System.out.println("Found user: " + result.getName() + " with ID: " + result.getId());
            }
            
            return result;
        } catch (Exception ex) {
            System.out.println("Exception in getUser: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    public boolean updateUser(User user) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            // Check if the password needs to be hashed
            // If it doesn't contain ":", it's a plain password and needs hashing
            if (!user.getPassword().contains(":")) {
                user.setPassword(createHashedPassword(user.getPassword()));
            }
            
            session.beginTransaction();
            session.update(user);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception in updateUser: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public boolean updateUserWithPasswordOption(int id, String name, String email, 
                                               String password, boolean updatePassword) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            // Get existing user directly with proper casting
            User user = (User) session.get(User.class, id);
            if (user == null) {
                System.out.println("updateUserWithPasswordOption: User not found with ID: " + id);
                return false;
            }
            
            // Update fields
            user.setName(name);
            user.setEmail(email);
            
            // Only update password if requested
            if (updatePassword) {
                user.setPassword(createHashedPassword(password));
            }
            
            session.beginTransaction();
            session.update(user);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            System.out.println("Exception in updateUserWithPasswordOption: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public boolean deleteUser(int id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            User user = (User) session.get(User.class, id);
            if (user != null) {
                session.beginTransaction();
                session.delete(user);
                session.getTransaction().commit();
                return true;
            } else {
                System.out.println("No user found with ID: " + id + " for deletion");
            }
        } catch (Exception ex) {
            System.out.println("Exception in deleteUser: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    @SuppressWarnings("unchecked")
    public List<User> searchUserByName(String key) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM User WHERE name LIKE :key");
            query.setParameter("key", "%" + key + "%");
            return query.list();
        } catch (Exception ex) {
            System.out.println("Exception in searchUserByName: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    @SuppressWarnings("unchecked")
    public List<User> getRecentUsers(int limit) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM User ORDER BY date DESC");
            query.setMaxResults(limit);
            return query.list();
        } catch (Exception ex) {
            System.out.println("Exception in getRecentUsers: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    // Methods for handling relationships with products
    
    public boolean addProductToUser(int userId, int productId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            User user = (User) session.get(User.class, userId);
            Product product = (Product) session.get(Product.class, productId);
            
            if (user != null && product != null) {
                // Need to add to both sides of the relationship
                user.getProducts().add(product);
                product.getUsers().add(user);
                
                session.beginTransaction();
                session.update(user);
                session.update(product);
                session.getTransaction().commit();
                return true;
            } else {
                System.out.println("User or Product not found for IDs: " + userId + ", " + productId);
            }
        } catch (Exception ex) {
            System.out.println("Exception in addProductToUser: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    public boolean removeProductFromUser(int userId, int productId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            User user = (User) session.get(User.class, userId);
            Product product = (Product) session.get(Product.class, productId);
            
            if (user != null && product != null) {
                // Need to remove from both sides of the relationship
                user.getProducts().remove(product);
                product.getUsers().remove(user);
                
                session.beginTransaction();
                session.update(user);
                session.update(product);
                session.getTransaction().commit();
                return true;
            } else {
                System.out.println("User or Product not found for IDs: " + userId + ", " + productId);
            }
        } catch (Exception ex) {
            System.out.println("Exception in removeProductFromUser: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
    
    @SuppressWarnings("unchecked")
    public List<Product> getUserProducts(int userId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            User user = (User) session.get(User.class, userId);
            
            if (user != null) {
                // Initialize the collection if it's lazy-loaded
                Hibernate.initialize(user.getProducts());
                return new ArrayList<>(user.getProducts());
            } else {
                System.out.println("No user found with ID: " + userId);
            }
        } catch (Exception ex) {
            System.out.println("Exception in getUserProducts: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            User user = (User) session.get(User.class, userId);
            
            if (user != null) {
                // Verify old password
                if (verifyPassword(oldPassword, user.getPassword())) {
                    // Update with new hashed password
                    user.setPassword(createHashedPassword(newPassword));
                    
                    session.beginTransaction();
                    session.update(user);
                    session.getTransaction().commit();
                    return true;
                } else {
                    System.out.println("Old password verification failed for user ID: " + userId);
                }
            } else {
                System.out.println("No user found with ID: " + userId);
            }
        } catch (Exception ex) {
            System.out.println("Exception in changePassword: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
}