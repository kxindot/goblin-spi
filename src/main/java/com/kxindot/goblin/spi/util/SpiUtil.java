package com.kxindot.goblin.spi.util;

import javax.annotation.processing.ProcessingEnvironment;

/**
 * SPI便捷工具集。
 * 
 * @author ZhaoQingJiang
 */
public final class SpiUtil {
	
	/**
	 * 创建消息日志对象。
	 * 
	 * @param environment ProcessingEnvironment
	 * @return ProcessingMessager
	 */
	public static ProcessingMessager createMessager(ProcessingEnvironment environment) {
		return new ProcessingMessager(environment.getMessager());
	}
	
	
}
