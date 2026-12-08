import requests                             #to access link and get the data (html format)
from bs4 import BeautifulSoup as soup       #library to access html by tags (id, class, etc.)
import pandas as pd                         #to save the list object as Excel file
import time

#link to scrapes...in this case Craiova but can be change to other city
#scrape_link = 'https://www.tripadvisor.com/Attractions-g190454-Activities-Vienna.html'
scrape_link = 'https://www.tripadvisor.com/Attractions-g186338-Activities-oa0-London_England.html'

link_review = []                            #list to store links to reviews
reviews_no = []                             #list to store reviews number for each link_review
attraction_type = []                        #list to store attraction type for each link_review

#TripAdvisor display 30 attractions on each page. For more pages, TripAdvisor insert into the link name, an -oa_nr after the word Activities
#Example: for second page, insert -oa30....for third page insert -oa60....and so on.... 
scrape_attractions = scrape_link[:(scrape_link.find('Activities')+10)] + '-oa{}' + scrape_link[(scrape_link.find('Activities')+10):]

#headers, to emulate access as Internet Browser, else TripAdvisor do not respond
headers = {'User-Agent':'Mozilla/5.0 (Windows NT 10.0; Win64; x64)'}



for i in range(0,91,30):                                                             #I choose to scrape first three pages...90 attractions
    html_attraction = requests.get(scrape_attractions.format(i),headers=headers)     #get the html of the page...each page with 30 attractions
    time.sleep(3)                                                                    ##wait 3 sec to open the web page
    bsobj = soup(html_attraction.content,'lxml')                                     #make an BeautifulSoup object to have access on tags
    #for name in bsobj.findAll('a',{'target':'_blank'}):  #tag and class name for attractions
    for container in bsobj.findAll('article',{'class':'GTuVU YCPCq yRNYf B1 Z BB Gi ndcfL e UvmSo aAQkj'}):
       name = container.find('a',{'target':'_blank'})
       has_review = name['href']                                                     #grab the link name of the attraction
       position = has_review.find('Attraction_Review')                               #just links which ends in REVIEWS are utils
       if(position==1): 
           link_review.append(has_review)                                            #and append the link to the list
           print(has_review)

       review = container.find('span',{'class':'biGQs _P pZUbB hmDzD'})            #tag for reviews number
       reviews_no.append(review.text.strip())                                        #grab the number of reviews


       attr_type = container.find('span',{'class':'biGQs _P pZUbB avBIb hmDzD'})    #tag for attraction type
       attraction_type.append(attr_type.text.strip())
       
print(len(link_review))
print(len(reviews_no))
print(len(attraction_type))

dict = {'attraction_link':[], 'attraction_type':[], 'reviews_no':[]}

for i in range(len(attraction_type)):
    position = link_review[i].find('#REVIEWS')                                       #find position of word '#REVIEWS'
    dict['attraction_link'].append(link_review[i][:position])                        #append without the word '#REVIEWS'
    position = attraction_type[i].find('Open now')                                   #find position of words 'Open now'
    dict['attraction_type'].append(attraction_type[i][:position])                    #append without the words  'Open now'
    dict['reviews_no'].append(reviews_no[i])


#save attractions to Excel file
df = pd.DataFrame.from_dict(dict)                                                    #create a data frame with pandas, to save into a Excel file

#df.to_excel('../Files/Attractions/AttractionsVienna.xlsx', index=False)             #save the pairs link_reviews/reviews_no into a Excel file
df.to_excel('../Files/Attractions/AttractionsLondon.xlsx', index=False)