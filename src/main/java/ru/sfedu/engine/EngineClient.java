package ru.sfedu.engine;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.engine.api.EngineService;
import ru.sfedu.engine.model.BuildingType;
import ru.sfedu.engine.model.GameSession;
import ru.sfedu.engine.model.GoalType;
import ru.sfedu.engine.model.Inventory;
import ru.sfedu.engine.model.Market;
import ru.sfedu.engine.model.Player;
import ru.sfedu.engine.model.Recipe;
import ru.sfedu.engine.model.ResourcePool;
import ru.sfedu.engine.model.ResourceType;
import ru.sfedu.engine.model.WorkerRole;

/**
 * Клиентский класс и точка входа CLI приложения «Экономический движок».
 * Поддерживает как интерактивный режим (REPL), так и выполнение разовых команд.
 */
public class EngineClient {

    private static final Logger logger = LogManager.getLogger(EngineClient.class);

    public EngineClient() {
        logger.debug("EngineClient[0]: starting application......");
    }

    /**
     * Логирует базовую системную информацию о среде запуска JVM.
     *
     * @return true, если системная информация успешно записана в лог
     */
    public boolean logBasicSystemInfo() {
        try {
            logger.info("Launching the application...");
            logger.info("Operating System: {} {}", System.getProperty("os.name"), System.getProperty("os.version"));
            logger.info("JRE: {}", System.getProperty("java.version"));
            logger.info("Java Launched From: {}", System.getProperty("java.home"));
            logger.info("Class Path: {}", System.getProperty("java.class.path"));
            logger.info("Library Path: {}", System.getProperty("java.library.path"));
            logger.info("User Home Directory: {}", System.getProperty("user.home"));
            logger.info("User Working Directory: {}", System.getProperty("user.dir"));
            logger.info("Test INFO logging.");
            return true;
        } catch (Exception ex) {
            logger.error("logBasicSystemInfo[ERROR]: {}", ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * Точка входа CLI-приложения.
     * Без аргументов (или с "shell" / "interactive") запускается интерактивная консоль.
     * Разовый запуск: {@code java -jar Economical_Engine-1.0-SNAPSHOT.jar <provider> <command> [args...]}
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        try {
            if (args == null || args.length == 0
                    || "shell".equalsIgnoreCase(args[0])
                    || "interactive".equalsIgnoreCase(args[0])) {
                runInteractiveMode();
                return;
            }
            if ("--help".equalsIgnoreCase(args[0]) || "-h".equalsIgnoreCase(args[0])
                    || "help".equalsIgnoreCase(args[0])) {
                printUsage();
                return;
            }
            if ("sysinfo".equalsIgnoreCase(args[0])) {
                new EngineClient().logBasicSystemInfo();
                return;
            }

            executeSingleCommand(args);
        } catch (Exception ex) {
            logger.error("CLI[FATAL]: {}", ex.getMessage(), ex);
            System.err.println("Error: " + ex.getMessage());
        }
    }

    /**
     * Запускает интерактивный цикл чтения команд из консоли.
     */
    public static void runInteractiveMode() {
        Charset consoleCharset = System.console() != null
                ? System.console().charset()
                : StandardCharsets.UTF_8;

        System.out.println("=== Economical Engine Interactive CLI ===");
        System.out.println("Format: <provider> <command> [args...]");
        System.out.println("Example: postgresql buy 1 1 TREE 10");
        System.out.println("Type 'help' for command list, 'exit' or 'quit' to close.");

        try (Scanner scanner = new Scanner(System.in, consoleCharset)) {
            while (true) {
                System.out.print("engine> ");
                System.out.flush();

                if (!scanner.hasNextLine()) {
                    System.out.println();
                    break;
                }

                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] tokens = parseCommandLine(line);
                if (tokens.length == 0) {
                    continue;
                }

                String first = tokens[0].toLowerCase();
                if ("exit".equals(first) || "quit".equals(first) || "q".equals(first)) {
                    System.out.println("Exiting Economical Engine CLI.");
                    break;
                }
                if ("help".equals(first) || "--help".equals(first) || "-h".equals(first)) {
                    printUsage();
                    continue;
                }
                if ("sysinfo".equals(first)) {
                    new EngineClient().logBasicSystemInfo();
                    continue;
                }

                executeSingleCommand(tokens);
            }
        } catch (Exception ex) {
            logger.error("CLI[INTERACTIVE_ERROR]: {}", ex.getMessage(), ex);
            System.err.println("Interactive session error: " + ex.getMessage());
        }
    }

    private static boolean executeSingleCommand(String[] args) {
        if (args == null || args.length < 2) {
            logger.error("CLI[ERROR]: Expected <provider> <command> [args...]");
            System.err.println("Expected: <provider> <command> [args...] (type 'help' for commands)");
            return false;
        }

        String provider = args[0].trim().toLowerCase();
        String command = args[1].trim().toLowerCase();

        try (EngineService service = new EngineService(provider)) {
            return dispatchCommand(service, command, args);
        } catch (ArrayIndexOutOfBoundsException ex) {
            logger.error("CLI[ERROR]: Not enough arguments for command '{}'", command);
            System.err.println("Not enough arguments for command '" + command + "'. Type 'help' to see usage.");
            return false;
        } catch (IllegalArgumentException ex) {
            logger.error("CLI[ERROR]: Invalid argument for command '{}': {}", command, ex.getMessage());
            System.err.println("Invalid argument: " + ex.getMessage());
            return false;
        } catch (Exception ex) {
            logger.error("CLI[ERROR]: Command '{}' failed: {}", command, ex.getMessage(), ex);
            System.err.println("Error: " + ex.getMessage());
            return false;
        }
    }

    private static boolean dispatchCommand(EngineService service, String command, String[] args) {
        switch (command) {
            case "init-demo":
                if (initDemoWorld(service)) {
                    System.out.println("Demo world initialized (session=1, players=1,2).");
                    return true;
                }
                return false;
            case "mine":
                System.out.println(service.mineResources(
                        Long.parseLong(args[2]),
                        Long.parseLong(args[3]),
                        ResourceType.valueOf(args[4].toUpperCase()),
                        Integer.parseInt(args[5])));
                return true;
            case "process":
                System.out.println(service.processResources(
                        Long.parseLong(args[2]),
                        Long.parseLong(args[3]),
                        Long.parseLong(args[4])));
                return true;
            case "buy":
                System.out.println(service.buyResources(
                        Long.parseLong(args[2]),
                        Long.parseLong(args[3]),
                        ResourceType.valueOf(args[4].toUpperCase()),
                        Integer.parseInt(args[5])));
                return true;
            case "sell":
                System.out.println(service.sellResources(
                        Long.parseLong(args[2]),
                        Long.parseLong(args[3]),
                        ResourceType.valueOf(args[4].toUpperCase()),
                        Integer.parseInt(args[5])));
                return true;
            case "trade-send":
                System.out.println(service.sendTradeOffer(
                        Long.parseLong(args[2]),
                        Long.parseLong(args[3]),
                        Long.parseLong(args[4]),
                        ResourceType.valueOf(args[5].toUpperCase()),
                        Integer.parseInt(args[6]),
                        ResourceType.valueOf(args[7].toUpperCase()),
                        Integer.parseInt(args[8])));
                return true;
            case "trade-accept":
                System.out.println(service.acceptTradeOffer(Long.parseLong(args[2])));
                return true;
            case "trade-decline":
                System.out.println(service.declineTradeOffer(Long.parseLong(args[2])));
                return true;
            case "worker-hire":
                System.out.println(service.hireWorker(
                        Long.parseLong(args[2]),
                        Long.parseLong(args[3]),
                        WorkerRole.valueOf(args[4].toUpperCase()),
                        Double.parseDouble(args[5]),
                        Double.parseDouble(args[6])));
                return true;
            case "worker-upgrade":
                System.out.println(service.upgradeWorkerQualification(
                        Long.parseLong(args[2]),
                        Double.parseDouble(args[3])));
                return true;
            case "worker-fire":
                System.out.println("Worker fired: " + service.fireWorker(Long.parseLong(args[2])));
                return true;
            case "build":
                System.out.println(service.buildStructure(
                        Long.parseLong(args[2]),
                        Long.parseLong(args[3]),
                        BuildingType.valueOf(args[4].toUpperCase()),
                        Double.parseDouble(args[5])));
                return true;
            case "build-upgrade":
                System.out.println(service.upgradeBuilding(
                        Long.parseLong(args[2]),
                        Double.parseDouble(args[3])));
                return true;
            case "build-demolish":
                System.out.println("Building demolished: " + service.demolishBuilding(Long.parseLong(args[2])));
                return true;
            case "goal":
                System.out.println(service.selectGoal(
                        Long.parseLong(args[2]),
                        Long.parseLong(args[3]),
                        GoalType.valueOf(args[4].toUpperCase()),
                        Double.parseDouble(args[5]),
                        args[6]));
                return true;
            case "finish-session":
                System.out.println(service.finishSession(Long.parseLong(args[2])));
                return true;
            case "assets":
                System.out.println(service.viewPlayerAssets(Long.parseLong(args[2])));
                return true;
            case "world":
                System.out.println(service.viewWorldResources(Long.parseLong(args[2])));
                return true;
            case "stats-dev":
                System.out.println(service.viewDevelopmentStats(Long.parseLong(args[2])));
                return true;
            case "stats-res":
                System.out.println(service.viewResourceConsumptionStats(Long.parseLong(args[2])));
                return true;
            default:
                logger.warn("CLI[WARN]: Unknown command '{}'", command);
                System.err.println("Unknown command '" + command + "'. Type 'help' for available commands.");
                return false;
        }
    }

    private static String[] parseCommandLine(String line) {
        if (line == null || line.isBlank()) {
            return new String[0];
        }
        try {
            List<String> tokens = new ArrayList<>();
            StringBuilder current = new StringBuilder();
            boolean inQuotes = false;

            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (c == '"') {
                    inQuotes = !inQuotes;
                } else if (Character.isWhitespace(c) && !inQuotes) {
                    if (current.length() > 0) {
                        tokens.add(current.toString());
                        current.setLength(0);
                    }
                } else {
                    current.append(c);
                }
            }
            if (current.length() > 0) {
                tokens.add(current.toString());
            }
            return tokens.toArray(new String[0]);
        } catch (Exception ex) {
            logger.error("CLI[ERROR]: Failed to parse command line '{}': {}", line, ex.getMessage(), ex);
            return new String[0];
        }
    }

