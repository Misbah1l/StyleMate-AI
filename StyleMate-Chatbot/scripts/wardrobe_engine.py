import json
import random
from itertools import product
from pathlib import Path


class StyleMateWardrobeEngine:

    def __init__(self):
        self.base_dir = Path(__file__).resolve().parent.parent
        self.wardrobe_file = self.base_dir / "wardrobe.json"

        self.wardrobe = []
        self.last_outfit_names = []

        self.refresh_wardrobe()

        # Colour pairs that usually coordinate well.
        self.compatible_colors = {
            "white": {
                "black", "blue", "navy", "beige", "cream",
                "grey", "brown", "pink", "green", "red",
                "lavender", "floral"
            },
            "black": {
                "white", "beige", "cream", "grey", "blue",
                "pink", "red", "green", "floral"
            },
            "blue": {
                "white", "black", "beige", "cream", "grey",
                "brown", "pink", "floral"
            },
            "navy": {
                "white", "beige", "cream", "grey", "pink",
                "blue", "floral"
            },
            "beige": {
                "white", "black", "blue", "navy", "brown",
                "cream", "green", "pink", "floral"
            },
            "cream": {
                "black", "blue", "navy", "beige", "brown",
                "green", "pink", "floral"
            },
            "grey": {
                "white", "black", "blue", "navy", "pink",
                "red", "green", "lavender", "floral"
            },
            "brown": {
                "white", "beige", "cream", "blue", "green",
                "pink", "floral"
            },
            "pink": {
                "white", "black", "beige", "cream", "grey",
                "navy", "brown", "blue"
            },
            "green": {
                "white", "black", "beige", "cream", "brown",
                "grey", "navy"
            },
            "red": {
                "white", "black", "grey", "navy", "beige"
            },
            "lavender": {
                "white", "grey", "black", "navy", "beige"
            },
            "floral": {
                "white", "black", "beige", "cream", "blue"
            }
        }

    # -------------------------------
    # Load and refresh wardrobe data
    # -------------------------------

    def load_wardrobe(self):

        if not self.wardrobe_file.exists():
            return []

        try:
            with open(
                self.wardrobe_file,
                "r",
                encoding="utf-8"
            ) as file:
                data = json.load(file)

            items = data.get("items", [])

            if not isinstance(items, list):
                print("Warning: 'items' must be a list in wardrobe.json.")
                return []

            return items

        except (json.JSONDecodeError, OSError):
            print("Warning: Unable to load wardrobe.json.")
            return []

    def refresh_wardrobe(self):
        self.wardrobe = self.load_wardrobe()

    # -------------------------------
    # Basic wardrobe functions
    # -------------------------------

    def get_items(self, category):

        return [
            item for item in self.wardrobe
            if item.get("category", "").lower() == category.lower()
        ]

    def get_wardrobe_summary(self):

        self.refresh_wardrobe()

        if not self.wardrobe:
            return "Your wardrobe is currently empty."

        categories = {}

        for item in self.wardrobe:
            category = item.get("category", "Other")
            categories[category] = categories.get(category, 0) + 1

        lines = [
            f"You currently have {len(self.wardrobe)} wardrobe items."
        ]

        for category, count in sorted(categories.items()):
            lines.append(f"{category}: {count} items")

        return "\n".join(lines)

    # -------------------------------
    # Colour matching
    # -------------------------------

    def normalize_color(self, color):

        color = (color or "").strip().lower()

        # Convert common colour variations to one standard name.
        aliases = {
            "navy blue": "navy",
            "dark blue": "navy",
            "light blue": "blue",
            "off-white": "cream",
            "off white": "cream",
            "ivory": "cream",
            "tan": "beige",
            "multicolour": "floral",
            "multi-color": "floral",
            "multi color": "floral"
        }

        return aliases.get(color, color)

    def get_color_score(self, first_item, second_item):

        first_color = self.normalize_color(first_item.get("color", ""))
        second_color = self.normalize_color(second_item.get("color", ""))

        # Missing colour information: neutral score.
        if not first_color or not second_color:
            return 1

        # Same colour can work as a monochrome outfit.
        if first_color == second_color:
            return 2

        # Check known compatible colour pairs.
        if second_color in self.compatible_colors.get(first_color, set()):
            return 3

        if first_color in self.compatible_colors.get(second_color, set()):
            return 3

        # Unknown colour pairs receive a lower score, not a rejection.
        return 1

    # -------------------------------
    # Occasion preferences
    # -------------------------------

    def get_occasion_score(self, item, occasion):

        if not occasion:
            return 0

        occasion = occasion.lower()
        name = item.get("name", "").lower()
        category = item.get("category", "").lower()

        score = 0

        if occasion in ["university", "casual", "everyday"]:
            if any(word in name for word in [
                "jeans", "t-shirt", "sneaker", "sneakers",
                "casual", "shirt"
            ]):
                score += 2

        elif occasion in ["office", "formal"]:
            if any(word in name for word in [
                "trouser", "trousers", "blazer", "formal",
                "shirt", "loafer"
            ]):
                score += 2

        elif occasion in ["party", "wedding", "birthday"]:
            if category == "dresses":
                score += 2

            if any(word in name for word in [
                "dress", "formal", "blazer", "heels"
            ]):
                score += 1

        return score

    # -------------------------------
    # Outfit selection helpers
    # -------------------------------

    def choose_best_pair(self, tops, bottoms, occasion=None):

        combinations = list(product(tops, bottoms))

        if not combinations:
            return None, None

        scored_combinations = []

        for top, bottom in combinations:

            score = self.get_color_score(top, bottom)

            score += self.get_occasion_score(top, occasion)
            score += self.get_occasion_score(bottom, occasion)

            scored_combinations.append((score, top, bottom))

        best_score = max(pair[0] for pair in scored_combinations)

        best_combinations = [
            pair for pair in scored_combinations
            if pair[0] == best_score
        ]

        _, selected_top, selected_bottom = random.choice(best_combinations)

        return selected_top, selected_bottom

    def choose_shoes(self, shoes, outfit):

        if not shoes:
            return None

        scored_shoes = []

        for shoe in shoes:

            score = 0

            for outfit_item in outfit:
                score += self.get_color_score(shoe, outfit_item)

            scored_shoes.append((score, shoe))

        best_score = max(item[0] for item in scored_shoes)

        best_shoes = [
            shoe for score, shoe in scored_shoes
            if score == best_score
        ]

        return random.choice(best_shoes)

    def choose_optional_item(self, items, outfit):

        if not items or random.choice([True, False]) is False:
            return None

        scored_items = []

        for item in items:

            score = 0

            for outfit_item in outfit:
                score += self.get_color_score(item, outfit_item)

            scored_items.append((score, item))

        best_score = max(item[0] for item in scored_items)

        best_items = [
            item for score, item in scored_items
            if score == best_score
        ]

        return random.choice(best_items)

    # -------------------------------
    # Main outfit recommendation
    # -------------------------------

    def recommend_outfit(self, occasion=None):

        self.refresh_wardrobe()

        if not self.wardrobe:
            return (
                "Your wardrobe is empty. "
                "Please add some clothing items first."
            )

        tops = self.get_items("Tops")
        bottoms = self.get_items("Bottoms")
        dresses = self.get_items("Dresses")
        shoes = self.get_items("Shoes")
        outerwear = self.get_items("Outerwear")
        accessories = self.get_items("Accessories")

        outfit = []

                # Choose clothing according to the occasion.
        occasion_key = (occasion or "").strip().lower()

        dress_occasions = {
            "party",
            "wedding",
            "birthday"
        }

        separates_occasions = {
            "university",
            "casual",
            "everyday",
            "office",
            "formal"
        }

        if occasion_key in dress_occasions and dresses:
            use_dress = True

        elif occasion_key in separates_occasions and tops and bottoms:
            use_dress = False

        else:
            use_dress = bool(dresses) and (
                not tops or not bottoms or random.choice([True, False])
            )

        if use_dress:
            outfit.append(random.choice(dresses))

        elif tops and bottoms:

            selected_top, selected_bottom = self.choose_best_pair(
                tops,
                bottoms,
                occasion
            )

            outfit.extend([selected_top, selected_bottom])

        elif dresses:
            outfit.append(random.choice(dresses))

        elif tops:
            outfit.append(random.choice(tops))

        elif bottoms:
            outfit.append(random.choice(bottoms))

        else:
            return (
                "I need at least a top, bottom or dress "
                "in your wardrobe to suggest an outfit."
            )

        # Add the best colour-matching shoes, if available.
        selected_shoes = self.choose_shoes(shoes, outfit)

        if selected_shoes:
            outfit.append(selected_shoes)

        # Add optional outerwear and accessories.
        selected_outerwear = self.choose_optional_item(outerwear, outfit)

        if selected_outerwear:
            outfit.append(selected_outerwear)

        selected_accessory = self.choose_optional_item(accessories, outfit)

        if selected_accessory:
            outfit.append(selected_accessory)

        # Avoid returning the exact same outfit consecutively.
        current_names = [
            item.get("name", "Clothing item")
            for item in outfit
        ]

        if current_names == self.last_outfit_names:
            alternative_bottoms = [
                item for item in bottoms
                if item.get("name") not in current_names
            ]

            if alternative_bottoms and tops and len(outfit) >= 2:
                new_bottom = random.choice(alternative_bottoms)
                outfit[1] = new_bottom

                current_names = [
                    item.get("name", "Clothing item")
                    for item in outfit
                ]

        self.last_outfit_names = current_names

        # Build the response.
        lines = [
            "Based on your wardrobe, here is an outfit suggestion:"
        ]

        if occasion:
            lines.append(f"Occasion: {occasion.title()}")

        lines.append("")

        for item in outfit:

            name = item.get("name", "Clothing item")
            color = item.get("color", "")

            if color:
                lines.append(f"- {name} ({color})")
            else:
                lines.append(f"- {name}")

        lines.append("")
        lines.append(
            "This suggestion uses items already saved in your wardrobe "
            "and prioritizes coordinated colours."
        )

        return "\n".join(lines)