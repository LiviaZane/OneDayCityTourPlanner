# Load in database all the cities and its attractions from old Excel files

import pandas as pd                                          #for read from Excel and make DataFrame to save in Excel
import requests                                              #for HTTP requests
import time                                                  #for sleep


#Load reviews with scores
#data = pd.read_excel('../Files/AttractionsScores/ReviewScoresCraiova.xlsx')
#data = pd.read_excel('../Files/AttractionsScores/ReviewScoresBucharest.xlsx')
#data = pd.read_excel('../Files/AttractionsScores/ReviewScoresParis.xlsx')
#data = pd.read_excel('../Files/AttractionsScores/ReviewScoresRome.xlsx')
#data = pd.read_excel('../Files/AttractionsScores/ReviewScoresBerlin.xlsx')
#data = pd.read_excel('../Files/AttractionsScores/ReviewScoresBarcelona.xlsx')
#data = pd.read_excel('../Files/AttractionsScores/ReviewScoresAmsterdam.xlsx')
#data = pd.read_excel('../Files/AttractionsScores/ReviewScoresLondon.xlsx')
data = pd.read_excel('../Files/AttractionsScores/ReviewScoresVienna.xlsx')

new_attractions_size = len(data)
current_city = data["city"][0]                               # store current city name


#prepare lists for useful data
cities = []; attractions = []; attractions_types = []; attractions_rev_nos = []; reviews_number = []; scores = []; lat = []; lon = []


#prepare data to get lat/lon from Geocoding API 
headers = {'User-Agent':'Chrome/114.0.0.0 Mobile'}
URI = 'https://geocode.maps.co/search?q='
my_api_key='key'

for i in range(new_attractions_size):
    print(data["attraction"][i])
    cities.append(data["city"][i])
    attractions.append(data["attraction"][i])
    attractions_types.append(data["attraction_type"][i])
    attractions_rev_nos.append(data["attraction_reviews_no"][i])
    reviews_number.append(data["reviews_no"][i])
    scores.append(data["reviews_score"][i])
    mystring = data["attraction"][i]
    mystring = mystring.replace(" ", "+")
    mystring = mystring + '+' + current_city
    mystring = mystring + '&api_key=' + my_api_key
    newURI = URI + mystring
    print(newURI)
    time.sleep(2)
    response = requests.get(newURI, headers)
    response_json = response.json()
    print(response_json)
    if len(response_json)>0:
        lat.append(response_json[0]['lat'])
        lon.append(response_json[0]['lon'])
    else:
        lat.append(0)
        lon.append(0)

#create a dictionary for useful data
dict = {'city':cities, 'attraction':attractions, 'attraction_type': attractions_types, 'attraction_reviews_no': attractions_rev_nos, 'reviews_no':reviews_number, 'reviews_score':scores, 'latitude':lat, 'longitude': lon}


#create a data frame with pandas, to save into a Excel file
df = pd.DataFrame.from_dict(dict)

#save the data frame into an Excel file
#df.to_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresCraiova.xlsx', index=False)
#df.to_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresBucharest.xlsx', index=False)
#df.to_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresParis.xlsx', index=False)
#df.to_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresRome.xlsx', index=False)
#df.to_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresBerlin.xlsx', index=False)
#df.to_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresBarcelona.xlsx', index=False)
#df.to_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresAmsterdam.xlsx', index=False)
#df.to_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresLondon.xlsx', index=False)
df.to_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresVienna.xlsx', index=False)