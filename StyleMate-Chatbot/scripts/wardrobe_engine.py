import json
import random
from itertools import product
from pathlib import Path


class StyleMateWardrobeEngine:

    def __init__(self):

        self.base_dir = Path(__file__).resolve().parent.parent

        self.wardrobe_file = self.base_dir / "wardrobe.json"
        self.preferences_file = self.base_dir / "user_preferences.json"

        self.wardrobe = []
        self.preferences = {}
        self.last_outfit_names = []

        self.refresh_wardrobe()
        self.preferences = self.load_preferences()

        self.compatible_colors = {

            "white": {
                "black", "blue", "navy", "beige", "cream",
                "grey", "brown", "pink", "green", "red",
                "lavender", "floral", "gold", "silver"
            },

            "black": {
                "white", "beige", "cream", "grey", "blue",
                "pink", "red", "green", "floral", "gold", "silver"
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
                "cream", "green", "pink", "floral", "gold"
            },

            "cream": {
                "black", "blue", "navy", "beige", "brown",
                "green", "pink", "floral", "gold"
            },

            "grey": {
                "white", "black", "blue", "navy", "pink",
                "red", "green", "lavender", "floral", "silver"
            },

            "brown": {
                "white", "beige", "cream", "blue", "green",
                "pink", "floral"
            },

            "pink": {
                "white", "black", "beige", "cream", "grey",
                "navy", "brown", "blue", "silver"
            },

            "green": {
                "white", "black", "beige", "cream", "brown",
                "grey", "navy", "gold"
            },

            "red": {
                "white", "black", "grey", "navy", "beige", "gold"
            },

            "lavender": {
                "white", "grey", "black", "navy", "beige", "silver"
            },

            "floral": {
                "white", "black", "beige", "cream", "blue"
            },

            "gold": {
                "white", "black", "beige", "cream", "brown", "red"
            },

            "silver": {
                "white", "black", "grey", "pink", "lavender", "blue"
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
    # User preferences
    # -------------------------------

    def load_preferences(self):

        if not self.preferences_file.exists():
            return {}

        try:

            with open(
                self.preferences_file,
                "r",
                encoding="utf-8"
            ) as file:

                data = json.load(file)

            if isinstance(data, dict):
                return data

            return {}

        except (json.JSONDecodeError, OSError):

            print("Warning: Unable to load user preferences.")
            return {}

    def refresh_preferences(self):

        self.preferences = self.load_preferences()

    def get_preference_score(self, item):

        score = 0

        color = self.normalize_color(
            item.get("color", "")
        )

        category = item.get("category", "").lower()

        preferred_colors = [
            self.normalize_color(c)
            for c in self.preferences.get(
                "preferred_colors", []
            )
        ]

        avoided_colors = [
            self.normalize_color(c)
            for c in self.preferences.get(
                "avoided_colors", []
            )
        ]

        preferred_categories = [
            c.lower()
            for c in self.preferences.get(
                "preferred_categories", []
            )
        ]

        if color in preferred_colors:
            score += 3

        if color in avoided_colors:
            score -= 5

        if category in preferred_categories:
            score += 2

        return score

    # -------------------------------
    # Style preference matching
    # -------------------------------

    def get_item_styles(self, item):

        styles = item.get("styles", [])

        if not isinstance(styles, list):
            return []

        return [
            str(style).strip().lower()
            for style in styles
        ]

    def matches_requested_style(self, item, requested_style):

        if not requested_style:
            return True

        item_styles = self.get_item_styles(item)

        return requested_style.strip().lower() in item_styles

    def filter_by_style(self, items, requested_style):

        if not requested_style:
            return items

        return [
            item for item in items
            if self.matches_requested_style(
                item, requested_style
            )
        ]

    def get_style_score(self, item, requested_style=None):

        item_styles = self.get_item_styles(item)

        preferred_styles = [
            str(style).strip().lower()
            for style in self.preferences.get(
                "preferred_styles", []
            )
        ]

        if requested_style:

            if requested_style.lower() in item_styles:
                return 15

            return -15

        score = 0

        for style in preferred_styles:

            if style in item_styles:
                score += 3

        return score

    # -------------------------------
    # Occasion normalization
    # -------------------------------

    def normalize_occasion(self, occasion):

        if not occasion:
            return ""

        value = str(occasion).strip().lower()

        aliases = {

            "shaadi": "wedding",
            "shadi": "wedding",
            "marriage": "wedding",

            "nikah": "nikkah",
            "nikkah": "nikkah",

            "barat": "baraat",
            "baraat": "baraat",

            "reception": "walima",

            "birthday party": "birthday",
            "birthday celebration": "birthday",

            "dinner party": "party",
            "night out": "party",
            "get together": "party",

            "everyday": "casual",
            "daily wear": "casual",
            "casual outing": "casual",

            "college": "university",
            "campus": "university",

            "workplace": "office",
            "job interview": "interview",
            "business meeting": "office"
        }

        return aliases.get(value, value)

    def item_matches_occasion(self, item, occasion):

        occasion = self.normalize_occasion(occasion)

        if not occasion:
            return True

        item_occasions = item.get("occasions")

        # Preserve compatibility with older wardrobe records.
        if not isinstance(item_occasions, list) or not item_occasions:
            return True

        normalized = {
            self.normalize_occasion(value)
            for value in item_occasions
        }

        return occasion in normalized

    def filter_by_occasion(self, items, occasion):

        if not occasion:
            return items

        return [
            item for item in items
            if self.item_matches_occasion(item, occasion)
        ]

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

            categories[category] = (
                categories.get(category, 0) + 1
            )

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
            "multi color": "floral",

            "champagne": "gold",
            "pastel pink": "pink"
        }

        return aliases.get(color, color)

    def get_color_score(self, first_item, second_item):

        first_color = self.normalize_color(
            first_item.get("color", "")
        )

        second_color = self.normalize_color(
            second_item.get("color", "")
        )

        if not first_color or not second_color:
            return 1

        if first_color == second_color:
            return 2

        if second_color in self.compatible_colors.get(
            first_color, set()
        ):
            return 3

        if first_color in self.compatible_colors.get(
            second_color, set()
        ):
            return 3

        return 1

    # -------------------------------
    # Occasion scoring
    # -------------------------------

    def get_occasion_score(self, item, occasion):

        if not occasion:
            return 0

        occasion = self.normalize_occasion(occasion)

        name = item.get("name", "").lower()
        category = item.get("category", "").lower()

        if not self.item_matches_occasion(item, occasion):
            return -100

        score = 0

        if occasion in ["university", "casual", "shopping"]:

            if category in ["tops", "bottoms"]:
                score += 2

            if any(word in name for word in [
                "jeans", "t-shirt", "sneaker",
                "sneakers", "casual", "shirt",
                "crossbody", "flats"
            ]):
                score += 3

        elif occasion in ["office", "formal", "interview"]:

            if any(word in name for word in [
                "trouser", "trousers", "blazer",
                "formal", "shirt", "loafer",
                "heels", "dress shoes", "flats"
            ]):
                score += 3

            if category == "outerwear" and "blazer" in name:
                score += 3

            if any(word in name for word in [
                "sneaker", "sneakers", "flip flop"
            ]):
                score -= 10

        elif occasion in [
            "wedding", "nikkah", "mehndi", "mayun",
            "baraat", "walima", "engagement",
            "party", "birthday"
        ]:

            if category == "dresses":
                score += 8

            if any(word in name for word in [
                "embroidered", "fancy", "formal",
                "maxi", "gown", "lehenga",
                "sharara", "gharara"
            ]):
                score += 4

            if any(word in name for word in [
                "heels", "sandals", "khussa",
                "clutch", "potli"
            ]):
                score += 3

            if any(word in name for word in [
                "sneaker", "sneakers", "flip flop"
            ]):
                score -= 20

        return score

    # -------------------------------
    # Select best item from a category
    # -------------------------------

    def choose_best_item(
        self, items, occasion=None, requested_style=None
    ):

        if not items:
            return None

        items = self.filter_by_occasion(items, occasion)

        items = self.filter_by_style(
            items, requested_style
        )

        if not items:
            return None

        scored_items = []

        for item in items:

            score = 0

            score += self.get_occasion_score(
                item, occasion
            )

            score += self.get_preference_score(item)

            score += self.get_style_score(
                item, requested_style
            )

            scored_items.append((score, item))

        best_score = max(
            score for score, item in scored_items
        )

        best_items = [
            item for score, item in scored_items
            if score == best_score
        ]

        return random.choice(best_items)

    # -------------------------------
    # Outfit selection helpers
    # -------------------------------

    def choose_best_pair(
        self, tops, bottoms, occasion=None, requested_style=None
    ):

        tops = self.filter_by_occasion(tops, occasion)
        bottoms = self.filter_by_occasion(bottoms, occasion)

        tops = self.filter_by_style(tops, requested_style)
        bottoms = self.filter_by_style(bottoms, requested_style)

        combinations = list(product(tops, bottoms))

        if not combinations:
            return None, None

        scored_combinations = []

        for top, bottom in combinations:

            score = self.get_color_score(top, bottom)

            score += self.get_occasion_score(top, occasion)
            score += self.get_occasion_score(bottom, occasion)

            score += self.get_preference_score(top)
            score += self.get_preference_score(bottom)

            score += self.get_style_score(
                top, requested_style
            )

            score += self.get_style_score(
                bottom, requested_style
            )

            scored_combinations.append(
                (score, top, bottom)
            )

        best_score = max(
            pair[0] for pair in scored_combinations
        )

        best_combinations = [
            pair for pair in scored_combinations
            if pair[0] == best_score
        ]

        _, selected_top, selected_bottom = random.choice(
            best_combinations
        )

        return selected_top, selected_bottom

    # -------------------------------
    # Occasion-aware shoes
    # -------------------------------

    def choose_shoes(
        self, shoes, outfit, occasion=None, requested_style=None
    ):

        if not shoes:
            return None

        shoes = self.filter_by_occasion(shoes, occasion)

        shoes = self.filter_by_style(
            shoes, requested_style
        )

        if not shoes:
            return None

        scored_shoes = []

        for shoe in shoes:

            score = 0

            for outfit_item in outfit:

                score += self.get_color_score(
                    shoe, outfit_item
                )

            score += self.get_occasion_score(
                shoe, occasion
            )

            score += self.get_preference_score(shoe)

            score += self.get_style_score(
                shoe, requested_style
            )

            scored_shoes.append((score, shoe))

        best_score = max(
            item[0] for item in scored_shoes
        )

        best_shoes = [
            shoe for score, shoe in scored_shoes
            if score == best_score
        ]

        return random.choice(best_shoes)

    # -------------------------------
    # Optional item selection
    # -------------------------------

    def choose_optional_item(
        self,
        items,
        outfit,
        occasion=None,
        requested_style=None
    ):

        if not items:
            return None

        items = self.filter_by_occasion(items, occasion)

        items = self.filter_by_style(
            items, requested_style
        )

        if not items:
            return None

        if random.choice([True, False]) is False:
            return None

        scored_items = []

        for item in items:

            score = 0

            for outfit_item in outfit:

                score += self.get_color_score(
                    item, outfit_item
                )

            score += self.get_occasion_score(
                item, occasion
            )

            score += self.get_preference_score(item)

            score += self.get_style_score(
                item, requested_style
            )

            scored_items.append((score, item))

        best_score = max(
            item[0] for item in scored_items
        )

        best_items = [
            item for score, item in scored_items
            if score == best_score
        ]

        return random.choice(best_items)

    # -------------------------------
    # Main outfit recommendation
    # -------------------------------

    def recommend_outfit(
        self, occasion=None, requested_style=None
    ):

        self.refresh_wardrobe()
        self.refresh_preferences()

        if not self.wardrobe:

            return (
                "Your wardrobe is currently empty. "
                "Please add some clothing items first."
            )

        tops = self.get_items("Tops")
        bottoms = self.get_items("Bottoms")
        dresses = self.get_items("Dresses")
        shoes = self.get_items("Shoes")
        outerwear = self.get_items("Outerwear")
        accessories = self.get_items("Accessories")

        outfit = []

        occasion_key = self.normalize_occasion(occasion)

        if requested_style:
            requested_style = requested_style.strip().lower()

        if requested_style:

            tops = self.filter_by_style(
                tops, requested_style
            )

            bottoms = self.filter_by_style(
                bottoms, requested_style
            )

            dresses = self.filter_by_style(
                dresses, requested_style
            )

            shoes = self.filter_by_style(
                shoes, requested_style
            )

            outerwear = self.filter_by_style(
                outerwear, requested_style
            )

            accessories = self.filter_by_style(
                accessories, requested_style
            )

        if not tops and not bottoms and not dresses:

            if requested_style:

                return (
                    f"Your wardrobe currently does not have "
                    f"enough items matching the "
                    f"{requested_style.title()} style. "
                    f"Please add matching clothing items "
                    f"to get a suitable outfit recommendation."
                )

            return (
                "I need at least a top, bottom or dress "
                "in your wardrobe to suggest an outfit."
            )

        wedding_events = {
            "wedding", "nikkah", "mehndi", "mayun",
            "baraat", "walima", "engagement"
        }

        dress_occasions = {
            "party", "wedding", "nikkah", "mehndi",
            "mayun", "baraat", "walima",
            "engagement", "birthday"
        }

        separates_occasions = {
            "university", "casual", "shopping",
            "office", "formal", "interview"
        }

        if occasion_key in dress_occasions:

            dresses = self.filter_by_occasion(
                dresses, occasion_key
            )

            use_dress = bool(dresses)

        elif occasion_key in separates_occasions and tops and bottoms:

            use_dress = False

        else:

            use_dress = bool(dresses) and (
                not tops or not bottoms
                or random.choice([True, False])
            )

        if occasion_key in wedding_events and not dresses:

            return (
                f"Your wardrobe does not currently contain "
                f"a dress tagged for {occasion_key.title()}. "
                f"Please add a suitable event outfit before "
                f"I recommend a complete look."
            )

        # Select main clothing items.

        if use_dress:

            selected_dress = self.choose_best_item(
                dresses,
                occasion_key,
                requested_style
            )

            if selected_dress:
                outfit.append(selected_dress)

        elif tops and bottoms:

            selected_top, selected_bottom = self.choose_best_pair(
                tops,
                bottoms,
                occasion_key,
                requested_style
            )

            if selected_top and selected_bottom:

                outfit.extend([
                    selected_top,
                    selected_bottom
                ])

        elif dresses:

            selected_dress = self.choose_best_item(
                dresses,
                occasion_key,
                requested_style
            )

            if selected_dress:
                outfit.append(selected_dress)

        elif tops:

            selected_top = self.choose_best_item(
                tops,
                occasion_key,
                requested_style
            )

            if selected_top:
                outfit.append(selected_top)

        elif bottoms:

            selected_bottom = self.choose_best_item(
                bottoms,
                occasion_key,
                requested_style
            )

            if selected_bottom:
                outfit.append(selected_bottom)

        if not outfit:

            return (
                "I could not create a suitable outfit "
                "from your available wardrobe items. "
                "Please add more suitable clothing items."
            )

        # Select suitable footwear.

        selected_shoes = self.choose_shoes(
            shoes,
            outfit,
            occasion_key,
            requested_style
        )

        if selected_shoes:

            outfit.append(selected_shoes)

        elif occasion_key in wedding_events:

            lines = [
                f"I found a suitable {occasion_key.title()} outfit, "
                "but your wardrobe has no suitable event footwear."
            ]

            for item in outfit:

                lines.append(
                    f"- {item.get('name', 'Clothing item')} "
                    f"({item.get('color', '')})"
                )

            lines.append(
                "Please add suitable heels, sandals or khussa."
            )

            return "\n".join(lines)

        # Add suitable outerwear.

        selected_outerwear = self.choose_optional_item(
            outerwear,
            outfit,
            occasion_key,
            requested_style
        )

        if selected_outerwear:
            outfit.append(selected_outerwear)

        # Wedding events require an appropriate handbag.

        event_bag_events = {
            "wedding", "nikkah", "mehndi", "mayun",
            "baraat", "walima", "engagement"
        }

        if occasion_key in event_bag_events:

            bag_items = [
                item for item in accessories
                if any(
                    word in item.get("name", "").lower()
                    for word in [
                        "clutch", "handbag", "potli", "purse"
                    ]
                )
            ]

            selected_accessory = self.choose_best_item(
                bag_items,
                occasion_key,
                requested_style
            )

            if selected_accessory:

                outfit.append(selected_accessory)

            else:

                lines = [
                    f"I found a suitable {occasion_key.title()} outfit, "
                    "but your wardrobe has no suitable event handbag or clutch."
                ]

                for item in outfit:

                    lines.append(
                        f"- {item.get('name', 'Clothing item')} "
                        f"({item.get('color', '')})"
                    )

                lines.append(
                    "Please add an event-appropriate handbag or clutch."
                )

                return "\n".join(lines)

            # Jewellery is an optional addition.

            jewellery = [
                item for item in accessories
                if any(
                    word in item.get("name", "").lower()
                    for word in ["jewellery", "earring"]
                )
            ]

            extra_accessory = self.choose_optional_item(
                jewellery,
                outfit,
                occasion_key,
                requested_style
            )

            if extra_accessory:
                outfit.append(extra_accessory)

        else:

            # For general outfits, exclude accessories reserved
            # exclusively for special events.

            general_accessories = accessories

            if not occasion_key:

                general_use_occasions = {
                    "university",
                    "casual",
                    "shopping",
                    "office",
                    "formal",
                    "interview",
                    "everyday"
                }

                general_accessories = [
                    item for item in accessories
                    if (
                        not isinstance(item.get("occasions"), list)
                        or not item.get("occasions")
                        or any(
                            self.normalize_occasion(value)
                            in general_use_occasions
                            for value in item.get("occasions", [])
                        )
                    )
                ]

            selected_accessory = self.choose_optional_item(
                general_accessories,
                outfit,
                occasion_key,
                requested_style
            )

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
                and self.item_matches_occasion(item, occasion_key)
            ]

            if alternative_bottoms and tops and len(outfit) >= 2:

                alternative_bottom = self.choose_best_item(
                    alternative_bottoms,
                    occasion_key,
                    requested_style
                )

                if alternative_bottom:

                    outfit[1] = alternative_bottom

                    current_names = [
                        item.get("name", "Clothing item")
                        for item in outfit
                    ]

        self.last_outfit_names = current_names

        # Build response.

        lines = [
            "Based on your wardrobe and personal preferences, "
            "here is an outfit suggestion:"
        ]

        if occasion:
            lines.append(
                f"Occasion: {occasion.title()}"
            )

        if requested_style:
            lines.append(
                f"Requested Style: {requested_style.title()}"
            )

        lines.append("")

        for item in outfit:

            name = item.get("name", "Clothing item")
            color = item.get("color", "")

            if color:

                lines.append(
                    f"- {name} ({color})"
                )

            else:

                lines.append(
                    f"- {name}"
                )

        lines.append("")

        explanation = (
            "This suggestion uses items from your saved wardrobe "
            "and considers your preferred colours, clothing "
            "categories, occasion suitability and colour coordination"
        )

        if requested_style:

            explanation += (
                f", while strictly matching your requested "
                f"{requested_style.title()} style"
            )

        lines.append(explanation + ".")

        return "\n".join(lines)
