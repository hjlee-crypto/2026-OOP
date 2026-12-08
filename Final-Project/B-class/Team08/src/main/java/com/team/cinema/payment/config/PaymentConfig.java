package com.team.cinema.payment.config;

import com.team.cinema.payment.repository.InMemoryPaymentRepository;
import com.team.cinema.payment.repository.PaymentRepository;
import com.team.cinema.payment.service.PaymentService;
import com.team.cinema.payment.service.PriceCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Spring의 설정 클래스. 요금 파트의 순수 Java 클래스들을 Spring Bean 으로 등록한다. */
@Configuration
public class PaymentConfig {
    @Bean
    PriceCalculator priceCalculator() { return new PriceCalculator(); }
    @Bean
    PaymentRepository paymentRepository() { return new InMemoryPaymentRepository(); }
    @Bean
    PaymentService paymentService(PaymentRepository repository) {
        return new PaymentService(repository);
    }
}
