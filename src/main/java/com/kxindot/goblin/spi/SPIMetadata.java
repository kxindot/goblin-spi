package com.kxindot.goblin.spi;

import static com.kxindot.goblin.Objects.isEqual;
import static com.kxindot.goblin.Objects.isNull;

import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * SPI元信息。
 * 
 * @author ZhaoQingJiang
 */
class SPIMetadata implements Iterable<Entry<String, Set<SPIServiceMetadata>>> {
	
	private Map<String, Set<SPIServiceMetadata>> services;
	
	SPIMetadata() {
		this.services = new TreeMap<>();
	}
	
	/**
	 * 元信息是否为空。
	 * 
	 * @return boolean
	 */
	public boolean isEmpty() {
		return services.isEmpty();
	}
	
	/**
	 * 指定的service信息是否存在。
	 * 
	 * @param service SPIServiceMetadata
	 * @return boolean
	 */
	public boolean contains(SPIServiceMetadata service) {
		if (services.isEmpty()) {
			return false;
		}
		return services.values().stream().flatMap(Set::stream)
				.filter(e -> isEqual(e.getName(), service.getName())).findFirst().isPresent();
	}
	
	/**
	 * 设置SPI元信息。
	 * 
	 * @param spi String
	 * @param service SPIServiceMetadata
	 */
	public void set(String spi, SPIServiceMetadata service) {
		Set<SPIServiceMetadata> list = services.get(spi);
		if (isNull(list)) {
			list = new TreeSet<>((s1, s2) -> s1.getName().compareTo(s2.getName()));
			services.put(spi, list);
		}
		list.add(service);
	}
	
	@Override
	public Iterator<Entry<String, Set<SPIServiceMetadata>>> iterator() {
		return services.entrySet().iterator();
	}
	
}