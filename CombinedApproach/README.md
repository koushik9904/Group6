# CombinedApproach: Enhanced MCF-FM with Historical Demand Integration

## Overview

This is the **enhanced version** of the MCF-FM (Minimum Cost Flow Fleet Management) system that builds upon the baseline implementation by integrating historical demand signals. This project demonstrates a hybrid approach that combines predictive demand estimation with historical demand correction for improved fleet management performance.

## Key Enhancements over Baseline

### New Features
- **STP Integration**: Blends historical demand signals into existing region weight computation
- **Hybrid Weight Algorithm**: Combines MCF weights with STP ratios for better demand prediction
- **STPDataLoader**: New utility class for loading and normalizing historical pickup/dropoff data
- **Configurable Beta Parameter**: Adjustable blending factor for historical vs. predictive weights

### Core Algorithm
```
W_hybrid(region, t) = W_mcf(region, t) × (1 + beta × STP_ratio(region, t))

STP_ratio(region, t) = clamp(raw(region,t) / maxRaw(t), 0.0, 1.0)
raw(region, t) = pickupCount − lambda × dropoffCount
maxRaw(t) = max over all regions at time slot t
```

## Installation and Setup

### Step 1: Install Dependencies (Same as Baseline)

#### System Requirements
- **Java 8 or higher**
- **Apache Maven**
- **Google OR-Tools** (follow baseline installation instructions)

#### OR-Tools Installation
Refer to the baseline Method 1 README for detailed OR-Tools installation instructions for your platform.

### Step 2: Prepare STP Data

#### Create Historical Data File
Generate `model/stp_data.txt` from historical NYC TLC trip records, formatted as:

```
hexAddr  timeSlot  pickupCount  dropoffCount
882a100891fffff  96  210  85
882a100893fffff  96  185  92
...
```

#### Example File
Use `model/stp_data_example.txt` as a format reference for the required data structure.

### Step 3: Generate Prediction Files (Required for First Run)

The prediction files were removed to meet GitHub size limits. You need to generate them before running the simulation:

**Option A: Use Existing Training Data**
1. Place your NYC TLC trip data in `datasets/yellow_tripdata_2016-06-01_busyhours.csv`
2. Run training script to generate predictions:
   ```bash
   cd MCF-FM
   java -cp "target/classes:target/dependency/*" MapCreator
   ```
3. This will generate the required prediction files in the `model/` directory

**Option B: Download Pre-trained Models**
1. Contact the project maintainer for pre-trained prediction models
2. Place the following files in the `model/` directory:
   - `intersectionPickup_1_6_pred.txt`
   - `pickup_pred_1_6.txt`
   - `dropoff_pred_1_6.txt`
   - `trafficPatternItem_pred_1_6.txt`

**Note**: Without these prediction files, the simulation will not run properly.

## Running the Enhanced System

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

### Step 4: Testing Different Beta Values

To test different blending factors, modify `beta` in `src/UserExamples/GlobalParameters.java`:

| Beta Value | Expected Effect |
|------------|-----------------|
| 0.0 | Baseline (no STP integration) |
| 0.3 | Conservative blend - slight demand bias |
| 0.5 | Moderate blend |
| 1.0 | Strong history - use cautiously |

For each test:
1. Update `public static double beta = X.X;` in `GlobalParameters.java`
2. Run: `mvn compile` (if you changed parameters)
3. Run: `mvn exec:exec`
4. Record performance metrics

With `beta > 0` and valid `stp_data.txt`, you should see console output:
```
[STP] region=882a100891fffff t=96 base=3.2000 stp=0.8200 hybrid=5.8240
```

If these lines don't appear with `beta > 0`, check that the STP file exists and contains valid data.

## New and Modified Files