    private static boolean initDemoWorld(EngineService service) {
        try {
            GameSession session = new GameSession();
            session.setId(1L);
            session.setActive(true);
            service.getSessionProvider().saveRecord(session);

            Player p1 = new Player();
            p1.setId(1L);
            p1.setSessionId(1L);
            p1.setName("Ivan");
            p1.setMoney(1000.0);
            service.getPlayerProvider().saveRecord(p1);

            Player p2 = new Player();
            p2.setId(2L);
            p2.setSessionId(1L);
            p2.setName("Anna");
            p2.setMoney(1000.0);
            service.getPlayerProvider().saveRecord(p2);

            Inventory inv1 = new Inventory();
            inv1.setId(1L);
            inv1.setPlayerId(1L);
            Map<ResourceType, Integer> items1 = new HashMap<>();
            items1.put(ResourceType.IRON, 15);
            items1.put(ResourceType.TREE, 40);
            inv1.setItems(items1);
            service.getInventoryProvider().saveRecord(inv1);

            Inventory inv2 = new Inventory();
            inv2.setId(2L);
            inv2.setPlayerId(2L);
            Map<ResourceType, Integer> items2 = new HashMap<>();
            items2.put(ResourceType.IRON, 10);
            items2.put(ResourceType.TREE, 30);
            inv2.setItems(items2);
            service.getInventoryProvider().saveRecord(inv2);

            Market market = new Market();
            market.setId(1L);
            market.setSessionId(1L);
            Map<ResourceType, Double> prices = new HashMap<>();
            prices.put(ResourceType.IRON, 12.5);
            prices.put(ResourceType.GOLD, 95.0);
            prices.put(ResourceType.TREE, 3.0);
            market.setPrices(prices);
            service.getMarketProvider().saveRecord(market);

            ResourcePool pool = new ResourcePool();
            pool.setId(1L);
            pool.setSessionId(1L);
            Map<ResourceType, Integer> remaining = new HashMap<>();
            remaining.put(ResourceType.IRON, 500);
            remaining.put(ResourceType.TREE, 800);
            remaining.put(ResourceType.OIL, 200);
            pool.setRemainingResources(remaining);
            service.getResourcePoolProvider().saveRecord(pool);

            Recipe recipe = new Recipe();
            recipe.setId(1L);
            recipe.setSessionId(1L);
            Map<ResourceType, Integer> in = new HashMap<>();
            in.put(ResourceType.TREE, 2);
            Map<ResourceType, Integer> out = new HashMap<>();
            out.put(ResourceType.BOARDS, 4);
            recipe.setInput(in);
            recipe.setOutput(out);
            service.getRecipeProvider().saveRecord(recipe);
            return true;
        } catch (Exception ex) {
            logger.error("CLI[ERROR]: Failed to initialize demo world: {}", ex.getMessage(), ex);
            System.err.println("Failed to initialize demo world: " + ex.getMessage());
            return false;
        }
    }

