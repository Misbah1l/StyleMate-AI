import os

# Set TensorFlow options BEFORE importing TensorFlow.
# This may help avoid some native oneDNN crashes on Windows.
os.environ["TF_ENABLE_ONEDNN_OPTS"] = "0"
os.environ["TF_CPP_MIN_LOG_LEVEL"] = "2"

import json
from pathlib import Path

import numpy as np
import tensorflow as tf
import matplotlib.pyplot as plt

# =========================================================
# CONFIGURATION
# =========================================================

DATASET_DIR = Path("dataset/cleaned")
MODEL_DIR = Path("models")
REPORT_DIR = Path("training_reports")
BACKUP_DIR = REPORT_DIR / "training_backup"

MODEL_DIR.mkdir(parents=True, exist_ok=True)
REPORT_DIR.mkdir(parents=True, exist_ok=True)

# Smaller images and model make CPU training more manageable.
IMAGE_SIZE = (160, 160)
BATCH_SIZE = 16
EPOCHS = 10
SEED = 42

# Use a NEW filename so the previous best checkpoint is preserved.
BEST_MODEL_PATH = MODEL_DIR / "best_stylemate_cnn_v2.keras"
FINAL_MODEL_PATH = MODEL_DIR / "stylemate_final_cnn_v2.keras"

# Limit CPU thread usage to reduce resource spikes on Windows.
try:
    tf.config.threading.set_intra_op_parallelism_threads(4)
    tf.config.threading.set_inter_op_parallelism_threads(2)
except RuntimeError:
    print("TensorFlow threading was already initialized; using current settings.")

tf.keras.utils.set_random_seed(SEED)

print("\nSTYLEMATE CNN TRAINING - OPTIMIZED CPU VERSION")
print("=" * 58)
print("TensorFlow:", tf.__version__)
print("Image size:", IMAGE_SIZE)
print("Batch size:", BATCH_SIZE)
print("Maximum epochs:", EPOCHS)
print("Training from scratch: YES")
print("Previous checkpoint will be preserved:", MODEL_DIR / "best_stylemate_cnn.keras")

# =========================================================
# CHECK DATASET
# =========================================================

for split in ("train", "validation", "test"):
    split_path = DATASET_DIR / split
    if not split_path.exists():
        raise FileNotFoundError(f"Dataset folder not found: {split_path}")

class_names = sorted(
    folder.name for folder in (DATASET_DIR / "train").iterdir()
    if folder.is_dir()
)
num_classes = len(class_names)

if num_classes < 2:
    raise ValueError("At least two class folders are required.")

print("\nClasses:", class_names)
print("Total classes:", num_classes)

# Calculate class weights from file counts without iterating through
# and decoding every training image a second time.
class_counts = []
valid_extensions = {".jpg", ".jpeg", ".png", ".bmp", ".gif"}

for class_name in class_names:
    class_dir = DATASET_DIR / "train" / class_name
    count = sum(
        1 for file in class_dir.iterdir()
        if file.is_file() and file.suffix.lower() in valid_extensions
    )
    class_counts.append(count)

class_counts = np.asarray(class_counts, dtype=np.float64)

if np.any(class_counts == 0):
    raise ValueError("At least one class has no training images.")

total_samples = class_counts.sum()
class_weights = {
    index: float(total_samples / (num_classes * count))
    for index, count in enumerate(class_counts)
}

print("\nTraining image counts:", dict(zip(class_names, class_counts.astype(int))))
print("Class weights:", class_weights)

# =========================================================
# LOAD DATASETS
# =========================================================

print("\nLoading training dataset...")

train_ds = tf.keras.utils.image_dataset_from_directory(
    DATASET_DIR / "train",
    image_size=IMAGE_SIZE,
    batch_size=BATCH_SIZE,
    label_mode="int",
    class_names=class_names,
    shuffle=True,
    seed=SEED
)

print("\nLoading validation dataset...")

val_ds = tf.keras.utils.image_dataset_from_directory(
    DATASET_DIR / "validation",
    image_size=IMAGE_SIZE,
    batch_size=BATCH_SIZE,
    label_mode="int",
    class_names=class_names,
    shuffle=False
)

# Keep prefetch small on a CPU-only Windows system.
train_ds = train_ds.prefetch(1)
val_ds = val_ds.prefetch(1)

# =========================================================
# DATA AUGMENTATION
# =========================================================

data_augmentation = tf.keras.Sequential(
    [
        tf.keras.layers.RandomFlip("horizontal"),
        tf.keras.layers.RandomRotation(0.04),
        tf.keras.layers.RandomZoom(0.08),
        tf.keras.layers.RandomContrast(0.08),
    ],
    name="data_augmentation"
)

# =========================================================
# CUSTOM CNN - ALL WEIGHTS INITIALIZED FROM SCRATCH
# =========================================================

inputs = tf.keras.Input(shape=(IMAGE_SIZE[0], IMAGE_SIZE[1], 3))

x = data_augmentation(inputs)
x = tf.keras.layers.Rescaling(1.0 / 255.0)(x)

