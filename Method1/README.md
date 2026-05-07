# Method 1: MCF-FM Baseline Fleet Management System

## Overview

This is the **baseline version** of the MCF-FM (Minimum Cost Flow Fleet Management) system for collaborative spatio-temporal searching. This project was submitted to ACM SIGSPATIAL GIS CUP 2020 and implements a sophisticated fleet management strategy using graph convolutional networks and optimization techniques.

## Key Features

- **Spatial Partitioning**: Uses Uber H3 library to divide space into hexagon regions
- **Demand Prediction**: Employs deep convolutional networks (GCN) for spatiotemporal resource prediction
- **Dynamic Travel Speed**: Uses MLP to predict dynamic travel speeds of agents
- **Collaborative Repositioning**: Guides idle agents based on region weights to avoid "herding" effects
- **Optimization**: Models fleet management as Minimum Cost Flow problem using Google OR-Tools
- **Continuous Dispatch**: Replaces nearest greedy dispatch with serial dispatch strategy

## Prerequisites

### System Requirements
- **Java 8 or higher**
- **Apache Maven** for building the project
- **Google OR-Tools** (installation instructions below)

### Platform-Specific Requirements

#### Windows 10 64-bit (x86_64)
- Install [Microsoft Visual C++ Redistributable for Visual Studio 2019](https://visualstudio.microsoft.com/zh-hans/downloads/?q=Visual+C%2B%2B+Redistributable+for+Visual+Studio)

#### Linux Ubuntu 20.04 64-bit
- Standard Linux development tools

## Installation and Setup

### Step 1: Download OR-Tools Library

#### For Windows:
1. Download [OR-Tools library for Java](https://developers.google.com/optimization/install/java/windows)
2. Extract the folder and rename it to `lib` under the project directory
3. Copy `jniortools.dll` from the lib folder into `C:\Windows\System32`

#### For Linux:
1. Download [OR-Tools library for Java](https://developers.google.com/optimization/install/java/linux)
2. Extract the folder and rename it to `ubuntu-lib` under the project directory
3. Copy all files from `ubuntu-lib` folder into `/usr/lib/`

### Step 2: Install OR-Tools JAR Dependencies

Navigate to the project root directory and run:

#### Windows:
```bash
cd lib
mvn install:install-file -Dfile=com.google.ortools.jar -DgroupId=com.google.ortools -DartifactId=com-google-ortools -Dversion=7.8.7959 -Dpackaging=jar
mvn install:install-file -Dfile=protobuf.jar -DgroupId=com.google.ortools -DartifactId=protobuf -Dversion=7.8.7959 -Dpackaging=jar
```

#### Linux:
```bash
mvn install:install-file -Dfile=./ubuntu-lib/com.google.ortools.jar -DgroupId=com.google.ortools -DartifactId=com-google-ortools -Dversion=7.8.7959 -Dpackaging=jar
mvn install:install-file -Dfile=./ubuntu-lib/protobuf.jar -DgroupId=com.google.ortools -DartifactId=protobuf -Dversion=7.8.7959 -Dpackaging=jar
```

### Step 3: Generate Prediction Files (Required for First Run)

The prediction files were removed to meet GitHub size limits. You need to generate them before running the simulation:

**Option A: Use Existing Training Data**
1. Place your NYC TLC trip data in `datasets/yellow_tripdata_2016-06-01_busyhours.csv`
2. Run the training script to generate predictions:
   ```bash
   cd MCF-FM
   java -cp "target/classes:target/dependency/*" MapCreator
   ```
3. This will generate the required prediction files in the `model/` directory

**Option B: Download Pre-trained Models**
1. Contact the project maintainer for pre-trained prediction models
2. Place the following files in `model/` directory:
   - `intersectionPickup_1_6_pred.txt`
   - `pickup_pred_1_6.txt`
   - `dropoff_pred_1_6.txt`
   - `trafficPatternItem_pred_1_6.txt`

**Note**: Without these prediction files, the simulation will not run properly.

## Running the Simulation

### Step 1: Build the Project
```bash
mvn install
```

### Step 2: Compile
```bash
mvn compile
```

### Step 3: Run Simulation
```bash
mvn exec:exec
```

## Expected Results

With the default configuration, the simulation runs on the Manhattan road network with 5000 agents using trip records from June 1st, 2016 (8:00am - 10:00pm). The simulation should complete in a few minutes with results similar to:

```
average agent search time: 416 seconds 
average resource wait time: 61 seconds 
resource expiration percentage: 0%

average agent cruise time: 345 seconds 
average agent approach time: 52 seconds 
average resource trip time: 673 seconds 
total number of assignments: 236267
total number of abortions: 24
total number of searches: 236267  
```

## Project Structure

```
Method 1/
├── MCF-FM/
│   ├── src/                    # Source code
│   ├── test/                   # Test files
│   ├── model/                  # Model files and data
│   ├── datasets/               # Dataset files
│   ├── maps/                   # Map files
│   ├── etc/                    # Configuration files
│   ├── native-libs/            # Native libraries
│   └── pom.xml                 # Maven configuration
└── README.md                   # This file
```

## Troubleshooting

### IntelliJ IDEA Issues
If you encounter build problems in IntelliJ, refer to: https://stackoverflow.com/questions/58819070/google-or-tools-in-intellij-unsatisfiedlinkerror

### Common Issues
- **OR-Tools Installation**: Ensure all native libraries are properly installed in system directories
- **Java Version**: Verify you're using Java 8 or higher
- **Maven Dependencies**: Make sure all OR-Tools JARs are correctly installed in local Maven repository

## Citation

If you use this code, please cite:
```
Lingfeng Ming, Qi Hu, Ming Dong, Bolong Zheng: An Effective Fleet Management Strategy for Collaborative Spatio-Temporal Searching: GIS Cup. SIGSPATIAL/GIS 2020: 651-654.
```

## Additional Information

For detailed prerequisites and OR-Tools installation, refer to: https://developers.google.com/optimization/install
