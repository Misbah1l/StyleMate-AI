import random
import re

from wardrobe_engine import StyleMateWardrobeEngine


class StyleMateResponseEngine:

    def __init__(self):

        self.last_intent = None
        self.last_response = None
        self.last_topic = None
        self.last_occasion = None
        self.last_requested_style = None

        self.wardrobe_engine = StyleMateWardrobeEngine()

        # --------------------------------
        # Weather categories
        # --------------------------------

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

        # --------------------------------
        # Occasion aliases
        # --------------------------------

        self.occasion_aliases = {

            "wedding": [
                "wedding", "marriage", "shaadi", "shadi",
                "bridal event"
            ],

            "nikkah": [
                "nikah", "nikkah"
            ],

            "mehndi": [
                "mehndi"
            ],

            "mayun": [
                "mayun", "mayoon"
            ],

            "baraat": [
                "baraat", "barat"
            ],

            "walima": [
                "walima", "reception"
            ],

            "engagement": [
                "engagement", "mangni"
            ],

            "party": [
                "party", "celebration", "dinner party",
                "get together", "get-together",
                "night out", "evening event"
            ],

            "birthday": [
                "birthday", "birthday party",
                "birthday celebration"
            ],

            "office": [
                "office", "workplace", "professional meeting",
                "job interview", "interview", "business meeting"
            ],

            "university": [
                "university", "uni", "college",
                "campus", "class", "lecture"
            ],

            "formal": [
                "formal event", "formal occasion",
                "formal gathering"
            ],

            "casual": [
                "casual outing", "outing",
                "shopping", "daily wear",
                "everyday", "casual"
            ]
        }
        
        # --------------------------------
        # General occasion suggestions
        # --------------------------------

        self.occasions = {

            "university": [
                "University ke liye comfortable jeans, a neat top aur sneakers ek acha combination ho sakta hai.",
                "Straight pants, simple shirt aur minimal accessories se smart university look create karo."
            ],

            "wedding": [
                "Wedding ke liye elegant outfit, coordinated footwear aur subtle accessories consider karo.",
                "Wedding styling mein outfit ki formality, colour coordination aur accessories ka balance important hota hai."
            ],

            "party": [
                "Party ke liye stylish outfit aur coordinated accessories consider karo.",
                "A chic outfit with matching footwear and a coordinated bag party look complete kar sakta hai."
            ],

            "office": [
                "Office ke liye tailored trousers, neat shirt aur comfortable formal shoes try karo.",
                "A simple formal outfit with minimal accessories ek polished look create kar sakta hai."
            ],

            "birthday": [
                "Birthday celebration ke liye stylish dress ya coordinated top and trousers try kar sakti ho.",
                "A smart outfit with coordinated accessories birthday gathering ke liye suitable ho sakta hai."
            ],

            "formal": [
                "Formal event ke liye polished clothing, coordinated colours aur appropriate footwear consider karo."
            ],

            "casual": [
                "Casual outing ke liye comfortable clothing aur simple accessories ek balanced look create kar sakte hain."
            ]
        }

        # --------------------------------
        # Weather responses
        # --------------------------------

        self.weather_responses = {

            "rainy": [
                "Rainy weather mein light waterproof jacket, comfortable trousers aur water-resistant shoes consider karo.",
                "Barish ke din comfortable trousers, light jacket aur practical footwear ek acha combination hain."
            ],

            "summer": [
                "Summer mein breathable cotton aur linen fabrics choose karo. Light-coloured clothes comfortable rehte hain.",
                "Garm mausam mein loose-fitting cotton clothes aur breathable fabrics useful rehte hain."
            ],

            "winter": [
                "Cold weather mein sweater, warm jacket aur comfortable trousers ke saath layering try karo.",
                "Winter look ke liye knitted sweater, jeans aur warm footwear ek practical combination hai."
            ],

            "windy": [
                "Windy weather mein lightweight jacket aur comfortable trousers try karo.",
                "Halki jacket, comfortable jeans aur closed shoes windy weather ke liye useful combination hain."
            ]
        }

        # --------------------------------
        # General fashion responses
        # --------------------------------

        self.responses = {

            "greeting": [
                "Hello! Welcome to StyleMate. What would you like help with today?",
                "Assalam o Alaikum! Main StyleMate hoon. Aaj kis fashion topic par help chahiye?",
                "Hi! Let's explore some fashion ideas."
            ],

            "outfit_recommendation": [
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
                "Classic aur modern fashion ko combine karna interesting styling approach hai.",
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
                "Main tumhari saved wardrobe ke items ke mutabiq outfit combinations suggest kar sakti hoon.",
                "Let's explore your wardrobe! Main tumhare saved clothing items ki details bata sakti hoon."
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

        # --------------------------------
        # Specific fashion knowledge
        # --------------------------------

        self.wardrobe_essentials = [
            "A useful wardrobe mein basic white shirt, black trousers, blue jeans, neutral tops, comfortable sneakers aur ek versatile jacket shamil ho sakti hai.",
            "Wardrobe essentials ke liye basic T-shirts, straight-fit jeans, neutral trousers, a classic shirt aur comfortable footwear consider karo."
        ]

        self.minimal_fashion = [
            "Minimal fashion ka focus simple designs, neutral colours aur versatile clothing pieces par hota hai. White shirts, beige trousers aur classic jeans is style ki examples hain.",
            "Minimal style ke liye black, white, beige aur grey jaise colours use karo. Simple silhouettes aur limited accessories look ko balanced rakhti hain."
        ]

        self.alternative_outfits = [
            "Ek fresh casual look ke liye black straight-leg trousers ke saath pastel top aur white sneakers try karo.",
            "Blue jeans ke bajaye beige wide-leg trousers ke saath a white shirt aur neutral footwear consider karo.",
            "A relaxed look ke liye a basic T-shirt, denim jacket aur comfortable trousers combine karo.",
            "Ek smart casual combination ke liye tailored trousers, tucked-in shirt aur minimal accessories try karo."
        ]

    # --------------------------------
    # Normalize user input
    # --------------------------------

    def normalize(self, text):

        return re.sub(r"\s+", " ", text.lower().strip())

    # --------------------------------
    # Detect weather category
    # --------------------------------

    def detect_weather_category(self, text):

        for category, keywords in self.weather_categories.items():

            if any(
                re.search(r"\b" + re.escape(word) + r"\b", text)
                for word in keywords
            ):
                return category

        return None

    # --------------------------------
    # Detect occasion
    # --------------------------------

    def detect_occasion(self, text):

        for occasion, keywords in self.occasion_aliases.items():

            for keyword in sorted(
                keywords, key=len, reverse=True
            ):

                if re.search(
                    r"\b" + re.escape(keyword) + r"\b",
                    text
                ):
                    return occasion

        return None

    # --------------------------------
    # Detect requested fashion style
    # --------------------------------

    def detect_style(self, text):

        style_keywords = {

            "casual": [
                "casual", "everyday", "relaxed"
            ],

            "elegant": [
                "elegant", "classy", "sophisticated"
            ],

            "minimalist": [
                "minimalist", "minimal", "simple"
            ]
        }

        for style, keywords in style_keywords.items():

            for keyword in keywords:

                if re.search(
                    r"\b" + re.escape(keyword) + r"\b",
                    text
                ):
                    return style

        return None

    # --------------------------------
    # Detect specific fashion topics
    # --------------------------------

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

    # --------------------------------
    # Detect follow-up question
    # --------------------------------

    def detect_follow_up_type(self, text):

        text = self.normalize(text)

        if any(phrase in text for phrase in [
            "different color", "another color",
            "other color", "change the color",
            "different colour", "another colour",
            "other colour", "colour change",
            "rang change", "color change"
        ]):
            return "different_color"

        if any(phrase in text for phrase in [
            "another outfit", "different outfit",
            "other outfit", "new outfit",
            "more outfits", "different look",
            "another look", "one more outfit",
            "another recommendation",
            "ek aur outfit", "aur outfit",
            "dusra outfit", "doosra outfit",
            "naya outfit", "ek aur look",
            "aur look"
        ]):
            return "another_outfit"

        if any(phrase in text for phrase in [
            "why this", "why this combination",
            "why do you suggest", "explain this",
            "reason for this", "iska reason",
            "ye kyun", "kyun suggest"
        ]):
            return "explanation"

        if any(phrase in text for phrase in [
            "more options", "other options",
            "more suggestions", "give me options",
            "some more", "anything else",
            "aur options", "mazeed options",
            "kuch aur options", "aur suggestions",
            "mazeed suggestions", "kuch aur",
            "mujhe aur options", "mujhe aur suggestions",
            "aur ideas", "kuch mazeed",
            "aur batao", "mazeed batao",
            "kuch aur suggest karo"
        ]):
            return "more_options"

        return "general"


    # --------------------------------
    # Generate alternative colours
    # --------------------------------

    def generate_color_alternative(self):

        if self.last_topic == "white_shirt_jeans":

            return (
                "White shirt ke saath blue jeans ke ilawa black jeans "
                "ya charcoal trousers bhi try kar sakti ho."
            )

        if self.last_topic == "black_trousers":

            return (
                "Black trousers ke saath pastel blue, lavender, "
                "cream ya soft pink top try karo."
            )

        if self.last_topic == "beige_trousers":

            return (
                "Beige trousers ke saath pastel blue, olive green "
                "ya dusty pink top try karo."
            )

        return (
            "Previous outfit mein colours change karke naya look "
            "create kar sakti ho. Beige, cream, black, grey ya "
            "pastel shades consider karo."
        )

    # --------------------------------
    # Generate generic alternative
    # --------------------------------

    def generate_alternative_outfit(self):

        available = [
            outfit for outfit in self.alternative_outfits
            if outfit != self.last_response
        ]

        if not available:
            available = self.alternative_outfits

        return random.choice(available)

    # --------------------------------
    # Generate personalized outfit again
    # --------------------------------

    def generate_wardrobe_alternative(self):

        response = self.wardrobe_engine.recommend_outfit(
            self.last_occasion,
            self.last_requested_style
        )

        self.last_response = response

        return response

    # --------------------------------
    # Handle follow-up questions
    # --------------------------------

    def handle_follow_up(self, text, language="english"):

        follow_up_type = self.detect_follow_up_type(text)

        if self.last_intent in [
            "outfit_recommendation",
            "occasion_styling"
        ]:

            if follow_up_type == "explanation":

                if language == "roman_urdu":
                    response = (
                        "StyleMate ne tumhari saved wardrobe, requested "
                        "occasion, available clothing items, preferred "
                        "colours aur colour coordination ko consider "
                        "karke outfit select kiya tha."
                    )
                else:
                    response = (
                        "StyleMate selected this outfit by considering "
                        "your saved wardrobe, requested occasion, "
                        "available clothing items, preferred colours "
                        "and colour coordination."
                    )

            else:

                wardrobe_response = (
                    self.generate_wardrobe_alternative()
                )

                wardrobe_response = (
                    self.localize_wardrobe_response(
                        wardrobe_response, language
                    )
                )

                if language == "roman_urdu":
                    response = (
                        "Tumhari saved wardrobe se ek aur "
                        "recommendation:\n\n"
                        + wardrobe_response
                    )
                else:
                    response = (
                        "Here is another recommendation from "
                        "your saved wardrobe:\n\n"
                        + wardrobe_response
                    )

            self.last_response = response
            return response

        if follow_up_type == "different_color":

            if language == "english":

                alternatives = {
                    "white_shirt_jeans":
                        "With a white shirt, you can also try black jeans or charcoal trousers.",

                    "black_trousers":
                        "Try black trousers with a pastel blue, lavender, cream or soft pink top.",

                    "beige_trousers":
                        "Beige trousers also pair well with pastel blue, olive green and dusty pink."
                }

                response = alternatives.get(
                    self.last_topic,
                    "Try beige, cream, black, grey or pastel shades for another colour combination."
                )

            else:

                response = self.generate_color_alternative()

        elif follow_up_type in [
            "another_outfit",
            "more_options"
        ]:

            if (
                self.last_intent == "weather_styling"
                and self.last_topic in self.weather_responses
            ):

                response = self.get_weather_response(
                    self.last_topic, language
                )

            elif self.last_intent == "color_matching":

                response = self.get_intent_response(
                    "color_matching", language
                )

            else:

                alternatives = {

                    "english": [
                        "Try a different combination of neutral trousers, a simple top and coordinated footwear.",
                        "You could explore another look using a versatile shirt, comfortable trousers and minimal accessories.",
                        "Consider changing the colour combination or adding a light layering piece for a fresh look."
                    ],

                    "roman_urdu": [
                        "Neutral trousers ke saath simple top aur matching footwear ka ek different combination try karo.",
                        "Versatile shirt, comfortable trousers aur minimal accessories ke saath naya look create kar sakti ho.",
                        "Fresh look ke liye colours change karo ya light layering piece add karo."
                    ]
                }

                response = random.choice(
                    alternatives[language]
                )

        elif follow_up_type == "explanation":

            if language == "roman_urdu":
                response = (
                    "Ye combination colours, clothing style aur "
                    "overall coordination ko dekh kar suggest kiya tha."
                )
            else:
                response = (
                    "This combination was suggested by considering "
                    "colour compatibility, clothing style and "
                    "overall outfit coordination."
                )

        else:

            if language == "roman_urdu":
                response = (
                    "Zaroor! Tum colour combination, outfit "
                    "ya kisi occasion ke baare mein mazeed pooch sakti ho."
                )
            else:
                response = (
                    "Sure! You can ask me for another outfit, "
                    "colour combination or occasion styling idea."
                )

        self.last_response = response
        return response


    # --------------------------------
    # Save conversation context
    # --------------------------------

    def save_context(
        self,
        intent,
        response,
        topic=None,
        occasion=None,
        requested_style=None
    ):

        self.last_intent = intent
        self.last_response = response
        self.last_topic = topic
        self.last_occasion = occasion
        self.last_requested_style = requested_style

    # --------------------------------
    # Main response generation
    # --------------------------------


    # --------------------------------
    # Detect user's language
    # --------------------------------

    def detect_language(self, text):

        tokens = set(re.findall(
            r"[a-z]+",
            self.normalize(text)
        ))

        roman_urdu_markers = {
            "mujhe", "mujhay", "mujhy",
            "meri", "mera", "mere",
            "tum", "tumhari", "tumhara", "tumhare",
            "apni", "apna", "apne",
            "kya", "kia", "konsa", "kaunsa",
            "konsi", "kaunsi", "acha", "achha",
            "achi", "achay", "hai", "hain", "ho",
            "karo", "karein", "karna", "krna",
            "batao", "btao", "chahiye", "chahye",
            "sath", "saath", "mein", "ke", "ka",
            "ki", "ko", "se", "aur", "kyun",
            "kaise", "kesy", "kesi", "kis",
            "kitna", "kitni", "hoga", "hogi",
            "sakti", "sakta", "sakte", "raha",
            "rahi", "tha", "thi", "hoon", "hun",
            "nahi", "nahin", "bohat", "zyada",
            "lagta", "lagti", "pehnu", "pehnun",
            "kardo", "krdo", "assalam", "alaikum"
        }

        if tokens.intersection(roman_urdu_markers):
            return "roman_urdu"

        return "english"

    # --------------------------------
    # Language-specific general responses
    # --------------------------------

    def get_intent_response(self, intent, language):

        responses = {

            "english": {

                "greeting": [
                    "Hello! Welcome to StyleMate. What would you like help with today?"
                ],

                "thanks": [
                    "You're welcome! Happy styling with StyleMate."
                ],

                "goodbye": [
                    "Goodbye! Keep exploring your personal style."
                ],

                "unknown": [
                    "I'm StyleMate, your fashion assistant. I can help with outfits, colours, wardrobe ideas and styling."
                ],

                "color_matching": [
                    "Black pairs well with white, beige, cream, grey and burgundy. Navy blue works well with white, beige and light grey.",
                    "For a balanced outfit, combine one bold colour with neutral shades.",
                    "White, beige, grey and cream are versatile colours that work well in many outfit combinations."
                ],

                "fashion_advice": [
                    "Try adding one accent colour to neutral shades for an interesting and balanced outfit.",
                    "Keep versatile basics in your wardrobe, such as simple shirts, trousers and layering pieces.",
                    "Choose accessories thoughtfully. A few coordinated pieces can complete an outfit."
                ],

                "fashion_conversation": [
                    "Minimal fashion focuses on simple silhouettes, neutral colours and versatile clothing.",
                    "Combining classic and modern fashion elements can create interesting outfits.",
                    "Exploring different colours and clothing combinations can help you develop your personal style."
                ],

                "clothing_combinations": [
                    "A white shirt with blue jeans and neutral sneakers is a timeless combination.",
                    "Beige trousers pair well with white, black and pastel tops.",
                    "A denim jacket works well with a basic T-shirt and straight-leg trousers."
                ],

                "outfit_recommendation": [
                    "A balanced everyday outfit can include comfortable trousers, a simple shirt and versatile footwear."
                ],

                "occasion_styling": [
                    "Choose an outfit that suits the occasion while keeping comfort and coordination in mind."
                ]
            },

            "roman_urdu": {

                "greeting": [
                    "Assalam o Alaikum! Main StyleMate hoon. Aaj kis fashion topic par madad chahiye?"
                ],

                "thanks": [
                    "Koi baat nahi! Mazeed fashion help chahiye ho to zaroor poochna."
                ],

                "goodbye": [
                    "Allah Hafiz! Apna personal style explore karti raho."
                ],

                "unknown": [
                    "Main StyleMate fashion assistant hoon. Main outfits, colours, wardrobe aur styling mein madad kar sakti hoon."
                ],

                "color_matching": [
                    "Black ke saath white, beige, cream, grey aur burgundy achay lagte hain. Navy blue ke saath white, beige aur light grey balanced combination banate hain.",
                    "Balanced outfit ke liye ek bold colour ke saath neutral shades combine karo.",
                    "White, beige, grey aur cream aise colours hain jo different outfits ke saath easily match ho jate hain."
                ],

                "fashion_advice": [
                    "Neutral shades ke saath ek accent colour add karne se outfit interesting aur balanced lagta hai.",
                    "Apni wardrobe mein basic shirts, trousers aur layering pieces jaise versatile clothes rakho.",
                    "Accessories carefully select karo. Kuch coordinated pieces outfit complete kar sakte hain."
                ],

                "fashion_conversation": [
                    "Minimal fashion mein simple designs, neutral colours aur versatile clothing important hoti hai.",
                    "Classic aur modern fashion ko combine karke interesting outfits create kiye ja sakte hain.",
                    "Different colours aur outfit combinations explore karne se apna personal style develop karne mein madad milti hai."
                ],

                "clothing_combinations": [
                    "White shirt ke saath blue jeans aur neutral sneakers ek timeless combination hai.",
                    "Beige trousers ke saath white, black aur pastel tops achay lagte hain.",
                    "Denim jacket ko basic T-shirt aur straight-leg trousers ke saath style kar sakti ho."
                ],

                "outfit_recommendation": [
                    "Daily wear ke liye comfortable trousers, simple shirt aur matching footwear ka combination acha rehta hai."
                ],

                "occasion_styling": [
                    "Occasion ke mutabiq outfit select karo aur comfort ke saath colour coordination ka bhi khayal rakho."
                ]
            }
        }

        language_data = responses.get(
            language, responses["english"]
        )

        return random.choice(
            language_data.get(
                intent,
                language_data["unknown"]
            )
        )

    # --------------------------------
    # Language-specific fashion topics
    # --------------------------------

    def get_topic_response(self, topic, language):

        topics = {

            "wardrobe_essentials": {
                "english": [
                    "A useful wardrobe can include a basic white shirt, black trousers, blue jeans, neutral tops, comfortable sneakers and a versatile jacket."
                ],
                "roman_urdu": [
                    "Useful wardrobe mein basic white shirt, black trousers, blue jeans, neutral tops, comfortable sneakers aur ek versatile jacket shamil ho sakti hai."
                ]
            },

            "minimal_fashion": {
                "english": [
                    "Minimal fashion focuses on simple designs, neutral colours and versatile clothing. White shirts, beige trousers and classic jeans are useful examples."
                ],
                "roman_urdu": [
                    "Minimal fashion mein simple designs, neutral colours aur versatile clothes important hote hain. White shirts, beige trousers aur classic jeans is style ki examples hain."
                ]
            },

            "white_shirt_jeans": {
                "english": [
                    "A white shirt with blue jeans is a classic combination. Light blue denim creates a relaxed look, while dark blue jeans create a more polished appearance."
                ],
                "roman_urdu": [
                    "White shirt ke saath blue jeans ek classic combination hai. Light blue denim casual look deta hai, jabke dark blue jeans thora polished look create karti hain."
                ]
            },

            "black_trousers": {
                "english": [
                    "Black trousers pair well with white, beige, pastel pink and light blue tops."
                ],
                "roman_urdu": [
                    "Black trousers ke saath white, beige, pastel pink ya light blue top acha combination banata hai."
                ]
            },

            "denim_jacket": {
                "english": [
                    "Style a denim jacket with a white T-shirt, black trousers and sneakers for a classic casual look."
                ],
                "roman_urdu": [
                    "Denim jacket ko white T-shirt, black trousers aur sneakers ke saath style kar sakti ho. Ye classic casual combination hai."
                ]
            },

            "beige_trousers": {
                "english": [
                    "Beige trousers look good with white, black, cream and pastel blue tops."
                ],
                "roman_urdu": [
                    "Beige trousers ke saath white, black, cream aur pastel blue tops achay lagte hain."
                ]
            }
        }

        topic_data = topics.get(topic)

        if not topic_data:
            return self.get_intent_response(
                "fashion_advice", language
            )

        return random.choice(
            topic_data[language]
        )

    # --------------------------------
    # Language-specific weather responses
    # --------------------------------

    def get_weather_response(self, category, language):

        weather = {

            "rainy": {
                "english": "On rainy days, consider a light waterproof jacket, comfortable trousers and water-resistant shoes.",
                "roman_urdu": "Barish ke din light waterproof jacket, comfortable trousers aur water-resistant shoes achay rehte hain."
            },

            "summer": {
                "english": "For summer, choose breathable cotton and linen fabrics. Light-coloured clothing can feel comfortable in warm weather.",
                "roman_urdu": "Summer mein breathable cotton aur linen fabrics choose karo. Light-coloured clothes garm mausam mein comfortable rehte hain."
            },

            "winter": {
                "english": "For cold weather, try layering a sweater with a warm jacket, comfortable trousers and suitable footwear.",
                "roman_urdu": "Thanday mausam mein sweater ke saath warm jacket, comfortable trousers aur suitable footwear use karo."
            },

            "windy": {
                "english": "For windy weather, consider a lightweight jacket, comfortable trousers and closed shoes.",
                "roman_urdu": "Hawa wale mausam mein lightweight jacket, comfortable trousers aur closed shoes acha option hain."
            }
        }

        selected = weather.get(category)

        if not selected:
            return self.get_intent_response(
                "fashion_advice", language
            )

        return selected[language]

    # --------------------------------
    # Translate wardrobe engine output
    # --------------------------------

    def localize_wardrobe_response(self, response, language):

        if language != "roman_urdu":
            return response

        text = response

        replacements = {

            "Your wardrobe is currently empty.":
                "Tumhari wardrobe abhi khaali hai.",

            "Your wardrobe is currently empty. Please add some clothing items first.":
                "Tumhari wardrobe abhi khaali hai. Pehle kuch clothing items add karo.",

            "Please add some clothing items first.":
                "Pehle kuch clothing items add karo.",

            "I need at least a top, bottom or dress in your wardrobe to suggest an outfit.":
                "Outfit suggest karne ke liye wardrobe mein kam az kam top, bottom ya dress hona chahiye.",

            "I could not create a suitable outfit from your available wardrobe items. Please add more suitable clothing items.":
                "Available wardrobe items se suitable outfit nahi ban saka. Mazeed matching clothes add karo.",

            "Based on your wardrobe and personal preferences, here is an outfit suggestion:":
                "Tumhari wardrobe aur personal preferences ko dekhte hue ye outfit suggestion hai:"
        }

        for original, translated in replacements.items():
            text = text.replace(original, translated)

        text = re.sub(
            r"Your wardrobe currently does not have enough items matching the (.+?) style\. Please add matching clothing items to get a suitable outfit recommendation\.",
            lambda match:
                f"Tumhari wardrobe mein {match.group(1)} style ke liye filhaal kafi items nahi hain. Munasib outfit recommendation ke liye matching clothes add karo.",
            text
        )

        text = re.sub(
            r"Your wardrobe does not currently contain a dress tagged for (.+?)\. Please add a suitable event outfit before I recommend a complete look\.",
            lambda match:
                f"Tumhari wardrobe mein {match.group(1)} ke liye tagged dress maujood nahi. Complete look ke liye suitable event outfit add karo.",
            text
        )

        text = re.sub(
            r"I found a suitable (.+?) outfit, but your wardrobe has no suitable event footwear\.",
            lambda match:
                f"{match.group(1)} ke liye outfit mil gaya, lekin wardrobe mein suitable event footwear nahi hai.",
            text
        )

        text = re.sub(
            r"I found a suitable (.+?) outfit, but your wardrobe has no suitable event handbag or clutch\.",
            lambda match:
                f"{match.group(1)} ke liye outfit mil gaya, lekin wardrobe mein suitable handbag ya clutch nahi hai.",
            text
        )

        text = text.replace(
            "Please add suitable heels, sandals or khussa.",
            "Suitable heels, sandals ya khussa add karo."
        )

        text = text.replace(
            "Please add an event-appropriate handbag or clutch.",
            "Event ke liye suitable handbag ya clutch add karo."
        )

        text = re.sub(
            r"^Occasion: ",
            "Mauqa: ",
            text,
            flags=re.MULTILINE
        )

        text = re.sub(
            r"^Requested Style: ",
            "Requested style: ",
            text,
            flags=re.MULTILINE
        )

        explanation_pattern = (
            r"This suggestion uses items from your saved wardrobe "
            r"and considers your preferred colours, clothing "
            r"categories, occasion suitability and colour coordination"
            r"(?:, while strictly matching your requested (.+?) style)?\."
        )

        def translate_explanation(match):

            translated = (
                "Ye suggestion tumhari saved wardrobe ke items par "
                "based hai. Is mein tumhare pasandeeda colours, "
                "clothing categories, occasion aur colour matching "
                "ka khayal rakha gaya hai"
            )

            if match.group(1):
                translated += (
                    f", aur requested {match.group(1)} style ko "
                    "strictly follow kiya gaya hai"
                )

            return translated + "."

        text = re.sub(
            explanation_pattern,
            translate_explanation,
            text
        )

        text = re.sub(
            r"You currently have (\d+) wardrobe items\.",
            r"Tumhari wardrobe mein filhaal \1 clothing items hain.",
            text
        )

        return text


    def generate_response(self, user_input, intent, confidence):

        text = self.normalize(user_input)
        language = self.detect_language(user_input)

        # --------------------------------
        # 1. Specific fashion topics
        # --------------------------------

        topic = self.detect_specific_topic(text)

        if topic:

            response = self.get_topic_response(
                topic, language
            )

            topic_intents = {
                "wardrobe_essentials": "fashion_advice",
                "minimal_fashion": "fashion_conversation",
                "white_shirt_jeans": "clothing_combinations",
                "black_trousers": "clothing_combinations",
                "denim_jacket": "clothing_combinations",
                "beige_trousers": "clothing_combinations"
            }

            self.save_context(
                topic_intents.get(topic, "fashion_advice"),
                response,
                topic
            )

            return response

        # --------------------------------
        # PRIORITY: Weather questions before outfit requests

        weather_category = self.detect_weather_category(text)

        if weather_category:

            response = self.get_weather_response(
                weather_category, language
            )

            self.save_context(
                "weather_styling",
                response,
                weather_category
            )

            return response

        # 2. Process follow-ups before detecting new outfit requests.

        follow_up_type = self.detect_follow_up_type(text)

        if (
            self.last_intent is not None
            and follow_up_type != "general"
        ):

            return self.handle_follow_up(
                text, language
            )

        if intent == "follow_up":

            if self.last_intent is None:

                if language == "roman_urdu":
                    response = (
                        "Zaroor! Kis cheez ka alternative chahiye? "
                        "Outfit, colour combination ya occasion styling?"
                    )
                else:
                    response = (
                        "Sure! What would you like an alternative for: "
                        "an outfit, colour combination or occasion styling?"
                    )

                self.last_response = response
                return response

            return self.handle_follow_up(
                text, language
            )

        # 2. Detect style and occasion
        # --------------------------------

        requested_style = self.detect_style(text)
        occasion = self.detect_occasion(text)

        # --------------------------------
        # 3. Detect outfit request
        # --------------------------------

        outfit_phrases = [
            "outfit",
            "what should i wear",
            "what can i wear",
            "suggest me",
            "recommend me",
            "style me",
            "outfit suggest",
            "outfit recommend",
            "suggest an outfit",
            "suggest outfit",
            "recommend an outfit",
            "recommend outfit",
            "wear for",
            "dress for",
            "outfit for",
            "styling for",
            "kya pehnu",
            "kya pehnun",
            "kapray suggest",
            "kapre suggest",
            "outfit suggest karo",
            "outfit recommend karo",
            "mujhe pehnay ke liye"
        ]

        outfit_request = any(
            phrase in text
            for phrase in outfit_phrases
        )

        event_request = (
            occasion is not None
            and intent in [
                "occasion_styling",
                "outfit_recommendation"
            ]
        )

        # --------------------------------
        # 4. Personalized wardrobe outfit
        # --------------------------------

        if outfit_request or event_request:

            response = self.wardrobe_engine.recommend_outfit(
                occasion,
                requested_style
            )

            response = self.localize_wardrobe_response(
                response, language
            )

            context_intent = (
                "occasion_styling"
                if occasion
                else "outfit_recommendation"
            )

            self.save_context(
                context_intent,
                response,
                occasion or requested_style or "outfit",
                occasion,
                requested_style
            )

            return response

        # --------------------------------
        # 5. Wardrobe summary
        # --------------------------------

        if intent == "wardrobe_query":

            response = (
                self.wardrobe_engine.get_wardrobe_summary()
            )

            response = self.localize_wardrobe_response(
                response, language
            )

            self.save_context(
                intent, response, "wardrobe"
            )

            return response

        # --------------------------------
        # 6. Outfit and occasion intent
        # --------------------------------

        if intent in [
            "outfit_recommendation",
            "occasion_styling"
        ]:

            if intent == "occasion_styling" and not occasion:

                response = self.get_intent_response(
                    "occasion_styling", language
                )

                self.save_context(
                    intent, response, "occasion"
                )

                return response

            response = self.wardrobe_engine.recommend_outfit(
                occasion,
                requested_style
            )

            response = self.localize_wardrobe_response(
                response, language
            )

            self.save_context(
                intent,
                response,
                occasion or requested_style or "outfit",
                occasion,
                requested_style
            )

            return response

        # --------------------------------
        # 7. Weather styling
        # --------------------------------

        weather_category = self.detect_weather_category(text)

        if weather_category:

            response = self.get_weather_response(
                weather_category, language
            )

            self.save_context(
                "weather_styling",
                response,
                weather_category
            )

            return response

        # --------------------------------
        # --------------------------------
        # 9. Unknown questions and low confidence
        # --------------------------------

        if intent == "unknown" or confidence < 20:

            response = self.get_intent_response(
                "unknown", language
            )

            self.save_context(
                "unknown", response, "unknown"
            )

            return response

        # --------------------------------
        # 10. Greeting, thanks and goodbye
        # --------------------------------

        if intent in [
            "greeting",
            "thanks",
            "goodbye"
        ]:

            response = self.get_intent_response(
                intent, language
            )

            if intent == "goodbye":

                self.last_intent = None
                self.last_topic = None
                self.last_response = None
                self.last_occasion = None
                self.last_requested_style = None

            else:

                self.last_response = response

            return response

        # --------------------------------
        # 11. General fashion intents
        # --------------------------------

        general_intents = [
            "color_matching",
            "fashion_advice",
            "fashion_conversation",
            "clothing_combinations"
        ]

        if intent in general_intents:

            response = self.get_intent_response(
                intent, language
            )

            self.save_context(
                intent, response, intent
            )

            return response

        # --------------------------------
        # 12. General occasion response
        # --------------------------------

        if intent == "occasion_styling":

            response = self.get_intent_response(
                "occasion_styling", language
            )

            self.save_context(
                intent, response, "occasion"
            )

            return response

        # --------------------------------
        # 13. General weather fallback
        # --------------------------------

        if intent == "weather_styling":

            response = self.get_intent_response(
                "fashion_advice", language
            )

            self.save_context(
                intent, response, "weather"
            )

            return response

        # --------------------------------
        # 14. Final safe fallback
        # --------------------------------

        response = self.get_intent_response(
            "unknown", language
        )

        self.save_context(
            "unknown", response, "unknown"
        )

        return response

