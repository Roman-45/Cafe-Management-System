/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package dao;
import java.util.*;
import model.Order;
import model.OrderItem;
import model.OrderStatus;
import model.PaymentStatus;
import model.PaymentMethod;
import org.hibernate.*;
import java.sql.Timestamp;
import model.Order;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class OrderDAO {
    
     public boolean createOrder(Order order) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            // Set creation timestamp if not already set
            if (order.getOrderDate() == null) {
                order.setOrderDate(new Timestamp(System.currentTimeMillis()));
            }
            
            // Generate order number if not already set
            if (order.getOrderNumber() == null || order.getOrderNumber().isEmpty()) {
                order.setOrderNumber("ORD" + System.currentTimeMillis());
            }
            
            session.beginTransaction();
            session.save(order);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    
    /**
     * Save order and return the saved entity
     */
    public Order save(Order order) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            // Set creation timestamp if not already set
            if (order.getOrderDate() == null) {
                order.setOrderDate(new Timestamp(System.currentTimeMillis()));
            }
            
            // Generate order number if not already set
            if (order.getOrderNumber() == null || order.getOrderNumber().isEmpty()) {
                order.setOrderNumber("ORD" + System.currentTimeMillis());
            }
            
            session.beginTransaction();
            session.save(order);
            session.getTransaction().commit();
            return order;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
    
    /**
     * Get order by ID
     */
    public Order getOrderById(Long id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            System.out.println("getOrderById called with ID: " + id);
            
            // Try direct get by ID
            Order order = (Order) session.get(Order.class, id);
            
            if (order == null) {
                System.out.println("No order found with ID: " + id + " using session.get");
                
                // Fallback to HQL query
                Query query = session.createQuery("FROM Order WHERE id = :id");
                query.setParameter("id", id);
                order = (Order) query.uniqueResult();
                
                if (order == null) {
                    System.out.println("No order found with ID: " + id + " using HQL query");
                } else {
                    System.out.println("Found order with HQL: " + order.getOrderNumber());
                }
            } else {
                System.out.println("Found order with session.get: " + order.getOrderNumber());
                // Initialize order items if lazy-loaded
                Hibernate.initialize(order.getOrderItems());
            }
            
            return order;
        } catch (Exception ex) {
            System.out.println("Exception in getOrderById: " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    
    /**
     * Alternative method using Long parameter (for consistency)
     */
    public Order findById(Long id) {
        return getOrderById(id);
    }
    
    /**
     * Get order by order number
     */
    public Order getOrderByNumber(String orderNumber) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Order WHERE orderNumber = :orderNumber");
            query.setParameter("orderNumber", orderNumber);
            Order order = (Order) query.uniqueResult();
            
            if (order != null) {
                // Initialize order items if lazy-loaded
                Hibernate.initialize(order.getOrderItems());
            }
            
            return order;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
    
    /**
     * Get all orders
     */
    @SuppressWarnings("unchecked")
    public List<Order> getAllOrders() {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            List<Order> orderList = session.createQuery("FROM Order ORDER BY orderDate DESC").list();
            return new ArrayList<>(orderList);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }
    
    /**
     * Alternative method name for consistency
     */
    public List<Order> findAll() {
        return getAllOrders();
    }
    
    /**
     * Get orders by status
     */
    @SuppressWarnings("unchecked")
    public List<Order> getOrdersByStatus(String status) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Order WHERE status = :status ORDER BY orderDate DESC");
            query.setParameter("status", OrderStatus.valueOf(status.toUpperCase()));
            return query.list();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }
    
    /**
     * Alternative method using OrderStatus enum
     */
    @SuppressWarnings("unchecked")
    public List<Order> findByStatus(OrderStatus status) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Order WHERE status = :status ORDER BY orderDate DESC");
            query.setParameter("status", status);
            return query.list();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }
    
    /**
     * Get orders by customer email
     */
    @SuppressWarnings("unchecked")
    public List<Order> getOrdersByCustomer(String customerEmail) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Order WHERE customerEmail = :email ORDER BY orderDate DESC");
            query.setParameter("email", customerEmail);
            return query.list();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }
    
    /**
     * Get today's orders
     */
    @SuppressWarnings("unchecked")
    public List<Order> getTodaysOrders() {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            // Calculate start and end of today
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Timestamp startOfDay = new Timestamp(cal.getTimeInMillis());
            
            cal.add(Calendar.DAY_OF_MONTH, 1);
            Timestamp startOfNextDay = new Timestamp(cal.getTimeInMillis());
            
            Query query = session.createQuery(
                "FROM Order WHERE orderDate >= :start AND orderDate < :end ORDER BY orderDate DESC");
            query.setParameter("start", startOfDay);
            query.setParameter("end", startOfNextDay);
            
            return query.list();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }
    
    /**
     * Get orders by date range
     */
    @SuppressWarnings("unchecked")
    public List<Order> getOrdersByDateRange(Date fromDate, Date toDate) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery(
                "FROM Order WHERE orderDate >= :fromDate AND orderDate <= :toDate ORDER BY orderDate DESC");
            query.setParameter("fromDate", new Timestamp(fromDate.getTime()));
            query.setParameter("toDate", new Timestamp(toDate.getTime()));
            return query.list();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }
    
    /**
     * Update order
     */
    public boolean updateOrder(Order order) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            session.beginTransaction();
            session.update(order);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    
    /**
     * Alternative method name for consistency
     */
    public Order update(Order order) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            session.beginTransaction();
            session.update(order);
            session.getTransaction().commit();
            return order;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
    
    /**
     * Update order status
     */
    public boolean updateOrderStatus(Long orderId, String newStatus) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Order order = (Order) session.get(Order.class, orderId);
            
            if (order != null) {
                order.setStatus(OrderStatus.valueOf(newStatus.toUpperCase()));
                
                // Set completed date if order is completed
                if ("COMPLETED".equalsIgnoreCase(newStatus)) {
                    order.setCompletedDate(new Timestamp(System.currentTimeMillis()));
                }
                
                session.beginTransaction();
                session.update(order);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    
    /**
     * Update payment status
     */
    public boolean updatePaymentStatus(Long orderId, String paymentStatus) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Order order = (Order) session.get(Order.class, orderId);
            
            if (order != null) {
                order.setPaymentStatus(PaymentStatus.valueOf(paymentStatus.toUpperCase()));
                
                session.beginTransaction();
                session.update(order);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    
    /**
     * Cancel order
     */
    public boolean cancelOrder(Long orderId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Order order = (Order) session.get(Order.class, orderId);
            
            if (order != null) {
                order.setStatus(OrderStatus.CANCELLED);
                
                session.beginTransaction();
                session.update(order);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    
    /**
     * Delete order
     */
    public boolean deleteOrder(Long id) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Order order = (Order) session.get(Order.class, id);
            if (order != null) {
                session.beginTransaction();
                session.delete(order);
                session.getTransaction().commit();
                return true;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    
    /**
     * Alternative method name for consistency
     */
    public boolean delete(Long id) {
        return deleteOrder(id);
    }
    
    /**
     * Search orders by customer name or order number
     */
    @SuppressWarnings("unchecked")
    public List<Order> searchOrders(String searchTerm) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery(
                "FROM Order WHERE customerName LIKE :term OR orderNumber LIKE :term ORDER BY orderDate DESC");
            query.setParameter("term", "%" + searchTerm + "%");
            return query.list();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }
    
    /**
     * Check if order number exists
     */
    public boolean isOrderNumberExists(String orderNumber) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM Order WHERE orderNumber = :orderNumber");
            query.setParameter("orderNumber", orderNumber);
            return query.uniqueResult() != null;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }
    
    /**
     * Get order count by status
     */
    public Long getOrderCountByStatus(OrderStatus status) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("SELECT COUNT(*) FROM Order WHERE status = :status");
            query.setParameter("status", status);
            return (Long) query.uniqueResult();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return 0L;
    }
    
    /**
     * Get total sales for today
     */
    public Double getTodaysSales() {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            
            // Calculate start of today
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Timestamp startOfDay = new Timestamp(cal.getTimeInMillis());
            
            cal.add(Calendar.DAY_OF_MONTH, 1);
            Timestamp startOfNextDay = new Timestamp(cal.getTimeInMillis());
            
            Query query = session.createQuery(
                "SELECT SUM(totalAmount) FROM Order WHERE orderDate >= :start AND orderDate < :end AND status != :cancelled");
            query.setParameter("start", startOfDay);
            query.setParameter("end", startOfNextDay);
            query.setParameter("cancelled", OrderStatus.CANCELLED);
            
            Double result = (Double) query.uniqueResult();
            return result != null ? result : 0.0;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return 0.0;
    }
    
    /**
     * Get order items for a specific order
     */
    @SuppressWarnings("unchecked")
    public List<OrderItem> getOrderItems(Long orderId) {
        try (AutoCloseableSessionWrapper wrapper = AutoCloseableSessionWrapper.openSession()) {
            Session session = wrapper.getSession();
            Query query = session.createQuery("FROM OrderItem WHERE order.id = :orderId");
            query.setParameter("orderId", orderId);
            return query.list();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }
}