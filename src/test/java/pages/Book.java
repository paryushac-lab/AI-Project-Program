package pages;

/**
 * POJO class representing a Book with name and price.
 */
public class Book {
    private String bookName;
    private String bookPrice;

    // Default Constructor
    public Book() {}

    // Parameterized Constructor
    public Book(String bookName, String bookPrice) {
        this.bookName = bookName;
        this.bookPrice = bookPrice;
    }

    // Getter for Book Name
    public String getBookName() {
        return bookName;
    }

    // Setter for Book Name
    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    // Getter for Book Price
    public String getBookPrice() {
        return bookPrice;
    }

    // Setter for Book Price
    public void setBookPrice(String bookPrice) {
        this.bookPrice = bookPrice;
    }

    @Override
    public String toString() {
        return "Book{bookName='" + bookName + '\'' + ", bookPrice='" + bookPrice + '\'' + '}';
    }
}
