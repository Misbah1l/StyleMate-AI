import pandas as pd
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent.parent
DATASET_PATH = BASE_DIR / "dataset" / "fashion_training_data.csv"

new_examples = {

    "outfit_recommendation": [
        ("Suggest a casual everyday outfit", "outfit_recommendation"),
        ("What should I wear for a normal day?", "outfit_recommendation"),
        ("Give me a simple daily outfit idea", "outfit_recommendation"),
        ("I need an outfit suggestion", "outfit_recommendation"),
        ("Mujhe daily wear ke liye outfit suggest karo", "outfit_recommendation"),
        ("Aaj ke liye koi simple outfit batao", "outfit_recommendation"),
        ("Mujhe casual look banana hai", "outfit_recommendation"),
        ("Koi acha sa everyday outfit suggest karo", "outfit_recommendation"),
        ("Main aaj kya outfit pehnu?", "outfit_recommendation"),
        ("Mujhe ek stylish casual look chahiye", "outfit_recommendation"),
        ("Give me an outfit idea for today", "outfit_recommendation"),
        ("Recommend a comfortable outfit", "outfit_recommendation"),
    ],

    "weather_styling": [
        ("What should I wear in rainy weather?", "weather_styling"),
        ("Suggest clothes for a cold day", "weather_styling"),
        ("What outfit is suitable for hot weather?", "weather_styling"),
        ("How should I dress when it is windy?", "weather_styling"),
        ("Suggest an outfit according to today's temperature", "weather_styling"),
        ("Aaj barish ke mausam mein kya pehnu?", "weather_styling"),
        ("Thand ke mausam ke liye outfit suggest karo", "weather_styling"),
        ("Garmi mein kis tarah ke kapray pehnay chahiye?", "weather_styling"),
        ("Aaj mausam thanda hai, kya pehnu?", "weather_styling"),
        ("Rainy day ke liye dressing ideas do", "weather_styling"),
        ("Weather ke mutabiq kapray suggest karo", "weather_styling"),
        ("Dhoop aur garmi mein comfortable outfit kya hoga?", "weather_styling"),
    ],

    "occasion_styling": [
        ("What should I wear to a wedding?", "occasion_styling"),
        ("Suggest an outfit for a birthday party", "occasion_styling"),
        ("I need a formal outfit for a meeting", "occasion_styling"),
        ("What should I wear to a dinner event?", "occasion_styling"),
        ("Suggest clothes for a family gathering", "occasion_styling"),
        ("Wedding ke liye outfit ideas do", "occasion_styling"),
        ("Birthday party mein kya pehnna chahiye?", "occasion_styling"),
        ("University presentation ke liye formal look suggest karo", "occasion_styling"),
        ("Dinner party ke liye dress suggest karo", "occasion_styling"),
        ("Eid ke liye koi acha outfit batao", "occasion_styling"),
        ("Office event ke liye dressing ideas do", "occasion_styling"),
        ("Mujhe engagement function ke liye outfit chahiye", "occasion_styling"),
    ],

    "fashion_advice": [
        ("How can I improve my personal style?", "fashion_advice"),
        ("Give me some basic fashion tips", "fashion_advice"),
        ("How can I make my outfits look more elegant?", "fashion_advice"),
        ("What are some common fashion mistakes to avoid?", "fashion_advice"),
        ("How do I create a balanced outfit?", "fashion_advice"),
        ("Apna fashion sense kaise improve karun?", "fashion_advice"),
        ("Stylish dikhne ke liye kuch tips do", "fashion_advice"),
        ("Outfit ko elegant kaise banaya ja sakta hai?", "fashion_advice"),
        ("Accessories ko properly style kaise karun?", "fashion_advice"),
        ("Fashion ke basic rules samjhao", "fashion_advice"),
        ("Mujhe dressing improve karne ke tips chahiye", "fashion_advice"),
        ("Simple outfit ko stylish kaise banayein?", "fashion_advice"),
    ],

    "fashion_conversation": [
        ("I really enjoy experimenting with fashion", "fashion_conversation"),
        ("I prefer simple and minimal outfits", "fashion_conversation"),
        ("What is your opinion about minimalist fashion?", "fashion_conversation"),
        ("I like wearing traditional clothes", "fashion_conversation"),
        ("I want to explore different fashion styles", "fashion_conversation"),
        ("Mujhe minimal fashion bohat pasand hai", "fashion_conversation"),
        ("Mujhe traditional aur modern fashion dono pasand hain", "fashion_conversation"),
        ("Fashion trends ke bare mein baat karte hain", "fashion_conversation"),
        ("Mera style simple aur classy hai", "fashion_conversation"),
        ("Mujhe naye fashion styles explore karna acha lagta hai", "fashion_conversation"),
        ("I love combining classic and modern fashion", "fashion_conversation"),
        ("What kind of fashion styles are popular?", "fashion_conversation"),
    ],

    "unknown": [
        ("Can you solve this mathematics problem?", "unknown"),
        ("Explain how computer networks work", "unknown"),
        ("Tell me about the history of Pakistan", "unknown"),
        ("Write a program in Python", "unknown"),
        ("What is the capital of Japan?", "unknown"),
        ("Mujhe mathematics ka question solve karna hai", "unknown"),
        ("Computer science kya hoti hai?", "unknown"),
        ("Pakistan ki history ke bare mein batao", "unknown"),
        ("Mujhe Python programming seekhni hai", "unknown"),
        ("Aaj cricket match ka score kya hai?", "unknown"),
        ("Explain database management systems", "unknown"),
        ("Mujhe English grammar samjhao", "unknown"),
    ]
}


def improve_dataset():

    print("\nLoading existing dataset...")

    df = pd.read_csv(DATASET_PATH)

    existing_texts = set(
        df["text"].dropna().astype(str).str.strip().str.casefold()
    )

    rows_to_add = []

    for intent, examples in new_examples.items():

        for text, label in examples:

            normalized_text = text.strip().casefold()

            if normalized_text not in existing_texts:

                rows_to_add.append({
                    "text": text,
                    "intent": label
                })

                existing_texts.add(normalized_text)

    if rows_to_add:

        new_df = pd.DataFrame(rows_to_add)

        df = pd.concat([df, new_df], ignore_index=True)

        df.to_csv(DATASET_PATH, index=False, encoding="utf-8")

        print("\nNew examples added successfully!")

    else:
        print("\nAll examples already exist. No duplicates added.")

    print("\nTotal examples:", len(df))
    print("Total intents:", df["intent"].nunique())

    print("\nUpdated examples per intent:")
    print(df["intent"].value_counts())

    print("\nDataset improvement completed!")


if __name__ == "__main__":
    improve_dataset()