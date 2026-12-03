from pathlib import Path
from PIL import Image
from collections import Counter

dataset_path = Path(
    r"E:\Downloads\StyleMate-AI-Model\downloads\AIG-Dataset\AIG-Dataset\AIG-Dataset\AIG-Dataset"
)

categories = [
    "Blouses", "Coats", "Dresses", "Hoodies",
    "Jackets_Vests", "Jeans", "Pants", "Shirts",
    "Shorts", "Skirts", "Sweaters", "Trousers",
    "T-Shirts"
]

extensions = {".jpg", ".jpeg", ".png", ".webp"}

print("\nSTYLEMATE DATASET QUALITY CHECK\n")

for category in categories:

    folder = dataset_path / category

    images = [
        file for file in folder.iterdir()
        if file.suffix.lower() in extensions
    ]

    sizes = Counter()
    valid = 0
    invalid = 0

    # First 100 images of each category
    for image_path in images[:100]:

        try:
            with Image.open(image_path) as img:
                sizes[img.size] += 1
                img.verify()
                valid += 1

        except Exception:
            invalid += 1

    print(f"\nCategory: {category}")
    print(f"Total images: {len(images)}")
    print(f"Valid sample images: {valid}")
    print(f"Invalid sample images: {invalid}")
    print(f"Image dimensions: {sizes.most_common(5)}")

print("\nQUALITY CHECK COMPLETED!")