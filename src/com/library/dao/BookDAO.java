package com.library.dao;

import com.library.DBConnection;
import com.library.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    public boolean addBook(Book b) throws Exception {
        String sql = "INSERT INTO Books (title, author, genre, published_year, is_available) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setString(3, b.getGenre());
            if (b.getPublishedYear() != null) ps.setInt(4, b.getPublishedYear());
            else ps.setNull(4, Types.INTEGER);
            ps.setBoolean(5, b.isAvailable());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { return false; }
    }

    public List<Book> listAll() throws Exception {
        String sql = "SELECT * FROM Books";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Book> list = new ArrayList<>();
            while (rs.next()) {
                Book b = new Book();
                b.setBookId(rs.getInt("book_id"));
                b.setTitle(rs.getString("title"));
                b.setAuthor(rs.getString("author"));
                b.setGenre(rs.getString("genre"));
                int py = rs.getInt("published_year");
                if (!rs.wasNull()) b.setPublishedYear(py);
                b.setAvailable(rs.getBoolean("is_available"));
                list.add(b);
            }
            return list;
        }
    }

    public boolean setAvailability(int bookId, boolean available) throws Exception {
        String sql = "UPDATE Books SET is_available = ? WHERE book_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setInt(2, bookId);
            int r = ps.executeUpdate();
            return r > 0;
        }
    }

    public Book findById(int id) throws Exception {
        String sql = "SELECT * FROM Books WHERE book_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Book b = new Book();
                    b.setBookId(rs.getInt("book_id"));
                    b.setTitle(rs.getString("title"));
                    b.setAuthor(rs.getString("author"));
                    b.setGenre(rs.getString("genre"));
                    int py = rs.getInt("published_year");
                    if (!rs.wasNull()) b.setPublishedYear(py);
                    b.setAvailable(rs.getBoolean("is_available"));
                    return b;
                }
                return null;
            }
        }
    }

    public boolean deleteBook(int id) throws Exception {
        String sql = "DELETE FROM Books WHERE book_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
