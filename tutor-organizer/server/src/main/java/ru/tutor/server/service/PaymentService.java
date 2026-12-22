package ru.tutor.server.service;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.tutor.common.LessonDto;
import ru.tutor.common.LessonStatus;
import ru.tutor.common.PaymentDto;
import ru.tutor.server.entity.Lesson;
import ru.tutor.server.entity.Payment;
import ru.tutor.server.exception.BusinessException;
import ru.tutor.server.repository.LessonRepository;
import ru.tutor.server.repository.PaymentRepository;

import java.math.BigDecimal;
import java.util.List;

/** Логика работы с оплатами. */
@Service
public class PaymentService {

    private final PaymentRepository payments;
    private final LessonRepository lessons;

    public PaymentService(PaymentRepository payments, LessonRepository lessons) {
        this.payments = payments;
        this.lessons = lessons;
    }

    public List<PaymentDto> findAll() {
        return payments.findAll(Sort.by("paymentDate")).stream().map(this::toDto).toList();
    }

    public PaymentDto create(PaymentDto dto) {
        return save(new Payment(), dto);
    }

    public PaymentDto update(Long id, PaymentDto dto) {
        Payment payment = payments.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Оплата не найдена."));
        return save(payment, dto);
    }

    public void delete(Long id) {
        if (!payments.existsById(id)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Оплата не найдена.");
        }
        payments.deleteById(id);
    }

    private PaymentDto save(Payment payment, PaymentDto dto) {
        if (dto.lessonId() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Выберите занятие.");
        }
        if (dto.amount() == null || dto.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Сумма оплаты должна быть больше нуля.");
        }
        if (dto.paymentDate() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Укажите дату оплаты.");
        }
        if (dto.method() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Выберите способ оплаты.");
        }
        Lesson lesson = lessons.findById(dto.lessonId())
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Занятие не найдено."));

        // Правило: на отменённое занятие оплату создавать нельзя
        if (lesson.getStatus() == LessonStatus.CANCELLED) {
            throw new BusinessException(HttpStatus.CONFLICT, "Нельзя создать оплату на отменённое занятие.");
        }

        payment.setLesson(lesson);
        payment.setAmount(dto.amount());
        payment.setPaymentDate(dto.paymentDate());
        payment.setMethod(dto.method());
        return toDto(payments.save(payment));
    }

    private PaymentDto toDto(Payment p) {
        Lesson l = p.getLesson();
        String info = LessonDto.describe(l.getDateTime(), l.getStudent().getFullName(), l.getTopic().getTitle());
        return new PaymentDto(p.getId(), l.getId(), info, p.getAmount(), p.getPaymentDate(), p.getMethod());
    }
}
