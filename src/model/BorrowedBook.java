package model;

public class BorrowedBook {
    private String readerName;
    private String bookTitle;
    private String returnDate; // Biến này phải khớp với "returnDate" ở Main
    private String status;

    public BorrowedBook(String readerName, String bookTitle, String returnDate, String status) {
        this.readerName = readerName;
        this.bookTitle = bookTitle;
        this.returnDate = returnDate;
        this.status = status;
    }

    // Getters cực kỳ quan trọng để TableView lấy được dữ liệu
    public String getReaderName() { return readerName; }
    public String getBookTitle() { return bookTitle; }
    public String getReturnDate() { return returnDate; }
    public String getStatus() { return status; }
}