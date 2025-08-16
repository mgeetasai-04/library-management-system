package com.library;

import com.library.dao.BookDAO;
import com.library.dao.IssueDAO;
import com.library.dao.MemberDAO;
import com.library.dao.UserDAO;
import com.library.model.Book;
import com.library.model.Member;
import com.library.model.User;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {

    private Scanner sc = new Scanner(System.in);
    private UserDAO userDAO = new UserDAO();
    private BookDAO bookDAO = new BookDAO();
    private MemberDAO memberDAO = new MemberDAO();
    private IssueDAO issueDAO = new IssueDAO();

    public void start() throws Exception {
        ensureAdminExists();
        while (true) {
            System.out.println("\n=== Library Management ===");
            System.out.println("1. Login");
            System.out.println("2. Register (user)");
            System.out.println("0. Exit");
            System.out.print("choice> ");
            int ch = Integer.parseInt(sc.nextLine());
            if (ch == 1) doLogin();
            else if (ch == 2) doRegister();
            else break;
        }
        System.out.println("Bye!");
    }

    private void ensureAdminExists() throws Exception {
        if (!userDAO.isAnyAdminPresent()) {
            System.out.println("No admin found. Create admin account now.");
            System.out.print("admin username: ");
            String u = sc.nextLine().trim();
            System.out.print("admin password: ");
            String p = sc.nextLine().trim();
            boolean ok = userDAO.createUser(u, p, "admin");
            if (ok) System.out.println("Admin created. Please login.");
            else System.out.println("Failed to create admin. Please check DB.");
        }
    }

    private void doRegister() throws Exception {
        System.out.print("username: "); String un = sc.nextLine();
        System.out.print("password: "); String pw = sc.nextLine();
        boolean ok = userDAO.createUser(un, pw, "user");
        System.out.println(ok ? "Registered." : "Failed. Maybe username exists.");
    }

    private void doLogin() throws Exception {
        System.out.print("username: "); String un = sc.nextLine();
        System.out.print("password: "); String pw = sc.nextLine();
        User u = userDAO.authenticate(un, pw);
        if (u == null) {
            System.out.println("Invalid credentials.");
            return;
        }
        String role = u.getRole() != null ? u.getRole().getName() : "user";
        if ("admin".equalsIgnoreCase(role)) adminLoop(u);
        else userLoop(u);
    }

    private void adminLoop(User u) {
        try {
            while (true) {
                System.out.println("\n--- Admin Menu ---");
                System.out.println("1. Add book");
                System.out.println("2. List books");
                System.out.println("3. Delete book");
                System.out.println("4. Add member");
                System.out.println("5. List members");
                System.out.println("6. Issue book");
                System.out.println("7. Return book");
                System.out.println("0. Logout");
                System.out.print("choice> ");
                int ch = Integer.parseInt(sc.nextLine());
                if (ch == 0) break;
                switch (ch) {
                    case 1: addBook(); break;
                    case 2: listBooks(); break;
                    case 3: deleteBook(); break;
                    case 4: addMember(); break;
                    case 5: listMembers(); break;
                    case 6: issueBook(); break;
                    case 7: returnBook(); break;
                    default: System.out.println("Unknown");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void userLoop(User u) {
        try {
            while (true) {
                System.out.println("\n--- User Menu ---");
                System.out.println("1. List books");
                System.out.println("2. Issue book");
                System.out.println("3. Return book");
                System.out.println("0. Logout");
                System.out.print("choice> ");
                int ch = Integer.parseInt(sc.nextLine());
                if (ch == 0) break;
                switch (ch) {
                    case 1: listBooks(); break;
                    case 2: issueBook(); break;
                    case 3: returnBook(); break;
                    default: System.out.println("Unknown");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void addBook() throws Exception {
        Book b = new Book();
        System.out.print("title: "); b.setTitle(sc.nextLine());
        System.out.print("author: "); b.setAuthor(sc.nextLine());
        System.out.print("genre: "); b.setGenre(sc.nextLine());
        System.out.print("year (optional): ");
        String y = sc.nextLine().trim();
        if (!y.isEmpty()) b.setPublishedYear(Integer.parseInt(y));
        b.setAvailable(true);
        boolean ok = bookDAO.addBook(b);
        System.out.println(ok ? "Book added." : "Failed to add.");
    }

    private void listBooks() throws Exception {
        List<Book> list = bookDAO.listAll();
        System.out.println("ID | Title | Author | Genre | Year | Available");
        for (Book b : list) {
            System.out.printf("%d | %s | %s | %s | %s | %s%n",
                    b.getBookId(), b.getTitle(), b.getAuthor(),
                    b.getGenre(), b.getPublishedYear() == null ? "" : b.getPublishedYear(),
                    b.isAvailable() ? "yes" : "no");
        }
    }

    private void deleteBook() throws Exception {
        System.out.print("book id: ");
        int id = Integer.parseInt(sc.nextLine());
        boolean ok = bookDAO.deleteBook(id);
        System.out.println(ok ? "Deleted." : "Failed or not found.");
    }

    private void addMember() throws Exception {
        Member m = new Member();
        System.out.print("name: "); m.setName(sc.nextLine());
        System.out.print("email: "); m.setEmail(sc.nextLine());
        System.out.print("phone: "); m.setPhone(sc.nextLine());
        boolean ok = memberDAO.addMember(m);
        System.out.println(ok ? "Member added." : "Failed.");
    }

    private void listMembers() throws Exception {
        List<Member> members = memberDAO.listAll();
        System.out.println("ID | Name | Email | Phone | Join Date");
        for (Member m : members) {
            System.out.printf("%d | %s | %s | %s | %s%n",
                    m.getMemberId(), m.getName(), m.getEmail(), m.getPhone(), m.getJoinDate());
        }
    }

    private void issueBook() throws Exception {
        System.out.print("book id: "); int bookId = Integer.parseInt(sc.nextLine());
        System.out.print("member id: "); int memberId = Integer.parseInt(sc.nextLine());
        System.out.print("days (loan duration): "); int days = Integer.parseInt(sc.nextLine());
        LocalDate due = LocalDate.now().plusDays(days);
        boolean ok = issueDAO.issueBook(bookId, memberId, Date.valueOf(due));
        System.out.println(ok ? "Issued, due: " + due : "Issue failed (book not available or invalid ids).");
    }

    private void returnBook() throws Exception {
        System.out.print("issue id: "); int issueId = Integer.parseInt(sc.nextLine());
        boolean ok = issueDAO.returnBook(issueId);
        System.out.println(ok ? "Returned." : "Return failed (invalid issue id or already returned).");
    }
}
