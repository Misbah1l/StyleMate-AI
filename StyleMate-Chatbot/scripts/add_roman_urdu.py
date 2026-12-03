import pandas as pd
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent.parent

DATASET_PATH = BASE_DIR / "dataset" / "fashion_training_data.csv"

roman_urdu_data = {

    "greeting": [
        "Assalam o alaikum",
        "Salam",
        "Kya haal hai",
        "Hello kya haal hai",
        "Fashion assistant kaisi ho"
    ],

    "outfit_recommendation": [
        "Mujhe koi acha outfit suggest karo",
        "Aaj kya pehnu",
        "Mere liye outfit choose karo",
        "Koi stylish combination batao",
        "Mujhe daily wear outfit chahiye",
        "Kuch acha pehnne ka idea do",
        "Mujhe outfit select karne mein help karo",
        "Aaj ke liye koi look suggest karo"
    ],

    "occasion_styling": [
        "University ke liye kya pehnu",
        "Party mein kya pehnna chahiye",
        "Wedding ke liye outfit suggest karo",
        "Dinner ke liye koi acha dress batao",
        "Formal event ke liye kya pehnu",
        "Birthday party ke liye outfit batao",
        "Interview ke liye dressing suggest karo"
    ],

    "color_matching": [
        "Black ke sath konsa color acha lagta hai",
        "Beige ke sath kya match hoga",
        "White ke sath konsa color pehnu",
        "Colors matching mein help karo",
        "Brown aur cream sath ache lagenge",
        "Blue ke sath konsa color match karega",
        "Mujhe color combination suggest karo"
    ],

    "wardrobe_query": [
        "Meri wardrobe mein kya clothes hain",
        "Mere kapron se outfit banao",
        "Mere paas kon se dresses hain",
        "Meri wardrobe check karo",
        "Mere existing clothes use karo",
        "Mere paas available kapron se look suggest karo"
    ],

    "fashion_advice": [
        "Mujhe fashion tips do",
        "Apna style kaise improve karun",
        "Outfit ko stylish kaise banaun",
        "Accessories kaise select karun",
        "Mujhe dressing advice chahiye",
        "Simple outfit ko attractive kaise banaun"
    ],

    "weather_styling": [
        "Garmi mein kya pehnu",
        "Sardi ke liye outfit suggest karo",
        "Barish mein kya pehnna chahiye",
        "Thanday mausam ke liye clothes batao",
        "Summer ke liye comfortable outfit suggest karo"
    ],

    "clothing_combinations": [
        "Jeans ke sath kya pehnu",
        "White shirt ke sath kya acha lagega",
        "Black pants ke sath konsa top pehnu",
        "Skirt ke sath sweater pehn sakti hun",
        "Denim jacket ko kaise style karun",
        "Beige top ke sath kya match hoga"
    ],

    "follow_up": [
        "Koi aur option batao",
        "Is se different kuch suggest karo",
        "Aur ideas do",
        "Koi simple combination batao",
        "Iska koi aur color option hai",
        "Thora aur explain karo"
    ],

    "thanks": [
        "Shukriya",
        "Bohat acha suggestion hai",
        "Thanks help ke liye",
        "Bohat meherbani",
        "Acha mashwara diya"
    ],

    "goodbye": [
        "Allah hafiz",
        "Phir milte hain",
        "Abhi ke liye itna hi",
        "Baad mein baat karte hain"
    ],

    "fashion_conversation": [
        "Mujhe fashion ka bohat shoq hai",
        "Mujhe styling seekhni hai",
        "Mujhe simple fashion pasand hai",
        "Fashion trends discuss karte hain",
        "Main apna personal style develop karna chahti hun",
        "Mujhe different outfits explore karne hain"
    ],

    "unknown": [
        "Mujhe maths ka question solve karna hai",
        "Computer programming samjhao",
        "Pakistan ki history batao",
        "Football ka score kya hai"
    ]
}


def add_data():

    df = pd.read_csv(DATASET_PATH)

    rows = []

    for intent, phrases in roman_urdu_data.items():

        for phrase in phrases:

            rows.append({
                "text": phrase,
                "intent": intent
            })

    new_df = pd.DataFrame(rows)

    combined = pd.concat(
        [df, new_df],
        ignore_index=True
    )

    combined["clean_text"] = (
        combined["text"].str.strip().str.casefold()
    )

    combined = combined.drop_duplicates(
        subset=["clean_text"]
    )

    combined = combined.drop(
        columns=["clean_text"]
    )

    combined.to_csv(
        DATASET_PATH,
        index=False,
        encoding="utf-8"
    )

    print("Roman Urdu examples added successfully!")
    print("Total examples:", len(combined))
    print("Total intents:", combined["intent"].nunique())


if __name__ == "__main__":
    add_data()