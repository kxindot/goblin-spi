package com.kxindot.goblin.spi.util;

import static com.kxindot.goblin.Objects.isEmpty;
import static com.kxindot.goblin.Objects.isNull;
import static com.kxindot.goblin.Objects.newPair;
import static com.kxindot.goblin.Objects.stringFormat;
import static javax.tools.Diagnostic.Kind.NOTE;
import static javax.tools.Diagnostic.Kind.WARNING;

import javax.annotation.processing.Messager;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.tools.Diagnostic.Kind;

import com.kxindot.goblin.map.Pair;

/**
 * 对{@link Messager}的简化使用包装类。
 * 
 * @author ZhaoQingJiang
 */
public class ProcessingMessager {

    private Messager messager;

    public ProcessingMessager(ProcessingEnvironment environment) {
        this.messager = environment.getMessager();
    }
    
    /**
     * 打印INFO级别消息日志。
     * 
     * @param message String
     */
    public void info(String message) {
        message(NOTE, message);
    }

    /**
     * 打印INFO级别消息日志。
     * 
     * @param message String
     * @param element Element
     */
    public void info(String message, Element element) {
    	message(NOTE, message, element);
    }

    /**
     * 打印INFO级别消息日志。
     * 
     * @param format String
     * @param args Object[]
     */
    public void info(String format, Object... args) {
    	message(NOTE, format, args);
    }
    
    /**
     * 打印WARN级别消息日志。
     * 
     * @param message String
     */
    public void warn(String message) {
        message(WARNING, message);
    }
    
    /**
     * 打印WARN级别消息日志。
     * 
     * @param message String
     * @param element Element
     */
    public void warn(String message, Element element) {
    	message(WARNING, message, element);
    }
    
    /**
     * 打印WARN级别消息日志。
     * 
     * @param format String
     * @param args Object[]
     */
    public void warn(String format, Object... args) {
    	message(WARNING, format, args);
    }
    
    /**
     * 打印ERROR级别消息日志。
     * 
     * @param message String
     */
    public void error(String message) {
    	message(WARNING, message);
    }
    
    /**
     * 打印ERROR级别消息日志。
     * 
     * @param message String
     * @param element Element
     */
    public void error(String message, Element element) {
        message(WARNING, message, element);
    }
    
    /**
     * 打印ERROR级别消息日志。
     * 
     * @param format String
     * @param args Object[]
     */
    public void error(String format, Object... args) {
        message(WARNING, format, args);
    }
    
    /**
     * 打印消息日志。
     * 
     * @param kind Kind
     * @param message String
     */
    private void message(Kind kind, String message) {
        messager.printMessage(kind, message);
    }
    
    /**
     * 打印消息日志。
     * 
     * @param kind Kind
     * @param message String
     * @param element Element
     */
    private void message(Kind kind, String message, Element element) {
        if (isNull(element)) {
            info(message);
            return;
        }
        messager.printMessage(kind, message, element);
    }
    
    /**
     * 打印消息日志。
     * 
     * @param kind Kind
     * @param format String
     * @param args Object[]
     */
    private void message(Kind kind, String format, Object... args) {
        Pair<String, Element> pair = format(format, args);
        info(pair.getKey(), pair.getValue());
    }
    
    /**
     * 格式化信息。
     */
    private Pair<String, Element> format(String format, Object... args) {
        if (isEmpty(args)) {
            return newPair(format, null);
        }
        int len = args.length;
        Object last = args[args.length - 1];
        if (Element.class.isInstance(last)) {
            if (len == 1) {
                return newPair(format, Element.class.cast(last));
            }
            Object[] copy = new Object[len - 1];
            System.arraycopy(args, 0, copy, 0, len - 1);
            args = copy;
            return newPair(stringFormat(format, args), Element.class.cast(last));
        }
        return newPair(stringFormat(format, args), null);
    }
    
}
