package com.kxindot.goblin.spi.util;

/**
 * JDK类型系统模型异常。
 * 
 * @author ZhaoQingJiang
 */
class TypeModelException extends RuntimeException {

	private static final long serialVersionUID = -8395994931786789821L;

	public TypeModelException(String message, Throwable cause) {
		super(message, cause);
	}

	public TypeModelException(String message) {
		super(message);
	}

	public TypeModelException(Throwable cause) {
		super(cause);
	}
	
}
