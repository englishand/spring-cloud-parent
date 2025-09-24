package org.example.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)// 该注解可以作用在方法上
@Retention(RetentionPolicy.RUNTIME)// 注解在运行时有效
@Documented
public @interface MqCacheListener {

    String value() default "";
}
