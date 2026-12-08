import pandas as pd                                          #for read from Excel and make DataFrame to save in Excel

import requests                                              #for HTTP requests

import tensorflow as tf
from tensorflow.keras.models import load_model

#Load trained model
trained_model = tf.keras.models.load_model('TripadvisorReviewsModel.keras')


#Load reviews
data = pd.read_excel('../Files/Reviews/ReviewsVienna.xlsx')

reviews = list(data["review"])                               #convert dictionary columns in list to have less indexes...
links = list(data["link"])                                   #...links[i] instead data["link"][i]
attractions_type = list(data["attraction_type"])
attractions_rev_no = list(data["attractions_reviews_no"])


previsions = trained_model.predict(reviews)                  #inference the data (reviews) to trained model

def find_nth(str, substr, n):                                #find the n-th appearance of a substring within a string
    rez = -1
    for _ in range(n):
        rez = str.find(substr, rez + len(substr))
        if rez == -1:
            break
    return rez

size = len(reviews)

#prepare lists for useful data
cities = []; attractions = []; reviews_number = []; scores = []; attractions_types = []; attractions_rev_nos = []

#extract the city name and the attraction name (and replace underscores with blanks) from link string
city = links[0][find_nth(links[0], '-',5)+1:links[0].find('_', find_nth(links[0], '-',5))]
current_city = city
attraction = links[0][find_nth(data['link'][0], '-',4)+1:find_nth(links[0], '-',5)].replace('_', ' ')
attraction_type = attractions_type[0]
attraction_review_no = attractions_rev_no[0]

#calculate reviews number, prevision suma and score (prevision_sum//reviews_no) for each attraction
reviews_no = 0
prevision_sum = 0


#iterate from 0 to size, and for the same attraction, calculate the reviews_no and scores
#and then append in the lists cities, attractions, reviews_number and scores
for i in range(size):
    city_name = links[i][find_nth(links[i], '-',5)+1:links[i].find('_', find_nth(links[i], '-',5))]
    attraction_name = links[i][find_nth(links[i], '-',4)+1:find_nth(links[i], '-',5)].replace('_', ' ')
    previs = previsions[i][0]
    if(city != city_name):                               #if it is other city than previous
        cities.append(city)                              #append old city, attraction, reviews_n0 and score into the lists
        attractions.append(attraction)
        reviews_number.append(reviews_no)
        scores.append(prevision_sum/reviews_no)
        attractions_types.append(attraction_type)
        attractions_rev_nos.append(attraction_review_no)
        city = city_name
        attraction = attraction_name
        attraction_type = attractions_type[i]
        attraction_review_no = attractions_rev_no[i]
        reviews_no = 1                                   #then make reviews_no = 1 .....first review for the new city
        prevision_sum = previs                           #and prevision_sum = previs....first prevision for the new city

    else:                                                #if the city is the same
        if(attraction != attraction_name):               #if it is other attraction than previous
            cities.append(city)                          #append old city, attraction, reviews_no and score into the lists
            attractions.append(attraction)
            reviews_number.append(reviews_no)
            scores.append(prevision_sum/reviews_no)
            attractions_types.append(attraction_type)
            attractions_rev_nos.append(attraction_review_no)
            attraction = attraction_name
            attraction_type = attractions_type[i]
            attraction_review_no = attractions_rev_no[i]
            reviews_no = 1                               #then make reviews_no = 1 .....first review for the new city
            prevision_sum = previs                       #and prevision_sum = previs....first prevision for the new city
            if(i == size-1):                             #if it is the last raw/record in the list
                cities.append(city_name)                 #must append new/last city, attraction, reviews_no and score into the lists
                attractions.append(attraction_name)
                reviews_number.append(reviews_no)
                scores.append(prevision_sum/reviews_no)
                attractions_types.append(attraction_type)
                attractions_rev_nos.append(attraction_review_no)
        else:                                            #if is the same city and attraction
            reviews_no += 1                              #go forward with increment reviews_no
            prevision_sum += previs                      #and prevision_sum
            if(i == size-1):                             #if it is the last raw/record in the list
                cities.append(city)                      #append city, attraction, reviews_no and score into the lists
                attractions.append(attraction)
                reviews_number.append(reviews_no)
                scores.append(prevision_sum/reviews_no)
                attractions_types.append(attraction_type)
                attractions_rev_nos.append(attraction_review_no)


#create a dictionary for useful data
dict = {'city':cities, 'attraction':attractions, 'attraction_type': attractions_types, 'attraction_reviews_no': attractions_rev_nos, 'reviews_no':reviews_number, 'reviews_score':scores}




#create a data frame with pandas, to save into a Excel file
df = pd.DataFrame.from_dict(dict)

#save the data frame into an Excel file
df.to_excel('../Files/AttractionsScores/ReviewScoresVienna.xlsx', index=False)