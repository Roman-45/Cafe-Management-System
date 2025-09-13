/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import service.implementation.AdminServiceImpl;
import service.implementation.OrderServiceImpl;
import service.implementation.ProductAdminDashboardServiceImpl;
import service.implementation.ProductServiceImpl;
import service.implementation.UserServiceImpl;

/**
 *
 * @author JONATHAN
 */
public class Server {
    public static void main(String[] args) {
        try {
            System.setProperty("java.rmi.server.hostname", "127.0.0.1");
            Registry theRegistry = LocateRegistry.createRegistry(6000);
            
            // Bind all service implementations
            theRegistry.rebind("admin", new AdminServiceImpl());
            theRegistry.rebind("product", new ProductServiceImpl());
            theRegistry.rebind("dashboard", new ProductAdminDashboardServiceImpl());
            theRegistry.rebind("user", new UserServiceImpl());
            theRegistry.rebind("order", new OrderServiceImpl());
            theRegistry.rebind("login", new UserServiceImpl());
            
            System.out.println("Server is running on port 6000");
            System.out.println("Available services: admin, product, dashboard, user, order"); 
            
            // Keep the server running
            Thread.currentThread().join();
        } catch (Exception ex) {
            System.out.println("Server initialization error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}