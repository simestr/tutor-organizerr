package ru.tutor.client;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Общая заготовка вкладки: таблица и кнопки "Добавить / Изменить / Удалить / Обновить".
 * Каждая вкладка (ученики, темы...) наследует этот класс и описывает только то,
 * что у неё отличается: откуда брать данные и как открывать окно редактирования.
 */
public abstract class TablePanel<T> extends JPanel {

    protected final ApiClient api;
    private final DefaultTableModel model;
    private final JTable table;
    private List<T> items = new ArrayList<>();

    protected TablePanel(ApiClient api, String[] columns) {
        this.api = api;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Таблица, в которой нельзя редактировать ячейки прямо на месте
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Кнопки сверху
        JButton addButton = new JButton("Добавить");
        JButton editButton = new JButton("Изменить");
        JButton deleteButton = new JButton("Удалить");
        JButton refreshButton = new JButton("Обновить");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        add(buttons, BorderLayout.NORTH);

        addButton.addActionListener(e -> safely(() -> {
            onAdd();
            reload();
        }));
        editButton.addActionListener(e -> edit());
        deleteButton.addActionListener(e -> delete());
        refreshButton.addActionListener(e -> refresh());

        // Двойной щелчок по строке — тоже "Изменить"
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    edit();
                }
            }
        });
    }

    // ---- то, что должна описать каждая вкладка ----

    /** Загрузить список с сервера. */
    protected abstract List<T> loadItems();

    /** Превратить объект в строку таблицы. */
    protected abstract Object[] toRow(T item);

    /** Открыть окно добавления. */
    protected abstract void onAdd();

    /** Открыть окно изменения выбранной записи. */
    protected abstract void onEdit(T item);

    /** Удалить запись на сервере. */
    protected abstract void onDelete(T item);

    // ---- общая работа ----

    /** Перезагрузить данные и показать их в таблице. */
    public void refresh() {
        safely(this::reload);
    }

    private void reload() {
        items = loadItems();
        model.setRowCount(0);
        for (T item : items) {
            model.addRow(toRow(item));
        }
    }

    private void edit() {
        T item = selectedItem();
        if (item != null) {
            safely(() -> {
                onEdit(item);
                reload();
            });
        }
    }

    private void delete() {
        T item = selectedItem();
        if (item == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Удалить выбранную запись?", "Подтверждение",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            safely(() -> {
                onDelete(item);
                reload();
            });
        }
    }

    /** Возвращает выбранную запись или показывает подсказку, если ничего не выбрано. */
    private T selectedItem() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Сначала выберите строку в таблице.", "Внимание",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return items.get(row);
    }

    /** Выполняет действие; если сервер вернул ошибку — показывает её в окне. */
    private void safely(Runnable action) {
        try {
            action.run();
        } catch (ApiException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}
