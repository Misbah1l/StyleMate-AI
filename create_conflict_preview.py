from pathlib import Path
from PIL import Image, ImageDraw
import pandas as pd
import math

# Original dataset
dataset_path = Path(
    r"E:\Downloads\StyleMate-AI-Model\downloads\AIG-Dataset\AIG-Dataset\AIG-Dataset\AIG-Dataset"
)

# CSV report
csv_path = Path(
    "analysis_reports/cross_category_duplicates.csv"
)

# Output folder
output_folder = Path("conflict_previews")
output_folder.mkdir(exist_ok=True)

# Read duplicate report
df = pd.read_csv(csv_path)

# Keep only Hoodies and T-Shirts conflicts
df = df[
    df["Categories In Group"] == "Hoodies, T-Shirts"
]

# One representative image per duplicate group
df = df.drop_duplicates(subset=["Duplicate Group"])

records = []

for _, row in df.iterrows():

    image_path = Path(row["Path"])

    if image_path.exists():
        records.append({
            "group": row["Duplicate Group"],
            "path": image_path
        })

# Preview settings
images_per_page = 25
columns = 5
cell_width = 200
cell_height = 230

total_pages = math.ceil(len(records) / images_per_page)

print("\nCREATING HOODIES / T-SHIRTS CONFLICT PREVIEWS")
print("=" * 50)

for page in range(total_pages):

    start = page * images_per_page
    end = start + images_per_page

    page_records = records[start:end]

    rows = math.ceil(len(page_records) / columns)

    sheet = Image.new(
        "RGB",
        (columns * cell_width, rows * cell_height),
        "white"
    )

    draw = ImageDraw.Draw(sheet)

    for index, record in enumerate(page_records):

        try:
            with Image.open(record["path"]) as img:

                img = img.convert("RGB")
                img.thumbnail((170, 175))

                x = (index % columns) * cell_width
                y = (index // columns) * cell_height

                image_x = x + (cell_width - img.width) // 2
                image_y = y + 5

                sheet.paste(img, (image_x, image_y))

                draw.text(
                    (x + 10, y + 185),
                    f"Group: {record['group']}",
                    fill="black"
                )

                draw.text(
                    (x + 10, y + 205),
                    "Hoodies / T-Shirts",
                    fill="black"
                )

        except Exception as error:
            print("Skipped:", record["path"], error)

    output_file = output_folder / f"hoodies_tshirts_page_{page + 1}.jpg"

    sheet.save(output_file, quality=95)

    print("Generated:", output_file)

print("\nTOTAL CONFLICT GROUPS:", len(records))
print("TOTAL PREVIEW PAGES:", total_pages)
print("\nPREVIEWS GENERATED SUCCESSFULLY!")
