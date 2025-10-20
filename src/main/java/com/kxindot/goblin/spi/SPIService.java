package com.kxindot.goblin.spi;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.SOURCE;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * SPI注解，标注在实现SPI服务的实现类上。
 * 标注此注解后实现类将自动生成SPI注册文件。
 * 
 * @author ZhaoQingJiang
 */
@Documented
@Target(TYPE)
@Retention(SOURCE)
public @interface SPIService {

	/**
	 * SPI服务类型列表。
	 * 
	 * @return Class<?>[] 
	 */
	Class<?>[] value() default {};
	
	/**
	 * SPI服务实例化工厂类型。
	 * 
	 * @return {@code Class<? extends SpiFactory>}
	 */
	Class<? extends SpiServiceFactory<?>> factory() default DefaultSpiServiceFactory.class;
	
}
