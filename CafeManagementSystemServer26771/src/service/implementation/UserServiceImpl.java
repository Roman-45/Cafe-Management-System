/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service.implementation;

import dao.UserDao;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.ArrayList;
import model.Product;
import model.User;
import model.UserDTO;
import service.UserService;

/**
 * Fixed UserService implementation with proper DTO handling
 * to avoid Hibernate serialization issues
 * 
 * @author habiy
 */
public class UserServiceImpl extends UnicastRemoteObject implements UserService {
    
    private final UserDao userDao;
    
    public UserServiceImpl() throws RemoteException {
        this.userDao = new UserDao();
    }
    
    @Override
    public User createUser(User user) throws RemoteException {
        boolean success = userDao.createUser(user);
        if (success) {
            return user;
        }
        return null;
    }

    @Override
    public User login(String email, String pass) throws RemoteException {
        return userDao.login(email, pass);
    }

    @Override
    public boolean isEmailTaken(String email) throws RemoteException {
        return userDao.isEmailTaken(email);
    }

    @Override
    public boolean isEmailTakenWhileUpdate(String email, int id) throws RemoteException {
        return userDao.isEmailTakenWhileUpdate(email, id);
    }

    @Override
    public User getUser(User user) throws RemoteException {
        return userDao.getUser(user);
    }
    
    @Override
    public User getUserById(int id) throws RemoteException {
        return userDao.getUserById(id);
    }
    
    @Override
    public User getUserByEmail(String email) throws RemoteException {
        return userDao.getUserByEmail(email);
    }

    @Override
    public List<User> getAllUsers() throws RemoteException {
        return userDao.getAllUsers();
    }

    @Override
    public boolean updateUser(User user) throws RemoteException {
        return userDao.updateUser(user);
    }
    
    @Override
    public boolean updateUserWithPasswordOption(int id, String name, String email, 
                                              String password, boolean updatePassword) throws RemoteException {
        return userDao.updateUserWithPasswordOption(id, name, email, password, updatePassword);
    }

    @Override
    public boolean deleteUser(int id) throws RemoteException {
        return userDao.deleteUser(id);
    }

    @Override
    public List<User> searchUserByName(String key) throws RemoteException {
        return userDao.searchUserByName(key);
    }
    
    @Override
    public List<User> getRecentUsers(int limit) throws RemoteException {
        return userDao.getRecentUsers(limit);
    }
    
    @Override
    public boolean addProductToUser(int userId, int productId) throws RemoteException {
        return userDao.addProductToUser(userId, productId);
    }
    
    @Override
    public boolean removeProductFromUser(int userId, int productId) throws RemoteException {
        return userDao.removeProductFromUser(userId, productId);
    }
    
    @Override
    public List<Product> getUserProducts(int userId) throws RemoteException {
        return userDao.getUserProducts(userId);
    }
    
    @Override
    public boolean changePassword(int userId, String oldPassword, String newPassword) throws RemoteException {
        return userDao.changePassword(userId, oldPassword, newPassword);
    }
    
    @Override
    public User authenticateUser(String email, String password) throws RemoteException {
        return login(email, password);
    }
    
    // FIXED DTO-based methods - No more Hibernate serialization issues
    
    @Override
    public UserDTO loginDTO(String email, String password) throws RemoteException {
        try {
            User user = userDao.login(email, password);
            if (user != null) {
                // Create clean DTO without any Hibernate dependencies
                UserDTO dto = new UserDTO();
                dto.setId(user.getId());
                dto.setName(user.getName());
                dto.setEmail(user.getEmail());
                dto.setPassword(user.getPassword());
                dto.setRole(user.getRole());
                dto.setDate(user.getDate());
                
                // Don't set product relationships to avoid Hibernate issues
                // dto.setProductIds(...); // Skip this completely
                
                System.out.println("LoginDTO successful for: " + email + " with role: " + user.getRole());
                return dto;
            } else {
                System.out.println("LoginDTO failed for: " + email);
                return null;
            }
        } catch (Exception e) {
            System.err.println("Error in loginDTO: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Authentication failed", e);
        }
    }
    
