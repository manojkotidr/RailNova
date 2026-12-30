package com.example.railway.reservation;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final TrainRepository trainRepository;

    public DataLoader(TrainRepository trainRepository) {
        this.trainRepository = trainRepository;
    }

    @Override
    public void run(String... args) {

        if (trainRepository.count() == 0) {

            addTrain("12627", "Karnataka Express",
                    "Bangalore", "Delhi", 40, 1200, 100);

            addTrain("12028", "Shatabdi Express",
                    "Bangalore", "Chennai", 5, 750, 80);

            addTrain("16589", "Rani Chennamma Express",
                    "Bangalore", "Belgaum", 10, 450, 60);

            addTrain("12607", "Lalbagh Express",
                    "Bangalore", "Chennai", 6, 550, 90);

            addTrain("16523", "Karwar Express",
                    "Bangalore", "Mangalore", 9, 600, 70);
        }
    }

    private void addTrain(String number, String name,
            String source, String destination,
            double duration, double fare, int seats) {

        Train train = new Train();

        train.setTrainNumber(number);
        train.setTrainName(name);
        train.setSource(source);
        train.setDestination(destination);
        train.setDurationHours(duration);
        train.setFare(fare);
        train.setAvailableSeats(seats);

        trainRepository.save(train);
    }
}