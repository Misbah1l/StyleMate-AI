from pathlib import Path
from PIL import Image, ImageFilter
from collections import defaultdict
import numpy as np
import random
import csv

# Original dataset
dataset_path = Path(
    r"E:\Downloads\StyleMate-AI-Model\downloads\AIG-Dataset\AIG-Dataset\AIG-Dataset\AIG-Dataset"
)

# Output folder
output_folder = Path("analysis_reports")
output_folder.mkdir(exist_ok=True)

categories = [
    "Blouses", "Coats", "Dresses", "Hoodies",
    "Jackets_Vests", "Jeans", "Pants", "Shirts",
    "Shorts", "Skirts", "Sweaters", "Trousers",
    "T-Shirts"
]

extensions = {".jpg", ".jpeg", ".png", ".webp"}

SAMPLE_SIZE = 500
random.seed(42)

results = []
image_scores = []

print("\nSTYLEMATE IMAGE SHARPNESS ANALYSIS")
print("=" * 55)

for category in categories:

    folder = dataset_path / category

    images = [
        file for file in folder.rglob("*")
        if file.is_file() and file.suffix.lower() in extensions
    ]

    samples = random.sample(
        images,
        min(SAMPLE_SIZE, len(images))
    )

    scores = []

    print(f"\nAnalyzing: {category}")

    for index, image_path in enumerate(samples, start=1):

        try:
            with Image.open(image_path) as img:

                # Standardize image size and grayscale
                img = img.convert("L")
                img = img.resize((224, 224))

                # Apply Laplacian edge filter
                laplacian = img.filter(
                    ImageFilter.Kernel(
                        (3, 3),
                        [0, 1, 0,
                         1, -4, 1,
                         0, 1, 0],
                        scale=1
                    )
                )

                # Calculate variance
                score = float(
                    np.var(np.asarray(laplacian, dtype=np.float32))
                )

                scores.append(score)

                image_scores.append({
                    "Category": category,
                    "Image": image_path.name,
                    "Sharpness Score": round(score, 3)
                })

        except Exception as error:
            print(f"Skipped: {image_path.name} - {error}")

    if scores:

        median_score = float(np.median(scores))
        p10 = float(np.percentile(scores, 10))
        p90 = float(np.percentile(scores, 90))

        results.append({
            "Category": category,
            "Images Checked": len(scores),
            "Median Sharpness": round(median_score, 3),
            "10th Percentile": round(p10, 3),
            "90th Percentile": round(p90, 3)
        })

        print(f"  Images checked: {len(scores)}")
        print(f"  Median sharpness: {median_score:.3f}")
        print(f"  10th percentile: {p10:.3f}")
        print(f"  90th percentile: {p90:.3f}")

# Save category summary
summary_path = output_folder / "sharpness_summary.csv"

with open(summary_path, "w", newline="", encoding="utf-8") as file:

    writer = csv.DictWriter(
        file,
        fieldnames=results[0].keys()
    )

    writer.writeheader()
    writer.writerows(results)

# Save individual image scores
details_path = output_folder / "sharpness_image_details.csv"

with open(details_path, "w", newline="", encoding="utf-8") as file:

    writer = csv.DictWriter(
        file,
        fieldnames=image_scores[0].keys()
    )

    writer.writeheader()
    writer.writerows(image_scores)

# Find lowest-scoring 10% within each category
low_quality = []

for category in categories:

    category_images = [
        item for item in image_scores
        if item["Category"] == category
    ]

    if not category_images:
        continue

    threshold = np.percentile(
        [item["Sharpness Score"] for item in category_images],
        10
    )

    for item in category_images:

        if item["Sharpness Score"] <= threshold:
            low_quality.append(item)

low_path = output_folder / "low_sharpness_candidates.csv"

with open(low_path, "w", newline="", encoding="utf-8") as file:

    writer = csv.DictWriter(
        file,
        fieldnames=["Category", "Image", "Sharpness Score"]
    )

    writer.writeheader()
    writer.writerows(low_quality)

print("\n" + "=" * 55)
print("SHARPNESS ANALYSIS COMPLETED!")
print("=" * 55)

print(f"Total images analyzed: {len(image_scores)}")
print(f"Potential low-sharpness candidates: {len(low_quality)}")

print("\nReports saved:")
print(summary_path)
print(details_path)
print(low_path)
