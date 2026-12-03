import pandas as pd
import joblib

from pathlib import Path

from sklearn.model_selection import train_test_split
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.pipeline import Pipeline, FeatureUnion
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import accuracy_score, classification_report


# Project paths
BASE_DIR = Path(__file__).resolve().parent.parent

DATASET_PATH = BASE_DIR / "dataset" / "fashion_training_data.csv"
MODEL_DIR = BASE_DIR / "model"

MODEL_PATH = MODEL_DIR / "stylemate_nlp_model.pkl"


def train_model():

    print("\nLoading StyleMate training dataset...")

    df = pd.read_csv(DATASET_PATH)

    # Validate dataset
    df = df.dropna(subset=["text", "intent"])

    df["text"] = df["text"].astype(str).str.strip()
    df["intent"] = df["intent"].astype(str).str.strip()

    df = df[df["text"] != ""]

    # Remove duplicate sentences
    df["clean_text"] = df["text"].str.casefold()
    df = df.drop_duplicates(subset=["clean_text"])
    df = df.drop(columns=["clean_text"])

    print("Total examples:", len(df))
    print("Total intents:", df["intent"].nunique())

    print("\nExamples per intent:")
    print(df["intent"].value_counts())

    # Training and testing data
    X = df["text"]
    y = df["intent"]

    X_train, X_test, y_train, y_test = train_test_split(
        X,
        y,
        test_size=0.25,
        random_state=42,
        stratify=y
    )

    print("\nTraining examples:", len(X_train))
    print("Testing examples:", len(X_test))

    # Word and character feature extraction
    features = FeatureUnion([

        (
            "word_features",
            TfidfVectorizer(
                lowercase=True,
                ngram_range=(1, 2),
                analyzer="word",
                sublinear_tf=True,
                max_features=15000
            )
        ),

        (
            "character_features",
            TfidfVectorizer(
                lowercase=True,
                analyzer="char_wb",
                ngram_range=(2, 5),
                sublinear_tf=True,
                max_features=20000
            )
        )

    ])

    # NLP pipeline
    model = Pipeline([

        ("features", features),

        (
            "classifier",
            LogisticRegression(
                max_iter=3000,
                class_weight="balanced",
                C=2.0,
                random_state=42
            )
        )

    ])

    print("\nTraining StyleMate NLP model...")
    print("Using Word + Character N-grams...")

    model.fit(X_train, y_train)

    # Predictions
    predictions = model.predict(X_test)

    accuracy = accuracy_score(y_test, predictions)

    print("\nTraining completed!")

    print("\nModel Accuracy:", round(accuracy * 100, 2), "%")

    print("\nClassification Report:\n")

    print(
        classification_report(
            y_test,
            predictions,
            zero_division=0
        )
    )

    # Save model
    MODEL_DIR.mkdir(parents=True, exist_ok=True)

    joblib.dump(model, MODEL_PATH)

    print("\nModel saved successfully!")
    print("Location:", MODEL_PATH)


if __name__ == "__main__":
    train_model()