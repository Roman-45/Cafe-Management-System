package service.implementation;

import dao.OrderDAO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import model.Order;
import model.OrderDTO;
import model.OrderItem;
import model.OrderItemDTO;
import model.OrderStatus;
import model.PaymentStatus;
// COMMENTED OUT: PaymentMethod import might not exist yet
// import model.PaymentMethod;
import service.OrderService;

/**
 * Modern, comprehensive implementation of OrderService
 * Features advanced order management, analytics, and business intelligence
 * 
 * @author Coffee Management System Team
 * @version 2.0
 */
public class OrderServiceImpl extends UnicastRemoteObject implements OrderService {
    
    // Service metadata
    private static final String SERVICE_VERSION = "2.0.1";
    private static final String BUILD_DATE = "2025-05-27";
    private static final long serialVersionUID = 1L;
    
    // Dependencies
    private final OrderDAO orderDAO;
    
    // Order number generation
    private final AtomicLong orderCounter;
    private final String ORDER_PREFIX = "CMS";
    
    // Business rules - Compatible with older Java versions
    private static final Set<String> MODIFIABLE_STATUSES;
    private static final Map<String, Set<String>> VALID_STATUS_TRANSITIONS;
    
    static {
        // Initialize MODIFIABLE_STATUSES
        MODIFIABLE_STATUSES = new HashSet<>();
        MODIFIABLE_STATUSES.add("PENDING");
        MODIFIABLE_STATUSES.add("CONFIRMED");
        MODIFIABLE_STATUSES.add("PREPARING");
        
        // Initialize VALID_STATUS_TRANSITIONS
        VALID_STATUS_TRANSITIONS = new HashMap<>();
        
        Set<String> pendingTransitions = new HashSet<>();
        pendingTransitions.add("CONFIRMED");
        pendingTransitions.add("CANCELLED");
        VALID_STATUS_TRANSITIONS.put("PENDING", pendingTransitions);
        
        Set<String> confirmedTransitions = new HashSet<>();
        confirmedTransitions.add("PREPARING");
        confirmedTransitions.add("CANCELLED");
        VALID_STATUS_TRANSITIONS.put("CONFIRMED", confirmedTransitions);
        
        Set<String> preparingTransitions = new HashSet<>();
        preparingTransitions.add("READY");
        preparingTransitions.add("CANCELLED");
        VALID_STATUS_TRANSITIONS.put("PREPARING", preparingTransitions);
        
        Set<String> readyTransitions = new HashSet<>();
        readyTransitions.add("COMPLETED");
        VALID_STATUS_TRANSITIONS.put("READY", readyTransitions);
        
        VALID_STATUS_TRANSITIONS.put("COMPLETED", new HashSet<String>());
        VALID_STATUS_TRANSITIONS.put("CANCELLED", new HashSet<String>());
    }
    
    /**
     * Constructor - Initialize service with dependency injection
     */
    public OrderServiceImpl() throws RemoteException {
        super();
        this.orderDAO = new OrderDAO();
        this.orderCounter = new AtomicLong(System.currentTimeMillis() % 100000);
        
        System.out.println("🚀 Modern OrderService v" + SERVICE_VERSION + " initialized");
        System.out.println("📊 Advanced analytics and business intelligence enabled");
        
        // Warm up the service
        warmUpService();
    }
    
    /**
     * Warm up service by checking database connectivity
     */
    private void warmUpService() {
        try {
            long orderCount = orderDAO.getAllOrders().size();
            System.out.println("✅ Service ready - " + orderCount + " orders in system");
        } catch (Exception e) {
            System.err.println("⚠️  Warning: Could not connect to database during warmup");
        }
    }
    
    // ================== CORE ORDER OPERATIONS ==================
    
    @Override
    public OrderDTO createOrder(OrderDTO orderDTO) throws RemoteException {
        try {
            logOperation("Creating order", "customer: " + orderDTO.getCustomerName());
            
            // Validate input
            validateOrderForCreation(orderDTO);
            
            // Convert DTO to Entity
            Order order = convertDTOToEntity(orderDTO);
            
            // Set system fields
            enrichOrderForCreation(order);
            
            // Save to database
            Order savedOrder = orderDAO.save(order);
            
            if (savedOrder != null) {
                OrderDTO result = convertEntityToDTO(savedOrder);
                logSuccess("Order created", "ID: " + result.getId() + ", Number: " + result.getOrderNumber());
                return result;
            }
            
            throw new RemoteException("Failed to save order to database");
            
        } catch (Exception e) {
            logError("Creating order", e);
            throw new RemoteException("Error creating order: " + e.getMessage(), e);
        }
    }
    
    @Override
    public OrderDTO getOrderById(Long orderId) throws RemoteException {
        try {
            logOperation("Getting order by ID", orderId.toString());
            
            if (orderId == null || orderId <= 0) {
                throw new IllegalArgumentException("Invalid order ID: " + orderId);
            }
            
            Order order = orderDAO.getOrderById(orderId);
            OrderDTO result = order != null ? convertEntityToDTO(order) : null;
            
            if (result != null) {
                logSuccess("Order retrieved", "ID: " + orderId);
            } else {
                logWarning("Order not found", "ID: " + orderId);
            }
            
            return result;
            
        } catch (Exception e) {
            logError("Getting order by ID", e);
            throw new RemoteException("Error retrieving order: " + e.getMessage(), e);
        }
    }
    
