package ru.sfedu.engine;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import clases.*; 
import java.util.*;
import java.util.stream.Collectors;
public class BaseLogic {
    private static final Logger logger = LogManager.getLogger(BaseLogic.class);
    public int calculateTotalResourceForAllPlayers(List<Player> players, ResourceType type) {
        logger.debug("calculateTotalResourceForAllPlayers[1]: Started with type: {}", type);
        int totalAmount = 0;
        
        if (players == null || players.isEmpty()) {// option
            logger.warn("calculateTotalResourceForAllPlayers[2]: Player list is empty or null");
            return 0;
        }

        for (Player player : players) {
            logger.debug("calculateTotalResourceForAllPlayers[3]: Processing player: {}", player.getName());
            Map<ResourceType, Integer> items = player.getInventory().getItems();
            if (items != null && items.containsKey(type)) {
                int amount = items.get(type);
                logger.debug("calculateTotalResourceForAllPlayers[4]: Player {} has {} of {}", player.getName(), amount, type);
                totalAmount += amount;
            }
        }
        logger.info("calculateTotalResourceForAllPlayers[5]: Total {} calculated as {}", type, totalAmount);
        return totalAmount;
    }
    
    
    
    public ResourceType getCheapestResourceOnMarket(Market market) { //пиши комментарии над методами, чтобы я понимал что это и для чего 
        logger.debug("getCheapestResourceOnMarket[1]: Analyzing market cheapest prices");
        
        if (market == null || market.getPrices() == null || market.getPrices().isEmpty()) {
            logger.error("getCheapestResourceOnMarket[2]: Market is empty");
            return null;
        }

        Map<ResourceType, Double> prices = market.getPrices();
        ResourceType cheapest = null;
        double minPrice = Double.MAX_VALUE;

        for (Map.Entry<ResourceType, Double> entry : prices.entrySet()) {
            logger.debug("getCheapestResourceOnMarket[3]: Checking {} price: {}", entry.getKey(), entry.getValue());
            if (entry.getValue() < minPrice) {
                minPrice = entry.getValue();
                cheapest = entry.getKey();
            }
        }
        
        logger.info("getCheapestResourceOnMarket[4]: Cheapest resource is {} with price {}", cheapest, minPrice);
        return cheapest;
    }
    // убрать отсюда
    public static void main(String[] args) {
    }
    
}
