import com.oocourse.library3.LibraryBookId;
import com.oocourse.library3.LibraryBookIsbn;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class BookShelf {
    private final HashMap<LibraryBookIsbn, ArrayList<LibraryBookId>> booklist = new HashMap<>();

    public BookShelf() {}

    public void addBook(Book book) {
        if (booklist.containsKey(book.getLibraryBookIsbn())) {
            booklist.get(book.getLibraryBookIsbn()).add(book.getLibraryBookId());
        }
        else {
            ArrayList<LibraryBookId> list = new ArrayList<>();
            list.add(book.getLibraryBookId());
            booklist.put(book.getLibraryBookIsbn(), list);
        }
    }

    private boolean containsBook(LibraryBookIsbn isbn) {
        if (!booklist.containsKey(isbn)) {
            return false;
        }
        return !booklist.get(isbn).isEmpty();
    }

    // 移除并返回某isbn的一本书，如果不存在副本，则返回null
    public LibraryBookId removeBook(LibraryBookIsbn isbn) {
        if (containsBook(isbn)) {
            return booklist.get(isbn).remove(booklist.get(isbn).size() - 1);
        }
        return null;
    }

    public ArrayList<LibraryBookId> clearBooks() {
        ArrayList<LibraryBookId> clearedBooks = new ArrayList<>();
        for (ArrayList<LibraryBookId> books : booklist.values()) {
            clearedBooks.addAll(books);
        }
        booklist.clear();
        return clearedBooks;
    }

    public ArrayList<LibraryBookId> removeHotBooks(HashSet<LibraryBookIsbn> hotBooks) {
        ArrayList<LibraryBookId> removeBooks = new ArrayList<>();
        for (LibraryBookIsbn isbn : hotBooks) {
            if (booklist.containsKey(isbn)) {
                removeBooks.addAll(booklist.get(isbn));
                booklist.remove(isbn);
            }
        }
        return removeBooks;
    }
}
