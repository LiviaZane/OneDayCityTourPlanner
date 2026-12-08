import pandas as pd
import numpy as np

import tensorflow as tf

from tensorflow.keras import layers
from tensorflow.keras import losses


#Load the dataset from file (500 positive reviews and 500 negative reviews)
train = pd.read_excel('TripAdvisorReviewsDataset.xlsx')


#Function to convert data into dataset
#Resource: https://www.tensorflow.org/tutorials/structured_data/preprocessing_layers
def data_to_dataset(dataframe, shuffle=True, batch_size=32):
  data = dataframe.copy()
  labels = data.pop('index')
  data = data["review"]
  dataset = tf.data.Dataset.from_tensor_slices((data, labels))
  if shuffle:
    dataset = dataset.shuffle(buffer_size=len(dataframe))
  dataset = dataset.batch(batch_size)
  dataset = dataset.prefetch(tf.data.AUTOTUNE)
  return dataset


#Create dataset to be used for train
train_data = data_to_dataset(train)

max_dictionary_words = 10000              #maximum number of the words within dictionary
max_review_words = 250                    #sequence lenght of the dense vector 

#Leayer for vectorization - change the wordataset in integers
vectorize_layer = layers.TextVectorization(
    max_tokens=max_dictionary_words,
    output_mode='int',
    output_sequence_length=max_review_words)


# Make a text-only dataset (without labels), then call adapt
train_text = train_data.map(lambda x, y: x)
vectorize_layer.adapt(train_text)

def vectorize_text(text, label):
  text = tf.expand_dims(text, -1)
  return vectorize_layer(text), label

#Create tensor for train
train_dataset = train_data.map(vectorize_text)


#Create a neural network model
embedding_dim = 16
model = tf.keras.Sequential([
  layers.Embedding(max_dictionary_words + 1, embedding_dim),
  layers.Dropout(0.2),
  layers.GlobalAveragePooling1D(),
  layers.Dense(1)])


#Compile the model
model.compile(loss=losses.BinaryCrossentropy(from_logits=True),
              optimizer='adam',
              metrics=tf.metrics.BinaryAccuracy(threshold=0.0))


#Train the model
epochs = 240
history = model.fit(
    train_dataset,
    epochs=epochs)


#Export the model
export_model = tf.keras.Sequential([
  vectorize_layer,
  model,
  layers.Activation('sigmoid')
])


export_model.compile(
    loss=losses.BinaryCrossentropy(from_logits=False), optimizer="adam", metrics=['accuracy']
)


#save the model in Keras format - uncomment the next line if you want save another model
export_model.save('TripadvisorReviewsModel.keras')