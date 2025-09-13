/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import model.Product;
import model.User;
import model.UserDTO;

/**
 *
 * @author JONATHAN
 */
public interface UserService extends Remote {
    User createUser(User user) throws RemoteException;
    User login(String email, String pass) throws RemoteException;
    boolean isEmailTaken(String email) throws RemoteException;
    boolean isEmailTakenWhileUpdate(String email, int id) throws RemoteException;
    User getUser(User user) throws RemoteException;
    User getUserById(int id) throws RemoteException;
    User getUserByEmail(String email) throws RemoteException;
    List<User> getAllUsers() throws RemoteException;
    boolean updateUser(User user) throws RemoteException;
    boolean updateUserWithPasswordOption(int id, String name, String email, 
                                        String password, boolean updatePassword) throws RemoteException;
    boolean deleteUser(int id) throws RemoteException;
    List<User> searchUserByName(String key) throws RemoteException;
    
    List<User> getRecentUsers(int limit) throws RemoteException;
    boolean addProductToUser(int userId, int productId) throws RemoteException;
    boolean removeProductFromUser(int userId, int productId) throws RemoteException;
    List<Product> getUserProducts(int userId) throws RemoteException;
    boolean changePassword(int userId, String oldPassword, String newPassword) throws RemoteException;
    User authenticateUser(String email, String password) throws RemoteException;
    
    // New DTO-based methods
    UserDTO createUserDTO(UserDTO userDTO) throws RemoteException;
    UserDTO getUserDTOById(int id) throws RemoteException;
    UserDTO getUserDTOByEmail(String email) throws RemoteException;
    List<UserDTO> getAllUsersDTO() throws RemoteException;
    boolean updateUserDTO(UserDTO userDTO) throws RemoteException;
    List<UserDTO> searchUserDTOByName(String key) throws RemoteException;
    List<UserDTO> getRecentUsersDTO(int limit) throws RemoteException;
    UserDTO loginDTO(String email, String password) throws RemoteException;
    
}