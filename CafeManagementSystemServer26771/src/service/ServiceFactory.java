/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service;
import java.rmi.RemoteException;
import service.implementation.AdminServiceImpl;
import service.implementation.ProductAdminDashboardServiceImpl;
import service.implementation.ProductServiceImpl;
import service.implementation.UserServiceImpl;

/**
 * Factory class for obtaining service implementations
 * @author JONATHAN
 */
public class ServiceFactory {
    
    private static AdminService adminService;
    private static ProductService productService;
    private static ProductAdminDashboardService dashboardService;
    private static UserService userService;
    
    /**
     * Gets the AdminService implementation
     * @return AdminService implementation
     * @throws RemoteException if there's an error creating the service
     */
    public static AdminService getAdminService() throws RemoteException {
        if (adminService == null) {
            adminService = new AdminServiceImpl();
        }
        return adminService;
    }
    
    /**
     * Gets the ProductService implementation
     * @return ProductService implementation
     * @throws RemoteException if there's an error creating the service
     */
    public static ProductService getProductService() throws RemoteException {
        if (productService == null) {
            productService = new ProductServiceImpl();
        }
        return productService;
    }
    
    /**
     * Gets the ProductAdminDashboardService implementation
     * @return ProductAdminDashboardService implementation
     * @throws RemoteException if there's an error creating the service
     */
    public static ProductAdminDashboardService getProductAdminDashboardService() throws RemoteException {
        if (dashboardService == null) {
            dashboardService = new ProductAdminDashboardServiceImpl();
        }
        return dashboardService;
    }
    
    /**
     * Gets the UserService implementation
     * @return UserService implementation
     * @throws RemoteException if there's an error creating the service
     */
    public static UserService getUserService() throws RemoteException {
        if (userService == null) {
            userService = new UserServiceImpl();
        }
        return userService;
    }
}