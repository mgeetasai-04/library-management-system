package com.library.dao;

import com.library.DBConnection;
import com.library.PasswordUtil;
import com.library.model.Role;
import com.library.model.User;

import java.sql.*;

public class UserDAO {
    public boolean isAnyAdminPresent() throws Exception {
        String sql = "SELECT COUNT(u.user_id) AS cnt FROM Users u JOIN Roles r ON u.role_id = r.role_id WHERE r.name = 'admin'";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt("cnt") > 0;
            return false;
        }
    }

    public User findByUsername(String username) throws Exception {
        String sql = "SELECT u.user_id, u.username, u.password_hash, u.salt, r.role_id, r.name FROM Users u LEFT JOIN Roles r ON u.role_id = r.role_id WHERE u.username = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setUserId(rs.getInt("user_id"));
                    u.setUsername(rs.getString("username"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    u.setSalt(rs.getString("salt"));
                    Role role = new Role();
                    role.setRoleId(rs.getInt("role_id"));
                    role.setName(rs.getString("name"));
                    u.setRole(role);
                    return u;
                }
                return null;
            }
        }
    }

    public boolean createUser(String username, String plainPassword, String roleName) throws Exception {
        // first find role id
        String roleSql = "SELECT role_id FROM Roles WHERE name = ?";
        int roleId = -1;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement rps = c.prepareStatement(roleSql)) {
            rps.setString(1, roleName);
            try (ResultSet rs = rps.executeQuery()) {
                if (rs.next()) roleId = rs.getInt("role_id");
            }
        }
        if (roleId == -1) return false;

        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(plainPassword, salt);

        String sql = "INSERT INTO Users (username, password_hash, salt, role_id) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            ps.setString(3, salt);
            ps.setInt(4, roleId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public User authenticate(String username, String password) throws Exception {
        User u = findByUsername(username);
        if (u == null) return null;
        boolean ok = PasswordUtil.verify(password, u.getSalt(), u.getPasswordHash());
        return ok ? u : null;
    }
}
