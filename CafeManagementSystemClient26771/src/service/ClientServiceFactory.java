/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Factory class for obtaining remote service references for client applications
 * @author habiy
 */
public class ClientServiceFactory {
    
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5000;
    
    private static Registry registry;
    private static AdminService adminService;
    private static ProductService productService;
    private static ProductAdminDashboardService dashboardService;
    private static UserService userService;
    
    /**
     * Gets the RMI registry
     * @return Registry instance
     * @throws RemoteException if there's an error connecting to the registry
     */
    private static Registry getRegistry() throws RemoteException {
        if (registry == null) {
            registry = LocateRegistry.getRegistry(HOST, PORT);
        }
        return registry;
    }
    
    /**
     * Gets the remote AdminService
     * @return AdminService implementation
     * @throws RemoteException if there's an error connecting to the service
     * @throws NotBoundException if the service is not bound in the registry
     */
    public static AdminService getAdminService() throws RemoteException, NotBoundException {
        if (adminService == null) {
            adminService = (AdminService) getRegistry().lookup("admin");
        }
        return adminService;
    }
    
    /**
     * Gets the remote ProductService
     * @return ProductService implementation
     * @throws RemoteException if there's an error connecting to the service
     * @throws NotBoundException if the service is not bound in the registry
     */
    public static ProductService getProductService() throws RemoteException, NotBoundException {
        if (productService == null) {
            productService = (ProductService) getRegistry().lookup("product");
        }
        return productService;
    }
    
    /**
     * Gets the remote ProductAdminDashboardService
     * @return ProductAdminDashboardService implementation
     * @throws RemoteException if there's an error connecting to the service
     * @throws NotBoundException if the service is not bound in the registry
     */
    public static ProductAdminDashboardService getProductAdminDashboardService() throws RemoteException, NotBoundException {
        if (dashboardService == null) {
            dashboardService = (ProductAdminDashboardService) getRegistry().lookup("dashboard");
        }
        return dashboardService;
    }
    
    /**
     * Gets the remote UserService
     * @return UserService implementation
     * @throws RemoteException if there's an error connecting to the service
     * @throws NotBoundException if the service is not bound in the registry
     */
    public static UserService getUserService() throws RemoteException, NotBoundException {
        if (userService == null) {
            userService = (UserService) getRegistry().lookup("user");
        }
        return userService;
    }
    
    /**
     * Sets the host and port for the RMI registry connection
     * Useful when connecting to a remote server
     * @param host The hostname or IP of the RMI server
     * @param port The port of the RMI registry
     */
    public static void setConnection(String host, int port) {
        // Reset all services to force reconnection
        registry = null;
        adminService = null;
        productService = null;
        dashboardService = null;
        userService = null;
    }
}