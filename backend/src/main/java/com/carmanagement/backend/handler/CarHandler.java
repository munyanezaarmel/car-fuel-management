package com.carmanagement.backend.handler;

import com.carmanagement.backend.model.Car;
import com.carmanagement.backend.model.FuelEntry;
import com.carmanagement.backend.model.FuelStats;
import com.carmanagement.backend.service.CarService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class CarHandler {
    private final CarService carService;
    private final ObjectMapper objectMapper;

    public CarHandler(CarService carService) {
        this.carService = carService;
        this.objectMapper = new ObjectMapper();
    }

    public void handleCreateCar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> requestBody = objectMapper.readValue(req.getReader(), Map.class);

        String brand = (String) requestBody.get("brand");
        String model = (String) requestBody.get("model");
        Integer year = (Integer) requestBody.get("year");

        if (brand == null || model == null || year == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\":\"Missing required fields: brand, model, year\"}");
            return;
        }

        Car car = carService.createCar(brand, model, year);
        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.setContentType("application/json");
        objectMapper.writeValue(resp.getWriter(), car);
    }

    public void handleListCars(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Car> cars = carService.getAllCars();
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("application/json");
        objectMapper.writeValue(resp.getWriter(), cars);
    }

    public void handleAddFuel(HttpServletRequest req, HttpServletResponse resp, Long carId) throws IOException {
        Map<String, Object> requestBody = objectMapper.readValue(req.getReader(), Map.class);

        Object litersObj = requestBody.get("liters");
        Object priceObj = requestBody.get("price");
        Object odometerObj = requestBody.get("odometer");

        if (litersObj == null || priceObj == null || odometerObj == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\":\"Missing required fields: liters, price, odometer\"}");
            return;
        }

        Double liters = ((Number) litersObj).doubleValue();
        Double price = ((Number) priceObj).doubleValue();
        Integer odometer = ((Number) odometerObj).intValue();

        boolean success = carService.addFuelEntry(carId, liters, price, odometer);
        if (!success) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\":\"Car not found with id: " + carId + "\"}");
            return;
        }

        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.setContentType("application/json");
        resp.getWriter().write("{\"message\":\"Fuel entry added successfully\"}");
    }

    public void handleGetStats(HttpServletRequest req, HttpServletResponse resp, Long carId) throws IOException {
        FuelStats stats = carService.getFuelStats(carId);
        if (stats == null) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\":\"Car not found with id: " + carId + "\"}");
            return;
        }

        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("application/json");
        objectMapper.writeValue(resp.getWriter(), stats);
    }
}
