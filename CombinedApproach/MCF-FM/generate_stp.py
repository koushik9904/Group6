import pandas as pd
import h3

print("Reading CSV...")
df = pd.read_csv('datasets/yellow_tripdata_2016-06-01_busyhours.csv')
print(f"Loaded {len(df)} rows.")

with open('model/regions.txt') as f:
    valid_regions = set(f.read().splitlines())

stp_data = {}

def get_slot(dt):
    return (dt.hour * 60 + dt.minute) // 5

df['tpep_pickup_datetime'] = pd.to_datetime(df['tpep_pickup_datetime'])
df['tpep_dropoff_datetime'] = pd.to_datetime(df['tpep_dropoff_datetime'])

print("Processing rows...")
for _, row in df.iterrows():
    try:
        pickup_hex = h3.latlng_to_cell(row['pickup_latitude'], row['pickup_longitude'], 8)
        dropoff_hex = h3.latlng_to_cell(row['dropoff_latitude'], row['dropoff_longitude'], 8)
        
        pickup_slot = get_slot(row['tpep_pickup_datetime'])
        dropoff_slot = get_slot(row['tpep_dropoff_datetime'])
        
        if pickup_hex in valid_regions:
            key = (pickup_hex, pickup_slot)
            if key not in stp_data: stp_data[key] = [0, 0]
            stp_data[key][0] += 1
            
        if dropoff_hex in valid_regions:
            key = (dropoff_hex, dropoff_slot)
            if key not in stp_data: stp_data[key] = [0, 0]
            stp_data[key][1] += 1
    except Exception:
        pass

print("Writing output...")
with open('model/stp_data.txt', 'w') as f:
    for (hex_addr, slot), (pk, dp) in stp_data.items():
        f.write(f"{hex_addr}\t{slot}\t{pk}\t{dp}\n")

print("Done! Created model/stp_data.txt")
