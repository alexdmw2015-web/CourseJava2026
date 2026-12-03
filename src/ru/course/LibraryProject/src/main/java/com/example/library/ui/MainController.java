package com.example.library.ui;

import com.example.library.model.Book;
import com.example.library.storage.BookStorage;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MainController {

    // --- верхняя панель ---
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private ComboBox<String> formatFilter;
    @FXML private CheckBox onlyReadCheck;
    @FXML private Button addBtn;
    @FXML private Button deleteBtn;

    // --- таблица ---
    @FXML private TableView<Book> booksTable;
    @FXML private TableColumn<Book, String> colTitle;
    @FXML private TableColumn<Book, String> colAuthor;
    @FXML private TableColumn<Book, String> colCategory;
    @FXML private TableColumn<Book, Number> colProgress;

    // --- карточка ---
    @FXML private ImageView coverView;
    @FXML private Label coverPlaceholder;
    @FXML private Label cardTitle;
    @FXML private Label cardAuthor;
    @FXML private Label cardCategories;
    @FXML private Label cardFormat;
    @FXML private ProgressBar progressBar;
    @FXML private Label progressLabel;


    // --- поля формы ---
    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextField totalPagesField;
    @FXML private TextField pagesReadField;
    @FXML private DatePicker addedDatePicker;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private CheckBox readCheck;
    @FXML private TextField coverUrlField;
    @FXML private TextField categoriesField;
    @FXML private ComboBox<String> formatBox;
    @FXML private Button saveBtn;
    @FXML private Button cancelBtn;
    // --- добавлено summary
    @FXML private TextArea cardSummaryArea;
    @FXML private Button saveSummaryBtn;

    private final BookStorage storage = new BookStorage();
    private final ObservableList<Book> allBooks = FXCollections.observableArrayList();
    private Book current; // null = создание

    private static final String ALL = "Все";

    @FXML
    public void initialize() {
        setupTable();
        loadData();
        setupFilters();
        setupFormListeners();
        setupButtons();

        // выбор книги в таблице
        booksTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, book) -> {
                    current = book;
                    if (book == null) clearForm();
                    else fillForm(book);
                });

        // формат по умолчанию
        formatBox.setItems(FXCollections.observableArrayList("бумажная", "электронная", "аудио"));
        formatBox.setValue("бумажная");

        saveSummaryBtn.setOnAction(event -> saveCurrentBookSummary());
    }

    private void saveCurrentBookSummary() {
        if (current == null) {
            return;
        }

        String newSummary = cardSummaryArea.getText();
        current.setSummary(newSummary); // обновляем модель

        // ГЛАВНОЕ: сохраняем всю коллекцию в JSON
        storage.save(allBooks);

        System.out.println("Резюме сохранено в JSON: " + (newSummary.isBlank() ? "(пусто)" : newSummary));
    }

    // ================= TABLE =================

    private void setupTable() {
//        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
//        colAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
//
//        colCategory.setCellValueFactory(cd ->
//                new javafx.beans.property.SimpleStringProperty(
//                        String.join(", ", cd.getValue().getCategories())));

        // Вместо PropertyValueFactory используем явную лямбду
        colTitle.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getTitle()));
        colAuthor.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getAuthor()));

        colCategory.setCellValueFactory(cd ->
                new javafx.beans.property.SimpleStringProperty(
                        String.join(", ", cd.getValue().getCategories())));

        colProgress.setCellValueFactory(cd ->
                new SimpleDoubleProperty(cd.getValue().getProgress()));

        colProgress.setCellValueFactory(cd ->
                new SimpleDoubleProperty(cd.getValue().getProgress()));

        colProgress.setCellFactory(col -> new TableCell<>() {
            private final ProgressBar bar = new ProgressBar(0);
            private final Label label = new Label();
            private final HBox box = new HBox(6, bar, label);
            {
                bar.setPrefWidth(100);
                box.setAlignment(Pos.CENTER_LEFT);
            }
            @Override
            protected void updateItem(Number value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setGraphic(null);
                    return;
                }
                bar.setProgress(value.doubleValue());
                Book b = getTableView().getItems().get(getIndex());
                label.setText(b.getProgressPercent() + "%");
                setGraphic(box);
            }
        });

        booksTable.setItems(allBooks);
        booksTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

