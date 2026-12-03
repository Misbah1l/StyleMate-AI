import json
from pathlib import Path

import tensorflow as tf
import numpy as np
import matplotlib.pyplot as plt

from sklearn.utils.class_weight import compute_class_weight

# ==========================================
# CONFIGURATION
# ==========================================

DATASET_DIR = Path("dataset/cleaned")
MODEL_DIR = Path("models")
REPORT_DIR = Path("training_reports")

MODEL_DIR.mkdir(exist_ok=True)
REPORT_DIR.mkdir(exist_ok=True)

IMAGE_SIZE = (224, 224)
BATCH_SIZE = 32
EPOCHS = 10
SEED = 42

tf.keras.utils.set_random_seed(SEED)

print("\nSTYLEMATE CNN TRAINING")
print("=" * 55)

print("TensorFlow:", tf.__version__)
print("Image size:", IMAGE_SIZE)
print("Batch size:", BATCH_SIZE)
print("Maximum epochs:", EPOCHS)

# ==========================================
# LOAD DATASETS
# ==========================================

print("\nLoading training dataset...")

train_ds = tf.keras.utils.image_dataset_from_directory(
    DATASET_DIR / "train",
    image_size=IMAGE_SIZE,
    batch_size=BATCH_SIZE,
    label_mode="int",
    shuffle=True,
    seed=SEED
)

print("\nLoading validation dataset...")

val_ds = tf.keras.utils.image_dataset_from_directory(
    DATASET_DIR / "validation",
    image_size=IMAGE_SIZE,
    batch_size=BATCH_SIZE,
    label_mode="int",
    shuffle=False
)

class_names = train_ds.class_names
num_classes = len(class_names)

print("\nClasses:", class_names)
print("Total classes:", num_classes)

# ==========================================
# CLASS WEIGHTS
# ==========================================

print("\nCalculating class weights...")

class_counts = np.zeros(num_classes, dtype=np.int64)

for _, labels in train_ds:
    class_counts += np.bincount(
        labels.numpy(),
        minlength=num_classes
    )

weights = compute_class_weight(
    class_weight="balanced",
    classes=np.arange(num_classes),
    y=np.repeat(
        np.arange(num_classes),
        class_counts
    )
)

class_weights = {
    i: float(weights[i])
    for i in range(num_classes)
}

print("Class weights:", class_weights)

# ==========================================
# PERFORMANCE SETTINGS
# ==========================================

AUTOTUNE = tf.data.AUTOTUNE

train_ds = train_ds.prefetch(AUTOTUNE)
val_ds = val_ds.prefetch(AUTOTUNE)

# ==========================================
# DATA AUGMENTATION
# ==========================================

data_augmentation = tf.keras.Sequential([
    tf.keras.layers.RandomFlip("horizontal"),
    tf.keras.layers.RandomRotation(0.08),
    tf.keras.layers.RandomZoom(0.10),
    tf.keras.layers.RandomContrast(0.10)
], name="data_augmentation")

# ==========================================
# CUSTOM CNN ARCHITECTURE
# ==========================================

inputs = tf.keras.Input(
    shape=(224, 224, 3)
)

x = data_augmentation(inputs)

x = tf.keras.layers.Rescaling(1.0 / 255)(x)

# Block 1
x = tf.keras.layers.Conv2D(
    32, 3, padding="same", activation="relu"
)(x)

x = tf.keras.layers.BatchNormalization()(x)

x = tf.keras.layers.MaxPooling2D()(x)

# Block 2
x = tf.keras.layers.Conv2D(
    64, 3, padding="same", activation="relu"
)(x)

x = tf.keras.layers.BatchNormalization()(x)

x = tf.keras.layers.MaxPooling2D()(x)

# Block 3
x = tf.keras.layers.Conv2D(
    128, 3, padding="same", activation="relu"
)(x)

x = tf.keras.layers.BatchNormalization()(x)

x = tf.keras.layers.MaxPooling2D()(x)

# Block 4
x = tf.keras.layers.Conv2D(
    128, 3, padding="same", activation="relu"
)(x)

