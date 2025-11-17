CREATE DATABASE airport_panel;
USE airport_panel;

CREATE TABLE flights (
  id INT AUTO_INCREMENT PRIMARY KEY,
  flight_number VARCHAR(10),
  airline VARCHAR(100),
  origin VARCHAR(100),
  destination VARCHAR(100),
  scheduled_time DATETIME,
  estimated_time DATETIME,
  status VARCHAR(20),
  gate VARCHAR(10)
);

INSERT INTO flights (flight_number, airline, origin, destination, scheduled_time, estimated_time, status, gate) VALUES
('AV123','Avianca','La Paz','Santa Cruz','2025-11-10 16:00:00','2025-11-10 16:00:00','SCHEDULED','A1'),
('LA456','LATAM','Cochabamba','La Paz','2025-11-10 17:30:00','2025-11-10 18:00:00','DELAYED','B3'),
('IB789','Iberia','Madrid','La Paz','2025-11-10 20:00:00','2025-11-10 20:00:00','SCHEDULED','C5');
