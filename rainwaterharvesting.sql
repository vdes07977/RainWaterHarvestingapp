-- 🌧 RAINWATER HARVESTING DATABASE (FINAL VERSION - NO ERRORS)

-- STEP 1: Recreate Database Safely
DROP DATABASE IF EXISTS rainwaterharvesting;
CREATE DATABASE rainwaterharvesting;
USE rainwaterharvesting;

-- STEP 2: Create Main Entity - RainwaterTank
DROP TABLE IF EXISTS RainwaterTank;
CREATE TABLE RainwaterTank (
    Tank_ID INT AUTO_INCREMENT PRIMARY KEY,
    Capacity INT NOT NULL,
    Location VARCHAR(100) NOT NULL,
    Type VARCHAR(50) NOT NULL
);

-- STEP 3: Create Entity - RainEvent
DROP TABLE IF EXISTS RainEvent;
CREATE TABLE RainEvent (
    Event_ID INT AUTO_INCREMENT PRIMARY KEY,
    Date DATE,
    RainfallAmount DECIMAL(5,2),
    CollectedWater INT
);

-- STEP 4: Create Relationship Table - Stores (RainEvent ↔ RainwaterTank)
DROP TABLE IF EXISTS Stores;
CREATE TABLE Stores (
    Event_ID INT,
    Tank_ID INT,
    StoredAmount INT,
    PRIMARY KEY (Event_ID, Tank_ID),
    FOREIGN KEY (Event_ID) REFERENCES RainEvent(Event_ID)
        ON DELETE CASCADE,
    FOREIGN KEY (Tank_ID) REFERENCES RainwaterTank(Tank_ID)
        ON DELETE CASCADE
);

-- STEP 5: Create Entity - UsageLog
DROP TABLE IF EXISTS UsageLog;
CREATE TABLE UsageLog (
    Usage_ID INT AUTO_INCREMENT PRIMARY KEY,
    Tank_ID INT,
    Date DATE,
    AmountUsed INT,
    Purpose VARCHAR(100),
    FOREIGN KEY (Tank_ID) REFERENCES RainwaterTank(Tank_ID)
        ON DELETE CASCADE
);

-- STEP 6: Create Entity - Maintenance
DROP TABLE IF EXISTS Maintenance;
CREATE TABLE Maintenance (
    Maintenance_ID INT AUTO_INCREMENT PRIMARY KEY,
    Tank_ID INT,
    Date DATE,
    Description VARCHAR(200),
    Cost DECIMAL(10,2),
    FOREIGN KEY (Tank_ID) REFERENCES RainwaterTank(Tank_ID)
        ON DELETE CASCADE
);

-- STEP 7: Insert Sample Data into RainwaterTank
INSERT INTO RainwaterTank (Capacity, Location, Type) VALUES
(5000, 'Building A Terrace', 'Concrete'),
(8000, 'Building B Garden', 'Plastic'),
(10000, 'Hostel Roof', 'Concrete'),
(4000, 'Library Area', 'Plastic');

-- STEP 8: Insert Sample Data into RainEvent
INSERT INTO RainEvent (Date, RainfallAmount, CollectedWater) VALUES
('2025-07-12', 45.5, 3000),
('2025-08-04', 60.2, 5000);

-- STEP 9: Insert Data into Stores (Many-to-Many Relation)
INSERT INTO Stores (Event_ID, Tank_ID, StoredAmount) VALUES
(1, 1, 1500),
(1, 2, 1000),
(2, 3, 4000),
(2, 4, 2500);

-- STEP 10: Insert Data into UsageLog
INSERT INTO UsageLog (Tank_ID, Date, AmountUsed, Purpose) VALUES
(1, '2025-07-15', 800, 'Gardening'),
(2, '2025-07-18', 1200, 'Cleaning'),
(3, '2025-07-20', 1800, 'Toilet Flushing'),
(4, '2025-07-25', 700, 'Drinking Water Treatment');

-- STEP 11: Insert Data into Maintenance
INSERT INTO Maintenance (Tank_ID, Date, Description, Cost) VALUES
(1, '2025-06-10', 'Tank Cleaning', 500.00),
(2, '2025-06-25', 'Pipe Repair', 750.00),
(3, '2025-07-01', 'Filter Replacement', 1200.00),
(4, '2025-07-10', 'Leak Fixing', 400.00);

-- STEP 12: Test - View All Data
SELECT * FROM RainwaterTank;
SELECT * FROM RainEvent;
SELECT * FROM Stores;
SELECT * FROM UsageLog;
SELECT * FROM Maintenance;

-- STEP 13: Optional - Calculate Average Water Level
SELECT AVG(StoredAmount) AS Average_Stored_Water FROM Stores;
