from pathlib import Path
import pandas as pd

# Input report
input_file = Path("analysis_reports/cross_category_duplicates.csv")

# Output review file
output_folder = Path("analysis_reports")
output_folder.mkdir(exist_ok=True)

output_file = output_folder / "hoodies_tshirts_review.csv"

# Read duplicate report
df = pd.read_csv(input_file)

# Filter exact Hoodies / T-Shirts conflicts
df = df[
    df["Categories In Group"] == "Hoodies, T-Shirts"
].copy()

review_records = []

# Process each duplicate group
for group_id, group_data in df.groupby("Duplicate Group"):

    hoodie_paths = group_data[
        group_data["Category"] == "Hoodies"
    ]["Path"].tolist()

    tshirt_paths = group_data[
        group_data["Category"] == "T-Shirts"
    ]["Path"].tolist()

    all_images = group_data["Image"].tolist()

    review_records.append({
        "Duplicate Group": group_id,
        "Image": all_images[0] if all_images else "",
        "Hoodies Files": " | ".join(hoodie_paths),
        "T-Shirts Files": " | ".join(tshirt_paths),
        "Decision": "",
        "Notes": ""
    })

# Create review DataFrame
review_df = pd.DataFrame(review_records)

# Save CSV
review_df.to_csv(output_file, index=False)

print("\nMANUAL REVIEW FILE CREATED")
print("=" * 40)
print("Total groups:", len(review_df))
print("Output:", output_file)

print("\nDecision options:")
print("Hoodie")
print("T-Shirt")
print("Exclude")

print("\nOpen the CSV in Excel and fill the Decision column.")