    private static void printUsage() {
        System.out.println("Economical Engine CLI");
        System.out.println("Interactive mode: java -jar Economical_Engine-1.0-SNAPSHOT.jar");
        System.out.println("Single command:   java -jar Economical_Engine-1.0-SNAPSHOT.jar <provider> <command> [args...]");
        System.out.println("Providers: csv | xml | jdbc | postgresql | mysql");
        System.out.println("Interactive commands: help | sysinfo | exit | quit");
        System.out.println("Engine commands (prefix with provider):");
        System.out.println("  init-demo");
        System.out.println("  mine <sessionId> <playerId> <RESOURCE> <amount>");
        System.out.println("  process <sessionId> <playerId> <recipeId>");
        System.out.println("  buy <sessionId> <playerId> <RESOURCE> <amount>");
        System.out.println("  sell <sessionId> <playerId> <RESOURCE> <amount>");
        System.out.println("  trade-send <offerId> <senderId> <receiverId> <OFFERED> <qty> <REQUESTED> <qty>");
        System.out.println("  trade-accept <offerId>");
        System.out.println("  trade-decline <offerId>");
        System.out.println("  worker-hire <workerId> <playerId> <ROLE> <salary> <productivity>");
        System.out.println("  worker-upgrade <workerId> <cost>");
        System.out.println("  worker-fire <workerId>");
        System.out.println("  build <buildingId> <playerId> <BUILDING_TYPE> <cost>");
        System.out.println("  build-upgrade <buildingId> <cost>");
        System.out.println("  build-demolish <buildingId>");
        System.out.println("  goal <goalId> <playerId> <GOAL_TYPE> <targetValue> <targetEntity>");
        System.out.println("  finish-session <sessionId>");
        System.out.println("  assets <playerId>");
        System.out.println("  world <sessionId>");
        System.out.println("  stats-dev <sessionId>");
        System.out.println("  stats-res <sessionId>");
    }
}