    @Override
    public UserDTO createUserDTO(UserDTO userDTO) throws RemoteException {
        try {
            // Convert DTO to User entity for persistence
            User user = new User();
            user.setName(userDTO.getName());
            user.setEmail(userDTO.getEmail());
            user.setPassword(userDTO.getPassword());
            user.setRole(userDTO.getRole());
            user.setDate(userDTO.getDate());
            
            // Create user using existing method
            User createdUser = createUser(user);
            
            if (createdUser != null) {
                // Convert back to clean DTO
                UserDTO resultDTO = new UserDTO();
                resultDTO.setId(createdUser.getId());
                resultDTO.setName(createdUser.getName());
                resultDTO.setEmail(createdUser.getEmail());
                resultDTO.setPassword(createdUser.getPassword());
                resultDTO.setRole(createdUser.getRole());
                resultDTO.setDate(createdUser.getDate());
                
                return resultDTO;
            }
            return null;
            
        } catch (Exception e) {
            System.err.println("Error in createUserDTO: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("User creation failed", e);
        }
    }
    
    @Override
    public UserDTO getUserDTOById(int id) throws RemoteException {
        try {
            User user = userDao.getUserById(id);
            if (user != null) {
                UserDTO dto = new UserDTO();
                dto.setId(user.getId());
                dto.setName(user.getName());
                dto.setEmail(user.getEmail());
                dto.setPassword(user.getPassword());
                dto.setRole(user.getRole());
                dto.setDate(user.getDate());
                return dto;
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error in getUserDTOById: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get user", e);
        }
    }
    
    @Override
    public UserDTO getUserDTOByEmail(String email) throws RemoteException {
        try {
            User user = userDao.getUserByEmail(email);
            if (user != null) {
                UserDTO dto = new UserDTO();
                dto.setId(user.getId());
                dto.setName(user.getName());
                dto.setEmail(user.getEmail());
                dto.setPassword(user.getPassword());
                dto.setRole(user.getRole());
                dto.setDate(user.getDate());
                return dto;
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error in getUserDTOByEmail: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get user", e);
        }
    }
    
    @Override
    public List<UserDTO> getAllUsersDTO() throws RemoteException {
        try {
            List<User> users = userDao.getAllUsers();
            List<UserDTO> dtoList = new ArrayList<>();
            
            if (users != null) {
                for (User user : users) {
                    try {
                        UserDTO dto = new UserDTO();
                        dto.setId(user.getId());
                        dto.setName(user.getName());
                        dto.setEmail(user.getEmail());
                        dto.setPassword(user.getPassword());
                        dto.setRole(user.getRole());
                        dto.setDate(user.getDate());
                        dtoList.add(dto);
                    } catch (Exception e) {
                        System.err.println("Error converting user to DTO: " + e.getMessage());
                        // Continue with other users
                    }
                }
            }
            return dtoList;
        } catch (Exception e) {
            System.err.println("Error in getAllUsersDTO: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get users", e);
        }
    }
    
    @Override
    public boolean updateUserDTO(UserDTO userDTO) throws RemoteException {
        try {
            User user = new User();
            user.setId(userDTO.getId());
            user.setName(userDTO.getName());
            user.setEmail(userDTO.getEmail());
            user.setPassword(userDTO.getPassword());
            user.setRole(userDTO.getRole());
            user.setDate(userDTO.getDate());
            
            return userDao.updateUser(user);
        } catch (Exception e) {
            System.err.println("Error in updateUserDTO: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to update user", e);
        }
    }
    
    @Override
    public List<UserDTO> searchUserDTOByName(String key) throws RemoteException {
        try {
            List<User> users = userDao.searchUserByName(key);
            List<UserDTO> dtoList = new ArrayList<>();
            
            if (users != null) {
                for (User user : users) {
                    try {
                        UserDTO dto = new UserDTO();
                        dto.setId(user.getId());
                        dto.setName(user.getName());
                        dto.setEmail(user.getEmail());
                        dto.setPassword(user.getPassword());
                        dto.setRole(user.getRole());
                        dto.setDate(user.getDate());
                        dtoList.add(dto);
                    } catch (Exception e) {
                        System.err.println("Error converting user to DTO: " + e.getMessage());
                        // Continue with other users
                    }
                }
            }
            return dtoList;
        } catch (Exception e) {
            System.err.println("Error in searchUserDTOByName: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to search users", e);
        }
    }
    
    @Override
    public List<UserDTO> getRecentUsersDTO(int limit) throws RemoteException {
        try {
            List<User> users = userDao.getRecentUsers(limit);
            List<UserDTO> dtoList = new ArrayList<>();
            
            if (users != null) {
                for (User user : users) {
                    try {
                        UserDTO dto = new UserDTO();
                        dto.setId(user.getId());
                        dto.setName(user.getName());
                        dto.setEmail(user.getEmail());
                        dto.setPassword(user.getPassword());
                        dto.setRole(user.getRole());
                        dto.setDate(user.getDate());
                        dtoList.add(dto);
                    } catch (Exception e) {
                        System.err.println("Error converting user to DTO: " + e.getMessage());
                        // Continue with other users
                    }
                }
            }
            return dtoList;
        } catch (Exception e) {
            System.err.println("Error in getRecentUsersDTO: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Failed to get recent users", e);
        }
    }
}