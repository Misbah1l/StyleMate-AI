import pandas as pd
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent.parent
DATASET_PATH = BASE_DIR / "dataset" / "fashion_training_data.csv"

new_examples = {

    "goodbye": [
        "Allah Hafiz, phir baat hogi",
        "Khuda Hafiz",
        "Talk to you soon",
        "I have to go now",
        "I am leaving now",
        "See you tomorrow",
        "Bye for now",
        "We will talk later",
        "Take care, goodbye",
        "Ab main chalti hoon",
        "Filhal ke liye Allah Hafiz",
        "Phir kisi din baat karenge",
        "Chat khatam karte hain",
        "Good night, bye",
        "I will talk to you another time",
    ],

    "follow_up": [
        "Can you recommend one more outfit?",
        "Show me another suggestion",
        "Can you suggest a new combination?",
        "Give me some alternative ideas",
        "What other options do I have?",
        "Can you change this outfit idea?",
        "Suggest a different style please",
        "Is there another way to style it?",
        "Aur koi outfit suggest karo",
        "Mujhe ek aur option chahiye",
        "Kuch aur combinations batao",
        "Iske ilawa kya pehen sakti hoon?",
        "Thora aur detail mein batao",
        "Kya koi alternative available hai?",
        "Pehla option change karo",
    ],

    "unknown": [
        "Explain the process of photosynthesis",
        "How does the internet work?",
        "What are the planets in our solar system?",
        "Explain the human digestive system",
        "Who invented the telephone?",
        "Tell me about artificial intelligence in general",
        "What is machine learning?",
        "Explain the water cycle",
        "How do airplanes fly?",
        "What causes earthquakes?",
        "Mujhe biology ka topic samjhao",
        "Solar system ke planets ke naam batao",
        "Internet kaise kaam karta hai?",
        "Human digestive system explain karo",
        "Mujhe science ka question solve karna hai",
        "Computer hardware ke bare mein batao",
        "Mobile phone kaise kaam karta hai?",
        "Mujhe geography samajhni hai",
        "World history ke bare mein batao",
        "English essay likhne mein help karo",
    ],

    "outfit_recommendation": [
        "Put together a complete look for me",
        "I want a comfortable outfit for the day",
        "Help me pick clothes for today",
        "Give me a fresh outfit combination",
        "Suggest a simple but fashionable look",
        "I need inspiration for my next outfit",
        "What would be a nice casual look?",
        "Choose a stylish combination for me",
        "Mujhe aaj ka complete look suggest karo",
        "Mere liye koi comfortable outfit choose karo",
        "Aaj kuch different pehnne ka idea do",
        "Mujhe simple aur stylish combination chahiye",
        "Koi decent sa look suggest karo",
        "Mujhe apne kapron se outfit banana hai",
        "Aaj ke liye complete dressing idea do",
    ]
}


def update_dataset():

    print("\nLoading dataset...")

    df = pd.read_csv(DATASET_PATH)

    df["text"] = df["text"].astype(str).str.strip()
    df["intent"] = df["intent"].astype(str).str.strip()

    df["normalized_text"] = df["text"].str.casefold()

    existing = set(df["normalized_text"])

    rows = []

    for intent, examples in new_examples.items():

        for sentence in examples:

            normalized = sentence.strip().casefold()

            if normalized not in existing:

                rows.append({
                    "text": sentence,
                    "intent": intent
                })

                existing.add(normalized)

    if rows:

        new_df = pd.DataFrame(rows)

        df = pd.concat([
            df[["text", "intent"]],
            new_df
        ], ignore_index=True)

        print("\nNew examples added:", len(rows))

    else:
        df = df[["text", "intent"]]
        print("\nNo new examples required.")

    df["normalized_text"] = df["text"].str.casefold()
    df = df.drop_duplicates(subset=["normalized_text"], keep="first")
    df = df.drop(columns=["normalized_text"])

    df.to_csv(DATASET_PATH, index=False, encoding="utf-8")

    print("\nFinal dataset size:", len(df))
    print("\nUpdated intent distribution:")
    print(df["intent"].value_counts())

    print("\nDataset updated successfully!")


if __name__ == "__main__":
    update_dataset()