package com.kxindot.goblin.spi;

import com.kxindot.goblin.Reflections;

/**
 * 内置默认SPI服务实例化工厂。
 * 
 * @author ZhaoQingJiang
 */
class DefaultSPIServiceFactory implements SPIServiceFactory<Object> {
	
	/**
	 * 内置默认SPI服务实例化工厂对象。 
	 */
	public static final SPIServiceFactory<?> INSTANCE = new DefaultSPIServiceFactory();
	
	
	private DefaultSPIServiceFactory() {}
	
	
	@Override
	public Object create(Class<? super Object> type) {
		return Reflections.newInstance(type);
	}
	
}