package com.stella.resume.parser;

import java.io.InputStream;

/**
 * 文档解析器接口。
 *
 * <p>用「策略模式」：每种文件格式一个实现，工厂按扩展名挑一个。
 * 以后要支持 Markdown / HTML，只需要加一个实现类，不用改上传逻辑。
 */
public interface DocumentParser {

    /** 支持的文件扩展名（小写，不带点） */
    String extension();

    /** 把文件流解析成纯文本 */
    String parse(InputStream inputStream) throws Exception;
}