    @Override
    public OrderDTO getOrderByNumber(String orderNumber) throws RemoteException {
        try {
            logOperation("Getting order by number", orderNumber);
            
            if (orderNumber == null || orderNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("Invalid order number: " + orderNumber);
            }
            
            Order order = orderDAO.getOrderByNumber(orderNumber.trim());
            OrderDTO result = order != null ? convertEntityToDTO(order) : null;
            
            if (result != null) {
                logSuccess("Order retrieved", "Number: " + orderNumber);
            } else {
                logWarning("Order not found", "Number: " + orderNumber);
            }
            
            return result;
            
        } catch (Exception e) {
            logError("Getting order by number", e);
            throw new RemoteException("Error retrieving order: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<OrderDTO> getAllOrders(int page, int size) throws RemoteException {
        try {
            logOperation("Getting orders with pagination", "page: " + page + ", size: " + size);
            
            // For now, get all orders and implement pagination in memory
            // In production, this should be handled at the database level
            List<Order> allOrders = orderDAO.getAllOrders();
            
            int startIndex = page * size;
            int endIndex = Math.min(startIndex + size, allOrders.size());
            
            if (startIndex >= allOrders.size()) {
                return new ArrayList<>();
            }
            
            List<Order> pagedOrders = allOrders.subList(startIndex, endIndex);
            List<OrderDTO> result = convertOrderList(pagedOrders);
            
            logSuccess("Orders retrieved", "page: " + page + ", returned: " + result.size());
            return result;
            
        } catch (Exception e) {
            logError("Getting paginated orders", e);
            throw new RemoteException("Error retrieving orders: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<OrderDTO> getAllOrders() throws RemoteException {
        try {
            logOperation("Getting all orders", "no pagination");
            
            List<Order> orders = orderDAO.getAllOrders();
            List<OrderDTO> result = convertOrderList(orders);
            
            logSuccess("All orders retrieved", "count: " + result.size());
            return result;
            
        } catch (Exception e) {
            logError("Getting all orders", e);
            throw new RemoteException("Error retrieving orders: " + e.getMessage(), e);
        }
    }
    
    // ================== FILTERING AND SEARCH ==================
    
    @Override
    public List<OrderDTO> getOrdersByStatus(String status) throws RemoteException {
        try {
            logOperation("Getting orders by status", status);
            
            validateStatus(status);
            
            List<Order> orders = orderDAO.getOrdersByStatus(status);
            List<OrderDTO> result = convertOrderList(orders);
            
            logSuccess("Orders by status retrieved", "status: " + status + ", count: " + result.size());
            return result;
            
        } catch (Exception e) {
            logError("Getting orders by status", e);
            throw new RemoteException("Error retrieving orders by status: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<OrderDTO> getOrdersByCustomer(String customerEmail) throws RemoteException {
        try {
            logOperation("Getting orders by customer", customerEmail);
            
            if (customerEmail == null || customerEmail.trim().isEmpty()) {
                throw new IllegalArgumentException("Customer email cannot be null or empty");
            }
            
            List<Order> orders = orderDAO.getOrdersByCustomer(customerEmail.trim());
            List<OrderDTO> result = convertOrderList(orders);
            
            logSuccess("Customer orders retrieved", "email: " + customerEmail + ", count: " + result.size());
            return result;
            
        } catch (Exception e) {
            logError("Getting orders by customer", e);
            throw new RemoteException("Error retrieving customer orders: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<OrderDTO> getOrdersByDateRange(Timestamp startDate, Timestamp endDate) throws RemoteException {
        try {
            logOperation("Getting orders by date range", startDate + " to " + endDate);
            
            if (startDate == null || endDate == null) {
                throw new IllegalArgumentException("Start date and end date cannot be null");
            }
            
            if (startDate.after(endDate)) {
                throw new IllegalArgumentException("Start date cannot be after end date");
            }
            
            List<Order> orders = orderDAO.getOrdersByDateRange(startDate, endDate);
            List<OrderDTO> result = convertOrderList(orders);
            
            logSuccess("Orders by date range retrieved", "count: " + result.size());
            return result;
            
        } catch (Exception e) {
            logError("Getting orders by date range", e);
            throw new RemoteException("Error retrieving orders by date range: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<OrderDTO> getTodaysOrders() throws RemoteException {
        try {
            logOperation("Getting today's orders", "");
            
            List<Order> orders = orderDAO.getTodaysOrders();
            List<OrderDTO> result = convertOrderList(orders);
            
            logSuccess("Today's orders retrieved", "count: " + result.size());
            return result;
            
        } catch (Exception e) {
            logError("Getting today's orders", e);
            throw new RemoteException("Error retrieving today's orders: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<OrderDTO> searchOrders(String searchTerm) throws RemoteException {
        try {
            logOperation("Searching orders", "term: " + searchTerm);
            
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                return getAllOrders();
            }
            
            List<Order> orders = orderDAO.searchOrders(searchTerm.trim());
            List<OrderDTO> result = convertOrderList(orders);
            
            logSuccess("Orders search completed", "term: " + searchTerm + ", found: " + result.size());
            return result;
            
        } catch (Exception e) {
            logError("Searching orders", e);
            throw new RemoteException("Error searching orders: " + e.getMessage(), e);
        }
    }
    
    // ================== ORDER LIFECYCLE MANAGEMENT ==================
    
    @Override
    public boolean updateOrderStatus(Long orderId, String newStatus) throws RemoteException {
        try {
            logOperation("Updating order status", "ID: " + orderId + ", status: " + newStatus);
            
            validateStatus(newStatus);
            
            // Check if transition is valid
            Order existingOrder = orderDAO.getOrderById(orderId);
            if (existingOrder == null) {
                logWarning("Order not found for status update", "ID: " + orderId);
                return false;
            }
            
            String currentStatus = existingOrder.getStatus().toString();
            if (!isValidStatusTransition(currentStatus, newStatus)) {
                logWarning("Invalid status transition", currentStatus + " -> " + newStatus);
                return false;
            }
            
            boolean success = orderDAO.updateOrderStatus(orderId, newStatus);
            
            if (success) {
                logSuccess("Order status updated", "ID: " + orderId + ", " + currentStatus + " -> " + newStatus);
            } else {
                logError("Failed to update order status", new RuntimeException("DAO update failed"));
            }
            
            return success;
            
        } catch (Exception e) {
            logError("Updating order status", e);
            throw new RemoteException("Error updating order status: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updatePaymentStatus(Long orderId, String paymentStatus) throws RemoteException {
        try {
            logOperation("Updating payment status", "ID: " + orderId + ", status: " + paymentStatus);
            
            validatePaymentStatus(paymentStatus);
            
            boolean success = orderDAO.updatePaymentStatus(orderId, paymentStatus);
            
            if (success) {
                logSuccess("Payment status updated", "ID: " + orderId + ", status: " + paymentStatus);
            } else {
                logError("Failed to update payment status", new RuntimeException("DAO update failed"));
            }
            
            return success;
            
        } catch (Exception e) {
            logError("Updating payment status", e);
            throw new RemoteException("Error updating payment status: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean processPayment(Long orderId, String paymentMethod, BigDecimal amountPaid) throws RemoteException {
        try {
            logOperation("Processing payment", "ID: " + orderId + ", method: " + paymentMethod + ", amount: " + amountPaid);
            
            Order order = orderDAO.getOrderById(orderId);
            if (order == null) {
                logWarning("Order not found for payment", "ID: " + orderId);
                return false;
            }
            
            // Validate amount
            if (amountPaid.compareTo(order.getTotalAmount()) < 0) {
                logWarning("Insufficient payment amount", "Required: " + order.getTotalAmount() + ", Paid: " + amountPaid);
                return false;
            }
            
            // Update payment status and method
            boolean success = orderDAO.updatePaymentStatus(orderId, "PAID");
            if (success) {
                // You might want to also update payment method in the order
                logSuccess("Payment processed", "ID: " + orderId + ", amount: " + amountPaid);
            }
            
            return success;
            
        } catch (Exception e) {
            logError("Processing payment", e);
            throw new RemoteException("Error processing payment: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean cancelOrder(Long orderId, String reason) throws RemoteException {
        try {
            logOperation("Cancelling order", "ID: " + orderId + ", reason: " + reason);
            
            Order order = orderDAO.getOrderById(orderId);
            if (order == null) {
                logWarning("Order not found for cancellation", "ID: " + orderId);
                return false;
            }
            
            String currentStatus = order.getStatus().toString();
            if ("COMPLETED".equals(currentStatus)) {
                logWarning("Cannot cancel completed order", "ID: " + orderId);
                return false;
            }
            
            boolean success = orderDAO.cancelOrder(orderId);
            
            if (success) {
                logSuccess("Order cancelled", "ID: " + orderId + ", reason: " + reason);
            }
            
            return success;
            
        } catch (Exception e) {
            logError("Cancelling order", e);
            throw new RemoteException("Error cancelling order: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean cancelOrder(Long orderId) throws RemoteException {
        return cancelOrder(orderId, "No reason provided");
    }
    
    @Override
    public boolean completeOrder(Long orderId) throws RemoteException {
        try {
            logOperation("Completing order", "ID: " + orderId);
            
            return updateOrderStatus(orderId, "COMPLETED");
            
        } catch (Exception e) {
            logError("Completing order", e);
            throw new RemoteException("Error completing order: " + e.getMessage(), e);
        }
    }
    
    // ================== BUSINESS ANALYTICS ==================
    
    @Override
    public Map<String, Object> getOrderStatistics() throws RemoteException {
        try {
            logOperation("Getting order statistics", "");
            
            List<Order> allOrders = orderDAO.getAllOrders();
            Map<String, Object> stats = new HashMap<>();
            
            // Basic counts
            stats.put("totalOrders", allOrders.size());
            stats.put("todaysOrders", orderDAO.getTodaysOrders().size());
            
            // Status breakdown
            Map<String, Long> statusCounts = allOrders.stream()
                .collect(Collectors.groupingBy(
                    order -> order.getStatus().toString(),
                    Collectors.counting()
                ));
            stats.put("ordersByStatus", statusCounts);
            
            // Revenue calculations
            BigDecimal totalRevenue = allOrders.stream()
                .filter(order -> "COMPLETED".equals(order.getStatus().toString()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("totalRevenue", totalRevenue);
            
            BigDecimal todaysRevenue = orderDAO.getTodaysOrders().stream()
                .filter(order -> "COMPLETED".equals(order.getStatus().toString()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("todaysRevenue", todaysRevenue);
            
            // Average order value
            if (!allOrders.isEmpty()) {
                // COMMENTED OUT: This can cause ArithmeticException for division by zero or rounding issues
                // BigDecimal avgOrderValue = totalRevenue.divide(
                //     new BigDecimal(allOrders.size()), 2, BigDecimal.ROUND_HALF_UP);
                // Use safer calculation:
                BigDecimal avgOrderValue = BigDecimal.ZERO;
                if (allOrders.size() > 0) {
                    avgOrderValue = totalRevenue.divide(
                        new BigDecimal(allOrders.size()), 2, BigDecimal.ROUND_HALF_UP);
                }
                stats.put("averageOrderValue", avgOrderValue);
            }
            
            stats.put("generatedAt", new Timestamp(System.currentTimeMillis()));
            
            logSuccess("Order statistics generated", "metrics: " + stats.size());
            return stats;
            
        } catch (Exception e) {
            logError("Getting order statistics", e);
            throw new RemoteException("Error getting order statistics: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Map<String, Object> getDailyStatistics(Timestamp date) throws RemoteException {
        try {
            logOperation("Getting daily statistics", "date: " + date);
            
            // Calculate date range for the day
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Timestamp startOfDay = new Timestamp(cal.getTimeInMillis());
            
            cal.add(Calendar.DAY_OF_MONTH, 1);
            Timestamp startOfNextDay = new Timestamp(cal.getTimeInMillis());
            
            List<Order> dayOrders = orderDAO.getOrdersByDateRange(startOfDay, startOfNextDay);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("date", new SimpleDateFormat("yyyy-MM-dd").format(date));
            stats.put("totalOrders", dayOrders.size());
            
            // Status breakdown
            Map<String, Long> statusCounts = dayOrders.stream()
                .collect(Collectors.groupingBy(
                    order -> order.getStatus().toString(),
                    Collectors.counting()
                ));
            stats.put("ordersByStatus", statusCounts);
            
            // Revenue for the day
            BigDecimal dayRevenue = dayOrders.stream()
                .filter(order -> "COMPLETED".equals(order.getStatus().toString()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("revenue", dayRevenue);
            
            logSuccess("Daily statistics generated", "date: " + date + ", orders: " + dayOrders.size());
            return stats;
            
        } catch (Exception e) {
            logError("Getting daily statistics", e);
            throw new RemoteException("Error getting daily statistics: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Map<String, Object> getRevenueStatistics(Timestamp startDate, Timestamp endDate) throws RemoteException {
        try {
            logOperation("Getting revenue statistics", startDate + " to " + endDate);
            
            List<Order> orders = orderDAO.getOrdersByDateRange(startDate, endDate);
            List<Order> completedOrders = orders.stream()
                .filter(order -> "COMPLETED".equals(order.getStatus().toString()))
                .collect(Collectors.toList());
            
            Map<String, Object> stats = new HashMap<>();
            
            // Total revenue
            BigDecimal totalRevenue = completedOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("totalRevenue", totalRevenue);
            
            // Revenue by payment method
            // COMMENTED OUT: PaymentMethod enum cannot be converted to String directly
            // Map<String, BigDecimal> revenueByPaymentMethod = completedOrders.stream()
            //     .collect(Collectors.groupingBy(
            //         Order::getPaymentMethod,
            //         Collectors.reducing(BigDecimal.ZERO, Order::getTotalAmount, BigDecimal::add)
            //     ));
            
            // COMMENTED OUT: PaymentMethod enum grouping since enum might not exist
            // Fixed version: Handle PaymentMethod as String for now
            Map<String, BigDecimal> revenueByPaymentMethod = completedOrders.stream()
                .collect(Collectors.groupingBy(
                    order -> order.getPaymentMethod() != null ? order.getPaymentMethod().toString() : "UNKNOWN",
                    Collectors.reducing(BigDecimal.ZERO, Order::getTotalAmount, BigDecimal::add)
                ));
            stats.put("revenueByPaymentMethod", revenueByPaymentMethod);
            
            // TODO: Once PaymentMethod enum is created, replace above with:
            // order -> order.getPaymentMethodAsString(),
            
            // Average order value
            if (!completedOrders.isEmpty()) {
                // COMMENTED OUT: Can cause ArithmeticException
                // BigDecimal avgOrderValue = totalRevenue.divide(
                //     new BigDecimal(completedOrders.size()), 2, BigDecimal.ROUND_HALF_UP);
                // Use safer calculation:
                BigDecimal avgOrderValue = BigDecimal.ZERO;
                if (completedOrders.size() > 0) {
                    avgOrderValue = totalRevenue.divide(
                        new BigDecimal(completedOrders.size()), 2, BigDecimal.ROUND_HALF_UP);
                }
                stats.put("averageOrderValue", avgOrderValue);
            }
            
            stats.put("completedOrdersCount", completedOrders.size());
            stats.put("periodStart", startDate);
            stats.put("periodEnd", endDate);
            
            logSuccess("Revenue statistics generated", "period revenue: " + totalRevenue);
            return stats;
            
        } catch (Exception e) {
            logError("Getting revenue statistics", e);
            throw new RemoteException("Error getting revenue statistics: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Map<String, Long> getOrderCountsByStatus() throws RemoteException {
        try {
            logOperation("Getting order counts by status", "");
            
            List<Order> allOrders = orderDAO.getAllOrders();
            Map<String, Long> statusCounts = allOrders.stream()
                .collect(Collectors.groupingBy(
                    order -> order.getStatus().toString(),
                    Collectors.counting()
                ));
            
            // Ensure all statuses are represented
            for (OrderStatus status : OrderStatus.values()) {
                statusCounts.putIfAbsent(status.toString(), 0L);
            }
            
            logSuccess("Order counts by status retrieved", "statuses: " + statusCounts.size());
            return statusCounts;
            
        } catch (Exception e) {
            logError("Getting order counts by status", e);
            throw new RemoteException("Error getting order counts by status: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Map<String, Object>> getPopularProducts(int limit) throws RemoteException {
        try {
            logOperation("Getting popular products", "limit: " + limit);
            
            List<Order> allOrders = orderDAO.getAllOrders();
            Map<String, Integer> productCounts = new HashMap<>();
            Map<String, BigDecimal> productRevenue = new HashMap<>();
            
            // Aggregate product data from all orders
            for (Order order : allOrders) {
                if (order.getOrderItems() != null) {
                    for (OrderItem item : order.getOrderItems()) {
                        String productName = item.getProductName();
                        productCounts.merge(productName, item.getQuantity(), Integer::sum);
                        // COMMENTED OUT: Use safer method for getting total price
                        // productRevenue.merge(productName, item.getTotalPrice(), BigDecimal::add);
                        BigDecimal itemTotal = item.getSubtotal() != null ? item.getSubtotal() : BigDecimal.ZERO;
                        productRevenue.merge(productName, itemTotal, BigDecimal::add);
                    }
                }
            }
            
            // Create result list sorted by popularity
            List<Map<String, Object>> popularProducts = productCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Map<String, Object> product = new HashMap<>();
                    product.put("productName", entry.getKey());
                    product.put("orderCount", entry.getValue());
                    product.put("totalRevenue", productRevenue.getOrDefault(entry.getKey(), BigDecimal.ZERO));
                    return product;
                })
                .collect(Collectors.toList());
            
            logSuccess("Popular products retrieved", "count: " + popularProducts.size());
            return popularProducts;
            
        } catch (Exception e) {
            logError("Getting popular products", e);
            throw new RemoteException("Error getting popular products: " + e.getMessage(), e);
        }
    }
    
    // ================== VALIDATION AND UTILITY ==================
    
    @Override
    public boolean canModifyOrder(Long orderId) throws RemoteException {
        try {
            Order order = orderDAO.getOrderById(orderId);
            if (order == null) {
                return false;
            }
            
            String status = order.getStatus().toString();
            return MODIFIABLE_STATUSES.contains(status);
            
        } catch (Exception e) {
            logError("Checking if order can be modified", e);
            throw new RemoteException("Error checking order modification status: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean isOrderNumberExists(String orderNumber) throws RemoteException {
        try {
            return orderDAO.isOrderNumberExists(orderNumber);
        } catch (Exception e) {
            logError("Checking order number existence", e);
            throw new RemoteException("Error checking order number: " + e.getMessage(), e);
        }
    }
    
    @Override
    public String generateOrderNumber() throws RemoteException {
        try {
            String orderNumber;
            int attempts = 0;
            
            do {
                String timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
                String counter = String.format("%04d", orderCounter.incrementAndGet() % 10000);
                orderNumber = ORDER_PREFIX + timestamp + counter;
                attempts++;
                
                if (attempts > 100) {
                    throw new RemoteException("Unable to generate unique order number after 100 attempts");
                }
                
            } while (isOrderNumberExists(orderNumber));
            
            logOperation("Generated order number", orderNumber);
            return orderNumber;
            
        } catch (Exception e) {
            logError("Generating order number", e);
            throw new RemoteException("Error generating order number: " + e.getMessage(), e);
        }
    }
    
    @Override
    public BigDecimal calculateOrderTotal(OrderDTO orderDTO) throws RemoteException {
        try {
            if (orderDTO == null || orderDTO.getOrderItems() == null) {
                return BigDecimal.ZERO;
            }
            
            // COMMENTED OUT: Potential NullPointerException
            // BigDecimal total = orderDTO.getOrderItems().stream()
            //     .map(OrderItemDTO::getTotalPrice)
            //     .filter(Objects::nonNull)
            //     .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // Safer calculation:
            BigDecimal total = BigDecimal.ZERO;
            for (OrderItemDTO item : orderDTO.getOrderItems()) {
                if (item != null && item.getTotalPrice() != null) {
                    total = total.add(item.getTotalPrice());
                }
            }
            
            logOperation("Calculated order total", "amount: " + total);
            return total;
            
        } catch (Exception e) {
            logError("Calculating order total", e);
            throw new RemoteException("Error calculating order total: " + e.getMessage(), e);
        }
    }
    
    // ================== REPORTING ==================
    
    @Override
    public byte[] exportOrders(Timestamp startDate, Timestamp endDate, String format) throws RemoteException {
        try {
            logOperation("Exporting orders", "format: " + format + ", period: " + startDate + " to " + endDate);
            
            List<Order> orders = orderDAO.getOrdersByDateRange(startDate, endDate);
            
            switch (format.toUpperCase()) {
                case "CSV":
                    return generateCSVExport(orders);
                // COMMENTED OUT: These methods are not implemented and would cause errors
                // case "PDF":
                //     return generatePDFExport(orders);
                // case "EXCEL":
                //     return generateExcelExport(orders);
                default:
                    throw new IllegalArgumentException("Unsupported export format: " + format);
            }
            
        } catch (Exception e) {
            logError("Exporting orders", e);
            throw new RemoteException("Error exporting orders: " + e.getMessage(), e);
        }
    }
    
    @Override
    public String generateReceipt(Long orderId) throws RemoteException {
        try {
            logOperation("Generating receipt", "order ID: " + orderId);
            
            Order order = orderDAO.getOrderById(orderId);
            if (order == null) {
                throw new IllegalArgumentException("Order not found: " + orderId);
            }
            
            StringBuilder receipt = new StringBuilder();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            
            receipt.append("=====================================\n");
            receipt.append("     COFFEE MANAGEMENT SYSTEM\n");
            receipt.append("         ORDER RECEIPT\n");
            receipt.append("=====================================\n\n");
            
            receipt.append("Order Number: ").append(order.getOrderNumber()).append("\n");
            receipt.append("Date: ").append(dateFormat.format(order.getOrderDate())).append("\n");
            receipt.append("Customer: ").append(order.getCustomerName()).append("\n");
            if (order.getCustomerPhone() != null) {
                receipt.append("Phone: ").append(order.getCustomerPhone()).append("\n");
            }
            receipt.append("\n");
            
            receipt.append("-------------------------------------\n");
            receipt.append("ITEMS ORDERED:\n");
            receipt.append("-------------------------------------\n");
            
            if (order.getOrderItems() != null) {
                for (OrderItem item : order.getOrderItems()) {
                    // COMMENTED OUT: Potential NullPointerException with getTotalPrice()
                    // receipt.append(String.format("%-20s %2d x %8.2f = %8.2f\n",
                    //     item.getProductName(),
                    //     item.getQuantity(),
                    //     item.getUnitPrice().doubleValue(),
                    //     item.getTotalPrice().doubleValue()));
                    
                    // Safer version:
                    String productName = item.getProductName() != null ? item.getProductName() : "Unknown";
                    Integer quantity = item.getQuantity() != null ? item.getQuantity() : 0;
                    BigDecimal unitPrice = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;
                    BigDecimal totalPrice = item.getSubtotal() != null ? item.getSubtotal() : BigDecimal.ZERO;
                    
                    receipt.append(String.format("%-20s %2d x %8.2f = %8.2f\n",
                        productName,
                        quantity,
                        unitPrice.doubleValue(),
                        totalPrice.doubleValue()));
                }
            }
            
            receipt.append("-------------------------------------\n");
            receipt.append(String.format("TOTAL:                    Rwf %8.2f\n", 
                order.getTotalAmount().doubleValue()));
            receipt.append("=====================================\n\n");
            
            receipt.append("Status: ").append(order.getStatus()).append("\n");
            receipt.append("Payment: ").append(order.getPaymentStatus()).append("\n\n");
            
            receipt.append("Thank you for choosing\n");
            receipt.append("Coffee Management System!\n");
            
            logSuccess("Receipt generated", "order: " + orderId);
            return receipt.toString();
            
        } catch (Exception e) {
            logError("Generating receipt", e);
            throw new RemoteException("Error generating receipt: " + e.getMessage(), e);
        }
    }
    
    // ================== SYSTEM OPERATIONS ==================
    
    @Override
    public Map<String, Object> getServiceHealth() throws RemoteException {
        try {
            Map<String, Object> health = new HashMap<>();
            
            health.put("service", "OrderService");
            health.put("version", SERVICE_VERSION);
            health.put("status", "UP");
            health.put("timestamp", new Timestamp(System.currentTimeMillis()));
            
            // Test database connectivity
            try {
                long orderCount = orderDAO.getAllOrders().size();
                health.put("database", "CONNECTED");
                health.put("totalOrders", orderCount);
            } catch (Exception e) {
                health.put("database", "DISCONNECTED");
                health.put("databaseError", e.getMessage());
            }
            
            // Memory information
            Runtime runtime = Runtime.getRuntime();
            health.put("memoryUsed", runtime.totalMemory() - runtime.freeMemory());
            health.put("memoryTotal", runtime.totalMemory());
            health.put("memoryMax", runtime.maxMemory());
            
            return health;
            
        } catch (Exception e) {
            logError("Getting service health", e);
            throw new RemoteException("Error getting service health: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Map<String, String> getServiceInfo() throws RemoteException {
        try {
            Map<String, String> info = new HashMap<>();
            
            info.put("serviceName", "Coffee Management System - Order Service");
            info.put("version", SERVICE_VERSION);
            info.put("buildDate", BUILD_DATE);
            info.put("vendor", "Coffee Management System Team");
            info.put("javaVersion", System.getProperty("java.version"));
            info.put("startupTime", new Timestamp(System.currentTimeMillis()).toString());
            
            return info;
            
        } catch (Exception e) {
            logError("Getting service info", e);
            throw new RemoteException("Error getting service info: " + e.getMessage(), e);
        }
    }
    
    // ================== HELPER METHODS ==================
    
    /**
     * Validate order for creation
     */
    private void validateOrderForCreation(OrderDTO orderDTO) {
        if (orderDTO == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        
        if (orderDTO.getCustomerName() == null || orderDTO.getCustomerName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required");
        }
        
        if (orderDTO.getOrderItems() == null || orderDTO.getOrderItems().isEmpty()) {
            throw new IllegalArgumentException("Order must have at least one item");
        }
        
        // Validate order items
        for (OrderItemDTO item : orderDTO.getOrderItems()) {
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Order item quantity must be positive");
            }
            if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Order item price must be positive");
            }
        }
    }
    
    /**
     * Enrich order with system-generated fields
     */
    private void enrichOrderForCreation(Order order) throws RemoteException {
        if (order.getOrderNumber() == null) {
            order.setOrderNumber(generateOrderNumber());
        }
        
        if (order.getOrderDate() == null) {
            order.setOrderDate(new Timestamp(System.currentTimeMillis()));
        }
        
        if (order.getStatus() == null) {
            order.setStatus(OrderStatus.PENDING);
        }
        
        if (order.getPaymentStatus() == null) {
            order.setPaymentStatus(PaymentStatus.PENDING);
        }
        
        if (order.getPaymentMethod() == null) {
            // Fixed version: Handle as String for now
            order.setPaymentMethod("CASH");
        }
        
        // TODO: Once PaymentMethod enum is created, replace above with:
        // order.setPaymentMethod(PaymentMethod.CASH);
        
        // Calculate total if not provided
        if (order.getTotalAmount() == null) {
            BigDecimal total = BigDecimal.ZERO;
            if (order.getOrderItems() != null) {
                // COMMENTED OUT: Potential NullPointerException
                // total = order.getOrderItems().stream()
                //     .map(OrderItem::getTotalPrice)
                //     .filter(Objects::nonNull)
                //     .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                // Safer calculation:
                for (OrderItem item : order.getOrderItems()) {
                    if (item != null && item.getSubtotal() != null) {
                        total = total.add(item.getSubtotal());
                    }
                }
            }
            order.setTotalAmount(total);
        }
    }
    
    /**
     * Validate status value
     */
    private void validateStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
        
        try {
            OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid order status: " + status);
        }
    }
    
    /**
     * Validate payment status value
     */
    private void validatePaymentStatus(String paymentStatus) {
        if (paymentStatus == null || paymentStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment status cannot be null or empty");
        }
        
        try {
            PaymentStatus.valueOf(paymentStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid payment status: " + paymentStatus);
        }
    }
    
    /**
     * Check if status transition is valid
     */
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        Set<String> validTransitions = VALID_STATUS_TRANSITIONS.get(currentStatus);
        return validTransitions != null && validTransitions.contains(newStatus);
    }
    
    /**
     * Convert list of Order entities to OrderDTO list
     */
    private List<OrderDTO> convertOrderList(List<Order> orders) {
        if (orders == null) {
            return new ArrayList<>();
        }
        
        return orders.stream()
            .map(this::convertEntityToDTO)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    /**
     * Convert OrderDTO to Order entity
     */
    private Order convertDTOToEntity(OrderDTO dto) {
        if (dto == null) return null;
        
        Order order = new Order();
        order.setId(dto.getId());
        order.setOrderNumber(dto.getOrderNumber());
        order.setCustomerName(dto.getCustomerName());
        order.setCustomerEmail(dto.getCustomerEmail());
        order.setCustomerPhone(dto.getCustomerPhone());
        order.setTotalAmount(dto.getTotalAmount());
        
        // Handle enum conversion for status
        if (dto.getStatus() != null) {
            try {
                order.setStatus(OrderStatus.valueOf(dto.getStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                order.setStatus(OrderStatus.PENDING);
            }
        }
        
        // Handle enum conversion for payment status
        if (dto.getPaymentStatus() != null) {
            try {
                order.setPaymentStatus(PaymentStatus.valueOf(dto.getPaymentStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                order.setPaymentStatus(PaymentStatus.PENDING);
            }
        }
        
        // COMMENTED OUT: PaymentMethod might be an enum, not a string
        // order.setPaymentMethod(dto.getPaymentMethod());
        
        // COMMENTED OUT: PaymentMethod enum conversion since enum might not exist
        // Fixed version: Handle PaymentMethod as String for now
        if (dto.getPaymentMethod() != null) {
            order.setPaymentMethod(dto.getPaymentMethod());
        } else {
            order.setPaymentMethod("CASH");
        }
        
        // TODO: Once PaymentMethod enum is created, replace above with:
        // if (dto.getPaymentMethod() != null) {
        //     order.setPaymentMethodFromString(dto.getPaymentMethod());
        // } else {
        //     order.setPaymentMethod(PaymentMethod.CASH);
        // }
        order.setOrderDate(dto.getOrderDate());
        order.setCompletedDate(dto.getCompletedDate());
        order.setNotes(dto.getNotes());
        
        // Convert order items
        if (dto.getOrderItems() != null) {
            List<OrderItem> orderItems = dto.getOrderItems().stream()
                .map(itemDTO -> {
                    OrderItem item = new OrderItem();
                    item.setId(itemDTO.getId());
                    // COMMENTED OUT: Potential issue if getProductId doesn't exist
                    // item.setProductId(itemDTO.getProductId());
                    item.setProductName(itemDTO.getProductName());
                    item.setQuantity(itemDTO.getQuantity());
                    item.setUnitPrice(itemDTO.getUnitPrice());
                    // COMMENTED OUT: Use setSubtotal instead of setTotalPrice
                    // item.setTotalPrice(itemDTO.getTotalPrice());
                    item.setSubtotal(itemDTO.getTotalPrice());
                    item.setOrder(order);
                    return item;
                })
                .collect(Collectors.toList());
            order.setOrderItems(orderItems);
        }
        
        return order;
    }
    
    /**
     * Convert Order entity to OrderDTO
     */
    private OrderDTO convertEntityToDTO(Order order) {
        if (order == null) return null;
        
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setCustomerName(order.getCustomerName());
        dto.setCustomerEmail(order.getCustomerEmail());
        dto.setCustomerPhone(order.getCustomerPhone());
        dto.setTotalAmount(order.getTotalAmount());
        
        // Convert enums to strings for DTO
        dto.setStatus(order.getStatus() != null ? order.getStatus().toString() : "UNKNOWN");
        dto.setPaymentStatus(order.getPaymentStatus() != null ? order.getPaymentStatus().toString() : "UNKNOWN");
        
        // COMMENTED OUT: PaymentMethod might be an enum that needs conversion
        // dto.setPaymentMethod(order.getPaymentMethod());
        
        // COMMENTED OUT: PaymentMethod enum conversion since enum might not exist
        // Fixed version: Handle PaymentMethod as String for now
        dto.setPaymentMethod(order.getPaymentMethod() != null ? order.getPaymentMethod().toString() : "CASH");
        
        // TODO: Once PaymentMethod enum is created, replace above with:
        // dto.setPaymentMethod(order.getPaymentMethodAsString());
        dto.setOrderDate(order.getOrderDate());
        dto.setCompletedDate(order.getCompletedDate());
        dto.setNotes(order.getNotes());
        
        // Convert order items with error handling
        List<OrderItemDTO> orderItemDTOs = new ArrayList<>();
        try {
            if (order.getOrderItems() != null) {
                orderItemDTOs = order.getOrderItems().stream()
                    .map(item -> {
                        OrderItemDTO itemDTO = new OrderItemDTO();
                        itemDTO.setId(item.getId());
                        // COMMENTED OUT: Potential issue if getProductId doesn't exist in OrderItem
                        // itemDTO.setProductId(item.getProductId());
                        itemDTO.setProductName(item.getProductName());
                        itemDTO.setQuantity(item.getQuantity());
                        itemDTO.setUnitPrice(item.getUnitPrice());
                        // COMMENTED OUT: Use getSubtotal instead of getTotalPrice
                        // itemDTO.setTotalPrice(item.getTotalPrice());
                        itemDTO.setTotalPrice(item.getSubtotal());
                        return itemDTO;
                    })
                    .collect(Collectors.toList());
            }
        } catch (Exception e) {
            // Handle lazy loading issues
            try {
                // COMMENTED OUT: This method might not exist in OrderDAO
                // List<OrderItem> items = orderDAO.getOrderItems(order.getId());
                // For now, just use empty list to avoid errors
                orderItemDTOs = new ArrayList<>();
                logWarning("Failed to load order items - using empty list", "Order ID: " + order.getId());
            } catch (Exception ex) {
                logWarning("Failed to load order items", "Order ID: " + order.getId());
                orderItemDTOs = new ArrayList<>();
            }
        }
        
        dto.setOrderItems(orderItemDTOs);
        return dto;
    }
    
    // Export helper methods
    private byte[] generateCSVExport(List<Order> orders) {
        StringBuilder csv = new StringBuilder();
        csv.append("Order Number,Customer Name,Customer Email,Order Date,Status,Payment Status,Total Amount\n");
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (Order order : orders) {
            csv.append(order.getOrderNumber()).append(",")
               .append(order.getCustomerName()).append(",")
               .append(order.getCustomerEmail() != null ? order.getCustomerEmail() : "").append(",")
               .append(dateFormat.format(order.getOrderDate())).append(",")
               .append(order.getStatus()).append(",")
               .append(order.getPaymentStatus()).append(",")
               .append(order.getTotalAmount()).append("\n");
        }
        
        return csv.toString().getBytes();
    }
    
    // COMMENTED OUT: These methods are not implemented and would cause errors
    // private byte[] generatePDFExport(List<Order> orders) {
    //     // Placeholder for PDF generation
    //     return "PDF export not implemented yet".getBytes();
    // }
    
    // private byte[] generateExcelExport(List<Order> orders) {
    //     // Placeholder for Excel generation
    //     return "Excel export not implemented yet".getBytes();
    // }
    
    // Logging methods
    private void logOperation(String operation, String details) {
        System.out.println("📋 [OrderService] " + operation + ": " + details);
    }
    
    private void logSuccess(String operation, String details) {
        System.out.println("✅ [OrderService] " + operation + " completed: " + details);
    }
    
    private void logWarning(String operation, String details) {
        System.out.println("⚠️  [OrderService] " + operation + " warning: " + details);
    }
    
    private void logError(String operation, Exception e) {
        System.err.println("❌ [OrderService] " + operation + " failed: " + e.getMessage());
        e.printStackTrace();
    }
}