# Cafe Management System

> A distributed Java desktop application for café operations — order placement, menu management, user administration, and billing — built on a client-server architecture using **Java RMI** and **Hibernate ORM**.

**Author:** Samuel Ngomituje (ID: 26771)  
**Repository:** [Roman-45/Cafe-Management-System](https://github.com/Roman-45/Cafe-Management-System)  
**Language:** Java · **Database:** MySQL · **Build Tool:** Apache Ant (NetBeans)

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Architecture Overview](#2-architecture-overview)
3. [Module Structure](#3-module-structure)
4. [Backend Deep-Dive](#4-backend-deep-dive)
   - [4.1 Entry Point — Server.java](#41-entry-point--serverjava)
   - [4.2 Model Layer — Entities & DTOs](#42-model-layer--entities--dtos)
   - [4.3 DAO Layer — Hibernate Persistence](#43-dao-layer--hibernate-persistence)
   - [4.4 Service Layer — Interfaces & Implementations](#44-service-layer--interfaces--implementations)
   - [4.5 Utility Classes](#45-utility-classes)
5. [Workflows](#5-workflows)
   - [5.1 Server Startup Workflow](#51-server-startup-workflow)
   - [5.2 Client Connection Workflow](#52-client-connection-workflow)
   - [5.3 User Authentication Workflow](#53-user-authentication-workflow)
   - [5.4 Order Placement Workflow](#54-order-placement-workflow)
   - [5.5 Order Status Update Workflow](#55-order-status-update-workflow)
   - [5.6 Product Management Workflow](#56-product-management-workflow)
   - [5.7 Billing & Payment Workflow](#57-billing--payment-workflow)
   - [5.8 Admin Dashboard Workflow](#58-admin-dashboard-workflow)
6. [Technology Stack](#6-technology-stack)
7. [Database Schema](#7-database-schema)
8. [Setup & Running](#8-setup--running)
9. [Key Design Decisions](#9-key-design-decisions)

---

## 1. Project Overview

The Cafe Management System solves the operational challenge of running a café where multiple staff members (cashiers, kitchen, admin) need a shared, real-time view of orders, stock, and billing. Instead of a web server, the system uses **Java RMI (Remote Method Invocation)** — a core Java distributed computing technology — so a client machine calls server methods directly over the network as if they were local Java method calls. The RMI infrastructure handles network transport, object serialization, and error propagation transparently.

The system supports three roles:

| Role | Capabilities |
|---|---|
| **Admin** | Manage products, view dashboard stats, manage users |
| **Cashier / Staff** | Place orders, update order status, process payments |
| **Kitchen** | View pending orders, mark items as ready |

---

## 2. Architecture Overview

```
┌─────────────────────────────────────────────────────────┐
│                     CLIENT MODULE                        │
│  CafeManagementSystemClient26771                         │
│                                                          │
│   ┌──────────┐   ┌──────────┐   ┌──────────┐            │
│   │  view/   │   │ service/ │   │ session/ │            │
│   │  (Swing) │──▶│ (stubs)  │   │ (state)  │            │
│   └──────────┘   └─────┬────┘   └──────────┘            │
│                        │  RMI call (TCP, port 1099)      │
└────────────────────────┼────────────────────────────────┘
                         │  Network
┌────────────────────────┼────────────────────────────────┐
│                     SERVER MODULE                        │
│  CafeManagementSystemServer26771                         │
│                                                          │
│   ┌─────────────────────────────┐                        │
│   │  controller/Server.java     │  ← RMI Registry + boot │
│   └──────────────┬──────────────┘                        │
│                  │                                        │
│   ┌──────────────▼──────────────┐                        │
│   │      service/ (interfaces)  │  AdminService          │
│   │      + implementation/      │  UserService           │
│   │        (Impl classes)       │  OrderService          │
│   │                             │  ProductService        │
│   │        ServiceFactory       │  ProductAdminDashboard │
│   └──────────────┬──────────────┘   Service              │
│                  │                                        │
│   ┌──────────────▼──────────────┐                        │
│   │         dao/                │  AdminDao              │
│   │   (Hibernate-backed DAOs)   │  UserDao               │
│   │                             │  OrderDAO              │
│   │   HibernateUtil             │  ProductDao            │
│   │   AutoCloseableSession      │  ProductAdminDashboard │
│   │   Wrapper                   │   Dao                  │
│   └──────────────┬──────────────┘                        │
│                  │                                        │
│   ┌──────────────▼──────────────┐                        │
│   │         model/              │  Entities (mapped)     │
│   │   Hibernate @Entity classes │  + DTOs (serializable) │
│   └──────────────┬──────────────┘                        │
│                  │ Hibernate ORM (JDBC)                   │
└──────────────────┼─────────────────────────────────────── ┘
                   │
        ┌──────────▼──────────┐
        │  MySQL Database     │
        │  cafe_management    │
        │  _system_db         │
        │  (port 3306)        │
        └─────────────────────┘
```

**Key principle — why DTOs?**  
Hibernate entity objects carry lazy-loaded proxy references and open `Session` state that cannot be serialized across RMI. Every service method converts the Hibernate entity into a plain serializable **DTO** (Data Transfer Object) before returning it to the client. The client works only with DTOs — it never touches a Hibernate entity or a database connection.

---

## 3. Module Structure

### Server Module — `CafeManagementSystemServer26771/`

```
src/
├── controller/
│   └── Server.java                        # RMI registry bootstrap + service binding
│
├── service/                               # Remote interfaces (extend java.rmi.Remote)
│   ├── AdminService.java
│   ├── UserService.java
│   ├── OrderService.java
│   ├── ProductService.java
│   ├── ProductAdminDashboardService.java
│   ├── ServiceFactory.java                # Lookup/factory for service instances
│   │
│   └── implementation/                    # Concrete implementations
│       ├── AdminServiceImpl.java
│       ├── UserServiceImpl.java
│       ├── OrderServiceImpl.java          # Largest file — full order lifecycle
│       ├── ProductServiceImpl.java
│       └── ProductAdminDashboardServiceImpl.java
│
├── dao/                                   # Data Access Objects (Hibernate)
│   ├── HibernateUtil.java                 # SessionFactory singleton
│   ├── AutoCloseableSessionWrapper.java   # try-with-resources helper
│   ├── AdminDao.java
│   ├── UserDao.java
│   ├── OrderDAO.java
│   ├── ProductDao.java
│   └── ProductAdminDashboardDao.java
│
├── model/                                 # Domain model
│   ├── Admin.java                         # @Entity — admin account
│   ├── AdminDTO.java
│   ├── User.java                          # @Entity — staff/customer user
│   ├── UserDTO.java
│   ├── UserRole.java                      # Enum: ADMIN, CASHIER, KITCHEN, ...
│   ├── Order.java                         # @Entity — order header
│   ├── OrderDTO.java
│   ├── OrderItem.java                     # @Entity — line item on an order
│   ├── OrderItemDTO.java
│   ├── OrderStatus.java                   # Enum: PENDING, PREPARING, READY, SERVED, PAID
│   ├── Product.java                       # @Entity — menu item
│   ├── ProductDTO.java
│   ├── ProductAdminDashboard.java         # @Entity — aggregated dashboard stats
│   ├── PaymentMethod.java                 # Enum / Entity: CASH, CARD, MOBILE_MONEY
│   └── PaymentStatus.java                 # Enum: PENDING, PAID, REFUNDED
│
├── util/
│   └── PaymentMethodUtils.java            # Helpers for payment method conversion
│
└── hibernate.cfg.xml                      # Hibernate + MySQL connection config
```

### Client Module — `CafeManagementSystemClient26771/`

```
src/
├── view/          # Swing JFrame/JPanel GUI screens
├── service/       # RMI stub wrappers (lookup + call server Remote interfaces)
├── session/       # Holds logged-in user state across screens
├── model/         # Mirror DTOs used for GUI binding
└── image/         # UI icons and assets
```

---

## 4. Backend Deep-Dive

### 4.1 Entry Point — `Server.java`

`controller/Server.java` is the single server entry point. It performs three tasks on startup:

1. **Creates the RMI registry** on port `1099` using `LocateRegistry.createRegistry(1099)`.
2. **Instantiates service implementations** (via `ServiceFactory` or directly) and exports each as an RMI remote object using `UnicastRemoteObject.exportObject()`.
3. **Binds each service** into the registry under a stable name string:
   ```
   Naming.rebind("//localhost/AdminService",    adminService);
   Naming.rebind("//localhost/UserService",     userService);
   Naming.rebind("//localhost/OrderService",    orderService);
   Naming.rebind("//localhost/ProductService",  productService);
   Naming.rebind("//localhost/DashboardService", dashboardService);
   ```

Once bound, the server thread blocks. Any client that has network access to port 1099 can now look up these names and receive a stub (proxy).

**`ServiceFactory`** acts as a lightweight dependency-injection container — it instantiates service implementations once and holds references so they are not garbage-collected (which would unexpectedly unexport them from RMI).

---

### 4.2 Model Layer — Entities & DTOs

The model layer has a strict two-class pattern for every domain object:

| Entity (Hibernate) | DTO (RMI-serializable) | Purpose |
|---|---|---|
| `Admin` | `AdminDTO` | Admin account (credentials, roles) |
| `User` | `UserDTO` | Staff user (name, role, contact, password hash) |
| `Order` | `OrderDTO` | Order header (table, timestamp, status, total) |
| `OrderItem` | `OrderItemDTO` | Line item linking an Order to a Product + quantity |
| `Product` | `ProductDTO` | Menu item (name, category, price, stock) |
| `ProductAdminDashboard` | — | Aggregated view for admin (mapped directly) |

**Enumerations:**

- `UserRole` — defines what screens and actions a logged-in user can access.
- `OrderStatus` — drives the order state machine (`PENDING → PREPARING → READY → SERVED → PAID`).
- `PaymentMethod` — `CASH`, `CARD`, `MOBILE_MONEY` (or similar), handled by `PaymentMethodUtils`.
- `PaymentStatus` — tracks whether the bill has been settled.

Hibernate annotations (`@Entity`, `@Table`, `@Column`, `@OneToMany`, `@ManyToOne`) on the entity classes tell Hibernate how to map each field to database columns. Because `hibernate.hbm2ddl.auto` is set to `update`, Hibernate automatically creates or alters MySQL tables to match the entity definitions on every server startup — no manual SQL DDL scripts required.

---

### 4.3 DAO Layer — Hibernate Persistence

The DAO layer is where all database I/O happens. No SQL runs anywhere else in the server.

**`HibernateUtil`** is a thread-safe singleton that builds the `SessionFactory` once on class load from `hibernate.cfg.xml`:

```java
// Pseudo-code — actual class in dao/HibernateUtil.java
public class HibernateUtil {
    private static final SessionFactory SESSION_FACTORY;
    static {
        Configuration cfg = new Configuration().configure("hibernate.cfg.xml");
        SESSION_FACTORY = cfg.buildSessionFactory();
    }
    public static SessionFactory getSessionFactory() { return SESSION_FACTORY; }
}
```

**`AutoCloseableSessionWrapper`** wraps a Hibernate `Session` in `AutoCloseable` so DAOs can safely use try-with-resources:

```java
try (AutoCloseableSessionWrapper wrapper = new AutoCloseableSessionWrapper()) {
    Session session = wrapper.getSession();
    // ... Hibernate operations
    session.getTransaction().commit();
}
// Session is closed automatically
```

**The five DAOs and their responsibilities:**

| DAO | Key operations |
|---|---|
| `UserDao` | `register()`, `login()`, `findById()`, `updateUser()`, `deleteUser()`, `getAllUsers()` |
| `AdminDao` | `adminLogin()`, `updateProfile()`, `fetchAdminDetails()` |
| `OrderDAO` | `createOrder()`, `addItemToOrder()`, `getOrderById()`, `getOrdersByStatus()`, `updateOrderStatus()`, `getOrdersByTable()`, `calculateOrderTotal()`, `getAllOrders()` |
| `ProductDao` | `addProduct()`, `updateProduct()`, `deleteProduct()`, `getProductById()`, `getAllProducts()`, `searchByCategory()`, `updateStock()` |
| `ProductAdminDashboardDao` | `getDashboardSummary()`, `getTopSellingProducts()`, `getDailyRevenue()`, `getLowStockItems()` |

Every DAO method:
1. Opens a session from `HibernateUtil.getSessionFactory()`.
2. Begins a transaction.
3. Executes HQL (Hibernate Query Language) or Criteria API operations.
4. Commits (or rolls back on exception).
5. Converts the entity result to a DTO before returning.
6. Closes the session.

---

### 4.4 Service Layer — Interfaces & Implementations

The service layer is the RMI boundary. Every service **interface** extends `java.rmi.Remote`, and every method declares `throws RemoteException`. This is what makes the methods callable from a remote JVM.

#### `UserService` / `UserServiceImpl`

Handles all user account operations. Delegates entirely to `UserDao`.  
Key remote methods: `registerUser()`, `login()`, `updateUser()`, `getAllUsers()`, `deleteUser()`.

On login, `UserServiceImpl` calls `UserDao.login()` which queries MySQL for a matching username/password. The returned `User` entity is converted to a `UserDTO` and returned over RMI to the client, which stores it in its `session/` package for the duration of the session.

#### `AdminService` / `AdminServiceImpl`

Admin-specific operations: `adminLogin()`, `updateAdminProfile()`, `getAdminDetails()`. The implementation verifies that the caller has admin credentials before exposing sensitive operations.

#### `OrderService` / `OrderServiceImpl`

The most complex service (53KB implementation file). Manages the full **order lifecycle**:

- `createOrder(tableNumber, userId)` → creates a new `Order` entity, persists it via `OrderDAO`, returns an `OrderDTO`.
- `addItemToOrder(orderId, productId, quantity)` → creates an `OrderItem`, links it to the order, adjusts product stock via `ProductDao`, updates the order total.
- `getOrdersByStatus(OrderStatus)` → the kitchen screen polls this to see all `PENDING` or `PREPARING` orders.
- `updateOrderStatus(orderId, newStatus)` → drives the state machine. The service validates that the transition is legal (e.g., cannot jump from `PENDING` to `PAID`).
- `processPayment(orderId, paymentMethod, amountTendered)` → finalises the bill, sets `OrderStatus.PAID`, sets `PaymentStatus.PAID`, records payment method, returns change amount if cash.
- `getOrderById()`, `getAllOrders()`, `getOrdersByTable()` — query methods.

#### `ProductService` / `ProductServiceImpl`

Full CRUD for the menu. `ProductServiceImpl` (19KB) also handles:
- Category filtering
- Stock management: when an item is added to an order, the service calls `ProductDao.updateStock()` to decrement the available quantity.
- Low-stock detection (triggers a warning when stock falls below a threshold).

#### `ProductAdminDashboardService` / `ProductAdminDashboardServiceImpl`

Aggregation service for the admin home screen. Calls `ProductAdminDashboardDao` to compute:
- Total revenue (today / this week / this month)
- Top-selling products
- Current order counts by status
- Low-stock product alerts

#### `ServiceFactory`

A factory/registry class that instantiates each `*Impl` class once and provides getter methods. `Server.java` calls `ServiceFactory.getOrderService()` etc. to obtain exported instances before binding them into the RMI registry.

---

### 4.5 Utility Classes

**`PaymentMethodUtils`** (in `util/`) provides helper methods to:
- Convert between the `PaymentMethod` enum and database-stored strings.
- Calculate change for cash transactions.
- Format payment method names for display in receipts.

---

## 5. Workflows

### 5.1 Server Startup Workflow

```
Server.java (main)
  │
  ├─▶ LocateRegistry.createRegistry(1099)
  │        Creates the RMI name server on port 1099
  │
  ├─▶ HibernateUtil (static initializer)
  │        Loads hibernate.cfg.xml
  │        Connects to MySQL: jdbc:mysql://localhost:3306/cafe_management_system_db
  │        Runs schema validation / table creation (hbm2ddl.auto=update)
  │        Builds SessionFactory singleton
  │
  ├─▶ ServiceFactory instantiates:
  │        new AdminServiceImpl()   ──▶ new AdminDao()
  │        new UserServiceImpl()    ──▶ new UserDao()
  │        new OrderServiceImpl()   ──▶ new OrderDAO()
  │        new ProductServiceImpl() ──▶ new ProductDao()
  │        new ProductAdminDashboardServiceImpl() ──▶ new ProductAdminDashboardDao()
  │
  ├─▶ UnicastRemoteObject.exportObject() for each service
  │        Assigns a random port for each service's transport channel
  │
  ├─▶ Naming.rebind("//localhost/XxxService", service) × 5
  │        Registers each service name in the local RMI registry
  │
  └─▶ Server is READY — listening for client connections
```

---

### 5.2 Client Connection Workflow

```
Client starts
  │
  ├─▶ service/ClientServiceLocator (or equivalent)
  │        Naming.lookup("//SERVER_HOST/UserService")
  │        Returns a UserService stub (proxy object)
  │
  │   (same for OrderService, ProductService, etc.)
  │
  └─▶ Client holds stubs — ready to call remote methods
          All subsequent calls are queued through the RMI
          transport layer and dispatched on the server's
          thread pool
```

---

### 5.3 User Authentication Workflow

```
User enters username + password in LoginFrame (view/)
  │
  ├─▶ client service/: userService.login(username, password)
  │        ─── RMI call over TCP ───▶
  │
  ├─▶ SERVER: UserServiceImpl.login()
  │        ├─▶ UserDao.login(username, password)
  │        │        Opens Hibernate session
  │        │        HQL: SELECT u FROM User u WHERE u.username=:u AND u.password=:p
  │        │        Fetches User entity
  │        │        Converts to UserDTO
  │        └─▶ Returns UserDTO (or null if not found)
  │
  ├─▶ client receives UserDTO
  │
  ├─▶ IF null → show "Invalid credentials" message
  │
  └─▶ IF valid:
           session/Session.setCurrentUser(userDTO)
           Read userDTO.getUserRole()
           Route to correct dashboard:
             ADMIN   → AdminDashboardFrame
             CASHIER → OrderManagementFrame
             KITCHEN → KitchenDisplayFrame
```

---

### 5.4 Order Placement Workflow

```
Cashier selects table number and adds items in OrderFrame
  │
  ├─▶ STEP 1: Create order header
  │        orderService.createOrder(tableNumber, userId)
  │        SERVER: OrderServiceImpl.createOrder()
  │           ├─▶ new Order(tableNumber, userId, OrderStatus.PENDING, now())
  │           ├─▶ OrderDAO.createOrder(order)
  │           │        session.save(order) → INSERT INTO orders (...)
  │           └─▶ Returns OrderDTO with generated orderId
  │
  ├─▶ STEP 2: Add line items (repeated for each product)
  │        orderService.addItemToOrder(orderId, productId, quantity)
  │        SERVER: OrderServiceImpl.addItemToOrder()
  │           ├─▶ ProductDao.getProductById(productId) → verify exists & in stock
  │           ├─▶ new OrderItem(orderId, productId, quantity, unitPrice)
  │           ├─▶ OrderDAO.addItem(orderItem) → INSERT INTO order_items (...)
  │           ├─▶ ProductDao.updateStock(productId, -quantity) → UPDATE products SET stock=...
  │           └─▶ Recalculate & update order total in the orders table
  │
  ├─▶ STEP 3: Submit order
  │        orderService.updateOrderStatus(orderId, OrderStatus.PENDING)
  │        (Order is already PENDING — this signals kitchen it's confirmed)
  │
  └─▶ Kitchen client polling getOrdersByStatus(PENDING) receives the new order
```

---

### 5.5 Order Status Update Workflow

The `OrderStatus` enum drives a state machine enforced in `OrderServiceImpl`:

```
PENDING ──▶ PREPARING ──▶ READY ──▶ SERVED ──▶ PAID
   │                                              ▲
   └── (cancelled) ──▶ CANCELLED                  │
                                           processPayment()
```

When the kitchen taps "Start Preparing":
```
kitchenService.updateOrderStatus(orderId, PREPARING)
  SERVER: OrderServiceImpl.updateOrderStatus()
    ├─▶ Fetch order, verify current status is PENDING
    ├─▶ OrderDAO.updateStatus(orderId, PREPARING)
    │        UPDATE orders SET status='PREPARING' WHERE id=?
    └─▶ Returns updated OrderDTO
```

When food is ready and served, similar transitions occur. The cashier screen polls `getOrdersByStatus(READY)` to know which tables are ready to bill.

---

### 5.6 Product Management Workflow

```
Admin opens Product Management screen
  │
  ├─▶ productService.getAllProducts()
  │        SERVER: ProductServiceImpl.getAllProducts()
  │           ProductDao.getAllProducts()
  │             HQL: SELECT p FROM Product p ORDER BY p.category
  │             Returns List<ProductDTO>
  │
  ├─▶ Admin fills in form: name, category, price, stock
  │
  ├─▶ productService.addProduct(productDTO)
  │        SERVER: ProductServiceImpl.addProduct()
  │           new Product (name, category, price, stock, ...)
  │           ProductDao.addProduct(product)
  │             session.save(product) → INSERT INTO products (...)
  │           Returns saved ProductDTO with generated id
  │
  ├─▶ Admin edits price/stock → productService.updateProduct(productDTO)
  │        SERVER: ProductServiceImpl.updateProduct()
  │           ProductDao.updateProduct(product)
  │             session.merge(product) → UPDATE products SET ... WHERE id=?
  │
  └─▶ Admin deletes → productService.deleteProduct(productId)
           SERVER: checks no active orders reference this product
           ProductDao.deleteProduct(productId)
             session.delete(product) → DELETE FROM products WHERE id=?
```

---

### 5.7 Billing & Payment Workflow

```
Cashier selects a SERVED order and clicks "Bill"
  │
  ├─▶ orderService.getOrderById(orderId)
  │        Returns OrderDTO with List<OrderItemDTO> + total
  │        Client renders itemised receipt in BillFrame
  │
  ├─▶ Cashier selects payment method (CASH / CARD / MOBILE_MONEY)
  │        If CASH: cashier enters amount tendered
  │        PaymentMethodUtils.calculateChange(total, tendered) → change
  │
  ├─▶ orderService.processPayment(orderId, paymentMethod, amountTendered)
  │        SERVER: OrderServiceImpl.processPayment()
  │           ├─▶ Fetch order, verify status == SERVED
  │           ├─▶ Set order.paymentMethod = paymentMethod
  │           ├─▶ Set order.paymentStatus = PaymentStatus.PAID
  │           ├─▶ Set order.status = OrderStatus.PAID
  │           ├─▶ Set order.paidAt = now()
  │           ├─▶ OrderDAO.save(order) → UPDATE orders SET ...
  │           └─▶ Returns FinalBillDTO (total, change, timestamp)
  │
  └─▶ Client displays receipt & marks table as available
```

---

### 5.8 Admin Dashboard Workflow

```
Admin logs in and opens AdminDashboardFrame
  │
  ├─▶ dashboardService.getDashboardSummary()
  │        SERVER: ProductAdminDashboardServiceImpl
  │           ProductAdminDashboardDao.getDashboardSummary()
  │             Multiple HQL aggregate queries:
  │               SELECT COUNT(o) FROM Order o WHERE o.status='PAID' AND DATE(o.paidAt)=TODAY
  │               SELECT SUM(o.total) FROM Order o WHERE ...
  │               SELECT p.name, SUM(oi.quantity) ... GROUP BY p.id ORDER BY 2 DESC
  │           Assembles ProductAdminDashboard object
  │           Returns DTO
  │
  ├─▶ Dashboard renders:
  │        - Today's revenue
  │        - Total orders (pending / preparing / served / paid)
  │        - Top 5 selling products
  │        - Low stock alerts
  │
  └─▶ (Admin can navigate to User Management or Product Management)
```

---

## 6. Technology Stack

| Layer | Technology |
|---|---|
| Language | Java (JDK 8+) |
| Network / IPC | Java RMI (Remote Method Invocation) |
| ORM | Hibernate 5.x |
| Database | MySQL 8.x |
| JDBC Driver | `com.mysql.jdbc.Driver` |
| GUI Framework | Java Swing / AWT |
| Build system | Apache Ant (NetBeans project format) |
| IDE | NetBeans (`.nbproject/` config present) |

---

## 7. Database Schema

Hibernate auto-generates the schema from entity annotations. The logical tables are:

```sql
-- Stores admin accounts (separate from regular users)
admins          (id, username, password, email, phone, ...)

-- All staff/cashier/kitchen user accounts
users           (id, username, password, full_name, role, email, phone, ...)

-- Order header — one row per table visit
orders          (id, table_number, user_id FK, status, payment_method,
                 payment_status, total, created_at, paid_at)

-- Line items — linked to orders and products
order_items     (id, order_id FK, product_id FK, quantity, unit_price, subtotal)

-- Menu product catalogue
products        (id, name, category, price, stock, image_path, is_available)

-- Denormalized/aggregated dashboard view (periodically updated)
product_admin_dashboard (id, total_revenue, total_orders, top_products_json, ...)
```

### Relationships

```
Admin  ──(manages)──▶  (system)

User   ──(places)──▶  Order  ──(contains)──▶  OrderItem  ──(references)──▶  Product
                         │                         │
                     OrderStatus              quantity, unit_price
                     PaymentStatus
                     PaymentMethod
```

---

## 8. Setup & Running

### Prerequisites

- JDK 8 or later
- MySQL 8.x running locally on port `3306`
- Apache Ant or NetBeans IDE

### 1. Database Setup

```sql
CREATE DATABASE cafe_management_system_db;
```

Hibernate will auto-create all tables on first server startup (because `hbm2ddl.auto=update`).

### 2. Configure Database Credentials

Edit `CafeManagementSystemServer26771/src/hibernate.cfg.xml`:

```xml
<property name="hibernate.connection.url">
    jdbc:mysql://localhost:3306/cafe_management_system_db?zeroDateTimeBehavior=convertToNull
</property>
<property name="hibernate.connection.username">YOUR_MYSQL_USERNAME</property>
<property name="hibernate.connection.password">YOUR_MYSQL_PASSWORD</property>
```

> ⚠️ **Never commit real credentials to version control.** Use environment variables or a `.env` file and load them at runtime.

### 3. Build & Run the Server

```bash
# From the server module root
cd CafeManagementSystemServer26771
ant jar
java -jar dist/CafeManagementSystemServer26771.jar
# Or open in NetBeans → Run Project
```

Expected output:
```
Hibernate: (schema update SQL if tables are new)
RMI Registry started on port 1099
AdminService bound
UserService bound
OrderService bound
ProductService bound
DashboardService bound
Server ready. Waiting for clients...
```

### 4. Build & Run the Client

```bash
cd CafeManagementSystemClient26771
ant jar
java -jar dist/CafeManagementSystemClient26771.jar
# Or open in NetBeans → Run Project
```

The client will connect to `localhost:1099` by default. To connect to a remote server, update the registry host in the client's service lookup calls.

---

## 9. Key Design Decisions

### Why RMI over REST?
RMI is a Java-native distributed computing mechanism taught in distributed systems coursework. It allows calling remote methods with strongly typed Java objects — no JSON serialisation/deserialisation needed. The tradeoff is Java-to-Java only, but for a café scenario with desktop clients on the same LAN, this is appropriate.

### Why Hibernate over Plain JDBC?
Hibernate eliminates repetitive SQL boilerplate, provides automatic schema management (`hbm2ddl.auto=update`), and offers lazy-loading, caching, and transaction management. The `HibernateUtil` singleton pattern ensures the `SessionFactory` (which is expensive to create) is built only once per JVM lifetime.

### Why separate Entity and DTO classes?
Hibernate entities contain Hibernate proxy objects that are not safely serializable across RMI. DTOs are plain Java objects (`implements Serializable`) with no framework dependencies, making them safe to transmit over the network and use on the client-side without requiring Hibernate in the client classpath.

### Why `ServiceFactory`?
RMI requires exported objects to remain referenced (not garbage-collected) for as long as they should be available to remote clients. `ServiceFactory` holds strong references to all service implementation instances. Without this, the JVM could GC a service implementation, which would silently unexport it from the registry.

### Entity-level Cascade and Stock Management
When an order item is added, `OrderServiceImpl` explicitly calls `ProductDao.updateStock()` to decrement stock. This is done as a separate, explicit call rather than relying on Hibernate cascade, because stock updates need to be validated (cannot go below zero) before being committed — giving the service layer control over the business rule.
