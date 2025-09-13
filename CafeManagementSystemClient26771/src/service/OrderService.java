package service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.sql.Timestamp;
import model.OrderDTO;

/**
 * Comprehensive OrderService interface for Coffee Management System
 * Provides complete order lifecycle management with advanced features
 * 
 * @author Coffee Management System Team
 * @version 2.0
 */
public interface OrderService extends Remote {
    
    // ================== CORE ORDER OPERATIONS ==================
    
    /**
     * Create a new order with complete validation
     * @param orderDTO Order details including items and customer info
     * @return Created order with generated ID and order number
     * @throws RemoteException if creation fails
     */
    OrderDTO createOrder(OrderDTO orderDTO) throws RemoteException;
    
    /**
     * Retrieve order by unique identifier
     * @param orderId Primary key of the order
     * @return Order details with all items, null if not found
     * @throws RemoteException if retrieval fails
     */
    OrderDTO getOrderById(Long orderId) throws RemoteException;
    
    /**
     * Find order by business identifier
     * @param orderNumber Human-readable order number (e.g., "ORD001234")
     * @return Order details, null if not found
     * @throws RemoteException if retrieval fails
     */
    OrderDTO getOrderByNumber(String orderNumber) throws RemoteException;
    
    /**
     * Get all orders with pagination support
     * @param page Page number (0-based)
     * @param size Number of orders per page
     * @return List of orders sorted by creation date (newest first)
     * @throws RemoteException if retrieval fails
     */
    List<OrderDTO> getAllOrders(int page, int size) throws RemoteException;
    
    /**
     * Get all orders without pagination (for legacy support)
     * @return Complete list of all orders
     * @throws RemoteException if retrieval fails
     */
    List<OrderDTO> getAllOrders() throws RemoteException;
    
    // ================== FILTERING AND SEARCH ==================
    
    /**
     * Filter orders by current status
     * @param status Order status (PENDING, CONFIRMED, PREPARING, READY, COMPLETED, CANCELLED)
     * @return List of orders matching the status
     * @throws RemoteException if retrieval fails
     */
    List<OrderDTO> getOrdersByStatus(String status) throws RemoteException;
    
    /**
     * Get customer's order history
     * @param customerEmail Customer's email address
     * @return List of orders for the customer, sorted by date
     * @throws RemoteException if retrieval fails
     */
    List<OrderDTO> getOrdersByCustomer(String customerEmail) throws RemoteException;
    
    /**
     * Get orders within a date range
     * @param startDate Start of date range (inclusive)
     * @param endDate End of date range (inclusive)
     * @return List of orders within the specified period
     * @throws RemoteException if retrieval fails
     */
    List<OrderDTO> getOrdersByDateRange(Timestamp startDate, Timestamp endDate) throws RemoteException;
    
    /**
     * Get today's orders for daily operations
     * @return List of orders placed today
     * @throws RemoteException if retrieval fails
     */
    List<OrderDTO> getTodaysOrders() throws RemoteException;
    
    /**
     * Search orders by multiple criteria
     * @param searchTerm Text to search in customer name, email, or order number
     * @return List of matching orders
     * @throws RemoteException if search fails
     */
    List<OrderDTO> searchOrders(String searchTerm) throws RemoteException;
    
    // ================== ORDER LIFECYCLE MANAGEMENT ==================
    
    /**
     * Update order status with business rules validation
     * @param orderId Order to update
     * @param newStatus New status to set
     * @return true if update successful, false if invalid transition
     * @throws RemoteException if update fails
     */
    boolean updateOrderStatus(Long orderId, String newStatus) throws RemoteException;
    
    /**
     * Update payment status independently from order status
     * @param orderId Order to update
     * @param paymentStatus New payment status (PENDING, PAID, FAILED, REFUNDED)
     * @return true if update successful
     * @throws RemoteException if update fails
     */
    boolean updatePaymentStatus(Long orderId, String paymentStatus) throws RemoteException;
    
    /**
     * Process payment for an order
     * @param orderId Order to process payment for
     * @param paymentMethod Method used (CASH, CARD, MOBILE_MONEY)
     * @param amountPaid Amount actually paid
     * @return true if payment processed successfully
     * @throws RemoteException if payment processing fails
     */
    boolean processPayment(Long orderId, String paymentMethod, BigDecimal amountPaid) throws RemoteException;
    
