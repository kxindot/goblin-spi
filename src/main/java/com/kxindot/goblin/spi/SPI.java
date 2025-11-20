package com.kxindot.goblin.spi;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.CLASS;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * SPI接口或类注解。标注在作为SPI的接口或类上。
 * 
 * @author ZhaoQingJiang
 */
@Documented
@Target(TYPE)
@Retention(CLASS)
public @interface SPI {

	
	
}
