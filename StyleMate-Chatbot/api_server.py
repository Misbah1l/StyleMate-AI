from pathlib import Path
import sys

import joblib
from flask import Flask, request, jsonify


# --------------------------------------------------
# Project paths
# --------------------------------------------------

BASE_DIR = Path(__file__).resolve().parent
SCRIPTS_DIR = BASE_DIR / "scripts"
MODEL_PATH = BASE_DIR / "model" / "stylemate_nlp_model.pkl"

# Allow importing existing chatbot engines
sys.path.insert(0, str(SCRIPTS_DIR))

from response_engine import StyleMateResponseEngine


# --------------------------------------------------
# Load trained chatbot model and response engine
# --------------------------------------------------

print("Loading StyleMate AI Chatbot...")

model = joblib.load(MODEL_PATH)

response_engine = StyleMateResponseEngine()

print("StyleMate AI Chatbot loaded successfully.")


# --------------------------------------------------
# Flask application
# --------------------------------------------------

app = Flask(__name__)


@app.route("/", methods=["GET"])
def home():
    return jsonify({
        "status": "running",
        "app": "StyleMate AI Fashion Assistant",
        "message": "StyleMate chatbot API is ready."
    })


@app.route("/health", methods=["GET"])
def health_check():
    return jsonify({
        "status": "healthy",
        "model_loaded": True
    })


@app.route("/chat", methods=["POST"])
def chat():

    data = request.get_json(silent=True)

    if not isinstance(data, dict):
        return jsonify({
            "error": "Request body must be valid JSON."
        }), 400

    user_message = data.get("message", "")

    if not isinstance(user_message, str):
        return jsonify({
            "error": "Message must be a string."
        }), 400

    user_message = user_message.strip()

    if not user_message:
        return jsonify({
            "error": "Message cannot be empty."
        }), 400

    try:

        # Predict intent using the trained NLP model
        probabilities = model.predict_proba([user_message])[0]

        best_index = probabilities.argmax()

        predicted_intent = model.classes_[best_index]

        confidence = float(probabilities[best_index] * 100)

        # Generate response using existing StyleMate engine
        response = response_engine.generate_response(
            user_message,
            predicted_intent,
            confidence
        )

        return jsonify({
            "success": True,
            "message": user_message,
            "intent": str(predicted_intent),
            "confidence": round(confidence, 2),
            "response": response
        })

    except Exception as error:

        app.logger.exception("Error while processing chatbot message")

        return jsonify({
            "success": False,
            "error": "Unable to generate a response."
        }), 500


# --------------------------------------------------
# Start API server
# --------------------------------------------------

if __name__ == "__main__":

    print("\n================================")
    print("       STYLEMATE CHATBOT API")
    print("================================")
    print("Server: http://127.0.0.1:5000")
    print("Health: http://127.0.0.1:5000/health")
    print("Press CTRL+C to stop the server.\n")

    app.run(
        host="0.0.0.0",
        port=5000,
        debug=False
    )