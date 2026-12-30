package com.example.railway.reservation;

import java.util.List;
import java.util.UUID;
import java.util.Comparator;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class RailwayController {

    @Autowired
    private TrainRepository trainRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping("/")
    public String home(Model model) {
        loadHome(model);
        return "index";
    }

    private void loadHome(Model model) {
        model.addAttribute("trains", trainRepository.findAll());
        model.addAttribute("bookings",
                bookingRepository.findAllByOrderByIdDesc());
        model.addAttribute("pnrResult", null);
        model.addAttribute("budget", null);
        model.addAttribute("trackingResult", null);
        model.addAttribute("estimatedArrival", null);
        model.addAttribute("comparisonTrains", null);
        model.addAttribute("cheapestTrain", null);
        model.addAttribute("expensiveTrain", null);
        model.addAttribute("bestValueTrain", null);
        model.addAttribute("alternativeTrains", null);
    }

    // TRAIN SEARCH

    @GetMapping("/search")
    public String search(
            @RequestParam String source,
            @RequestParam String destination,
            Model model) {

        String from = source.trim();
        String to = destination.trim();

        List<Train> trains =
                trainRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase(
                        from, to);

        model.addAttribute("trains", trains);

        // SMART ALTERNATIVE TRAIN SUGGESTION

        List<Train> alternativeTrains = new ArrayList<>();

        if (trains.isEmpty()) {

            List<Train> allTrains = trainRepository.findAll();

            for (Train train : allTrains) {

                boolean sameSource =
                        train.getSource().equalsIgnoreCase(from);

                boolean sameDestination =
                        train.getDestination().equalsIgnoreCase(to);

                boolean sameRoute =
                        sameSource && sameDestination;

                if ((sameSource || sameDestination) && !sameRoute) {
                    alternativeTrains.add(train);
                }
            }
        }

        model.addAttribute("alternativeTrains", alternativeTrains);
        model.addAttribute("alternativeSource", from);
        model.addAttribute("alternativeDestination", to);

        model.addAttribute("bookings",
                bookingRepository.findAllByOrderByIdDesc());
        model.addAttribute("pnrResult", null);
        model.addAttribute("budget", null);
        model.addAttribute("trackingResult", null);
        model.addAttribute("estimatedArrival", null);

        return "index";
    }

    // SMART TRAIN RECOMMENDATION

    @GetMapping("/recommend")
    public String recommend(
            @RequestParam String source,
            @RequestParam String destination,
            Model model) {

        List<Train> trains =
                trainRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase(
                        source.trim(), destination.trim());

        trains.sort(Comparator.comparingDouble(
                Train::getDurationHours));

        model.addAttribute("trains", trains);

        model.addAttribute("alternativeTrains", null);

        model.addAttribute("bookings",
                bookingRepository.findAllByOrderByIdDesc());
        model.addAttribute("pnrResult", null);
        model.addAttribute("budget", null);
        model.addAttribute("trackingResult", null);
        model.addAttribute("estimatedArrival", null);

        return "index";
    }

    // FARE COMPARISON SYSTEM

    @GetMapping("/compare")
    public String compareFares(
            @RequestParam String source,
            @RequestParam String destination,
            Model model) {

        List<Train> trains =
                trainRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase(
                        source.trim(), destination.trim());

        model.addAttribute("comparisonTrains", trains);

        if (!trains.isEmpty()) {

            Train cheapestTrain = trains.stream()
                    .min(Comparator.comparingDouble(Train::getFare))
                    .orElse(null);

            Train expensiveTrain = trains.stream()
                    .max(Comparator.comparingDouble(Train::getFare))
                    .orElse(null);

            Train bestValueTrain = trains.stream()
                    .filter(t -> t.getDurationHours() > 0)
                    .min(Comparator.comparingDouble(
                            t -> t.getFare() / t.getDurationHours()))
                    .orElse(null);

            model.addAttribute("cheapestTrain", cheapestTrain);
            model.addAttribute("expensiveTrain", expensiveTrain);
            model.addAttribute("bestValueTrain", bestValueTrain);

        } else {
            model.addAttribute("error",
                    "No trains found for fare comparison.");
        }

        model.addAttribute("trains", trainRepository.findAll());
        model.addAttribute("alternativeTrains", null);

        model.addAttribute("bookings",
                bookingRepository.findAllByOrderByIdDesc());
        model.addAttribute("pnrResult", null);
        model.addAttribute("budget", null);
        model.addAttribute("trackingResult", null);
        model.addAttribute("estimatedArrival", null);

        return "index";
    }

    // TICKET BOOKING

    @PostMapping("/book")
    public String bookTicket(
            @RequestParam Long trainId,
            @RequestParam String passengerName,
            @RequestParam int age,
            @RequestParam int seats,
            Model model) {

        Train train = trainRepository.findById(trainId).orElse(null);

        if (train == null || age < 1 || age > 120
                || seats < 1
                || train.getAvailableSeats() < seats) {

            model.addAttribute("error",
                    "Invalid details or insufficient seats.");
            loadHome(model);
            return "index";
        }

        Booking booking = new Booking();

        booking.setTrain(train);
        booking.setPassengerName(passengerName);
        booking.setAge(age);
        booking.setSeats(seats);

        booking.setPnr(UUID.randomUUID().toString()
                .substring(0, 10).toUpperCase());

        booking.setStatus("CONFIRMED");
        booking.setTotalFare(train.getFare() * seats);

        bookingRepository.save(booking);

        train.setAvailableSeats(
                train.getAvailableSeats() - seats);

        trainRepository.save(train);

        model.addAttribute("pnrResult", booking);
        model.addAttribute("trains", trainRepository.findAll());
        model.addAttribute("bookings",
                bookingRepository.findAllByOrderByIdDesc());
        model.addAttribute("budget", null);
        model.addAttribute("trackingResult", null);
        model.addAttribute("estimatedArrival", null);
        model.addAttribute("alternativeTrains", null);

        return "index";
    }

    // PNR STATUS

    @GetMapping("/pnr")
    public String checkPnr(
            @RequestParam String pnr,
            Model model) {

        Booking booking = bookingRepository
                .findByPnr(pnr.trim().toUpperCase())
                .orElse(null);

        model.addAttribute("pnrResult", booking);
        model.addAttribute("trains", trainRepository.findAll());
        model.addAttribute("bookings",
                bookingRepository.findAllByOrderByIdDesc());
        model.addAttribute("budget", null);
        model.addAttribute("trackingResult", null);
        model.addAttribute("estimatedArrival", null);
        model.addAttribute("alternativeTrains", null);

        if (booking == null) {
            model.addAttribute("error", "PNR not found.");
        }

        return "index";
    }

    // TRAVEL BUDGET CALCULATOR

    @PostMapping("/budget")
    public String calculateBudget(
            @RequestParam double fare,
            @RequestParam int passengers,
            @RequestParam double food,
            @RequestParam double localTravel,
            Model model) {

        if (fare < 0 || passengers < 1
                || food < 0 || localTravel < 0) {

            model.addAttribute("error",
                    "Please enter valid budget details.");
            model.addAttribute("budget", null);

        } else {
            double totalBudget =
                    (fare * passengers) + food + localTravel;
            model.addAttribute("budget", totalBudget);
        }

        model.addAttribute("trains", trainRepository.findAll());
        model.addAttribute("bookings",
                bookingRepository.findAllByOrderByIdDesc());
        model.addAttribute("pnrResult", null);
        model.addAttribute("trackingResult", null);
        model.addAttribute("estimatedArrival", null);
        model.addAttribute("alternativeTrains", null);

        return "index";
    }

    // LIVE TRAIN TRACKING AND ARRIVAL ESTIMATOR

    @GetMapping("/tracking")
    public String trackTrain(
            @RequestParam String trainNumber,
            Model model) {

        TrainTracking trackingResult = null;
        double totalJourneyHours = 0;

        String number = trainNumber.trim();

        if (number.equals("12627")) {

            trackingResult = new TrainTracking(
                    "Karnataka Express", "12627",
                    "Bengaluru", "Delhi", 45, "Running");

            totalJourneyHours = 36;

        } else if (number.equals("12027")) {

            trackingResult = new TrainTracking(
                    "Shatabdi Express", "12027",
                    "Bengaluru", "Chennai", 60, "Running");

            totalJourneyHours = 6;

        } else if (number.equals("16585")) {

            trackingResult = new TrainTracking(
                    "Pancha Ganga Express", "16585",
                    "Bengaluru", "Belagavi", 30, "Running");

            totalJourneyHours = 12;
        }

        String estimatedArrival = null;

        if (trackingResult != null) {

            double remainingHours = totalJourneyHours
                    * (100 - trackingResult.getProgress()) / 100.0;

            estimatedArrival = String.format(
                    "%.1f hours remaining", remainingHours);
        }

        model.addAttribute("trackingResult", trackingResult);
        model.addAttribute("estimatedArrival", estimatedArrival);
        model.addAttribute("trains", trainRepository.findAll());
        model.addAttribute("bookings",
                bookingRepository.findAllByOrderByIdDesc());
        model.addAttribute("pnrResult", null);
        model.addAttribute("budget", null);
        model.addAttribute("alternativeTrains", null);

        if (trackingResult == null) {
            model.addAttribute("error",
                    "Train number not found.");
        }

        return "index";
    }

    // TICKET CANCELLATION

    @PostMapping("/cancel/{pnr}")
    public String cancelTicket(
            @PathVariable String pnr,
            Model model) {

        Booking booking = bookingRepository
                .findByPnr(pnr.trim().toUpperCase())
                .orElse(null);

        if (booking != null
                && "CONFIRMED".equals(booking.getStatus())) {

            booking.setStatus("CANCELLED");
            bookingRepository.save(booking);

            Train train = booking.getTrain();

            train.setAvailableSeats(
                    train.getAvailableSeats() + booking.getSeats());

            trainRepository.save(train);

            model.addAttribute("message",
                    "Ticket cancelled successfully.");

        } else {
            model.addAttribute("error",
                    "Booking not found or already cancelled.");
        }

        loadHome(model);
        return "index";
    }
}