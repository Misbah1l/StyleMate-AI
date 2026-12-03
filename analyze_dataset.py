from pathlib import Path
from PIL import Image
from collections import Counter
import csv

# Dataset location
dataset_path = Path(
    r"E:\Downloads\StyleMate-AI-Model\downloads\AIG-Dataset\AIG-Dataset\AIG-Dataset\AIG-Dataset"
)

# Report location
report_folder = Path("analysis_reports")
report_folder.mkdir(exist_ok=True)

categories = [
    "Blouses", "Coats", "Dresses", "Hoodies",
    "Jackets_Vests", "Jeans", "Pants", "Shirts",
    "Shorts", "Skirts", "Sweaters", "Trousers",
    "T-Shirts"
]

extensions = {".jpg", ".jpeg", ".png", ".webp"}

report = []

grand_total = 0
grand_valid = 0
grand_invalid = 0

print("\nSTYLEMATE COMPLETE DATASET ANALYSIS")
print("=" * 50)

for category in categories:

    folder = dataset_path / category

    images = [
        file for file in folder.rglob("*")
        if file.is_file() and file.suffix.lower() in extensions
    ]

    dimensions = Counter()
    valid = 0
    invalid = 0
    small_files = 0
    total_size = 0

    print(f"\nAnalyzing: {category}")

    for index, image_path in enumerate(images, start=1):

        try:
            file_size = image_path.stat().st_size
            total_size += file_size

            if file_size < 10 * 1024:
                small_files += 1

            with Image.open(image_path) as img:
                dimensions[img.size] += 1
                img.verify()

            valid += 1

        except Exception:
            invalid += 1

        if index % 1000 == 0:
            print(f"  Checked {index}/{len(images)} images")

    grand_total += len(images)
    grand_valid += valid
    grand_invalid += invalid

    most_common_dimension = (
        dimensions.most_common(1)[0][0]
        if dimensions else "N/A"
    )

    average_size_mb = (
        total_size / len(images) / (1024 * 1024)
        if images else 0
    )

    report.append({
        "Category": category,
        "Total Images": len(images),
        "Valid Images": valid,
        "Invalid Images": invalid,
        "Most Common Resolution": most_common_dimension,
        "Different Resolutions": len(dimensions),
        "Files Under 10KB": small_files,
        "Average File Size MB": round(average_size_mb, 3)
    })

    print(f"  Total: {len(images)}")
    print(f"  Valid: {valid}")
    print(f"  Invalid: {invalid}")
    print(f"  Common Resolution: {most_common_dimension}")
    print(f"  Small Files (<10KB): {small_files}")

# Save CSV report
csv_path = report_folder / "dataset_quality_report.csv"

with open(csv_path, "w", newline="", encoding="utf-8") as file:

    writer = csv.DictWriter(
        file,
        fieldnames=report[0].keys()
    )

    writer.writeheader()
    writer.writerows(report)

print("\n" + "=" * 50)
print("FINAL DATASET SUMMARY")
print("=" * 50)

print(f"Total Images: {grand_total}")
print(f"Valid Images: {grand_valid}")
print(f"Invalid Images: {grand_invalid}")

print(f"\nReport saved at: {csv_path}")
print("\nDATASET ANALYSIS COMPLETED!")