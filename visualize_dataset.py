from pathlib import Path
from PIL import Image, ImageDraw
import random

# Original dataset location
dataset_path = Path(
    r"E:\Downloads\StyleMate-AI-Model\downloads\AIG-Dataset\AIG-Dataset\AIG-Dataset\AIG-Dataset"
)

# Preview output folder
output_path = Path("dataset_preview")
output_path.mkdir(exist_ok=True)

categories = [
    "Blouses", "Coats", "Dresses", "Hoodies",
    "Jackets_Vests", "Jeans", "Pants", "Shirts",
    "Shorts", "Skirts", "Sweaters", "Trousers",
    "T-Shirts"
]

extensions = {".jpg", ".jpeg", ".png", ".webp"}

random.seed(42)

print("\nGENERATING DATASET PREVIEWS\n")

for category in categories:

    folder = dataset_path / category

    images = [
        file for file in folder.iterdir()
        if file.suffix.lower() in extensions
    ]

    # Select 12 random images
    samples = random.sample(images, min(12, len(images)))

    # Contact sheet settings
    cell_width = 220
    cell_height = 260
    columns = 4
    rows = (len(samples) + columns - 1) // columns

    sheet = Image.new(
        "RGB",
        (columns * cell_width, rows * cell_height),
        "white"
    )

    draw = ImageDraw.Draw(sheet)

    for index, image_path in enumerate(samples):

        try:
            with Image.open(image_path) as img:

                img = img.convert("RGB")
                img.thumbnail((190, 210))

                x = (index % columns) * cell_width
                y = (index // columns) * cell_height

                image_x = x + (cell_width - img.width) // 2
                image_y = y + 10

                sheet.paste(img, (image_x, image_y))

                draw.text(
                    (x + 10, y + 225),
                    f"{category} - {index + 1}",
                    fill="black"
                )

        except Exception as error:
            print(f"Skipped: {image_path.name} | {error}")

    output_file = output_path / f"{category}_preview.jpg"

    sheet.save(output_file, quality=95)

    print(f"Generated: {output_file}")

print("\nALL PREVIEWS GENERATED SUCCESSFULLY!")