---
title: Exercise Tracker
author: Anish Dhaubanjar (dhaubana@myumanitoba.ca)
date: April 1st 2026
---

## Flows of Interaction

### Resources

- [Strava - how activity tracking apps work](https://www.strava.com/)
- [Path finding algorithms overview](https://en.wikipedia.org/wiki/Pathfinding)
- [logic.Stack data structure](https://en.wikipedia.org/wiki/Stack_(abstract_data_type))

### Diagrams

#### Create Account
```mermaid
flowchart
    subgraph **CREATE ACCOUNT**
        start[[Start]]
        enterDetails{Enter name, username and password}
        accountCreated[[Home Feed]]

        start ==> enterDetails
        enterDetails -.username already taken.-> start
        enterDetails -.name or password is empty.-> start
        enterDetails -.account created successfully.-> accountCreated
    end
```

#### Sign In
```mermaid
flowchart
    subgraph **SIGN IN**
        start[[Start]]
        enterCreds{Enter username and password}
        home[[Home Feed]]

        start ==> enterCreds
        enterCreds -.username not found.-> start
        enterCreds -.wrong password.-> start
        enterCreds -.signed in successfully.-> home
    end
```

#### Update Profile
```mermaid
flowchart
    subgraph **UPDATE PROFILE**
        home[[Home Feed]]
        enterDetails{Enter new name, password and VO2Max}
        saved[[Profile Updated]]

        home ==> enterDetails
        enterDetails -.name or password is empty.-> home
        enterDetails -.VO2Max is negative.-> home
        enterDetails -.profile updated successfully.-> saved
        saved ==> home
    end
```

#### View Activity Feed
```mermaid
flowchart
    subgraph **VIEW ACTIVITY FEED**
        home[[Home Feed]]
        load{Load activities from self and followed users}
        feed[[Display Feed]]

        home ==> load
        load -.no activities found.-> home
        load -.activities found.-> feed
        feed ==> home
    end
```

#### Follow a Person
```mermaid
flowchart
subgraph **FOLLOW A PERSON**
home[[Home Feed]]
search{Enter username to follow}
followed[[Now Following - Feed Updated]]

home ==> search
search -.user not found.-> home
search -.already following.-> home
search -.cannot follow yourself.-> home
search -.user found.-> followed
followed ==> home
end
```

#### Add New Activity
```mermaid
flowchart
    subgraph **ADD NEW ACTIVITY**
        home[[Home Feed]]
        enterDetails{Enter name, speed and date}
        chooseRoute{Choose route input method}
        enterManual{Enter route coordinates}
        selectPrevious[[Select from previous activities]]
        saved[[Activity Saved]]

        home ==> enterDetails
        enterDetails -.invalid details.-> home
        enterDetails -.details valid.-> chooseRoute
        chooseRoute -.enter manually.-> enterManual
        chooseRoute -.use previous route.-> selectPrevious
        enterManual -.route is invalid.-> chooseRoute
        enterManual -.route is valid.-> saved
        selectPrevious -.no previous activities.-> enterManual
        selectPrevious -.route selected.-> saved
        saved ==> home
    end
```

#### Add model.Obstacle
```mermaid
flowchart
    subgraph **ADD OBSTACLE**
        home[[Home Feed]]
        enterDetails{Enter obstacle type, location and size}
        saved[[model.Obstacle Added to Map]]

        home ==> enterDetails
        enterDetails -.outside map bounds or overlaps existing obstacle.-> home
        enterDetails -.invalid type or size.-> home
        enterDetails -.obstacle added successfully.-> saved
        saved ==> home
    end
```

#### Find model.Route
```mermaid
flowchart
  subgraph **FIND ROUTE**
    home[[Home Feed]]
    enterPoints{Enter start and end coordinates}
    chooseMode{Choose route mode}
    searchPersonal[[Search using own routes only]]
    searchFeed[[Search using all feed routes]]
    found[[Display Found model.Route]]

    home ==> enterPoints
    enterPoints -.coordinates outside map.-> home
    enterPoints -.coordinates valid.-> chooseMode
    chooseMode -.personal routes only.-> searchPersonal
    chooseMode -.all feed routes.-> searchFeed
    searchPersonal -.no path found.-> home
    searchPersonal -.path found.-> found
    searchFeed -.no path found.-> home
    searchFeed -.path found.-> found
    found ==> home
  end
```

---

## Domain Model

### Resources
- [Strava](https://www.strava.com/)
- [UML Class Diagram Guide](https://www.lucidchart.com/pages/uml-class-diagram)

## Changes

Here is what I changed from Phase 4:


- `Stack<T>` interface replaced with the course provided `ca.umanitoba.cs.comp2450.stack.Stack` dependency
- Added persistence layer in `UserPersistence.java` to save and load user data to JSON
- Added test suites `StackTests`, `UserTests`, `AccountManagerTests` and `TestHarness` in `src/test`
## Diagram

```mermaid
classDiagram
    class Stack {
        <>
        push(T item) void
        pop() T
        peek() T
        size() int
        isEmpty() bool
    }
    note for Stack "Preconditions:
        * push: item != null
        * pop: !isEmpty()
        * peek: !isEmpty()
    Postconditions:
        * push: size increases by 1
        * pop: size decreases by 1
        * peek: size unchanged
    "

    class LinkedStack {
        -Node head
        -int size
        push(T item) void
        pop() T
        peek() T
        size() int
        isEmpty() bool
    }
    note for LinkedStack "Class Invariants:
        * size >= 0
        * head == null if and only if size == 0
        * every node has non-null data
        * Node is a private static inner class
    "

    class ExerciseTracker {
        -AccountManager accountManager
        -ExerciseMap map
    }
    note for ExerciseTracker "Class Invariants:
        * accountManager != null
        * map != null
    "

    class AccountManager {
        -List~User~ users
        addUser(User) void
        findByUsername(String) User
        authenticate(String, String) User
        getAllUsers() List~User~
    }
    note for AccountManager "Class Invariants:
        * users != null
        * no null elements in users
        * no two users share the same username
    "

    class PathFinder {
        -ExerciseMap map
        findPath(Coordinate, Coordinate, List~Running~) List~Coordinate~
    }
    note for PathFinder "Class Invariants:
        * map != null
    "

    class FeedManager {
        getFeed(User) List~Running~
        getPersonalActivities(User) List~Running~
    }

    class User {
        -String name
        -String username
        -String password
        -double vo2Max
        -List~Running~ activities
        -List~User~ following
        follow(User) void
        unfollow(User) void
        getFeed() List~Running~
        addActivity(Running) void
        removeActivity(int) bool
        updateProfile(String, String, double) void
    }
    note for User "Class Invariants:
        * name != null and not empty
        * username != null and not empty
        * password != null and not empty
        * vo2Max >= 0
        * activities != null
        * following != null
        * following does not contain this user
    "

    class Running {
        -int id
        -String name
        -double averageSpeed
        -double duration
        -LocalDateTime startTime
        -Route route
        complete() void
        getDistance() double
    }
    note for Running "Class Invariants:
        * id >= 0
        * name != null and not empty
        * averageSpeed >= 0
        * duration >= 0
        * startTime != null
        * route != null
    "

    class Route {
        -List~Coordinate~ path
        -double totalDistance
        getPath() List~Coordinate~
        getTotalDistance() double
    }
    note for Route "Class Invariants:
        * path != null and not empty
        * no null elements in path
        * consecutive points are adjacent
        * totalDistance >= 0
    "

    class ExerciseMap {
        -Grid grid
        -List~Obstacle~ obstacles
        addObstacle(Obstacle) void
        removeObstacle(int) bool
        hasObstacleAt(Coordinate) bool
    }
    note for ExerciseMap "Class Invariants:
        * grid != null
        * obstacles != null
        * every obstacle is inside the grid
        * no two obstacles overlap
    "

    class Obstacle {
        -int id
        -ObstacleType type
        -Coordinate topLeft
        -int width
        -int height
        occupies(Coordinate) bool
    }
    note for Obstacle "Class Invariants:
        * id >= 0
        * type != null
        * topLeft != null
        * width >= 1
        * height >= 1
    "

    class ObstacleType {
        <>
        ROCK
        TREE
        BUSH
        PUDDLE
    }

    class Coordinate {
        -int x
        -int y
        isAdjacentTo(Coordinate) bool
    }
    note for Coordinate "Class Invariants:
        * x >= 0
        * y >= 0
    "

    class Grid {
        -int width
        -int height
        contains(Coordinate) bool
    }
    note for Grid "Class Invariants:
        * width >= 1
        * height >= 1
    "

    Stack <|.. LinkedStack
    PathFinder --> Stack
    PathFinder --> ExerciseMap
    FeedManager --> User
    ExerciseTracker --* AccountManager
    ExerciseTracker --* ExerciseMap
    AccountManager --* User
    User --> User
    User --* Running
    Running --* Route
    Route --* Coordinate
    ExerciseMap --* Obstacle
    ExerciseMap --* Grid
    Obstacle --* Coordinate
    Obstacle --> ObstacleType
```

---

## Bug Reports

* `BadStack1`
    * `isEmpty` always returns `true` even after pushing items onto the stack
    * `peek` throws `EmptyStackException` when the stack is not empty

* `BadStack2`
    * `pop` does not remove items from the stack, size does not decrease after popping
    * LIFO order is broken, returns wrong values when popping multiple items

* `BadStack3`
    * `size` always returns one less than the actual number of items in the stack
    * `pop` does not decrease size correctly

* `BadStack4`
    * `peek` removes the item from the stack instead of just looking at it, behaves like `pop`

* `BadStack5`
    * No bugs found, all tests pass

---

# Running


* The functional application can be started by running the `main` method in `Main.java`.
* All tests can be run by running the `main` method in `TestHarness.java` in the `src/test` folder.
---

## Dependencies

- [Google Guava 32.1.3](https://repo1.maven.org/maven2/com/google/guava/guava/32.1.3-jre/guava-32.1.3-jre.jar) — place `guava-32.1.3-jre.jar` in the `src` folder
- [ca.umanitoba.cs.comp2450 stack](https://home.cs.umanitoba.ca/~fbristow/2450-dependencies/) 
- [javax.json 1.1.4](https://mvnrepository.com/artifact/org.glassfish/javax.json/1.1.4)

---

## Commands

- `HELP` — List all commands
- `CREATE ACCOUNT` — Create a new account
- `SIGN IN` — Sign in to your account
- `SIGN OUT` — Sign out
- `UPDATE PROFILE` — Update your name, password and VO2Max
- `VIEW FEED` — View your activity feed
- `FOLLOW` — Follow another user
- `ADD ACTIVITY` — Record a new running activity
- `ADD OBSTACLE` — Add an obstacle to the map
- `FIND ROUTE` — Find a route between two points
- `SHOW MAP` — Display the map
- `SHOW OBSTACLES` — List all obstacles
- `SHOW ACTIVITIES` — List your activities
- `REMOVE ACTIVITY` — Remove an activity
- `REMOVE OBSTACLE` — Remove an obstacle
- `EXIT` / `QUIT` — Exit the program

---

## Input Formats

- **Coordinates** → `x y` (e.g. `3 5`)
- **Obstacle ID** → integer
- **Activity ID** → integer
- **Date/Time** → `yyyy-MM-dd HH:mm` (e.g. `2026-03-10 07:00`)
- **Obstacle types** → `ROCK`, `TREE`, `BUSH`, `PUDDLE`
- **Route entry** → enter coordinates one by one, type `DONE` when finished
---

## Map Symbols

- `.` — Empty
- `>` — Activity route
- `*` — model.Obstacle
