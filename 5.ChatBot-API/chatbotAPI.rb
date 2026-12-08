# Import needed gems (libraries)
require 'sinatra'      # web app library with Rack web server
require 'json'         # json parser

# Lists for first and second words
firstWords = [
  { word1: "without", description: "without, no, out, cut" },
  { word1: "only", description: "only, just" },
  { word1: "more", description: "more, add, increase, new, other" },
  { word1: "less", description: "less, substract, reduce, fewer, except" }
]

secondWords = [
  { word2: "Arenas & Stadium", description: "arena, arenas, stadium, stadiums, stadion, stadions" },
  { word2: "Religious Site", description: "religious, church, cathedral, abbey, chapel, temple" },
  { word2: "Shopping Mall", description: "shopping, shopp, shopps, mall, malls" },
  { word2: "Speciality Museum", description: "museum, museums" },
  { word2: "Cemeterie", description: "cemeterie, cemeteries" },
  { word2: "Park", description: "park, parks" },
  { word2: "Garden", description: "garden, gardens" }
]

get '/fit/all' do
  {firstWords: firstWords, secondWords: secondWords}.to_json
end

# GET route for API
get '/fit' do
  phrase = params["phrase"]

  puts "****** Received request with phrase: #{phrase}"

  # Split the phrase into individual words
  words = phrase.split(' ').map(&:strip)

  # Try finding word1 in firstWords and word2 in secondWords
  firstWord = nil
  secondWord = nil

  words.each do |word|
    if !firstWord
      firstWord = find_element_by_description(word, firstWords)
    elsif !secondWord
      secondWord = find_element_by_description(word, secondWords)
    else
      break # Exit loop if both words are found
    end
  end

  if firstWord && secondWord
    { word1: firstWord[:word1], word2: secondWord[:word2] }.to_json
  else
    puts "****** No records found for phrase: #{phrase}"
    status 404
    { error: "No records found" }.to_json
  end
end

# Function to find one element (word1 or word2) which fits with description
def find_element_by_description(description, elements)
  # Remove non-alphabetic characters from the description
  description = description.gsub(/[^a-zA-Z\s]/, ' ')

  elements.find { |element| description_contains_word?(element[:description], description) }
end

# Function to find if a description contain a specific word
def description_contains_word?(description, word)
  description.split(', ').map(&:strip).include?(word)
end
