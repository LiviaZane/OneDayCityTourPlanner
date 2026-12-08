# Load in database all the cities and its attractions from old Excel files

import pandas as pd                                          #for read from Excel and make DataFrame to save in Excel
import requests                                              #for HTTP requests


#Load reviews with scores
#data = pd.read_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresCraiova.xlsx')
#data = pd.read_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresBucharest.xlsx')
#data = pd.read_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresParis.xlsx')
#data = pd.read_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresRome.xlsx')
#data = pd.read_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresBerlin.xlsx')
#data = pd.read_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresBarcelona.xlsx')
#data = pd.read_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresAmsterdam.xlsx')
#data = pd.read_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresLondon.xlsx')
data = pd.read_excel('../Files/AttractionsWithScoresAndCoordonates/ReviewScoresVienna.xlsx')
new_attractions_size = len(data)
current_city = data["city"][0]                               # store current city name


#Get records from REST API
#URI = "http://localhost:9000/attractions"
URI = "http://attractionsapi.ignorelist.com:9000/attractions"
response = requests.get(URI)
response_json = response.json()
old_attractions_size = len(response.json())


# If current city exists in database, first delete all the attraction from database
for i in range(old_attractions_size):
    if(response_json[i]["city"] == current_city):
        new_URI = URI + '/delete/' + str(response_json[i]["id"])
        requests.delete(new_URI)



# Add in database the current city with all its attractions
for i in range(new_attractions_size):
    new_URI = URI + '/add'
    json_stream = {'city':data["city"][i], 'attraction':data["attraction"][i], 'attraction_type': data["attraction_type"][i], 'attraction_reviews_no': data["attraction_reviews_no"][i], 'reviews_no':data["reviews_no"][i], 'reviews_score':data["reviews_score"][i], 'latitude':data["latitude"][i],'longitude':data["longitude"][i]}
    requests.post(new_URI, json_stream)

print('In database was inserted the {} city with {} attractions!'.format(current_city, new_attractions_size))




