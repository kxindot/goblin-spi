package com.kxindot.goblin.spi;

/**
 * SPI服务实例化工厂接口。
 * 
 * @author ZhaoQingJiang
 */
public interface SPIServiceFactory<T> {

	/**
	 * 创建SPI服务实例。
	 * 
	 * @param type SPI服务实现类型
	 * @return T SPI服务实例
	 */
	T create(Class<? super T> type);
	
}
