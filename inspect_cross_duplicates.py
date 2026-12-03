import csv
from pathlib import Path
from collections import defaultdict

report_path = Path(
    "analysis_reports/exact_duplicates_report.csv"
)

output_path = Path(
    "analysis_reports/cross_category_duplicates.csv"
)

groups = defaultdict(list)

with open(report_path, "r", encoding="utf-8") as file:

    reader = csv.DictReader(file)

    for row in reader:
        groups[row["Duplicate Group"]].append(row)

cross_category_groups = []

for group_id, images in groups.items():

    categories = sorted({
        item["Category"] for item in images
    })

    if len(categories) > 1:

        for item in images:

            cross_category_groups.append({
                "Duplicate Group": group_id,
                "Category": item["Category"],
                "Image": item["Image"],
                "Path": item["Path"],
                "Categories In Group": ", ".join(categories)
            })

with open(output_path, "w", newline="", encoding="utf-8") as file:

    fields = [
        "Duplicate Group",
        "Category",
        "Image",
        "Path",
        "Categories In Group"
    ]

    writer = csv.DictWriter(file, fieldnames=fields)

    writer.writeheader()
    writer.writerows(cross_category_groups)

print("\nCROSS-CATEGORY DUPLICATE INVESTIGATION")
print("=" * 45)

print(
    "Duplicate groups:",
    len({
        row["Duplicate Group"]
        for row in cross_category_groups
    })
)

print("Total image records:", len(cross_category_groups))

print("\nReport saved:", output_path)
