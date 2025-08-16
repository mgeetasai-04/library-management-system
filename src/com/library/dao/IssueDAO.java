package com.library.dao;

import com.library.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class IssueDAO {

    public boolean issueBook(int bookId, int memberId, Date dueDate) throws Exception {
        // check availability
        String check = "SELECT is_available FROM Books WHERE book_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(check)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                boolean avail = rs.getBoolean("is_available");
                if (!avail) return false;
            }
        }

        String insert = "INSERT INTO Issued_Books (book_id, member_id, due_date) VALUES (?, ?, ?)";
        String upd = "UPDATE Books SET is_available = FALSE WHERE book_id = ?";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ips = c.prepareStatement(insert);
                 PreparedStatement ups = c.prepareStatement(upd)) {
                ips.setInt(1, bookId);
                ips.setInt(2, memberId);
                ips.setDate(3, dueDate);
                ips.executeUpdate();

                ups.setInt(1, bookId);
                ups.executeUpdate();
                c.commit();
                return true;
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public boolean returnBook(int issueId) throws Exception {
        String get = "SELECT book_id FROM Issued_Books WHERE issue_id = ? AND return_date IS NULL";
        Integer bookId = null;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(get)) {
            ps.setInt(1, issueId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) bookId = rs.getInt("book_id");
            }
        }
        if (bookId == null) return false;

        String updIssue = "UPDATE Issued_Books SET return_date = CURRENT_DATE WHERE issue_id = ?";
        String updBook = "UPDATE Books SET is_available = TRUE WHERE book_id = ?";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps1 = c.prepareStatement(updIssue);
                 PreparedStatement ps2 = c.prepareStatement(updBook)) {
                ps1.setInt(1, issueId);
                ps1.executeUpdate();
                ps2.setInt(1, bookId);
                ps2.executeUpdate();
                c.commit();
                return true;
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}
