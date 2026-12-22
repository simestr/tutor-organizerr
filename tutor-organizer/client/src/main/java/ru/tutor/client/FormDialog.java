package ru.tutor.client;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeParseException;

/**
 * Общая заготовка окна с формой: подписи слева, поля справа, кнопки "Сохранить" и "Отмена".
 * Наследник добавляет поля через addField() и описывает, что делать при сохранении (save()).
 */
public abstract class FormDialog extends JDialog {

    private final JPanel form = new JPanel(new GridBagLayout());
    private int row = 0;

    protected FormDialog(Component parent, String title) {
        super(SwingUtilities.getWindowAncestor(parent), title, ModalityType.APPLICATION_MODAL);
    }

    /** Добавить строку формы: подпись и поле ввода. */
    protected void addField(String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.weightx = 0;
        form.add(new JLabel(label), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, c);
    }

    /** Сохранить данные формы (отправить на сервер). Ошибки показываются автоматически. */
    protected abstract void save();

    /** Текст из поля без пробелов по краям. */
    protected static String text(JTextField field) {
        return field.getText().trim();
    }

    /** Собрать окно и показать его. Пока окно открыто, остальная программа ждёт. */
    public void open() {
        JButton saveButton = new JButton("Сохранить");
        JButton cancelButton = new JButton("Отмена");
        saveButton.addActionListener(e -> trySave());
        cancelButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(saveButton);
        buttons.add(cancelButton);

        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveButton);

        pack();
        setMinimumSize(new Dimension(460, getHeight()));
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void trySave() {
        try {
            save();
            dispose(); // окно закрывается, только если сохранение прошло успешно
        } catch (ApiException e) {
            showError(e.getMessage());
        } catch (DateTimeParseException e) {
            showError("Неверный формат даты или времени.\nПример даты: 25.12.2026\nПример даты и времени: 25.12.2026 15:30");
        } catch (NumberFormatException e) {
            showError("В числовое поле введите число (например: 60 или 1500.50).");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
