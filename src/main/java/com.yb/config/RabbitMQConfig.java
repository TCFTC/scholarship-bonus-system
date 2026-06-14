package com.yb.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_STUDENT_TO_COUNSELOR = "queue.student.to.counselor";
    public static final String QUEUE_COUNSELOR_TO_ACADEMIC = "queue.counselor.to.academic";
    public static final String QUEUE_FINAL_AUDIT_TO_STUDENT = "queue.final.audit.to.student";
    public static final String QUEUE_COUNSELOR_REVIEW_TO_STUDENT = "queue.counselor.review.to.student";
    public static final String QUEUE_ACADEMIC_REVIEW_TO_STUDENT = "queue.academic.review.to.student";
    public static final String EXCHANGE_APPLICATION = "exchange.application";
    public static final String ROUTING_KEY_STUDENT_TO_COUNSELOR = "routing.student.to.counselor";
    public static final String ROUTING_KEY_COUNSELOR_TO_ACADEMIC = "routing.counselor.to.academic";
    public static final String ROUTING_KEY_FINAL_AUDIT_TO_STUDENT = "routing.final.audit.to.student";
    public static final String ROUTING_KEY_COUNSELOR_REVIEW_TO_STUDENT = "routing.counselor.review.to.student";
    public static final String ROUTING_KEY_ACADEMIC_REVIEW_TO_STUDENT = "routing.academic.review.to.student";

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            SimpleRabbitListenerContainerFactoryConfigurer configurer) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        SimpleMessageConverter converter = new SimpleMessageConverter();
        converter.addAllowedListPatterns("*");
        factory.setMessageConverter(converter);
        return factory;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        SimpleMessageConverter converter = new SimpleMessageConverter();
        converter.addAllowedListPatterns("*");
        template.setMessageConverter(converter);
        return template;
    }

    @Bean
    public DirectExchange applicationExchange() {
        return new DirectExchange(EXCHANGE_APPLICATION, true, false);
    }

    @Bean
    public Queue studentToCounselorQueue() {
        return new Queue(QUEUE_STUDENT_TO_COUNSELOR, true);
    }

    @Bean
    public Queue counselorToAcademicQueue() {
        return new Queue(QUEUE_COUNSELOR_TO_ACADEMIC, true);
    }

    @Bean
    public Binding bindingStudentToCounselor() {
        return BindingBuilder.bind(studentToCounselorQueue())
                .to(applicationExchange())
                .with(ROUTING_KEY_STUDENT_TO_COUNSELOR);
    }

    @Bean
    public Binding bindingCounselorToAcademic() {
        return BindingBuilder.bind(counselorToAcademicQueue())
                .to(applicationExchange())
                .with(ROUTING_KEY_COUNSELOR_TO_ACADEMIC);
    }

    @Bean
    public Queue finalAuditToStudentQueue() {
        return new Queue(QUEUE_FINAL_AUDIT_TO_STUDENT, true);
    }

    @Bean
    public Binding bindingFinalAuditToStudent() {
        return BindingBuilder.bind(finalAuditToStudentQueue())
                .to(applicationExchange())
                .with(ROUTING_KEY_FINAL_AUDIT_TO_STUDENT);
    }

    @Bean
    public Queue counselorReviewToStudentQueue() {
        return new Queue(QUEUE_COUNSELOR_REVIEW_TO_STUDENT, true);
    }

    @Bean
    public Binding bindingCounselorReviewToStudent() {
        return BindingBuilder.bind(counselorReviewToStudentQueue())
                .to(applicationExchange())
                .with(ROUTING_KEY_COUNSELOR_REVIEW_TO_STUDENT);
    }

    @Bean
    public Queue academicReviewToStudentQueue() {
        return new Queue(QUEUE_ACADEMIC_REVIEW_TO_STUDENT, true);
    }

    @Bean
    public Binding bindingAcademicReviewToStudent() {
        return BindingBuilder.bind(academicReviewToStudentQueue())
                .to(applicationExchange())
                .with(ROUTING_KEY_ACADEMIC_REVIEW_TO_STUDENT);
    }
}
