package com.library.dao;

import com.library.DBConnection;
import com.library.model.Member;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {
    public boolean addMember(Member m) throws Exception {
        String sql = "INSERT INTO Members (name, email, phone) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getEmail());
            ps.setString(3, m.getPhone());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { return false; }
    }

    public List<Member> listAll() throws Exception {
        String sql = "SELECT * FROM Members";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Member> out = new ArrayList<>();
            while (rs.next()) {
                Member m = new Member();
                m.setMemberId(rs.getInt("member_id"));
                m.setName(rs.getString("name"));
                m.setEmail(rs.getString("email"));
                m.setPhone(rs.getString("phone"));
                m.setJoinDate(rs.getDate("join_date"));
                out.add(m);
            }
            return out;
        }
    }

    public Member findById(int id) throws Exception {
        String sql = "SELECT * FROM Members WHERE member_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Member m = new Member();
                    m.setMemberId(rs.getInt("member_id"));
                    m.setName(rs.getString("name"));
                    m.setEmail(rs.getString("email"));
                    m.setPhone(rs.getString("phone"));
                    m.setJoinDate(rs.getDate("join_date"));
                    return m;
                }
                return null;
            }
        }
    }
}
