import com.oocourse.library3.LibraryBookId;
import com.oocourse.library3.LibraryBookIsbn;
import com.oocourse.library3.LibraryBookState;
import com.oocourse.library3.LibraryTrace;

import java.util.ArrayList;

public class Book {
    private final LibraryBookIsbn libraryBookIsbn;
    private final LibraryBookId libraryBookId;
    private LibraryBookState libraryBookState;
    private final ArrayList<LibraryTrace> libraryTraces;

    public Book(LibraryBookIsbn libraryBookIsbn, LibraryBookId libraryBookId) {
        this.libraryBookIsbn = libraryBookIsbn;
        this.libraryBookId = libraryBookId;
        this.libraryTraces = new ArrayList<>();
        this.libraryBookState = LibraryBookState.BOOKSHELF;
    }

    public void setLibraryBookState(LibraryBookState libraryBookState) {
        this.libraryBookState = libraryBookState;
    }

    public LibraryBookIsbn getLibraryBookIsbn() {
        return libraryBookIsbn;
    }

    public LibraryBookId getLibraryBookId() {
        return libraryBookId;
    }

    public LibraryBookState getLibraryBookState() {
        return libraryBookState;
    }

    public void addLibraryTrace(LibraryTrace libraryTrace) {
        libraryTraces.add(libraryTrace);
    }

    public ArrayList<LibraryTrace> getLibraryTraces() {
        return libraryTraces;
    }
}
