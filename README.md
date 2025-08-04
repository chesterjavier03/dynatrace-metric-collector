# Dynatrace Metric Collector

A Java Spring Boot application for collecting and processing metrics from Dynatrace APIs.

---

## Features

- Collects metric data from Dynatrace endpoints
- Multithreaded data fetching and processing
- Extensible service and entity architecture
- Configurable via properties

---

## Project Structure

```
dynatrace-metric-collector/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── ai/
│   │   │       └── curix/
│   │   │           └── collector/
│   │   │               ├── DynatraceMetricCollectorApplication.java  # Main Spring Boot entry point
│   │   │               ├── entity/      # Data models for metrics, entities, etc.
│   │   │               ├── exception/   # Custom exception handling
│   │   │               ├── service/     # Business logic and metric collection services
│   │   │               ├── thread/      # Multithreaded data collection logic
│   │   │               └── utility/     # Utility classes (e.g., JSON mappers)
│   │   └── resources/
│   └── test/
├── pom.xml            # Maven build configuration
├── mvnw, mvnw.cmd     # Maven wrapper scripts
├── HELP.md            # Additional help and troubleshooting
└── README.md          # Project documentation (this file)
```

---

## Getting Started

### Prerequisites

- Java 17+ (or as specified in `pom.xml`)
- Maven 3.x

### Build

```bash
mvn clean package
```

### Run

```bash
mvn spring-boot:run
```
or
```bash
java -jar target/dynatrace-metric-collector-*.jar
```

### Configuration

Edit `src/main/resources/application.properties` to set your Dynatrace API URI, token, and other settings.

---

## Usage

The application will start collecting metrics from Dynatrace as configured. Review logs for collection status and errors.

---

## Development

- Main logic in `CollectorService` and `MetricValuesThread`
- Entities in `entity/`
- Extend services or entities to support new metric types or endpoints

---

## Authors

👋 Chester Javier <br />
chesterjavier03@gmail.com <br />
[https://chesterjavier03.vercel.app/](https://chesterjavier03.vercel.app/)<br />

## License

[MIT](LICENSE)
