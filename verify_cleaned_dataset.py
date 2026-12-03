from pathlib import Path
from PIL import Image
import hashlib

BASE = Path("dataset/cleaned")

SPLITS = ["train", "validation", "test"]

hash_locations = {}
total_images = 0
corrupt_images = []

print("\nSTYLEMATE CLEANED DATASET VERIFICATION")
print("=" * 55)

for split in SPLITS:

    split_path = BASE / split

    print(f"\n{split.upper()} DATASET")
    print("-" * 40)

    categories = sorted(
        folder for folder in split_path.iterdir()
        if folder.is_dir()
    )

    split_total = 0

    for category in categories:

        images = [
            p for p in category.iterdir()
            if p.suffix.lower() in
            [".jpg", ".jpeg", ".png", ".webp"]
        ]

        valid_count = 0

        for image_path in images:

            try:
                with Image.open(image_path) as img:
                    img.verify()

                sha = hashlib.sha256(
                    image_path.read_bytes()
                ).hexdigest()

                hash_locations.setdefault(sha, []).append(
                    (split, category.name, image_path.name)
                )

                valid_count += 1

            except Exception:
                corrupt_images.append(str(image_path))

        split_total += valid_count

        print(f"{category.name}: {valid_count}")

    total_images += split_total

    print("Split total:", split_total)

# Check exact duplicates across all splits
duplicates = {
    sha: locations
    for sha, locations in hash_locations.items()
    if len(locations) > 1
}

print("\n" + "=" * 55)
print("FINAL VERIFICATION")
print("=" * 55)

print("Total valid images:", total_images)
print("Corrupt images:", len(corrupt_images))
print("Exact duplicate groups:", len(duplicates))
print("Categories:", len(list((BASE / "train").iterdir())))

if corrupt_images:
    print("\nCorrupt image examples:")
    for item in corrupt_images[:10]:
        print(item)

if duplicates:
    print("\nDuplicate examples:")
    for locations in list(duplicates.values())[:5]:
        print(locations)

if not corrupt_images and not duplicates:
    print("\nDATASET VERIFICATION PASSED!")

else:
    print("\nPLEASE REVIEW DATASET ISSUES.")