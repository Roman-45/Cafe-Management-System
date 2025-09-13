/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service;

import java.math.BigDecimal;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.Timestamp;
import java.util.List;
import model.ProductAdminDashboard;

/**
 *
 * @author JONATHAN
 */
public interface ProductAdminDashboardService extends Remote {
    ProductAdminDashboard createDashboardEntry(ProductAdminDashboard dashboard) throws RemoteException;
    boolean createDashboardEntry(String productName, BigDecimal price, 
                                int adminId, int productId) throws RemoteException;
    ProductAdminDashboard getDashboardEntry(int id) throws RemoteException;
    List<ProductAdminDashboard> getAllDashboardEntries() throws RemoteException;
    boolean updateDashboardEntry(ProductAdminDashboard dashboard) throws RemoteException;
    boolean updateDashboardEntry(int id, String productName, BigDecimal price) throws RemoteException;
    boolean deleteDashboardEntry(int id) throws RemoteException;
    
    List<ProductAdminDashboard> searchDashboardByProductName(String key) throws RemoteException;
    List<ProductAdminDashboard> getDashboardEntriesByAdmin(int adminId) throws RemoteException;
    List<ProductAdminDashboard> getDashboardEntriesByProduct(int productId) throws RemoteException;
    List<ProductAdminDashboard> getRecentDashboardEntries(int limit) throws RemoteException;
    List<ProductAdminDashboard> getDashboardEntriesByDateRange(Timestamp startDate, Timestamp endDate) throws RemoteException;
    List<ProductAdminDashboard> getDashboardEntriesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) throws RemoteException;
    boolean assignProductToAdmin(int productId, int adminId) throws RemoteException;
}