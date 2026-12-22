package ru.tutor.client;

import ru.tutor.common.LessonDto;
import ru.tutor.common.PaymentDto;
import ru.tutor.common.PaymentMethod;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Окно добавления / изменения оплаты. */
public class PaymentDialog extends FormDialog {

    private final ApiClient api;
    private final PaymentDto payment;

    private final JComboBox<LessonDto> lessonBox;
    private final JTextField amountField = new JTextField(15);
    private final JTextField dateField = new JTextField();
    private final JComboBox<PaymentMethod> methodBox = new JComboBox<>(PaymentMethod.values());

    public PaymentDialog(Component parent, ApiClient api, PaymentDto payment) {
        super(parent, payment == null ? "Новая оплата" : "Редактирование оплаты");
        this.api = api;
        this.payment = payment;

        List<LessonDto> lessons = api.getList("/api/lessons", LessonDto.class);
        lessonBox = new JComboBox<>(lessons.toArray(new LessonDto[0]));

        addField("Занятие *", lessonBox);
        addField("Сумма, ₽ *", amountField);
        addField("Дата оплаты * (дд.мм.гггг)", dateField);
        addField("Способ оплаты", methodBox);

        if (payment != null) {
            for (LessonDto l : lessons) {
                if (l.id().equals(payment.lessonId())) {
                    lessonBox.setSelectedItem(l);
                }
            }
            amountField.setText(payment.amount().toPlainString());
            dateField.setText(payment.paymentDate().format(Formats.DATE));
            methodBox.setSelectedItem(payment.method());
        } else {
            dateField.setText(LocalDate.now().format(Formats.DATE));
            methodBox.setSelectedItem(PaymentMethod.TRANSFER);
        }
    }

    @Override
    protected void save() {
        LessonDto lesson = (LessonDto) lessonBox.getSelectedItem();
        if (lesson == null) {
            throw new ApiException("Сначала добавьте занятие на вкладке «Занятия».");
        }
        BigDecimal amount = new BigDecimal(text(amountField).replace(',', '.'));
        LocalDate date = LocalDate.parse(text(dateField), Formats.DATE);

        Long id = payment == null ? null : payment.id();
        PaymentDto dto = new PaymentDto(id, lesson.id(), null, amount, date,
                (PaymentMethod) methodBox.getSelectedItem());
        if (id == null) {
            api.create("/api/payments", dto);
        } else {
            api.update("/api/payments", id, dto);
        }
    }
}
