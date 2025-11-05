package com.kxindot.goblin.spi;

/**
 * SPI服务元信息。
 * 
 * @author ZhaoQingJiang
 */
class SPIServiceMetadata {
	
	private String name;
	private String factory;
	
	SPIServiceMetadata(String name) {
		this.name = name;
	}
	
	public SPIServiceMetadata(String name, String factory) {
		this.name = name;
		this.factory = factory;
	}

	/**
	 * @return String
	 */
	public String getName() {
		return name;
	}

	/**
	 * @return String
	 */
	public String getFactory() {
		return factory;
	}
	
	/**
	 * @param factory String
	 */
	public void setFactory(String factory) {
		this.factory = factory;
	}
	
	@Override
	public int hashCode() {
		return name.hashCode();
	}
	
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("SPIServiceMetadata [name=").append(name).append(", factory=").append(factory).append("]");
		return builder.toString();
	}
	
}