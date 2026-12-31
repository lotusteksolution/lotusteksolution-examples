package com.lotusteksolution.typeannotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Retention(RetentionPolicy.RUNTIME) // without this, reflection never sees it
@Target(ElementType.TYPE_USE)       // allowed wherever a type is used
public @interface NonNull {
}
