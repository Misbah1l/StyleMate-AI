from pathlib import Path
from collections import defaultdict
import hashlib
import csv

# Original dataset location
dataset_path = Path(
    r"E:\Downloads\StyleMate-AI-Model\downloads\AIG-Dataset\AIG-Dataset\AIG-Dataset\AIG-Dataset"
)

# Report folder
report_folder = Path("analysis_reports")
report_folder.mkdir(exist_ok=True)

categories = [
    "Blouses", "Coats", "Dresses", "Hoodies",
    "Jackets_Vests", "Jeans", "Pants", "Shirts",
    "Shorts", "Skirts", "Sweaters", "Trousers",
    "T-Shirts"
]

extensions = {".jpg", ".jpeg", ".png", ".webp"}

# Store images by their SHA-256 hash
hash_groups = defaultdict(list)

total_checked = 0
failed = 0

print("\nSTYLEMATE DUPLICATE IMAGE ANALYSIS")
print("=" * 55)

for category in categories:

    folder = dataset_path / category

    images = [
        file for file in folder.rglob("*")
        if file.is_file() and file.suffix.lower() in extensions
    ]

    print(f"\nScanning: {category}")

    for index, image_path in enumerate(images, start=1):

        try:
            digest = hashlib.sha256()

            with open(image_path, "rb") as image_file:

                for chunk in iter(
                    lambda: image_file.read(1024 * 1024),
                    b""
                ):
                    digest.update(chunk)

            hash_value = digest.hexdigest()

            hash_groups[hash_value].append({
                "Category": category,
                "Image": image_path.name,
                "Path": str(image_path)
            })

            total_checked += 1

        except Exception as error:
            failed += 1
            print(f"Skipped: {image_path.name} - {error}")

        if index % 2000 == 0:
            print(f"  Checked {index}/{len(images)} images")

# Find duplicate groups
duplicate_groups = [
    group
    for group in hash_groups.values()
    if len(group) > 1
]

duplicate_rows = []

for group_number, group in enumerate(duplicate_groups, start=1):

    categories_found = sorted({
        item["Category"] for item in group
    })

    for item in group:

        duplicate_rows.append({
            "Duplicate Group": group_number,
            "Category": item["Category"],
            "Image": item["Image"],
            "Path": item["Path"],
            "Number Of Copies": len(group),
            "Categories In Group": ", ".join(categories_found)
        })

# Save duplicate report
report_path = report_folder / "exact_duplicates_report.csv"

with open(report_path, "w", newline="", encoding="utf-8") as file:

    fieldnames = [
        "Duplicate Group",
        "Category",
        "Image",
        "Path",
        "Number Of Copies",
        "Categories In Group"
    ]

    writer = csv.DictWriter(file, fieldnames=fieldnames)
    writer.writeheader()
    writer.writerows(duplicate_rows)

# Summary
duplicate_image_count = sum(
    len(group) for group in duplicate_groups
)

extra_copies = sum(
    len(group) - 1 for group in duplicate_groups
)

cross_category_groups = sum(
    len({item["Category"] for item in group}) > 1
    for group in duplicate_groups
)

print("\n" + "=" * 55)
print("DUPLICATE ANALYSIS SUMMARY")
print("=" * 55)

print(f"Total images checked: {total_checked}")
print(f"Failed checks: {failed}")
print(f"Unique file hashes: {len(hash_groups)}")
print(f"Duplicate groups: {len(duplicate_groups)}")
print(f"Images in duplicate groups: {duplicate_image_count}")
print(f"Extra duplicate copies: {extra_copies}")
print(f"Cross-category duplicate groups: {cross_category_groups}")

print(f"\nReport saved: {report_path}")
print("\nDUPLICATE ANALYSIS COMPLETED!")
