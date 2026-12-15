package ru.sfedu.engine.readers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import ru.sfedu.engine.Constants;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;

public class XmlReader {
    private static final Logger log = LogManager.getLogger(XmlReader.class);

    public static String getProperty(String key, String defaultPath) {
        String path = System.getProperty(Constants.CONFIG_PATH_XML, defaultPath);
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new File(path));
            NodeList nodes = doc.getElementsByTagName(key);
            if (nodes.getLength() > 0) {
                log.debug("XmlUtil[1]: Loaded config from {}", path);
                return nodes.item(0).getTextContent();
            }
        } catch (Exception e) {
            log.error("XmlUtil[2]: Error reading XML: {}", e.getMessage());
        }
        return null;
    }
}
