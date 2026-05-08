package model;

import com.google.common.base.Preconditions;

import java.time.LocalDateTime;

public class Running {
     private static int nextId = 1;

     private final int id;
     private final String name;
     private double averageSpeed;
     private double duration;
     private final LocalDateTime startTime;
     private LocalDateTime endTime;
     private Route route;
     private boolean completed;

     public Running(String name, double averageSpeed, LocalDateTime startTime, Route route) {
          this.name         = name;
          this.averageSpeed = averageSpeed;
          this.startTime    = startTime;
          this.route        = route;
          this.completed    = false;
          checkInvariant();
          this.id = nextId++;
          complete();
     }

     private void checkInvariant() {
          Preconditions.checkNotNull(name, "name must not be null");
          Preconditions.checkArgument(!name.isBlank(), "name must not be empty");
          Preconditions.checkArgument(averageSpeed >= 0, "averageSpeed must be >= 0");
          Preconditions.checkNotNull(startTime, "startTime must not be null");
          Preconditions.checkNotNull(route, "route must not be null");
     }

     public void complete() {
          if (averageSpeed > 0) {
               this.duration = route.getTotalDistance() / averageSpeed;
          } else {
               this.duration = 0;
          }
          long minutesLong = (long)(duration * 60);
          this.endTime   = startTime.plusMinutes(minutesLong);
          this.completed = true;
     }

     public static void resetIdCounter() { nextId = 1; }

     public int getId(){
          return id;
     }
     public String getName(){
          return name;
     }
     public double getAverageSpeed(){
          return averageSpeed;
     }
     public double getDuration(){
          return duration;
     }
     public LocalDateTime getStartTime() {
          return startTime;
     }
     public LocalDateTime getEndTime(){
          return endTime;
     }
     public Route getRoute(){
          return route;
     }
     public boolean isCompleted(){
          return completed;
     }
     public double getDistance(){
          return route.getTotalDistance();
     }
}