//    private void loadData() {
//        allBooks.setAll(storage.load());
//    }

    private void loadData() {
        allBooks.setAll(storage.load());

        // 👇 ДОБАВЬ ЭТО ДЛЯ ОТЛАДКИ
        System.out.println("=== ОТЛАДКА ТАБЛИЦЫ ===");
        System.out.println("Всего книг в памяти: " + allBooks.size());
        if (!allBooks.isEmpty()) {
            Book first = allBooks.get(0);
            System.out.println("Первая книга: \"" + first.getTitle() + "\" автор: " + first.getAuthor());
            System.out.println("Категории первой книги: " + first.getCategories());
            System.out.println("Прогресс первой книги: " + first.getProgressPercent() + "%");
        } else {
            System.out.println("⚠️ Список книг ПУСТ! Проверь BookStorage и файл данных.");
        }
        System.out.println("=======================");
    }

    // ================= FILTERS =================

    private void setupFilters() {
        refreshFilterOptions();

        searchField.textProperty().addListener((o, a, b) -> applyFilter());
        categoryFilter.valueProperty().addListener((o, a, b) -> applyFilter());
        formatFilter.valueProperty().addListener((o, a, b) -> applyFilter());
        onlyReadCheck.selectedProperty().addListener((o, a, b) -> applyFilter());
    }

    private void refreshFilterOptions() {
        Set<String> cats = new TreeSet<>();
        cats.add(ALL);
        Set<String> formats = new TreeSet<>();
        formats.add(ALL);

        for (Book b : allBooks) {
            if (b.getCategories() != null) cats.addAll(b.getCategories());
            if (b.getFormat() != null && !b.getFormat().isBlank()) formats.add(b.getFormat());
        }

        String prevCat = categoryFilter.getValue();
        String prevFmt = formatFilter.getValue();

        categoryFilter.setItems(FXCollections.observableArrayList(cats));
        formatFilter.setItems(FXCollections.observableArrayList(formats));

        categoryFilter.setValue(prevCat != null && cats.contains(prevCat) ? prevCat : ALL);
        formatFilter.setValue(prevFmt != null && formats.contains(prevFmt) ? prevFmt : ALL);
    }

    private void applyFilter() {
        String q = searchField.getText() == null ? "" : searchField.getText().toLowerCase().trim();
        String cat = categoryFilter.getValue();
        String fmt = formatFilter.getValue();
        boolean onlyRead = onlyReadCheck.isSelected();

        List<Book> filtered = allBooks.stream()
                .filter(b -> q.isEmpty()
                        || (b.getTitle() != null && b.getTitle().toLowerCase().contains(q))
                        || (b.getAuthor() != null && b.getAuthor().toLowerCase().contains(q)))
                .filter(b -> cat == null || ALL.equals(cat)
                        || (b.getCategories() != null && b.getCategories().contains(cat)))
                .filter(b -> fmt == null || ALL.equals(fmt)
                        || Objects.equals(b.getFormat(), fmt))
                .filter(b -> !onlyRead || b.isRead())
                .collect(Collectors.toList());


        booksTable.setItems(FXCollections.observableArrayList(filtered));
    }

    // ================= FORM =================

    private void setupFormListeners() {
        // живой пересчёт прогресса
        totalPagesField.textProperty().addListener((o, a, b) -> recalcProgressPreview());
        pagesReadField.textProperty().addListener((o, a, b) -> recalcProgressPreview());

        // обновление превью обложки при вводе URL
        coverUrlField.focusedProperty().addListener((o, was, is) -> {
            if (!is) loadCoverPreview(coverUrlField.getText());
        });
    }

    private void recalcProgressPreview() {
        int total = parseIntSafe(totalPagesField.getText());
        int read = parseIntSafe(pagesReadField.getText());
        double p = total > 0 ? Math.min(1.0, (double) read / total) : 0;
        progressBar.setProgress(p);
        progressLabel.setText(read + " / " + total + " (" + Math.round(p * 100) + "%)");
    }

    private void setupButtons() {
        addBtn.setOnAction(e -> {
            current = null;
            booksTable.getSelectionModel().clearSelection();
            clearForm();
            titleField.requestFocus();
        });

        deleteBtn.setOnAction(e -> deleteSelected());

        saveBtn.setOnAction(e -> saveForm());

        cancelBtn.setOnAction(e -> {
            current = null;
            booksTable.getSelectionModel().clearSelection();
            clearForm();
        });
    }

    private void fillForm(Book b) {
        titleField.setText(b.getTitle());
        authorField.setText(b.getAuthor());
        totalPagesField.setText(String.valueOf(b.getTotalPages()));
        pagesReadField.setText(String.valueOf(b.getPagesRead()));
        addedDatePicker.setValue(parseDate(b.getAddedDate()));
        startDatePicker.setValue(parseDate(b.getStartDate()));
        endDatePicker.setValue(parseDate(b.getEndDate()));
        readCheck.setSelected(b.isRead());
        coverUrlField.setText(b.getCoverUrl());
        categoriesField.setText(b.getCategories() == null ? "" : String.join(", ", b.getCategories()));
        formatBox.setValue(b.getFormat() == null ? "бумажная" : b.getFormat());

        // шапка карточки
        cardTitle.setText(b.getTitle());
        cardAuthor.setText(b.getAuthor());
        cardCategories.setText("Категории: " + (b.getCategories() == null ? "" : String.join(", ", b.getCategories())));
        cardFormat.setText("Формат: " + (b.getFormat() == null ? "" : b.getFormat()));
        // Заполняем резюме
        String summary = b.getSummary();
        if (summary == null || summary.isBlank()) {
            cardSummaryArea.clear(); // просто очищаем, без заглушки
        } else {
            cardSummaryArea.setText(summary);
        }

// Временно вместо логики с summary
//        cardSummaryArea.setText("ТЕСТ: блок виден, верстка ОК");

        recalcProgressPreview();
        loadCoverPreview(b.getCoverUrl());
    }

    private void clearForm() {
        titleField.clear();
        authorField.clear();
        totalPagesField.clear();
        pagesReadField.clear();
        addedDatePicker.setValue(null);
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        readCheck.setSelected(false);
        coverUrlField.clear();
        categoriesField.clear();
        formatBox.setValue("бумажная");

        cardTitle.setText("—");
        cardAuthor.setText("—");
        cardCategories.setText("");
        cardFormat.setText("");
        progressBar.setProgress(0);
        progressLabel.setText("0 / 0 (0%)");

        coverView.setImage(null);
        coverPlaceholder.setVisible(true);
        cardSummaryArea.clear();
    }

    private void saveForm() {
        String title = titleField.getText() == null ? "" : titleField.getText().trim();
        if (title.isEmpty()) {
            showError("Название обязательно");
            return;
        }

        Book b = (current == null) ? new Book() : current;

        b.setTitle(title);
        b.setAuthor(safe(authorField.getText()));
        b.setTotalPages(parseIntSafe(totalPagesField.getText()));
        int read = parseIntSafe(pagesReadField.getText());
        b.setPagesRead(Math.max(0, Math.min(read, b.getTotalPages())));
        b.setAddedDate(formatDate(addedDatePicker.getValue()));
        b.setStartDate(formatDate(startDatePicker.getValue()));
        b.setEndDate(formatDate(endDatePicker.getValue()));
        b.setRead(readCheck.isSelected());
        b.setCoverUrl(safe(coverUrlField.getText()));
        b.setCategories(parseTags(categoriesField.getText()));
        b.setFormat(formatBox.getValue());

        // авто-логика "прочитана"
        if (b.getTotalPages() > 0 && b.getPagesRead() >= b.getTotalPages()) {
            b.setRead(true);
            if (b.getEndDate() == null) b.setEndDate(LocalDate.now().toString());
        }

        // кэшируем обложку (если URL задан) — не критично при ошибке
        if (!b.getCoverUrl().isBlank()) {
            try {
                Path cached = storage.cacheCover(b.getCoverUrl());
                if (cached != null) {
                    b.setCoverFile(storage.getDataDir().relativize(cached).toString());
                }
            } catch (IOException ex) {
                System.err.println("Не удалось закэшировать обложку: " + ex.getMessage());
            }
        }

        if (current == null) {
            allBooks.add(b);
        }

        storage.save(allBooks);
        refreshFilterOptions();
        applyFilter();
        booksTable.refresh();
        current = null;
        clearForm();
    }

    private void deleteSelected() {
        Book sel = booksTable.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить книгу \"" + sel.getTitle() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

        allBooks.remove(sel);
        storage.save(allBooks);
        refreshFilterOptions();
        applyFilter();
        current = null;
        clearForm();
    }

    // ================= COVER =================

    private void loadCoverPreview(String url) {
        if (url == null || url.isBlank()) {
            coverView.setImage(null);
            coverPlaceholder.setVisible(true);
            return;
        }
        try {
            Image img = new Image(url, true); // фоновая загрузка
            img.errorProperty().addListener((o, a, isError) -> {
                if (isError) {
                    coverView.setImage(null);
                    coverPlaceholder.setVisible(true);
                }
            });
            img.progressProperty().addListener((o, a, b) -> {
                if (b.doubleValue() >= 1.0 && !img.isError()) {
                    coverView.setImage(img);
                    coverPlaceholder.setVisible(false);
                }
            });
        } catch (Exception ex) {
            coverView.setImage(null);
            coverPlaceholder.setVisible(true);
        }
    }

    // ================= HELPERS =================

    private static int parseIntSafe(String s) {
        if (s == null || s.isBlank()) return 0;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private static List<String> parseTags(String s) {
        if (s == null || s.isBlank()) return new ArrayList<>();
        return Arrays.stream(s.split(","))
                .map(String::trim)
                .filter(x -> !x.isEmpty())
                .collect(Collectors.toList());
    }

    private static LocalDate parseDate(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static String formatDate(LocalDate d) {
        return d == null ? null : d.toString();
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}