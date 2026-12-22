package ru.tutor.common;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Данные оплаты. lessonInfo — готовое описание занятия для таблицы. */
public record PaymentDto(Long id, Long lessonId, String lessonInfo, BigDecimal amount,
                         LocalDate paymentDate, PaymentMethod method) {
}
