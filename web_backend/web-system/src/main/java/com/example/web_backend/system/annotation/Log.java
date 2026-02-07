package com.example.web_backend.system.annotation;

import java.lang.annotation.*;

@Target({ ElementType.PARAMETER, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    String title() default "";

    BusinessType businessType() default BusinessType.OTHER;

    OperatorType operatorType() default OperatorType.MANAGE;

    boolean isSaveRequestData() default true;

    boolean isSaveResponseData() default true;

    public enum BusinessType {
        OTHER,
        INSERT,
        UPDATE,
        DELETE,
        GRANT,
        EXPORT,
        IMPORT,
        FORCE,
        GENCODE,
        CLEAN,
    }

    public enum OperatorType {
        OTHER,
        MANAGE,
        MOBILE,
    }
}
