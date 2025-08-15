package com.ming.study.annotation;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
@Documented
public @interface BusinessNotificationTestAnnotation {
    int code();
}
