package ru.tutor.client;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Точка запуска клиента. */
public class ClientApp {
    public static void main(String[] args) {
        // Всё, что связано с окнами, в Swing выполняется в специальном потоке
        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup(); // современный внешний вид

            // Русские надписи на стандартных кнопках диалогов
            UIManager.put("OptionPane.yesButtonText", "Да");
            UIManager.put("OptionPane.noButtonText", "Нет");
            UIManager.put("OptionPane.okButtonText", "ОК");
            UIManager.put("OptionPane.cancelButtonText", "Отмена");

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            frame.refreshCurrentTab(); // сразу загружаем первую вкладку
        });
    }
}
