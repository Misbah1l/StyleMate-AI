from pathlib import Path
from collections import defaultdict
import hashlib
import random
import shutil
import pandas as pd

# -----------------------------------------
# PATHS
# -----------------------------------------

SOURCE = Path(
    r"E:\Downloads\StyleMate-AI-Model\downloads\AIG-Dataset\AIG-Dataset\AIG-Dataset\AIG-Dataset"
)

CROSS_REPORT = Path("analysis_reports/cross_category_duplicates.csv")

OUTPUT = Path("dataset/cleaned")

# Reproducible split
random.seed(42)

# -----------------------------------------
# SETTINGS
# -----------------------------------------

TRAIN_RATIO = 0.80
VALIDATION_RATIO = 0.10
TEST_RATIO = 0.10

# -----------------------------------------
# CHECK INPUTS
# -----------------------------------------

if not SOURCE.exists():
    raise FileNotFoundError(f"Dataset source not found: {SOURCE}")

if not CROSS_REPORT.exists():
    raise FileNotFoundError(f"Cross-category report not found: {CROSS_REPORT}")

# -----------------------------------------
# LOAD CROSS-CATEGORY CONFLICTS
# -----------------------------------------

report = pd.read_csv(CROSS_REPORT)

conflict_paths = set()

for value in report["Path"].dropna():
    conflict_paths.add(
        str(Path(value).resolve()).lower()
    )

print("\nSTYLEMATE DATASET CLEANING")
print("=" * 50)
print("Cross-category conflict records:", len(conflict_paths))

# -----------------------------------------
# FIND CATEGORY FOLDERS
# -----------------------------------------

categories = sorted(
    folder.name for folder in SOURCE.iterdir()
    if folder.is_dir()
)

print("Categories found:", len(categories))

# -----------------------------------------
# CLEAN EACH CATEGORY
# -----------------------------------------

for category in categories:

    print(f"\nProcessing: {category}")

    category_folder = SOURCE / category

    unique_images = []
    seen_hashes = set()

    total = 0
    conflicts_removed = 0
    duplicates_removed = 0

    for image_path in category_folder.iterdir():

        if not image_path.is_file():
            continue

        if image_path.suffix.lower() not in [
            ".jpg", ".jpeg", ".png", ".webp"
        ]:
            continue

        total += 1

        normalized_path = str(image_path.resolve()).lower()

        # Exclude cross-category conflicts
        if normalized_path in conflict_paths:
            conflicts_removed += 1
            continue

        # Calculate exact file hash
        sha = hashlib.sha256()

        try:
            with open(image_path, "rb") as file:
                for chunk in iter(lambda: file.read(1024 * 1024), b""):
                    sha.update(chunk)

        except Exception as error:
            print("Skipped unreadable file:", image_path, error)
            continue

        file_hash = sha.hexdigest()

        # Remove exact duplicates within this category
        if file_hash in seen_hashes:
            duplicates_removed += 1
            continue

        seen_hashes.add(file_hash)
        unique_images.append(image_path)

    # Shuffle deterministically
    random.shuffle(unique_images)

    count = len(unique_images)

    train_end = int(count * TRAIN_RATIO)
    validation_end = train_end + int(count * VALIDATION_RATIO)

    split_data = {
        "train": unique_images[:train_end],
        "validation": unique_images[train_end:validation_end],
        "test": unique_images[validation_end:]
    }

    # Copy into separate cleaned dataset
    for split_name, images in split_data.items():

        destination = OUTPUT / split_name / category
        destination.mkdir(parents=True, exist_ok=True)

        for image_path in images:
            shutil.copy2(
                image_path,
                destination / image_path.name
            )

    print("Original images:", total)
    print("Cross-category conflicts excluded:", conflicts_removed)
    print("Same-category duplicates removed:", duplicates_removed)
    print("Unique images retained:", count)
    print("Training:", len(split_data["train"]))
    print("Validation:", len(split_data["validation"]))
    print("Testing:", len(split_data["test"]))

print("\n" + "=" * 50)
print("DATASET CLEANING AND SPLITTING COMPLETED!")
print("Output folder:", OUTPUT.resolve())
print("\nOriginal dataset has NOT been modified.")
