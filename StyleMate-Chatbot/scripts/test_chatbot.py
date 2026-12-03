import joblib
from pathlib import Path

from response_engine import StyleMateResponseEngine


BASE_DIR = Path(__file__).resolve().parent.parent

MODEL_PATH = BASE_DIR / "model" / "stylemate_nlp_model.pkl"


print("\nLoading StyleMate AI Fashion Assistant...")

model = joblib.load(MODEL_PATH)

response_engine = StyleMateResponseEngine()


print("\n================================")
print("       STYLEMATE AI CHATBOT")
print("================================")

print("Your Personal Fashion Assistant")
print("Type 'exit' to stop.\n")


while True:

    user_input = input("You: ").strip()

    if user_input.lower() == "exit":

        print("\nStyleMate: Goodbye! Happy Styling.")
        break

    if not user_input:
        continue

    probabilities = model.predict_proba([user_input])[0]

    best_index = probabilities.argmax()

    predicted_intent = model.classes_[best_index]

    confidence = probabilities[best_index] * 100

    response = response_engine.generate_response(
        user_input,
        predicted_intent,
        confidence
    )

    print("\nStyleMate:", response)

    print("--------------------------------")