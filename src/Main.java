import dao.ReaderDAO;
import dao.StatisticDAO;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Reader;
import model.BookStatistic;

public class Main extends Application {
    // Gọi các lớp xử lý dữ liệu
    ReaderDAO readerDao = new ReaderDAO();
    StatisticDAO statDao = new StatisticDAO();

    // Khai báo 2 cái bảng
    TableView<Reader> readerTable = new TableView<>();
    TableView<BookStatistic> statTable = new TableView<>();

    @Override
    public void start(Stage stage) {
        TabPane tabPane = new TabPane();

        // ================= TAB 1: QUẢN LÝ ĐỘC GIẢ (UC1) =================
        Tab tabReader = new Tab("Quản Lý Độc Giả");
        tabReader.setClosable(false);

        // 1. Các ô nhập liệu
        TextField txtName = new TextField();
        txtName.setPromptText("Tên độc giả");
        TextField txtPhone = new TextField();
        txtPhone.setPromptText("Số điện thoại");

        // 2. Các nút bấm
        Button btnAdd = new Button("Thêm Độc Giả");
        Button btnUpdate = new Button("Cập Nhật");
        Button btnDelete = new Button("Xóa Độc Giả");

        // 3. Cấu hình các cột cho bảng Độc Giả
        TableColumn<Reader, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Reader, String> colName = new TableColumn<>("Họ và Tên");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Reader, String> colPhone = new TableColumn<>("Số điện thoại");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        readerTable.getColumns().setAll(colId, colName, colPhone); // Thêm cột vào bảng

        // 4. Sự kiện cho Tab 1
        refreshReaderTable(); // Load dữ liệu ban đầu

        readerTable.setOnMouseClicked(e -> {
            Reader selected = readerTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                txtName.setText(selected.getName());
                txtPhone.setText(selected.getPhone());
            }
        });

        btnAdd.setOnAction(e -> {
            readerDao.addReader(new Reader(txtName.getText(), txtPhone.getText()));
            refreshReaderTable();
            txtName.clear(); txtPhone.clear();
        });

        btnUpdate.setOnAction(e -> {
            Reader selected = readerTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                readerDao.updateReader(new Reader(selected.getId(), txtName.getText(), txtPhone.getText()));
                refreshReaderTable();
            }
        });

        btnDelete.setOnAction(e -> {
            Reader selected = readerTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                readerDao.deleteReader(selected.getId());
                refreshReaderTable();
            }
        });

        VBox layoutReader = new VBox(10, new Label("THÔNG TIN ĐỘC GIẢ"), txtName, txtPhone, btnAdd, btnUpdate, readerTable, btnDelete);
        layoutReader.setPadding(new Insets(20));
        tabReader.setContent(layoutReader);


        // ================= TAB 2: THỐNG KÊ MƯỢN SÁCH (UC2) =================
        Tab tabStat = new Tab("Thống Kê Mượn Sách");
        tabStat.setClosable(false);

        // 1. Cấu hình cột cho bảng Thống kê
        TableColumn<BookStatistic, String> colTitle = new TableColumn<>("Tên Sách");
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        TableColumn<BookStatistic, Integer> colCount = new TableColumn<>("Số Lần Mượn");
        colCount.setCellValueFactory(new PropertyValueFactory<>("borrowCount"));

        statTable.getColumns().setAll(colTitle, colCount);

        // 2. Nút làm mới
        Button btnRefreshStat = new Button("🔄 Cập nhật thống kê");
        btnRefreshStat.setOnAction(e -> refreshStatTable());

        VBox layoutStat = new VBox(10, new Label("SÁCH MƯỢN NHIỀU NHẤT"), btnRefreshStat, statTable);
        layoutStat.setPadding(new Insets(20));
        tabStat.setContent(layoutStat);

        // ================= TAB 3: THEO DÕI MƯỢN TRẢ (UC3) =================
        Tab tabBorrow = new Tab("Sách Đang Mượn/Quá Hạn");
        tabBorrow.setClosable(false);

        TableView<model.BorrowedBook> borrowTable = new TableView<>();

        TableColumn<model.BorrowedBook, String> colRName = new TableColumn<>("Người Mượn");
        colRName.setCellValueFactory(new PropertyValueFactory<>("readerName"));

        TableColumn<model.BorrowedBook, String> colBTitle = new TableColumn<>("Tên Sách");
        colBTitle.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));

        TableColumn<model.BorrowedBook, String> colDate = new TableColumn<>("Hạn Trả");
        colDate.setCellValueFactory(new PropertyValueFactory<>("returnDate"));

        TableColumn<model.BorrowedBook, String> colStatus = new TableColumn<>("Tình Trạng");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        borrowTable.getColumns().addAll(colRName, colBTitle, colDate, colStatus);

        Button btnRefreshBorrow = new Button("🔄 Cập nhật danh sách");
        btnRefreshBorrow.setOnAction(e -> {
            borrowTable.setItems(FXCollections.observableArrayList(statDao.getOverdueBooks()));
        });

        VBox layoutBorrow = new VBox(10, new Label("DANH SÁCH SÁCH CHƯA TRẢ"), btnRefreshBorrow, borrowTable);
        layoutBorrow.setPadding(new Insets(20));
        tabBorrow.setContent(layoutBorrow);

        // Thêm Tab 3 vào TabPane chính
        tabPane.getTabs().add(tabBorrow);

        // ================= HIỂN THỊ TỔNG THỂ =================
        tabPane.getTabs().addAll(tabReader, tabStat);
        Scene scene = new Scene(tabPane, 550, 650);
        stage.setTitle("Hệ Thống Quản Lý Thư Viện");
        stage.setScene(scene);
        stage.show();
    }

    private void refreshReaderTable() {
        readerTable.setItems(FXCollections.observableArrayList(readerDao.getAll()));
    }

    private void refreshStatTable() {
        statTable.setItems(FXCollections.observableArrayList(statDao.getTopBorrowedBooks()));
    }

    public static void main(String[] args) {
        launch();
    }

}