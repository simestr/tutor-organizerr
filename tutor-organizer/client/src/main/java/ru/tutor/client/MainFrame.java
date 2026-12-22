package ru.tutor.client;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

/** Главное окно: пять вкладок. */
public class MainFrame extends JFrame {

    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame() {
        super("Органайзер репетитора");
        ApiClient api = new ApiClient();

        tabs.addTab("Ученики", new StudentPanel(api));
        tabs.addTab("Темы", new TopicPanel(api));
        tabs.addTab("Занятия", new LessonPanel(api));
        tabs.addTab("Домашние задания", new HomeworkPanel(api));
        tabs.addTab("Оплаты", new PaymentPanel(api));

        // При переключении вкладки данные обновляются, чтобы всегда были свежими
        tabs.addChangeListener(e -> refreshCurrentTab());

        add(tabs);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
    }

    /** Обновить таблицу на открытой вкладке. */
    public void refreshCurrentTab() {
        ((TablePanel<?>) tabs.getSelectedComponent()).refresh();
    }
}
