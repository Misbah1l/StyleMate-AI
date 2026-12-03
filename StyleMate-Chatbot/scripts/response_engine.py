import random
import re


class StyleMateResponseEngine:

    def __init__(self):

        self.last_intent = None
        self.last_response = None
        self.last_topic = None

        # Weather categories
        self.weather_categories = {
            "rainy": [
                "rainy", "rain", "raining", "barish",
                "baarish", "rainy day", "wet weather"
            ],
            "summer": [
                "summer", "hot weather", "hot day",
                "garmi", "garam mausam", "dhoop"
            ],
            "winter": [
                "winter", "cold", "chilly", "thand",
                "sardi", "thanday mausam", "snow"
            ],
            "windy": [
                "windy", "wind", "hawa", "tez hawa"
            ]
        }

        # Occasion-based suggestions
        self.occasions = {
            "university": [
                "University ke liye comfortable jeans, a neat top aur sneakers ek acha combination ho sakta hai.",
                "Straight pants, simple shirt aur minimal accessories se smart university look create karo."
            ],
            "wedding": [
                "Wedding ke liye elegant formal dress ke saath subtle accessories aur coordinated footwear try karo.",
                "A graceful traditional outfit with matching accessories wedding ke liye acha option ho sakta hai."
            ],
            "party": [
                "Party ke liye stylish dress, elegant shoes aur statement accessories consider karo.",
                "A chic outfit with a coordinated bag and footwear party look complete kar sakta hai."
            ],
            "office": [
                "Office ke liye tailored trousers, neat shirt aur comfortable formal shoes try karo.",
                "A simple formal outfit with minimal accessories ek polished look create kar sakta hai."
            ],
            "birthday": [
                "Birthday celebration ke liye stylish dress ya coordinated top and trousers try kar sakti ho.",
                "A smart casual outfit with attractive accessories birthday gathering ke liye suitable ho sakta hai."
            ]
        }

        # Weather responses
        self.weather_responses = {
            "rainy": [
                "Rainy weather mein light waterproof jacket, comfortable trousers aur water-resistant shoes consider karo. Neutral umbrella bhi useful rahega.",
                "Barish ke din comfortable trousers, light jacket aur practical footwear ek acha combination hain."
            ],
            "summer": [
                "Summer mein breathable cotton aur linen fabrics choose karo. Light-coloured shirt, relaxed trousers aur comfortable footwear acha option hain.",
                "Garm mausam mein loose-fitting cotton clothes aur breathable fabrics comfortable rehte hain."
            ],
            "winter": [
                "Cold weather mein sweater, warm jacket aur comfortable trousers ke saath layering try karo.",
                "Winter look ke liye knitted sweater, jeans aur warm footwear ek practical combination hai."
            ],
            "windy": [
                "Windy weather mein lightweight jacket aur comfortable trousers try karo. Aisi layers choose karo jo easily manage ho sakein.",
                "Halki jacket, comfortable jeans aur closed shoes windy weather ke liye useful combination hain."
            ]
        }

        # General fashion responses
        self.responses = {

            "greeting": [
                "Hello! Welcome to StyleMate. What would you like help with today?",
                "Assalam o Alaikum! Main StyleMate hoon. Aaj kis fashion topic par help chahiye?",
                "Hi! Let's explore some fashion ideas."
            ],

            "outfit_recommendation": [
                "Aaj ke liye straight-fit jeans, comfortable top aur clean sneakers try karo. Minimal accessories look complete karengi.",
                "A balanced everyday look ke liye trousers, simple shirt aur comfortable footwear consider karo.",
                "Wide-leg pants ke saath fitted top aur simple accessories ek stylish casual look create kar sakte hain."
            ],

            "occasion_styling": [
                "Occasion ke mutabiq outfit select karna best hota hai. Event ki formality aur comfort dono consider karo.",
                "Acha occasion look banane ke liye outfit, footwear aur accessories ko coordinated rakho."
            ],

            "fashion_advice": [
                "Fashion tip: Neutral shades ke saath ek accent colour add karna interesting look create karta hai.",
                "Apni wardrobe mein versatile basics rakho. Simple shirts, trousers aur layering pieces multiple combinations banane mein help karte hain.",
                "Accessories ko thoughtfully select karo. Har outfit mein bohat zyada accessories ki zaroorat nahi hoti."
            ],

            "fashion_conversation": [
                "Minimal fashion mein simple silhouettes, neutral colours aur versatile clothing pieces important hote hain.",
                "Classic aur modern fashion ko combine karna interesting styling approach hai. Tumhein kis type ka fashion explore karna pasand hai?",
                "Personal style develop karne ke liye different colours, silhouettes aur outfit combinations explore karna useful hota hai."
            ],

            "color_matching": [
                "Black ke saath white, beige, cream, grey aur burgundy achay colour combinations ho sakte hain.",
                "Navy blue ke saath white, beige aur light grey balanced combination banate hain.",
                "Agar outfit mein ek bold colour hai, to baqi pieces neutral shades mein rakhna acha idea hai."
            ],

            "clothing_combinations": [
                "White shirt ke saath blue jeans aur neutral sneakers ek timeless combination hai.",
                "Beige trousers ke saath white, black ya pastel top ek balanced outfit create kar sakta hai.",
                "Denim jacket ko basic T-shirt aur straight-leg trousers ke saath combine karke casual look banaya ja sakta hai."
            ],

            "wardrobe_query": [
                "Main tumhari wardrobe ke items ke mutabiq outfit combinations suggest kar sakti hoon. Apne available clothing items ke names bata do.",
                "Let's explore your wardrobe! Tumhare paas tops, trousers, dresses aur shoes mein se kya kya available hai?"
            ],

            "thanks": [
                "You're welcome! Happy styling with StyleMate.",
                "Koi baat nahi! Aur fashion help chahiye ho to pooch sakti ho.",
                "You're welcome! Have fun experimenting with your style."
            ],

            "goodbye": [
                "Allah Hafiz! Keep exploring your personal style.",
                "Goodbye! See you next time on StyleMate.",
                "Take care! Happy styling."
            ],

            "unknown": [
                "Main StyleMate fashion assistant hoon. Main outfits, colours, wardrobe aur styling ke topics mein help kar sakti hoon.",
                "Sorry, ye question meri fashion knowledge se related nahi hai. Tum mujhse outfit ideas ya fashion advice pooch sakti ho."
            ]
        }

        # Specific fashion knowledge
        self.wardrobe_essentials = [
            "A useful wardrobe mein basic white shirt, black trousers, blue jeans, neutral tops, comfortable sneakers aur ek versatile jacket shamil ho sakti hai.",
            "Wardrobe essentials ke liye basic T-shirts, straight-fit jeans, neutral trousers, a classic shirt aur comfortable footwear consider karo."
        ]

        self.minimal_fashion = [
            "Minimal fashion ka focus simple designs, neutral colours aur versatile clothing pieces par hota hai. White shirts, beige trousers aur classic jeans is style ki examples hain.",
            "Minimal style ke liye black, white, beige aur grey jaise colours use karo. Simple silhouettes aur limited accessories look ko balanced rakhti hain."
        ]

        # Alternative outfit suggestions
        self.alternative_outfits = [
            "Ek fresh casual look ke liye black straight-leg trousers ke saath pastel top aur white sneakers try karo.",
            "Blue jeans ke bajaye beige wide-leg trousers ke saath a white shirt aur neutral footwear consider karo.",
            "A relaxed look ke liye a basic T-shirt, denim jacket aur comfortable trousers combine karo.",
            "Ek smart casual combination ke liye tailored trousers, tucked-in shirt aur minimal accessories try karo."
        ]

    # Normalize user input
    def normalize(self, text):
        return re.sub(r"\s+", " ", text.lower().strip())

    # Detect weather category
    def detect_weather_category(self, text):

        for category, keywords in self.weather_categories.items():

            if any(word in text for word in keywords):
                return category

        return None

    # Detect occasion
    def detect_occasion(self, text):

        for occasion in self.occasions:

            if occasion in text:
                return occasion

        if "uni" in text:
            return "university"

        return None

    # Detect specific fashion topics
    def detect_specific_topic(self, text):

        if any(word in text for word in [
            "wardrobe essential", "wardrobe basics",
            "basic clothes", "build a wardrobe"
        ]):
            return "wardrobe_essentials"

        if any(word in text for word in [
            "minimal fashion", "minimalist fashion",
            "minimal style", "simple fashion"
        ]):
            return "minimal_fashion"

        if "white shirt" in text and (
            "jeans" in text or "denim" in text
        ):
            return "white_shirt_jeans"

        if "black trousers" in text or "black pants" in text:
            return "black_trousers"

        if "denim jacket" in text:
            return "denim_jacket"

        if "beige trousers" in text:
            return "beige_trousers"

        return None

    # Identify the type of follow-up question
    def detect_follow_up_type(self, text):

        if any(word in text for word in [
            "different color", "another color",
            "other color", "change the color",
            "different colour", "another colour",
            "other colour", "colour change"
        ]):
            return "different_color"

        if any(word in text for word in [
            "another outfit", "different outfit",
            "other outfit", "new outfit",
            "more outfits", "different look",
            "another look"
        ]):
            return "another_outfit"

        if any(word in text for word in [
            "why this", "why this combination",
            "why do you suggest", "explain this",
            "reason for this"
        ]):
            return "explanation"

        if any(word in text for word in [
            "more options", "other options",
            "more suggestions", "give me options",
            "some more", "anything else"
        ]):
            return "more_options"

        return "general"

    # Generate alternative colours based on previous context
    def generate_color_alternative(self):

        if self.last_topic == "white_shirt_jeans":
            return (
                "White shirt ke saath blue jeans ke ilawa black jeans "
                "ya charcoal trousers bhi try kar sakti ho. "
                "Dono combinations different looks create karte hain."
            )

        if self.last_topic == "black_trousers":
            return (
                "Black trousers ke saath pastel blue, lavender, "
                "cream ya soft pink top try karo. Ye colours "
                "black ke saath balanced contrast create karte hain."
            )

        if self.last_topic == "beige_trousers":
            return (
                "Beige trousers ke saath pastel blue, olive green "
                "ya dusty pink top try karo. Ye neutral beige ke "
                "saath attractive combinations hain."
            )

        return (
            "Bilkul! Previous outfit mein colours change karke "
            "naya look create kar sakti ho. Neutral shades ke liye "
            "beige, cream, black ya grey try karo. Agar colourful "
            "look chahiye to pastel blue, lavender ya sage green "
            "consider karo."
        )

    # Generate a different outfit
    def generate_alternative_outfit(self):

        available = [
            outfit for outfit in self.alternative_outfits
            if outfit != self.last_response
        ]

        if not available:
            available = self.alternative_outfits

        return random.choice(available)

    # Handle follow-up questions
    def handle_follow_up(self, text):

        follow_up_type = self.detect_follow_up_type(text)

        if follow_up_type == "different_color":

            response = self.generate_color_alternative()

        elif follow_up_type == "another_outfit":

            response = self.generate_alternative_outfit()

        elif follow_up_type == "more_options":

            if self.last_intent == "weather_styling" and self.last_topic:
                response = random.choice(
                    self.weather_responses[self.last_topic]
                )

            elif self.last_intent == "occasion_styling" and self.last_topic in self.occasions:
                response = random.choice(
                    self.occasions[self.last_topic]
                )

            else:
                response = self.generate_alternative_outfit()

        elif follow_up_type == "explanation":

            response = (
                "Main ne ye combination colours, clothing style "
                "aur overall coordination ko consider karke suggest "
                "kiya tha. Is tarah outfit balanced aur versatile "
                "look create karta hai."
            )

        else:

            if self.last_intent == "weather_styling" and self.last_topic:
                response = random.choice(
                    self.weather_responses[self.last_topic]
                )

            elif self.last_intent == "occasion_styling" and self.last_topic in self.occasions:
                response = random.choice(
                    self.occasions[self.last_topic]
                )

            else:
                response = self.generate_alternative_outfit()

        self.last_response = response

        return "Sure! " + response

    # Main response generation method
    def generate_response(self, user_input, intent, confidence):

        text = self.normalize(user_input)

        # 1. Specific fashion topics
        topic = self.detect_specific_topic(text)

        if topic == "wardrobe_essentials":

            response = random.choice(self.wardrobe_essentials)

            self.last_intent = "fashion_advice"
            self.last_topic = topic
            self.last_response = response

            return response

        if topic == "minimal_fashion":

            response = random.choice(self.minimal_fashion)

            self.last_intent = "fashion_conversation"
            self.last_topic = topic
            self.last_response = response

            return response

        if topic == "white_shirt_jeans":

            response = (
                "White shirt ke saath blue jeans ek classic "
                "combination hai. Light blue denim casual look "
                "deta hai, jabke dark blue jeans slightly "
                "polished look create karti hain."
            )

            self.last_intent = "clothing_combinations"
            self.last_topic = topic
            self.last_response = response

            return response

        if topic == "black_trousers":

            response = (
                "Black trousers ke saath white, beige, "
                "pastel pink ya light blue top acha combination banata hai."
            )

            self.last_intent = "clothing_combinations"
            self.last_topic = topic
            self.last_response = response

            return response

        if topic == "denim_jacket":

            response = (
                "Denim jacket ko white T-shirt, black trousers "
                "aur sneakers ke saath style kar sakti ho. "
                "Ye classic casual combination hai."
            )

            self.last_intent = "clothing_combinations"
            self.last_topic = topic
            self.last_response = response

            return response

        if topic == "beige_trousers":

            response = (
                "Beige trousers ke saath white, black, cream "
                "aur pastel blue tops achay lagte hain. "
                "White sneakers ya neutral footwear look complete kar sakte hain."
            )

            self.last_intent = "clothing_combinations"
            self.last_topic = topic
            self.last_response = response

            return response

        # 2. Weather recognition
        weather_category = self.detect_weather_category(text)

        if weather_category:

            response = random.choice(
                self.weather_responses[weather_category]
            )

            self.last_intent = "weather_styling"
            self.last_topic = weather_category
            self.last_response = response

            return response

        # 3. Follow-up questions
        # Check before general response generation
        if intent == "follow_up":

            if self.last_intent is None:

                return (
                    "Sure! Kis cheez ka alternative chahiye? "
                    "Outfit, colour combination ya occasion styling?"
                )

            return self.handle_follow_up(text)

        # 4. Unknown questions
        if intent == "unknown" or confidence < 20:

            return random.choice(self.responses["unknown"])

        # 5. Greeting, thanks and goodbye
        if intent in ["greeting", "thanks", "goodbye"]:

            response = random.choice(self.responses[intent])

            if intent == "goodbye":

                self.last_intent = None
                self.last_topic = None
                self.last_response = None

            return response

        # 6. Occasion recognition
        if intent == "occasion_styling":

            occasion = self.detect_occasion(text)

            if occasion:

                response = random.choice(
                    self.occasions[occasion]
                )

                self.last_topic = occasion

            else:

                response = random.choice(
                    self.responses["occasion_styling"]
                )

                self.last_topic = None

        else:

            response = random.choice(
                self.responses.get(
                    intent,
                    self.responses["unknown"]
                )
            )

        # 7. Save conversation context
        self.last_intent = intent
        self.last_response = response

        return response