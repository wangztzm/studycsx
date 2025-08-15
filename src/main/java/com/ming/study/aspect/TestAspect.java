package com.ming.study.aspect;

import com.ming.study.annotation.BusinessNotificationAnnotation;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Component
public class TestAspect {

    @Pointcut(value = "@annotation(com.ming.study.annotation.BusinessNotificationTestAnnotation)")
    public void businessNotificationTestAnnotation() {
    }

    @Before("@annotation(businessNotificationTestAnnotation)")
    public void doBefore(BusinessNotificationAnnotation businessNotificationTestAnnotation) {
        System.out.println("===test before");
    }

    @After("@annotation(businessNotificationTestAnnotation)")
    public void doAfter(BusinessNotificationAnnotation businessNotificationTestAnnotation) {
        System.out.println("===test after");
    }

    @AfterReturning("@annotation(businessNotificationTestAnnotation)")
    public void doAfterReturn(BusinessNotificationAnnotation businessNotificationTestAnnotation) {
        System.out.println("===test afterReturn");
    }

    @Around("@annotation(businessNotificationTestAnnotation)")
    public void doAround(ProceedingJoinPoint joinPoint, BusinessNotificationAnnotation businessNotificationTestAnnotation) throws Throwable {

        System.out.println("===test around before");
        joinPoint.proceed();
        System.out.println("===test around after");
    }

    @AfterThrowing("@annotation(businessNotificationTestAnnotation)")
    public void doAfterThrowing(BusinessNotificationAnnotation businessNotificationTestAnnotation) {
        System.out.println("===test afterThrowing");
    }
}