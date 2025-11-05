package com.kxindot.goblin.spi;

/**
 * 注册SPI服务异常。
 * 
 * @author ZhaoQingJiang
 */
class SPIServiceRegisterException extends RuntimeException {

	private static final long serialVersionUID = -8040229181415984450L;

	SPIServiceRegisterException(String message, Throwable cause) {
		super(message, cause);
	}

	SPIServiceRegisterException(String message) {
		super(message);
	}

	SPIServiceRegisterException(Throwable cause) {
		super(cause);
	}
	
}
