package com.carmanagement.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class CliApplication {
    private static final String BASE_URL = "http://localhost:8080";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        ApiClient apiClient = new ApiClient(BASE_URL);
        String command = args[0];

        try {
            switch (command) {
                case "create-car":
                    handleCreateCar(apiClient, args);
                    break;
                case "add-fuel":
                    handleAddFuel(apiClient, args);
                    break;
                case "fuel-stats":
                    handleFuelStats(apiClient, args);
                    break;
                default:
                    System.out.println("Unknown command: " + command);
                    printUsage();
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void handleCreateCar(ApiClient apiClient, String[] args) throws Exception {
        String brand = null;
        String model = null;
        Integer year = null;

        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("--brand") && i + 1 < args.length) {
                brand = args[++i];
            } else if (args[i].equals("--model") && i + 1 < args.length) {
                model = args[++i];
            } else if (args[i].equals("--year") && i + 1 < args.length) {
                year = Integer.parseInt(args[++i]);
            }
        }

        if (brand == null || model == null || year == null) {
            System.out.println("Missing required parameters: --brand, --model, --year");
            return;
        }

        String response = apiClient.createCar(brand, model, year);
        JsonNode jsonNode = objectMapper.readTree(response);

        System.out.println("Car created successfully!");
        System.out.println("ID: " + jsonNode.get("id").asLong());
        System.out.println("Brand: " + jsonNode.get("brand").asText());
        System.out.println("Model: " + jsonNode.get("model").asText());
        System.out.println("Year: " + jsonNode.get("year").asInt());
    }

    private static void handleAddFuel(ApiClient apiClient, String[] args) throws Exception {
        Long carId = null;
        Double liters = null;
        Double price = null;
        Integer odometer = null;

        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("--carId") && i + 1 < args.length) {
                carId = Long.parseLong(args[++i]);
            } else if (args[i].equals("--liters") && i + 1 < args.length) {
                liters = Double.parseDouble(args[++i]);
            } else if (args[i].equals("--price") && i + 1 < args.length) {
                price = Double.parseDouble(args[++i]);
            } else if (args[i].equals("--odometer") && i + 1 < args.length) {
                odometer = Integer.parseInt(args[++i]);
            }
        }

        if (carId == null || liters == null || price == null || odometer == null) {
            System.out.println("Missing required parameters: --carId, --liters, --price, --odometer");
            return;
        }

        apiClient.addFuel(carId, liters, price, odometer);
        System.out.println("Fuel entry added successfully!");
    }

    private static void handleFuelStats(ApiClient apiClient, String[] args) throws Exception {
        Long carId = null;

        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("--carId") && i + 1 < args.length) {
                carId = Long.parseLong(args[++i]);
            }
        }

        if (carId == null) {
            System.out.println("Missing required parameter: --carId");
            return;
        }

        String response = apiClient.getFuelStats(carId);
        JsonNode jsonNode = objectMapper.readTree(response);

        System.out.println("Fuel Statistics for Car ID: " + carId);
        System.out.println("Total fuel: " + String.format("%.1f", jsonNode.get("totalFuel").asDouble()) + " L");
        System.out.println("Total cost: " + String.format("%.2f", jsonNode.get("totalCost").asDouble()));
        System.out.println("Average consumption: " + String.format("%.1f", jsonNode.get("averageConsumption").asDouble()) + " L/100km");
    }

    private static void printUsage() {
        System.out.println("Car Management CLI");
        System.out.println();
        System.out.println("Usage:");
        System.out.println("  create-car --brand <brand> --model <model> --year <year>");
        System.out.println("  add-fuel --carId <id> --liters <liters> --price <price> --odometer <odometer>");
        System.out.println("  fuel-stats --carId <id>");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  create-car --brand Toyota --model Corolla --year 2018");
        System.out.println("  add-fuel --carId 1 --liters 40 --price 52.5 --odometer 45000");
        System.out.println("  fuel-stats --carId 1");
    }
}