| File | Change Type | Description |
|------|-------------|-------------|
| `src/UserExamples/STPDataLoader.java` | **NEW** | Loads and normalizes historical pickup/dropoff data |
| `src/UserExamples/GlobalParameters.java` | **MODIFIED** | Added `beta=0.3` and `stp_file` parameters |
| `src/UserExamples/MCFFleetManager.java` | **MODIFIED** | Updated `getRegionWeight()` method with hybrid algorithm |
| `etc/config.properties` | **MODIFIED** | Added `mcf.beta` and `mcf.stp_file` configuration |
| `model/stp_data_example.txt` | **NEW** | Example STP input file with real region hex addresses |

## Project Structure

```
CombinedApproach/
├── MCF-FM/
│   ├── src/                    # Source code (enhanced with STP integration)
│   │   └── UserExamples/
│   │       ├── STPDataLoader.java    # NEW: Historical data loader
│   │       ├── MCFFleetManager.java # MODIFIED: Hybrid weight algorithm
│   │       └── GlobalParameters.java # MODIFIED: Beta parameter
│   ├── test/                   # Test files
│   ├── model/                  # Model files and STP data
│   │   └── stp_data_example.txt    # NEW: Example STP data format
│   ├── datasets/               # Dataset files
│   ├── maps/                   # Map files
│   ├── etc/                    # Configuration files (enhanced)
│   ├── native-libs/            # Native libraries
│   ├── pom.xml                 # Maven configuration
│   └── walkthrough.md          # Detailed technical walkthrough
└── README.md                   # This file
```

## Configuration Parameters

### New Parameters in GlobalParameters.java
```java
public static double beta = 0.3;                    // STP blending factor (0.0 = baseline)
public static String stp_file = "model/stp_data.txt"; // STP data file path
```

### Configuration File Settings
Add to `etc/config.properties`:
```properties
# STP Integration Parameters
mcf.beta=0.3
mcf.stp_file=model/stp_data.txt
```

## Performance Comparison

### Expected Improvements
- **Better Demand Prediction**: Historical data complements predictive models
- **Reduced Search Times**: More accurate region weighting
- **Improved Resource Utilization**: Better agent positioning

### Testing Methodology
1. Run baseline (beta = 0.0) and record metrics
2. Test multiple beta values (0.3, 0.5, 1.0)
3. Compare:
   - Average agent search time
   - Average resource wait time  
   - Resource expiration percentage
   - Total assignments and abortions

## Troubleshooting

### STP Integration Issues
- **No STP Console Output**: Verify `stp_data.txt` exists and is properly formatted
- **All Ratios = 0**: Check time slot alignment and hex address consistency
- **Weight Explosion**: Reduce beta value if weights become too large (avoid beta > 0.5)

### Common Issues (Same as Baseline)
- **OR-Tools Installation**: Follow baseline troubleshooting guide
- **Java Version**: Ensure Java 8+ is installed
- **Maven Dependencies**: Verify all OR-Tools JARs are properly installed

## Build Verification

Clean build to ensure all changes compile correctly:
```bash
mvn clean install -DskipTests
```

Expected output:
```
[INFO] BUILD SUCCESS
[INFO] Total time:  17.635 s
[INFO] Finished at: 2026-04-20T20:26:10+05:30
```

## Technical Documentation

For detailed implementation information, see:
- `walkthrough.md` - Comprehensive technical walkthrough
- Inline code comments in modified files
- Original baseline documentation for core MCF-FM functionality

## Citation

If you use this enhanced code, please cite the original paper:
```
Lingfeng Ming, Qi Hu, Ming Dong, Bolong Zheng: An Effective Fleet Management Strategy for Collaborative Spatio-Temporal Searching: GIS Cup. SIGSPATIAL/GIS 2020: 651-654.
```

## Additional Information

- The hybrid model is **backward-compatible**: setting `beta = 0.0` or omitting STP file recovers the original MCF baseline exactly
- STP ratios are clamped to [0, 1] to ensure pure additive boost with no negative weighting
- Default `beta = 0.3` provides conservative historical demand integration
