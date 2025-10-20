package com.kxindot.goblin.spi;

import com.kxindot.goblin.Reflections;

/**
 * 内置默认SPI服务实例化工厂。
 * 
 * @author ZhaoQingJiang
 */
public class DefaultSpiServiceFactory implements SpiServiceFactory<Object> {
	
	/**
	 * 内置默认SPI服务实例化工厂对象。 
	 */
	public static final SpiServiceFactory<?> INSTANCE = new DefaultSpiServiceFactory();
	
	
	private DefaultSpiServiceFactory() {}
	
	
	@Override
	public Object create(Class<? super Object> type) {
		return Reflections.newInstance(type);
	}
	
}