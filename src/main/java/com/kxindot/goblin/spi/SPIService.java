package com.kxindot.goblin.spi;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.CLASS;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * SPI服务注解，标注在实现SPI接口或类的实现类上。
 * 标注此注解后实现类将自动生成SPI注册文件。
 * 
 * @author ZhaoQingJiang
 */
@Documented
@Target(TYPE)
@Retention(CLASS)
public @interface SPIService {

	/**
	 * SPI服务类型列表。
	 * 
	 * @return Class<?>[] 
	 */
	Class<?>[] value() default {};
	
	/**
	 * SPI服务实例化工厂类型。<br>
	 * <b>注意：此属性1.0.0版本并未实现，预计1.0.1版本实现此功能。</b>
	 * 
	 * @return {@code Class<? extends SpiFactory>}
	 */
	Class<? extends SPIServiceFactory<?>> factory() default DefaultSPIServiceFactory.class;
	
}
