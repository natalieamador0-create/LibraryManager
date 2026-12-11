package com.library.ui;

import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private static final String[] ITEM_TYPES = {"Book", "Magazine"};
    private static final String[] GENRES = {
            "Fiction", "Non-Fiction", "Science", "Technology", "History", "Biography", "Fantasy"
    };

    private final Library library;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JComboBox<String> typeComboBox;
    private final JTextField titleField;
    private final JTextField yearField;
    private final JTextField authorField;
    private final JComboBox<String> genreComboBox;
    private final JTextField issueField;
    private final JTextField searchField;

    private final JButton addButton;
    private final JButton editButton;
    private final JButton deleteButton;
    private final JButton borrowReturnButton;
    private final JButton searchButton;
    private final JButton clearSearchButton;

    public MainFrame() {
        this.library = new Library();

        setTitle("Personal Library Manager");
        setSize(880, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        String[] columns = {"ID", "Type", "Title", "Author / Issue", "Year", "Genre", "Status"};
        this.tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        this.table = new JTable(tableModel);
        this.table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.table.setAutoCreateRowSorter(true);

        this.typeComboBox = new JComboBox<>(ITEM_TYPES);
        this.titleField = new JTextField(15);
        this.yearField = new JTextField(8);
        this.authorField = new JTextField(15);
        this.genreComboBox = new JComboBox<>(GENRES);
        this.issueField = new JTextField(8);
        this.searchField = new JTextField(18);

        this.addButton = new JButton("Add Item");
        this.editButton = new JButton("Edit Selected");
        this.deleteButton = new JButton("Delete Selected");
        this.borrowReturnButton = new JButton("Borrow / Return");
        this.searchButton = new JButton("Search");
        this.clearSearchButton = new JButton("Clear");

        buildLayout();
        updateFormFieldsByType();
        attachListeners();
        refreshTable(library.getAllItems());
    }

    private void buildLayout() {
        JPanel topContainer = new JPanel(new BorderLayout(5, 5));
        topContainer.setBorder(BorderFactory.createEmptyBorder(8, 10, 0, 10));

        JPanel formPanel = new JPanel(new GridLayout(2, 6, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Item Form"));

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeComboBox);
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Year:"));
        formPanel.add(yearField);

        formPanel.add(new JLabel("Author:"));
        formPanel.add(authorField);
        formPanel.add(new JLabel("Genre:"));
        formPanel.add(genreComboBox);
        formPanel.add(new JLabel("Issue #:"));
        formPanel.add(issueField);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.add(new JLabel("Search (Title / Author / ID):"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);

        topContainer.add(formPanel, BorderLayout.CENTER);
        topContainer.add(searchPanel, BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(borrowReturnButton);

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void updateFormFieldsByType() {
        boolean isBook = "Book".equals(typeComboBox.getSelectedItem());

        authorField.setEnabled(isBook);
        genreComboBox.setEnabled(isBook);
        issueField.setEnabled(!isBook);

        if (!isBook) {
            authorField.setText("");
        } else {
            issueField.setText("");
        }
    }

    private void attachListeners() {
        typeComboBox.addActionListener(e -> updateFormFieldsByType());
        addButton.addActionListener(e -> handleAddItem());
        editButton.addActionListener(e -> handleEditItem());
        deleteButton.addActionListener(e -> handleDeleteItem());
        borrowReturnButton.addActionListener(e -> handleBorrowOrReturn());
        searchButton.addActionListener(e -> refreshTable(library.search(searchField.getText())));
        clearSearchButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable(library.getAllItems());
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int modelRow = getSelectedModelRow();
                    if (modelRow != -1) {
                        String id = tableModel.getValueAt(modelRow, 0).toString();
                        LibraryItem item = library.findById(id);
                        if (item != null) {
                            JOptionPane.showMessageDialog(
                                    MainFrame.this,
                                    item.getDetails(),
                                    "Item Details",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                        }
                    }
                }
            }
        });
    }

    private int parsePositiveInt(String rawValue, String fieldLabel) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldLabel + " cannot be empty.");
        }
        try {
            return Integer.parseInt(rawValue.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldLabel + " must be a valid whole number.");
        }
    }

    private void handleAddItem() {
        try {
            String selectedType = (String) typeComboBox.getSelectedItem();
            String title = titleField.getText();
            int year = parsePositiveInt(yearField.getText(), "Year");
            String id = library.generateNextId();

            LibraryItem newItem;
            if ("Magazine".equals(selectedType)) {
                int issueNumber = parsePositiveInt(issueField.getText(), "Issue number");
                newItem = new Magazine(id, title, year, issueNumber);
            } else {
                String author = authorField.getText();
                String genre = (String) genreComboBox.getSelectedItem();
                newItem = new Book(id, title, year, author, genre);
            }

            library.addItem(newItem);
            refreshTable(library.getAllItems());
            clearForm();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleEditItem() {
        int selectedRow = getSelectedModelRow();
        if (selectedRow == -1) {
            showError("Please select a row to edit.");
            return;
        }

        String id = tableModel.getValueAt(selectedRow, 0).toString();
        LibraryItem existing = library.findById(id);
        if (existing == null) {
            showError("Selected item was not found.");
            return;
        }

        if (existing instanceof Book) {
            editBookDialog((Book) existing);
        } else if (existing instanceof Magazine) {
            editMagazineDialog((Magazine) existing);
        }
    }

    private void editBookDialog(Book book) {
        JTextField editTitleField = new JTextField(book.getTitle());
        JTextField editAuthorField = new JTextField(book.getAuthor());
        JTextField editYearField = new JTextField(String.valueOf(book.getYear()));
        JComboBox<String> editGenreBox = new JComboBox<>(GENRES);
        editGenreBox.setSelectedItem(book.getGenre());

        JPanel panel = new JPanel(new GridLayout(4, 2, 6, 6));
        panel.add(new JLabel("Title:"));
        panel.add(editTitleField);
        panel.add(new JLabel("Author:"));
        panel.add(editAuthorField);
        panel.add(new JLabel("Year:"));
        panel.add(editYearField);
        panel.add(new JLabel("Genre:"));
        panel.add(editGenreBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Edit Book (" + book.getId() + ")",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                int updatedYear = parsePositiveInt(editYearField.getText(), "Year");
                library.updateBook(
                        book.getId(),
                        editTitleField.getText(),
                        editAuthorField.getText(),
                        updatedYear,
                        (String) editGenreBox.getSelectedItem()
                );
                refreshTable(library.getAllItems());
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editMagazineDialog(Magazine magazine) {
        JTextField editTitleField = new JTextField(magazine.getTitle());
        JTextField editIssueField = new JTextField(String.valueOf(magazine.getIssueNumber()));
        JTextField editYearField = new JTextField(String.valueOf(magazine.getYear()));

        JPanel panel = new JPanel(new GridLayout(3, 2, 6, 6));
        panel.add(new JLabel("Title:"));
        panel.add(editTitleField);
        panel.add(new JLabel("Issue #:"));
        panel.add(editIssueField);
        panel.add(new JLabel("Year:"));
        panel.add(editYearField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Edit Magazine (" + magazine.getId() + ")",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                int updatedIssue = parsePositiveInt(editIssueField.getText(), "Issue number");
                int updatedYear = parsePositiveInt(editYearField.getText(), "Year");
                library.updateMagazine(
                        magazine.getId(),
                        editTitleField.getText(),
                        updatedYear,
                        updatedIssue
                );
                refreshTable(library.getAllItems());
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleDeleteItem() {
        int selectedRow = getSelectedModelRow();
        if (selectedRow == -1) {
            showError("Please select a row to delete.");
            return;
        }

        String id = tableModel.getValueAt(selectedRow, 0).toString();
        String title = tableModel.getValueAt(selectedRow, 2).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \"" + title + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            library.removeItemById(id);
            refreshTable(library.getAllItems());
        }
    }

    private void handleBorrowOrReturn() {
        int selectedRow = getSelectedModelRow();
        if (selectedRow == -1) {
            showError("Please select an item first.");
            return;
        }

        String id = tableModel.getValueAt(selectedRow, 0).toString();
        LibraryItem item = library.findById(id);
        if (!(item instanceof Borrowable)) {
            showError("This item cannot be borrowed or returned.");
            return;
        }

        Borrowable borrowable = (Borrowable) item;
        try {
            if (borrowable.isBorrowed()) {
                borrowable.returnItem();
                JOptionPane.showMessageDialog(this, "Item marked as Available.");
            } else {
                String borrower = JOptionPane.showInputDialog(this, "Enter borrower's name:");
                if (borrower == null) {
                    return;
                }
                borrowable.borrow(borrower);
                JOptionPane.showMessageDialog(this, "Item marked as Borrowed.");
            }
            refreshTable(library.getAllItems());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private int getSelectedModelRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            return -1;
        }
        return table.convertRowIndexToModel(viewRow);
    }

    private void refreshTable(List<LibraryItem> itemsToShow) {
        tableModel.setRowCount(0);
        for (LibraryItem item : itemsToShow) {
            String type = "Item";
            String authorOrIssue = "N/A";
            String genre = "N/A";
            String status = "Available";

            if (item instanceof Book) {
                Book book = (Book) item;
                type = "Book";
                authorOrIssue = book.getAuthor();
                genre = book.getGenre();
                status = book.isBorrowed() ? "Borrowed (" + book.getBorrowerName() + ")" : "Available";
            } else if (item instanceof Magazine) {
                Magazine mag = (Magazine) item;
                type = "Magazine";
                authorOrIssue = "Issue #" + mag.getIssueNumber();
                genre = "N/A";
                status = mag.isBorrowed() ? "Borrowed (" + mag.getBorrowerName() + ")" : "Available";
            }

            tableModel.addRow(new Object[]{
                    item.getId(),
                    type,
                    item.getTitle(),
                    authorOrIssue,
                    item.getYear(),
                    genre,
                    status
            });
        }
    }

    private void clearForm() {
        titleField.setText("");
        yearField.setText("");
        authorField.setText("");
        genreComboBox.setSelectedIndex(0);
        issueField.setText("");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }
}