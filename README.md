# Smart Climate Control - Multi-Agent System (JADE & Fuzzy Logic)

An intelligent, decentralized climate control system built using the **JADE (Java Agent Development Framework)** and driven by a custom **Fuzzy Logic Controller**. The project simulates a smart room environment (e.g., a conference hall) where environmental factors dynamically change, and an automated HVAC agent makes human-like decisions to maintain optimal comfort.

---

## System Architecture

The project is designed around the core principles of **Multi-Agent Systems (MAS)**, where autonomous entities communicate asynchronously via ACL (Agent Communication Language) messages.



The system consists of three main components:

1. **`EnvironmentAgent` (The Room):** * Simulates the physical space.
   * Maintains state variables: Temperature (°C), Humidity (%), and Crowding level (0-10 scale).
   * Introduces random natural fluctuations over time.
   * Applies corrective HVAC actions.

2. **`ClimateControlAgent` (The Smart Thermostat):**
   * Acts as the brain of the HVAC system.
   * Periodically requests environmental updates from the room every 2 seconds.
   * Consults the Fuzzy Controller to determine the best course of action.
   * Sends command actions back to the environment.

3. **`FuzzyController` (The Decision Maker):**
   * A pure mathematical engine utilizing **Fuzzy Logic**.
   * Translates crisp numeric inputs into linguistic values (e.g., *Cold, Comfortable, Hot*).
   * Evaluates rules and outputs a clear-cut decision (`COOL`, `HEAT`, `VENTILATE`, `DEHUMIDIFY`, or `IDLE`).

---

## Protocol & Communication Flow

The agents interact in a continuous loop utilizing a request-response protocol:

```text
 [ClimateControlAgent]                   [EnvironmentAgent]
          |                                       |
          | ----- 1. REQUEST: "GET_STATE" ------> | (Updates state naturally)
          | <---- 2. INFORM: "temp;humid;crowd" - |
          |                                       |
   (Runs Fuzzy Logic)                             |
          |                                       |
          | ----- 3. REQUEST: "ACTION:COOL" ----> | (Applies action rules)
          | <---- 4. INFORM: "ACTION_APPLIED" --- |
```


## Fuzzy Logic Decision Matrix

Instead of rigid thresholds, inputs are mapped using functions into  scores (0.0 to 1.0).

-   **`COOL` Score:** Directly proportional to how **Hot** it is.
    
-   **`HEAT` Score:** Directly proportional to how **Cold** it is.
    
-   **`DEHUMIDIFY` Score:** Triggered when conditions are too **Humid**.
    
-   **`VENTILATE` Score:** Evaluated using `Math.max(humid, crowded)` — triggers if the room is either suffocatingly humid _OR_ heavily packed with people.
    
-   **`IDLE` Score:** High only when temperature and humidity are perfectly balanced, and the room is mostly empty.
    

The system evaluates all scores simultaneously and executes the action with the **highest truth value**.


## Getting Started

### Prerequisites

-   Java JDK 8 or higher
    
-   [JADE Framework Jar](https://jade.tilab.com/)
    

### How to Run

1.  Compile the java files inside the `smartclimate` package:
    
    Bash
    ```
    javac -cp jade.jar smartclimate/*.java
    
    ```
    
2.  Launch the JADE main container, initializing both agents:
    
    Bash
    
    ```
    java -cp jade.jar:.. jade.Boot -gui -agents environment:smartclimate.EnvironmentAgent;climate:smartclimate.ClimateControlAgent
    
    ```
    

##  Sample Output Logs


```
[Environment] Started.
[Environment] Initial state: T=25.0°C, H=65.0%, crowding=7.0

[ClimateControl] Sensed environment:
[ClimateControl] Temperature = 25.12
[ClimateControl] Humidity = 66.23
[ClimateControl] Crowding = 7.15
[Fuzzy] cold=0.0 hot=0.42 humid=0.56 crowded=0.38
[ClimateControl] Fuzzy decision = DEHUMIDIFY
[Environment] Applied action: DEHUMIDIFY
