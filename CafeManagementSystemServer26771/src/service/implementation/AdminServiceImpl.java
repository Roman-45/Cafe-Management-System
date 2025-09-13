/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service.implementation;

import dao.AdminDao;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import model.Admin;
import model.AdminDTO;
import model.Product;
import service.AdminService;

/**
 *
 * @author habiy
 */
public class AdminServiceImpl extends UnicastRemoteObject implements AdminService {
    
    private final AdminDao adminDao;
    
    public AdminServiceImpl() throws RemoteException {
        this.adminDao = new AdminDao();
    }
    
    @Override
    public Admin createAdmin(Admin admin) throws RemoteException {
        boolean success = adminDao.createAdmin(admin);
        if (success) {
            return admin;
        }
        return null;
    }

    @Override
    public Admin login(String email, String pass) throws RemoteException {
        return adminDao.login(email, pass);
    }

    @Override
    public boolean isEmailTaken(String email) throws RemoteException {
        return adminDao.isEmailTaken(email);
    }

    @Override
    public boolean isEmailTakenWhileUpdate(String email, int id) throws RemoteException {
        return adminDao.isEmailTakenWhileUpdate(email, id);
    }

    @Override
    public Admin getAdmin(Admin admin) throws RemoteException {
        return adminDao.getAdmin(admin);
    }
    
    @Override
    public Admin getAdminById(int id) throws RemoteException {
        return adminDao.getAdminById(id);
    }

    @Override
    public List<Admin> getAllAdmins() throws RemoteException {
        return adminDao.getAllAdmins();
    }

    @Override
    public boolean updateAdmin(Admin admin) throws RemoteException {
        return adminDao.updateAdmin(admin);
    }
    
    @Override
    public boolean updateAdminWithPasswordOption(int id, String name, String email, 
                                               String password, boolean updatePassword) throws RemoteException {
        return adminDao.updateAdminWithPasswordOption(id, name, email, password, updatePassword);
    }

    @Override
    public boolean deleteAdmin(int id) throws RemoteException {
        return adminDao.deleteAdmin(id);
    }

    @Override
    public List<Admin> searchAdmin(String key) throws RemoteException {
        return adminDao.searchAdmin(key);
    }
    
    @Override
    public boolean addProductToAdmin(int adminId, int productId) throws RemoteException {
        return adminDao.addProductToAdmin(adminId, productId);
    }
    
    @Override
    public boolean removeProductFromAdmin(int adminId, int productId) throws RemoteException {
        return adminDao.removeProductFromAdmin(adminId, productId);
    }
    
    @Override
    public List<Product> getAdminManagedProducts(int adminId) throws RemoteException {
        return adminDao.getAdminManagedProducts(adminId);
    }
    
    @Override
    public Admin authenticateAdmin(String email, String password) throws RemoteException {
        return login(email, password);
    }
    
    // ================== NEW DTO METHODS FOR RMI COMMUNICATION ==================
    
    @Override
    public AdminDTO createAdminDTO(AdminDTO adminDTO) throws RemoteException {
        try {
            // Convert DTO to Entity for database operations
            Admin admin = convertDTOToEntity(adminDTO);
            
            boolean success = adminDao.createAdmin(admin);
            if (success) {
                // Convert back to DTO for response
                return convertEntityToDTO(admin);
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Error creating admin: " + e.getMessage());
        }
    }
    
    @Override
    public AdminDTO loginDTO(String email, String pass) throws RemoteException {
        try {
            Admin admin = adminDao.login(email, pass);
            return admin != null ? convertEntityToDTO(admin) : null;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Error during login: " + e.getMessage());
        }
    }
    
    @Override
    public AdminDTO getAdminByIdDTO(int id) throws RemoteException {
        try {
            Admin admin = adminDao.getAdminById(id);
            return admin != null ? convertEntityToDTO(admin) : null;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Error getting admin: " + e.getMessage());
        }
    }
    
    @Override
    public List<AdminDTO> getAllAdminsDTO() throws RemoteException {
        try {
            List<Admin> admins = adminDao.getAllAdmins();
            List<AdminDTO> adminDTOs = new ArrayList<>();
            if (admins != null) {
                for (Admin admin : admins) {
                    adminDTOs.add(convertEntityToDTO(admin));
                }
            }
            return adminDTOs;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Error getting all admins: " + e.getMessage());
        }
    }
    
    @Override
    public boolean updateAdminDTO(AdminDTO adminDTO) throws RemoteException {
        try {
            Admin admin = convertDTOToEntity(adminDTO);
            return adminDao.updateAdmin(admin);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Error updating admin: " + e.getMessage());
        }
    }
    
    @Override
    public List<AdminDTO> searchAdminDTO(String key) throws RemoteException {
        try {
            List<Admin> admins = adminDao.searchAdmin(key);
            List<AdminDTO> adminDTOs = new ArrayList<>();
            if (admins != null) {
                for (Admin admin : admins) {
                    adminDTOs.add(convertEntityToDTO(admin));
                }
            }
            return adminDTOs;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Error searching admins: " + e.getMessage());
        }
    }
    
    @Override
    public AdminDTO authenticateAdminDTO(String email, String password) throws RemoteException {
        return loginDTO(email, password);
    }
    
    // ================== HELPER METHODS FOR DTO CONVERSION ==================
    
    /**
     * Convert AdminDTO to Admin entity
     */
    private Admin convertDTOToEntity(AdminDTO dto) {
        if (dto == null) return null;
        
        Admin admin = new Admin();
        admin.setId(dto.getId());
        admin.setName(dto.getName());
        admin.setEmail(dto.getEmail());
        admin.setPassword(dto.getPassword());
        admin.setDate(dto.getDate());
        return admin;
    }
    
    /**
     * Convert Admin entity to AdminDTO
     */
    private AdminDTO convertEntityToDTO(Admin admin) {
        if (admin == null) return null;
        
        AdminDTO dto = new AdminDTO();
        dto.setId(admin.getId());
        dto.setName(admin.getName());
        dto.setEmail(admin.getEmail());
        dto.setPassword(admin.getPassword());
        dto.setDate(admin.getDate());
        return dto;
    }
}