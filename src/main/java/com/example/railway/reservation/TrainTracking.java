package com.example.railway.reservation;

public class TrainTracking {

    private String trainName;
    private String trainNumber;
    private String currentStation;
    private String nextStation;
    private int progress;
    private String status;

    public TrainTracking() {
    }

    public TrainTracking(String trainName, String trainNumber,
                         String currentStation, String nextStation,
                         int progress, String status) {
        this.trainName = trainName;
        this.trainNumber = trainNumber;
        this.currentStation = currentStation;
        this.nextStation = nextStation;
        this.progress = progress;
        this.status = status;
    }

    public String getTrainName() {
        return trainName;
    }

    public void setTrainName(String trainName) {
        this.trainName = trainName;
    }

    public String getTrainNumber() {
        return trainNumber;
    }

    public void setTrainNumber(String trainNumber) {
        this.trainNumber = trainNumber;
    }

    public String getCurrentStation() {
        return currentStation;
    }

    public void setCurrentStation(String currentStation) {
        this.currentStation = currentStation;
    }

    public String getNextStation() {
        return nextStation;
    }

    public void setNextStation(String nextStation) {
        this.nextStation = nextStation;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}