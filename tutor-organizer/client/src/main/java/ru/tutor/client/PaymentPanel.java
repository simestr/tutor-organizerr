package ru.tutor.client;

import ru.tutor.common.PaymentDto;

import java.util.List;

/** Вкладка «Оплаты»: таблица и кнопки. */
public class PaymentPanel extends TablePanel<PaymentDto> {

    public PaymentPanel(ApiClient api) {
        super(api, new String[]{"Занятие", "Сумма", "Дата оплаты", "Способ"});
    }

    @Override
    protected List<PaymentDto> loadItems() {
        return api.getList("/api/payments", PaymentDto.class);
    }

    @Override
    protected Object[] toRow(PaymentDto item) {
        return new Object[]{item.lessonInfo(), item.amount().toPlainString() + " ₽", item.paymentDate().format(Formats.DATE), item.method()};
    }

    @Override
    protected void onAdd() {
        new PaymentDialog(this, api, null).open();
    }

    @Override
    protected void onEdit(PaymentDto item) {
        new PaymentDialog(this, api, item).open();
    }

    @Override
    protected void onDelete(PaymentDto item) {
        api.delete("/api/payments", item.id());
    }
}
