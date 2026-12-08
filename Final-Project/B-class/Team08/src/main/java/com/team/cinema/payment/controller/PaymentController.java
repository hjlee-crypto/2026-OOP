package com.team.cinema.payment.controller;

import com.team.cinema.payment.domain.FareBreakdown;
import com.team.cinema.payment.domain.Payment;
import com.team.cinema.payment.method.PaymentMethodFactory;
import com.team.cinema.payment.service.ReservationPaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** REST API 요청을 처리하는 컨트롤러 클래스 */
@RestController
/** 공통 URL 경로. {reservationId} 에는 예약 ID가 들어감. */
@RequestMapping("/api/reservations/{reservationId}")
public class PaymentController {
    private final ReservationPaymentService service;

    private final PaymentMethodFactory methodFactory;

    public PaymentController(ReservationPaymentService service, PaymentMethodFactory methodFactory) {
        this.service = service;
        this.methodFactory = methodFactory;
    }

    /** 결제 요청. 본문이 없으면 카드 일시불 */
    public record PaymentRequest(String method, int installmentMonths) {}

    /** 요금 조회 결과를 클라이언트에 전달하기 위한 DTO */
    public record FareResponse(int adultTotal, int youthTotal, int seatSurcharge, int totalPrice) {}
    /** 결제 결과를 클라이언트에 전달하기 위한 DTO */
    public record PaymentResponse(Long paymentId, int amount, String status, String method) {
        static PaymentResponse from(Payment p) { return new PaymentResponse(p.getId(), p.getAmount(), p.getStatus().name(), p.getMethodName()); }
    }

    @GetMapping("/fare") /** 조회 요청 처리, 요청 URL: /api/reservations/{reservationId}/fare */
    public FareResponse fare(@PathVariable Long reservationId) {
        FareBreakdown f = service.quote(reservationId);
        return new FareResponse(f.getAdultTotal(), f.getYouthTotal(), f.getSeatSurcharge(), f.getTotalPrice());
    }

    @PostMapping("/payment") /** 결제 진행. 취소(환불)는 DELETE /api/reservations/{reservationId} 로 한다. */
    public ResponseEntity<PaymentResponse> pay(@PathVariable Long reservationId,
                                               @RequestBody(required = false) PaymentRequest req) {
        var method = req == null ? methodFactory.create("CARD", 0)
                                 : methodFactory.create(req.method(), req.installmentMonths());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PaymentResponse.from(service.pay(reservationId, method)));
    }
}
