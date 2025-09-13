/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import model.Admin;
import model.AdminDTO;
import model.Product;

/**
 *
 * @author JONATHAN
 */
public interface AdminService extends Remote {
    Admin createAdmin(Admin admin) throws RemoteException;
    Admin login(String email, String pass) throws RemoteException;
    boolean isEmailTaken(String email) throws RemoteException;
    boolean isEmailTakenWhileUpdate(String email, int id) throws RemoteException;
    Admin getAdmin(Admin admin) throws RemoteException;
    Admin getAdminById(int id) throws RemoteException;
    List<Admin> getAllAdmins() throws RemoteException;
    boolean updateAdmin(Admin admin) throws RemoteException;
    boolean deleteAdmin(int id) throws RemoteException;
    List<Admin> searchAdmin(String key) throws RemoteException;
    
    boolean updateAdminWithPasswordOption(int id, String name, String email, 
                                         String password, boolean updatePassword) throws RemoteException;
    boolean addProductToAdmin(int adminId, int productId) throws RemoteException;
    boolean removeProductFromAdmin(int adminId, int productId) throws RemoteException;
    List<Product> getAdminManagedProducts(int adminId) throws RemoteException;
    Admin authenticateAdmin(String email, String password) throws RemoteException;
    
    // NEW DTO methods for RMI client communication
    AdminDTO createAdminDTO(AdminDTO adminDTO) throws RemoteException;
    AdminDTO loginDTO(String email, String pass) throws RemoteException;
    AdminDTO getAdminByIdDTO(int id) throws RemoteException;
    List<AdminDTO> getAllAdminsDTO() throws RemoteException;
    boolean updateAdminDTO(AdminDTO adminDTO) throws RemoteException;
    List<AdminDTO> searchAdminDTO(String key) throws RemoteException;
    AdminDTO authenticateAdminDTO(String email, String password) throws RemoteException;
}