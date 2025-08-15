package com.ming.study.aspect;

import com.ming.study.annotation.BusinessNotificationAnnotation;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LogAspect {

    @Pointcut(value = "@annotation(com.ming.study.annotation.BusinessNotificationAnnotation)")
    public void businessNotificationAnnotation() {
    }

    @Before("@annotation(businessNotificationAnnotation)")
    public void doBefore(BusinessNotificationAnnotation businessNotificationAnnotation) {
        System.out.println("===before");
    }

    @After("@annotation(businessNotificationAnnotation)")
    public void doAfter(BusinessNotificationAnnotation businessNotificationAnnotation) {
        System.out.println("===after");
    }

    @AfterReturning("@annotation(businessNotificationAnnotation)")
    public void doAfterReturn(BusinessNotificationAnnotation businessNotificationAnnotation) {
        System.out.println("===afterReturn");
    }

    @Around("@annotation(businessNotificationAnnotation)")
    public void doAround(ProceedingJoinPoint joinPoint, BusinessNotificationAnnotation businessNotificationAnnotation) throws Throwable {

        System.out.println("===around before");
        joinPoint.proceed();
        System.out.println("===around after");
    }

    @AfterThrowing("@annotation(businessNotificationAnnotation)")
    public void doAfterThrowing(BusinessNotificationAnnotation businessNotificationAnnotation) {
        System.out.println("===afterThrowing");
    }
}