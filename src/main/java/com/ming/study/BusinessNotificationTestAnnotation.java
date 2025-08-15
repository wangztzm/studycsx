package com.ming.study;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
@Documented
public @interface BusinessNotificationTestAnnotation {
    int code();
}