x = tf.keras.layers.BatchNormalization()(x)

x = tf.keras.layers.GlobalAveragePooling2D()(x)

# Classifier
x = tf.keras.layers.Dense(
    128, activation="relu"
)(x)

x = tf.keras.layers.Dropout(0.4)(x)

outputs = tf.keras.layers.Dense(
    num_classes,
    activation="softmax"
)(x)

model = tf.keras.Model(
    inputs=inputs,
    outputs=outputs,
    name="StyleMate_Custom_CNN"
)

# ==========================================
# COMPILE MODEL
# ==========================================

model.compile(
    optimizer=tf.keras.optimizers.Adam(
        learning_rate=0.001
    ),
    loss="sparse_categorical_crossentropy",
    metrics=["accuracy"]
)

print("\nMODEL ARCHITECTURE")
print("=" * 55)

model.summary()

# ==========================================
# SAVE CLASS NAMES
# ==========================================

with open(
    MODEL_DIR / "class_names.json",
    "w"
) as file:

    json.dump(class_names, file, indent=4)

# ==========================================
# CALLBACKS
# ==========================================

callbacks = [

    tf.keras.callbacks.ModelCheckpoint(
        filepath=str(
            MODEL_DIR / "best_stylemate_cnn.keras"
        ),
        monitor="val_accuracy",
        save_best_only=True,
        verbose=1
    ),

    tf.keras.callbacks.EarlyStopping(
        monitor="val_loss",
        patience=3,
        restore_best_weights=True,
        verbose=1
    ),

    tf.keras.callbacks.ReduceLROnPlateau(
        monitor="val_loss",
        factor=0.5,
        patience=2,
        min_lr=0.00001,
        verbose=1
    )
]

# ==========================================
# TRAIN MODEL
# ==========================================

print("\nSTARTING SCRATCH CNN TRAINING")
print("=" * 55)

history = model.fit(
    train_ds,
    validation_data=val_ds,
    epochs=EPOCHS,
    class_weight=class_weights,
    callbacks=callbacks
)

# ==========================================
# SAVE FINAL MODEL
# ==========================================

model.save(
    MODEL_DIR / "stylemate_final_cnn.keras"
)

print("\nTraining completed!")

# ==========================================
# SAVE TRAINING HISTORY
# ==========================================

history_data = {
    key: [float(value) for value in values]
    for key, values in history.history.items()
}

with open(
    REPORT_DIR / "training_history.json",
    "w"
) as file:

    json.dump(history_data, file, indent=4)

# ==========================================
# ACCURACY GRAPH
# ==========================================

plt.figure(figsize=(9, 5))

plt.plot(
    history.history["accuracy"],
    label="Training Accuracy"
)

plt.plot(
    history.history["val_accuracy"],
    label="Validation Accuracy"
)

plt.title("StyleMate CNN Accuracy")
plt.xlabel("Epoch")
plt.ylabel("Accuracy")
plt.legend()
plt.grid(True)

plt.savefig(
    REPORT_DIR / "accuracy.png",
    dpi=150
)

plt.close()

# ==========================================
# LOSS GRAPH
# ==========================================

plt.figure(figsize=(9, 5))

plt.plot(
    history.history["loss"],
    label="Training Loss"
)

plt.plot(
    history.history["val_loss"],
    label="Validation Loss"
)

plt.title("StyleMate CNN Loss")
plt.xlabel("Epoch")
plt.ylabel("Loss")
plt.legend()
plt.grid(True)

plt.savefig(
    REPORT_DIR / "loss.png",
    dpi=150
)

plt.close()

print("\nOUTPUT FILES")
print("=" * 55)

print("Best model: models/best_stylemate_cnn.keras")
print("Final model: models/stylemate_final_cnn.keras")
print("Class names: models/class_names.json")
print("Accuracy graph: training_reports/accuracy.png")
print("Loss graph: training_reports/loss.png")

print("\nSTYLEMATE CNN TRAINING FINISHED!")