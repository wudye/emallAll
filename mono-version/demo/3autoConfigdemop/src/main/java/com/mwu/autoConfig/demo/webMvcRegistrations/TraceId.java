package com.mwu.autoConfig.demo.webMvcRegistrations;



import java.lang.annotation.*;

@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TraceId {
}
