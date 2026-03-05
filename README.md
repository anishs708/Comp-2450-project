---
title: Exercise Tracker
author: Anish Dhaubanjar (dhaubana@myumanitoba.ca)
date: February 26th 2026
---

## Domain Model

### Resources

- [Resource 1 (link)](https://www.strava.com/)
- [Resource 2 (link)](https://www.lucidchart.com/pages/uml-class-diagram)

### Diagram

```mermaid
classDiagram
        class User{
            -Number VO2Max
            -Text Name 
            -Coordinate currentLocation
            -List ~Running~ activities
            updateVO2Max(Number)
        }
        note for User "Class Invariants:
            * name != null AND name != empty
            * vo2Max >= 0
            * currentLocation != null
            * activities contains no null elements
            "
        class Map {
            -Grid grid
            -List~Obstacle~ obstacles
            hasObstacleAt(Coordinate)
        }
        note for Map "Class Invariants:
            * grid != null
            * obstacles != null
            * Every obstacle location is inside grid
            * No two obstacle share the same location
        "
        class Obstacle{
            -ObstacleType type
            -Coordinate location
        }
        note for Obstacle "Class Invariants:
            * type!=null
            * obstacles != null
            * location != null
        "
        class ObstacleType {
            <<enumeration>>
            Rock
            Tree
            Bush
            Puddle
        }
        class Running{
            -Number averageSpeed
            -Number Duration
            -DateTime startTime
            -DateTime endTime
            -Route route
            complete()
            calculateStats()
        }
        note for Running "Class Invariants:
        * duration >= 0
        * endTime >= startTime (if completed)
        * route != null when completed
    "
        class Coordinate{
            -number X
            -number Y

        }
        note for Coordinate"Class Invariants:
            * x >= 0
            * y >= 0
            * x and y are integers
            "
        class Route{
            -List~Coordinate~ path
            -Number totaldistance
        }
        note for Route "Class Invariants:
          * path != null
          * path.size >= 1
          * no null coordinates in path
          *Consecutive points are adjacent

        "
        class Grid{
            -number width
            -number height
        }
        note for Grid "Class Invariants:
            * width >= 1
            * height >= 1
        "

        User --* Running


        Running --* Route
        Running --* Map


        Route --* Coordinate

        Map --* Obstacle
        Map --* Grid

     
        Obstacle --* Coordinate


        
      


        
      