# Block 1
x = tf.keras.layers.Conv2D(
    24, 3, padding="same", use_bias=False, kernel_initializer="he_normal"
)(x)
x = tf.keras.layers.BatchNormalization()(x)
x = tf.keras.layers.Activation("relu")(x)
x = tf.keras.layers.MaxPooling2D()(x)

# Block 2
x = tf.keras.layers.Conv2D(
    48, 3, padding="same", use_bias=False, kernel_initializer="he_normal"
)(x)
x = tf.keras.layers.BatchNormalization()(x)
x = tf.keras.layers.Activation("relu")(x)
x = tf.keras.layers.MaxPooling2D()(x)

# Block 3
x = tf.keras.layers.Conv2D(
    96, 3, padding="same", use_bias=False, kernel_initializer="he_normal"
)(x)
x = tf.keras.layers.BatchNormalization()(x)
x = tf.keras.layers.Activation("relu")(x)
x = tf.keras.layers.MaxPooling2D()(x)

# Compact final feature block
x = tf.keras.layers.Conv2D(
    128, 3, padding="same", use_bias=False, kernel_initializer="he_normal"
)(x)
x = tf.keras.layers.BatchNormalization()(x)
x = tf.keras.layers.Activation("relu")(x)
x = tf.keras.layers.GlobalAveragePooling2D()(x)

x = tf.keras.layers.Dense(128, activation="relu")(x)
x = tf.keras.layers.Dropout(0.45)(x)
outputs = tf.keras.layers.Dense(num_classes, activation="softmax")(x)

model = tf.keras.Model(
    inputs=inputs,
    outputs=outputs,
    name="StyleMate_Optimized_Custom_CNN"
)

model.compile(
    optimizer=tf.keras.optimizers.Adam(learning_rate=0.0005),
    loss="sparse_categorical_crossentropy",
    metrics=["accuracy"]
)

print("\nMODEL ARCHITECTURE")
print("=" * 58)
model.summary()

# Save class labels for later inference.
with open(MODEL_DIR / "class_names_v2.json", "w", encoding="utf-8") as file:
    json.dump(class_names, file, indent=4)

# =========================================================
# CALLBACKS / CRASH RECOVERY
# =========================================================

callbacks = [
    # Saves the best validation-accuracy model.
    tf.keras.callbacks.ModelCheckpoint(
        filepath=str(BEST_MODEL_PATH),
        monitor="val_accuracy",
        mode="max",
        save_best_only=True,
        verbose=1
    ),

    # Stores training state so a normal interruption can be recovered
    # when this same script is run again.
    tf.keras.callbacks.BackupAndRestore(
        backup_dir=str(BACKUP_DIR),
        save_freq="epoch",
        delete_checkpoint=False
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
    ),

    tf.keras.callbacks.CSVLogger(
        str(REPORT_DIR / "training_log_v2.csv"),
        append=True
    )
]

# =========================================================
# TRAIN
# =========================================================

print("\nSTARTING OPTIMIZED SCRATCH CNN TRAINING")
print("=" * 58)
print("Best checkpoint:", BEST_MODEL_PATH)
print("Recovery backup:", BACKUP_DIR)

history = model.fit(
    train_ds,
    validation_data=val_ds,
    epochs=EPOCHS,
    class_weight=class_weights,
    callbacks=callbacks,
    verbose=1
)

# =========================================================
# SAVE FINAL MODEL AND HISTORY
# =========================================================

model.save(FINAL_MODEL_PATH)

history_data = {
    key: [float(value) for value in values]
    for key, values in history.history.items()
}

with open(REPORT_DIR / "training_history_v2.json", "w", encoding="utf-8") as file:
    json.dump(history_data, file, indent=4)

# Accuracy graph
plt.figure(figsize=(9, 5))
plt.plot(history.history["accuracy"], label="Training Accuracy")
plt.plot(history.history["val_accuracy"], label="Validation Accuracy")
plt.title("StyleMate Optimized CNN Accuracy")
plt.xlabel("Epoch")
plt.ylabel("Accuracy")
plt.legend()
plt.grid(True)
plt.tight_layout()
plt.savefig(REPORT_DIR / "accuracy_v2.png", dpi=150)
plt.close()

# Loss graph
plt.figure(figsize=(9, 5))
plt.plot(history.history["loss"], label="Training Loss")
plt.plot(history.history["val_loss"], label="Validation Loss")
plt.title("StyleMate Optimized CNN Loss")
plt.xlabel("Epoch")
plt.ylabel("Loss")
plt.legend()
plt.grid(True)
plt.tight_layout()
plt.savefig(REPORT_DIR / "loss_v2.png", dpi=150)
plt.close()

print("\nTRAINING SESSION FINISHED")
print("=" * 58)
print("Best model:", BEST_MODEL_PATH)
print("Final model:", FINAL_MODEL_PATH)
print("Class names:", MODEL_DIR / "class_names_v2.json")
print("Training log:", REPORT_DIR / "training_log_v2.csv")
print("Accuracy graph:", REPORT_DIR / "accuracy_v2.png")
print("Loss graph:", REPORT_DIR / "loss_v2.png")
