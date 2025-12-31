package com.carmanagement.backend.service;

import com.carmanagement.backend.model.Car;
import com.carmanagement.backend.model.FuelEntry;
import com.carmanagement.backend.model.FuelStats;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class CarService {
    private static CarService instance;
    private final Map<Long, Car> cars;
    private final AtomicLong idGenerator;

    private CarService() {
        this.cars = new ConcurrentHashMap<>();
        this.idGenerator = new AtomicLong(1);
    }

    public static synchronized CarService getInstance() {
        if (instance == null) {
            instance = new CarService();
        }
        return instance;
    }

    public Car createCar(String brand, String model, Integer year) {
        Long id = idGenerator.getAndIncrement();
        Car car = new Car(id, brand, model, year);
        cars.put(id, car);
        return car;
    }

    public List<Car> getAllCars() {
        return new ArrayList<>(cars.values());
    }

    public Car getCarById(Long id) {
        return cars.get(id);
    }

    public boolean addFuelEntry(Long carId, Double liters, Double price, Integer odometer) {
        Car car = cars.get(carId);
        if (car == null) {
            return false;
        }
        FuelEntry entry = new FuelEntry(liters, price, odometer);
        car.addFuelEntry(entry);
        return true;
    }

    public FuelStats getFuelStats(Long carId) {
        Car car = cars.get(carId);
        if (car == null) {
            return null;
        }

        List<FuelEntry> entries = car.getFuelEntries();
        if (entries.isEmpty()) {
            return new FuelStats(0, 0, 0);
        }

        double totalFuel = 0;
        double totalCost = 0;
        Integer minOdometer = null;
        Integer maxOdometer = null;

        for (FuelEntry entry : entries) {
            totalFuel += entry.getLiters();
            totalCost += entry.getPrice();

            if (minOdometer == null || entry.getOdometer() < minOdometer) {
                minOdometer = entry.getOdometer();
            }
            if (maxOdometer == null || entry.getOdometer() > maxOdometer) {
                maxOdometer = entry.getOdometer();
            }
        }

        double averageConsumption = 0;
        if (minOdometer != null && maxOdometer != null && maxOdometer > minOdometer) {
            double distanceKm = maxOdometer - minOdometer;
            averageConsumption = (totalFuel / distanceKm) * 100;
        }

        return new FuelStats(totalFuel, totalCost, averageConsumption);
    }
}