    /**
     * Cancel order with business rules validation
     * @param orderId Order to cancel
     * @param reason Reason for cancellation
     * @return true if cancellation successful
     * @throws RemoteException if cancellation fails
     */
    boolean cancelOrder(Long orderId, String reason) throws RemoteException;
    
    /**
     * Cancel order (legacy method without reason)
     * @param orderId Order to cancel
     * @return true if cancellation successful
     * @throws RemoteException if cancellation fails
     */
    boolean cancelOrder(Long orderId) throws RemoteException;
    
    /**
     * Mark order as completed and ready for pickup/delivery
     * @param orderId Order to complete
     * @return true if completion successful
     * @throws RemoteException if completion fails
     */
    boolean completeOrder(Long orderId) throws RemoteException;
    
    // ================== BUSINESS ANALYTICS ==================
    
    /**
     * Get comprehensive order statistics
     * @return Map containing various metrics (total orders, revenue, etc.)
     * @throws RemoteException if calculation fails
     */
    Map<String, Object> getOrderStatistics() throws RemoteException;
    
    /**
     * Get daily statistics for a specific date
     * @param date Date to get statistics for
     * @return Map with daily metrics
     * @throws RemoteException if calculation fails
     */
    Map<String, Object> getDailyStatistics(Timestamp date) throws RemoteException;
    
    /**
     * Get revenue statistics for a date range
     * @param startDate Start of period
     * @param endDate End of period
     * @return Map with revenue breakdown by status, payment method, etc.
     * @throws RemoteException if calculation fails
     */
    Map<String, Object> getRevenueStatistics(Timestamp startDate, Timestamp endDate) throws RemoteException;
    
    /**
     * Get order count by status
     * @return Map with status names as keys and counts as values
     * @throws RemoteException if calculation fails
     */
    Map<String, Long> getOrderCountsByStatus() throws RemoteException;
    
    /**
     * Get popular products based on order history
     * @param limit Number of top products to return
     * @return List of product IDs/names with order counts
     * @throws RemoteException if calculation fails
     */
    List<Map<String, Object>> getPopularProducts(int limit) throws RemoteException;
    
    // ================== VALIDATION AND UTILITY ==================
    
    /**
     * Validate if an order can be modified
     * @param orderId Order to check
     * @return true if order can be modified (not completed/cancelled)
     * @throws RemoteException if validation fails
     */
    boolean canModifyOrder(Long orderId) throws RemoteException;
    
    /**
     * Check if order number is unique
     * @param orderNumber Order number to check
     * @return true if number is already in use
     * @throws RemoteException if check fails
     */
    boolean isOrderNumberExists(String orderNumber) throws RemoteException;
    
    /**
     * Generate next available order number
     * @return Unique order number string
     * @throws RemoteException if generation fails
     */
    String generateOrderNumber() throws RemoteException;
    
    /**
     * Calculate total amount for order items
     * @param orderDTO Order with items to calculate
     * @return Total amount including taxes/fees if applicable
     * @throws RemoteException if calculation fails
     */
    BigDecimal calculateOrderTotal(OrderDTO orderDTO) throws RemoteException;
    
    // ================== REPORTING ==================
    
    /**
     * Export orders to various formats
     * @param startDate Start date for export
     * @param endDate End date for export
     * @param format Export format (CSV, PDF, EXCEL)
     * @return Byte array of exported data
     * @throws RemoteException if export fails
     */
    byte[] exportOrders(Timestamp startDate, Timestamp endDate, String format) throws RemoteException;
    
    /**
     * Generate receipt for a specific order
     * @param orderId Order to generate receipt for
     * @return Receipt as formatted string or byte array
     * @throws RemoteException if generation fails
     */
    String generateReceipt(Long orderId) throws RemoteException;
    
    // ================== SYSTEM OPERATIONS ==================
    
    /**
     * Health check for order service
     * @return Service status information
     * @throws RemoteException if health check fails
     */
    Map<String, Object> getServiceHealth() throws RemoteException;
    
    /**
     * Get service version and build information
     * @return Version details
     * @throws RemoteException if retrieval fails
     */
    Map<String, String> getServiceInfo() throws RemoteException;
}