package ru.sfedu.engine.readers;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import ru.sfedu.engine.Constants;
import ru.sfedu.engine.util.PathUtil;

/**
 * Утилита чтения переменных окружения из файлов формата .xml.
 */
public class XmlReader {

    private static final Logger log = LogManager.getLogger(XmlReader.class);

    private static Document loadDocument(String defaultPath) throws Exception {
        String path = System.getProperty(Constants.CONFIG_PATH_XML, defaultPath);
        try (InputStream is = PathUtil.openResourceOrFile(path)) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            return builder.parse(is);
        }
    }

    /**
     * Возвращает строковое значение XML-тега по имени.
     *
     * @param key имя тега
     * @param defaultPath путь к файлу по умолчанию
     * @return текстовое значение или пустая строка, если тег не найден
     */
    public static String getProperty(String key, String defaultPath) {
        try {
            if (key == null || key.isBlank()) {
                log.error("XmlReader[0]: Key is null or blank");
                return "";
            }
            Document doc = loadDocument(defaultPath);
            NodeList nodes = doc.getElementsByTagName(key);
            if (nodes.getLength() > 0) {
                String value = nodes.item(0).getTextContent().trim();
                log.debug("XmlReader[1]: Loaded key={} from XML", key);
                return value;
            }
            log.warn("XmlReader[2]: Tag {} not found in XML", key);
            return "";
        } catch (Exception e) {
            log.error("XmlReader[3]: Error reading XML key={}: {}", key, e.getMessage());
            return "";
        }
    }

    /**
     * Возвращает список строковых элементов (дочерние теги item) внутри указанного тега.
     *
     * @param key имя родительского тега списка
     * @param defaultPath путь к файлу по умолчанию
     * @return список строк или пустой список при отсутствии тега
     */
    public static List<String> getList(String key, String defaultPath) {
        try {
            if (key == null || key.isBlank()) {
                log.error("XmlReader[4]: Key is null or blank");
                return Collections.emptyList();
            }
            Document doc = loadDocument(defaultPath);
            NodeList parents = doc.getElementsByTagName(key);
            if (parents.getLength() == 0) {
                log.warn("XmlReader[5]: List tag {} not found", key);
                return Collections.emptyList();
            }
            Element parent = (Element) parents.item(0);
            NodeList items = parent.getElementsByTagName("item");
            List<String> result = new ArrayList<>();
            for (int i = 0; i < items.getLength(); i++) {
                String text = items.item(i).getTextContent().trim();
                if (!text.isEmpty()) {
                    result.add(text);
                }
            }
            log.info("XmlReader[6]: Loaded list key={}, size={}", key, result.size());
            return result;
        } catch (Exception e) {
            log.error("XmlReader[7]: Error reading XML list key={}: {}", key, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Возвращает словарь (атрибут key - текст тега entry) внутри указанного родительского тега.
     *
     * @param key имя родительского тега словаря
     * @param defaultPath путь к файлу по умолчанию
     * @return словарь значений или пустой словарь при ошибке
     */
    public static Map<Integer, String> getMap(String key, String defaultPath) {
        try {
            if (key == null || key.isBlank()) {
                log.error("XmlReader[8]: Key is null or blank");
                return Collections.emptyMap();
            }
            Document doc = loadDocument(defaultPath);
            NodeList parents = doc.getElementsByTagName(key);
            if (parents.getLength() == 0) {
                log.warn("XmlReader[9]: Map tag {} not found", key);
                return Collections.emptyMap();
            }
            Element parent = (Element) parents.item(0);
            NodeList entries = parent.getElementsByTagName("entry");
            Map<Integer, String> result = new LinkedHashMap<>();
            for (int i = 0; i < entries.getLength(); i++) {
                Element entry = (Element) entries.item(i);
                int k = Integer.parseInt(entry.getAttribute("key").trim());
                String v = entry.getTextContent().trim();
                result.put(k, v);
            }
            log.info("XmlReader[10]: Loaded map key={}, size={}", key, result.size());
            return result;
        } catch (Exception e) {
            log.error("XmlReader[11]: Error reading XML map key={}: {}", key, e.getMessage());
            return Collections.emptyMap();
        }
    }
}