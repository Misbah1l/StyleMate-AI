import pandas as pd
from pathlib import Path

# Project directories
BASE_DIR = Path(__file__).resolve().parent.parent
DATASET_FILE = BASE_DIR / "dataset" / "fashion_training_data.csv"

# New training examples
new_data = {

    "greeting": [
        "Hello StyleMate",
        "Hey",
        "Hey there",
        "Good morning",
        "Good evening",
        "Hi assistant",
        "Hello how are you",
        "Can we chat",
        "Are you available",
        "Let's talk about fashion",
        "Hi fashion assistant",
        "What's up"
    ],

    "outfit_recommendation": [
        "Help me choose an outfit",
        "Suggest a stylish outfit for me",
        "I need an outfit idea",
        "What outfit would look good today",
        "Give me a nice outfit combination",
        "I don't know what to wear",
        "Help me style my clothes",
        "Recommend a complete outfit",
        "I need something fashionable",
        "Give me a trendy look",
        "Suggest an everyday outfit",
        "What would you recommend wearing"
    ],

    "occasion_styling": [
        "What should I wear for a wedding",
        "Suggest an outfit for a birthday party",
        "I need university outfit ideas",
        "Help me dress for an interview",
        "What can I wear to a dinner",
        "Suggest a formal outfit",
        "I need a casual party look",
        "What should I wear for a family gathering",
        "Suggest an outfit for a picnic",
        "Help me choose clothes for a special event",
        "What is suitable for a graduation ceremony",
        "Suggest a smart casual look"
    ],

    "color_matching": [
        "Does beige go with black",
        "Which colors match navy blue",
        "Suggest a color combination",
        "What colors look good with white",
        "Can I combine brown and cream",
        "Which colors complement green",
        "Help me coordinate outfit colors",
        "What goes well with grey",
        "Suggest some neutral color combinations",
        "Does pink match white",
        "Which colors should I avoid combining",
        "How can I create a balanced color palette"
    ],

    "wardrobe_query": [
        "Show me my wardrobe items",
        "What outfits can I make from my clothes",
        "Which tops do I have",
        "Do I have any dresses saved",
        "What shoes are in my wardrobe",
        "Suggest something using my existing clothes",
        "Can you check my available clothing",
        "Help me use clothes I already own",
        "What can I wear from my wardrobe",
        "Find matching clothes in my wardrobe"
    ],

    "fashion_advice": [
        "Give me some styling tips",
        "How can I improve my outfit",
        "How do I dress more elegantly",
        "Give me fashion advice",
        "How can I make a simple outfit stylish",
        "What are some timeless fashion tips",
        "How do I accessorize an outfit",
        "How can I create a balanced look",
        "What makes an outfit look coordinated",
        "Give me tips for everyday styling",
        "How should I layer my clothes",
        "What are common styling mistakes"
    ],

    "weather_styling": [
        "What should I wear on a rainy day",
        "Suggest clothes for hot weather",
        "What is suitable for winter",
        "Help me dress for cold weather",
        "What should I wear on a warm day",
        "Suggest a comfortable summer outfit",
        "What clothes are suitable for autumn",
        "How should I dress in windy weather",
        "Suggest a light outfit for summer",
        "What should I wear when it is chilly"
    ],

    "clothing_combinations": [
        "Can I wear a skirt with a sweater",
        "Does a white shirt go with blue jeans",
        "Can I pair trousers with sneakers",
        "What can I wear with a denim jacket",
        "Can I combine a dress with boots",
        "Suggest combinations with black pants",
        "What goes well with a beige top",
        "Can I wear a blazer with jeans",
        "How can I style wide leg trousers",
        "What can I pair with a long skirt",
        "Suggest a combination with a white blouse",
        "Can I wear sneakers with a dress"
    ],

    "follow_up": [
        "Can you suggest another option",
        "Give me more choices",
        "What about another color",
        "Can you make it more casual",
        "Suggest something simpler",
        "Can you explain that further",
        "What else would work",
        "Give me a different combination",
        "Can you change the shoes",
        "Suggest another style"
    ],

    "fashion_conversation": [
        "I really enjoy fashion",
        "I want to learn more about styling",
        "Let's discuss clothing trends",
        "I like minimalist fashion",
        "What makes fashion interesting",
        "I prefer simple outfits",
        "I want to explore different styles",
        "Tell me about timeless fashion",
        "I am interested in color theory",
        "How does personal style develop",
        "I want to experiment with my style",
        "Let's talk about outfit aesthetics"
    ],

    "thanks": [
        "Thanks a lot",
        "Thank you so much",
        "That was helpful",
        "I appreciate your help",
        "Thanks for the suggestion",
        "Great advice thank you"
    ],

    "goodbye": [
        "Bye",
        "See you later",
        "Talk to you later",
        "Goodbye assistant",
        "I will come back later",
        "That's all for now"
    ],

    "unknown": [
        "Tell me about computer programming",
        "How does a car engine work",
        "What is the capital of Japan",
        "Explain quantum physics",
        "Help me solve a mathematics problem",
        "What is the latest football score"
    ]
}


def expand_dataset():

    # Load existing dataset
    if DATASET_FILE.exists():
        df = pd.read_csv(DATASET_FILE)
    else:
        raise FileNotFoundError(
            f"Dataset not found: {DATASET_FILE}"
        )

    # Validate columns
    required_columns = {"text", "intent"}

    if not required_columns.issubset(df.columns):
        raise ValueError(
            "CSV must contain text and intent columns."
        )

    # Convert new examples into rows
    rows = []

    for intent, phrases in new_data.items():
        for phrase in phrases:
            rows.append({
                "text": phrase,
                "intent": intent
            })

    new_df = pd.DataFrame(rows)

    # Combine old and new data
    combined = pd.concat(
        [df, new_df],
        ignore_index=True
    )

    # Remove empty entries
    combined = combined.dropna(
        subset=["text", "intent"]
    )

    # Remove duplicate sentences
    combined["clean_text"] = (
        combined["text"].astype(str).str.strip().str.casefold()
    )

    combined = combined.drop_duplicates(
        subset=["clean_text"]
    )

    combined = combined.drop(
        columns=["clean_text"]
    )

    # Save expanded dataset
    combined.to_csv(
        DATASET_FILE,
        index=False,
        encoding="utf-8"
    )

    print("\nDataset expansion completed!")
    print("--------------------------------")
    print("Total examples:", len(combined))
    print("Total intents:", combined["intent"].nunique())

    print("\nExamples per intent:")
    print(combined["intent"].value_counts())

    print("\nDataset saved at:")
    print(DATASET_FILE)


if __name__ == "__main__":
    expand_dataset()