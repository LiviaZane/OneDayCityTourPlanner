import requests                                                                 #to access link and get the data (html format)
from bs4 import BeautifulSoup as soup                                           #library to access html by tags (id, class, etc.)
import pandas as pd                                                             #to save the list object as Excel file
import time                                                                     #to sleep n seconds


class Review:                                                                   #class to store objects link_review/text_review
    def __init__(self, link, type, reviews_no, text):
        self.link = link
        self.type = type
        self.reviews_no = reviews_no
        self.text = text

list_reviews = []                                                               #list to store all Review objects


#headers, to emulate access as Internet Browser, else TripAdvisor do not respond
headers = {'User-Agent':'Chrome/114.0.0.0 Mobile'}


#Read attraction links from Excel file
data = pd.read_excel('../Files/Attractions/AttractionsVienna.xlsx')

#Copy the attraction links to a list
attractions_list = data['attraction_link'].tolist()
attractions_reviews_no = data['reviews_no'].tolist()
attractions_type = data['attraction_type'].tolist()
previews_review = ''


#Scrape reviews for items within attractions_list
for i in range(len(attractions_list)):
    #TripAdvisor display 10 reviews on each page. For more pages, TripAdvisor insert into the link name, an -or_nr after the word Reviews
    #Example: for second page, insert -or10....for third page insert -or20....and so on.... 
    scrape_reviews = attractions_list[i][:(attractions_list[i].find('Reviews')+7)] + '-or{}' + attractions_list[i][(attractions_list[i].find('Reviews')+7):]
    for j in range(0,271,10):                                                    #I choose to scrape first 270 reviews for each attraction
        html_reviews = requests.get('https://www.tripadvisor.com'+scrape_reviews.format(j), headers=headers)
        time.sleep(3)                                                            ##wait 3 sec to open the web page
        bsobj = soup(html_reviews.content,'lxml')                                #make an BeautifulSoup object to have access on DOM tags
        for r in bsobj.select('span.JguWG'):                                     #tag for the review text
            review_text = r.get_text()                                           #grab the review text
            print(review_text)
            if(review_text==""):                                                 #skip over empty reviews
                continue                                                         #skip next instructions and continue with the start of to the loop
            if(review_text != previews_review):                                  #avoid double review which are the same
                previews_review = review_text
                #create an object Review
                raw = Review(attractions_list[i], attractions_type[i], attractions_reviews_no[i], review_text) 
                list_reviews.append(raw)                                                          #append the object to the list


#Create a dictonary, convert in a dataframe and save in an Excel file
lst = [[x.link, x.type, x.reviews_no, x.text] for x in list_reviews]                              #copy the list_review into list lst
df = pd.DataFrame(lst, columns=['link', 'attraction_type', 'attractions_reviews_no', 'review'])   #create a data frame with pandas, to save into a Excel file

df.to_excel('../Files/Reviews/ReviewsVienna.xlsx', index=False, header=True)                     #save the pairs link/review into a Excel file