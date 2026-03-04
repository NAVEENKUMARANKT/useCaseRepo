package om.example.library;

import java.util.ArrayList;
import java.util.List;

public class Library {
    private List<Book> books = new ArrayList<>();
    private int nextId = 1;

    public Book addBook(String title) {
        Book b = new Book(nextId++, title);
        books.add(b);
        return b;
    }

    public List<Book> listBooks() {
        return books;
    }

    public boolean borrowBook(int id) {
        for (Book b : books) {
            if (b.getId() == id && !b.isBorrowed()) {
                b.borrow();
                return true;
            }
        }
        return false;
    }

    public boolean returnBook(int id) {
        for (Book b : books) {
            if (b.getId() == id && b.isBorrowed()) {
                b.returnBook();
                return true;
            }
        }
        return false;
    }
}