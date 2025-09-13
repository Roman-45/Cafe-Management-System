/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service.implementation;

import dao.ProductAdminDashboardDao;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Timestamp;
import java.util.List;
import model.ProductAdminDashboard;
import service.ProductAdminDashboardService;

/**
 *
 * @author habiy
 */
public class ProductAdminDashboardServiceImpl extends UnicastRemoteObject implements ProductAdminDashboardService {
    
    private final ProductAdminDashboardDao dashboardDao;
    
    public ProductAdminDashboardServiceImpl() throws RemoteException {
        this.dashboardDao = new ProductAdminDashboardDao();
    }
    
    @Override
    public ProductAdminDashboard createDashboardEntry(ProductAdminDashboard dashboard) throws RemoteException {
        boolean success = dashboardDao.createDashboardEntry(dashboard);
        if (success) {
            return dashboard;
        }
        return null;
    }
    
    @Override
    public boolean createDashboardEntry(String productName, BigDecimal price, 
                                      int adminId, int productId) throws RemoteException {
        return dashboardDao.createDashboardEntry(productName, price, adminId, productId);
    }

    @Override
    public ProductAdminDashboard getDashboardEntry(int id) throws RemoteException {
        return dashboardDao.getDashboardEntry(id);
    }

    @Override
    public List<ProductAdminDashboard> getAllDashboardEntries() throws RemoteException {
        return dashboardDao.getAllDashboardEntries();
    }

    @Override
    public boolean updateDashboardEntry(ProductAdminDashboard dashboard) throws RemoteException {
        return dashboardDao.updateDashboardEntry(dashboard);
    }
    
    @Override
    public boolean updateDashboardEntry(int id, String productName, BigDecimal price) throws RemoteException {
        return dashboardDao.updateDashboardEntry(id, productName, price);
    }

    @Override
    public boolean deleteDashboardEntry(int id) throws RemoteException {
        return dashboardDao.deleteDashboardEntry(id);
    }

    @Override
    public List<ProductAdminDashboard> searchDashboardByProductName(String key) throws RemoteException {
        return dashboardDao.searchDashboardByProductName(key);
    }
    
    @Override
    public List<ProductAdminDashboard> getDashboardEntriesByAdmin(int adminId) throws RemoteException {
        return dashboardDao.getDashboardEntriesByAdmin(adminId);
    }
    
    @Override
    public List<ProductAdminDashboard> getDashboardEntriesByProduct(int productId) throws RemoteException {
        return dashboardDao.getDashboardEntriesByProduct(productId);
    }
    
    @Override
    public List<ProductAdminDashboard> getRecentDashboardEntries(int limit) throws RemoteException {
        return dashboardDao.getRecentDashboardEntries(limit);
    }
    
    @Override
    public List<ProductAdminDashboard> getDashboardEntriesByDateRange(Timestamp startDate, Timestamp endDate) throws RemoteException {
        return dashboardDao.getDashboardEntriesByDateRange(startDate, endDate);
    }
    
    @Override
    public List<ProductAdminDashboard> getDashboardEntriesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) throws RemoteException {
        return dashboardDao.getDashboardEntriesByPriceRange(minPrice, maxPrice);
    }
    
    @Override
    public boolean assignProductToAdmin(int productId, int adminId) throws RemoteException {
        return dashboardDao.assignProductToAdmin(productId, adminId);
    }
}