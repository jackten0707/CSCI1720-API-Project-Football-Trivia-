# Project 3: NFL Football Trivia Challenge

## 1. Project Description

My project is an NFL Football Trivia Challenge written in Java. The purpose of the program is to retrieve real NFL information from a Web API and use that information to create an interactive trivia game.

Users can choose between NFL team information and NFL player statistics. The program retrieves information based on the user's selection and generates trivia questions using the returned data.

The goal is to make learning about NFL teams and players interactive while demonstrating how Java can communicate with a Web API and process JSON data.

## 2. Web API Used

**API:** FootballStatLab

**Documentation:** https://footballstatlab.com/developers

The program uses HTTP GET requests to retrieve NFL information.

Examples of API requests:

- Team information: `https://footballstatlab.com/api/v1/teams/KC`
- Quarterback statistics: `https://footballstatlab.com/api/v1/players?group=QB`

The program uses user input to determine which API request to make.

## 3. How the Program Works

When the program starts, the user is presented with two options:

1. NFL Team Information
2. NFL Player Statistics

For team trivia, the user enters a team abbreviation, such as KC.

For player trivia, the user enters a position, such as QB, RB, WR, or TE.

The program then sends an HTTP request to the API and receives a JSON response.

Jackson is used to parse the JSON response so the program can access individual pieces of information.

The program uses that information to display statistics and generate trivia questions.

## 4. Java Methods and Their Purpose

The program uses several methods to organize its functionality.

- `main()` – Starts the program and controls the main menu and replay loop.
- `buildApiUrl()` – Creates the API request URL based on user input.
- `retrieveApiResponse()` – Sends the HTTP GET request and retrieves the API response.
- `parseApiResponse()` – Uses Jackson to read the JSON response.
- `displayTeamInformation()` – Displays NFL team information.
- `displayPlayerInformation()` – Displays NFL player information.
- `playTrivia()` – Creates team trivia questions.
- `playPlayerTrivia()` – Creates player trivia questions.
- `askMultipleChoiceQuestion()` – Displays answer choices and checks the user's answer.
- `createAnswerChoices()` – Creates multiple-choice answers.
- `displayResults()` – Displays the player's final score.
- `saveHighScore()` – Saves the highest score to a text file.
- `askPlayAgain()` – Allows the user to play another round or exit.

## 5. Additional Features

I added several features to make the program more interactive.

**Multiple-Choice Questions:** Users receive four possible answers for each question.

**Scoring System:** The program tracks how many questions the user answers correctly.

**High-Score System:** The program saves the highest score in a text file named `highscore.txt`.

**Play Again Option:** Users can return to the main menu and play another round without restarting the program.

**Random Player Selection:** The player trivia feature randomly selects a player from the API response.

## 6. How the Project Meets the Assignment Requirements

The project meets the main requirements in the following ways:

- Uses JSON data retrieved from a Web API.
- Uses user input to determine which API information is requested.
- Uses Java's HTTP client to send API requests.
- Uses Jackson to parse JSON into Java-accessible data.
- Uses multiple methods to organize the program.
- Does more than display API information by creating an interactive trivia game.
- Uses API data to generate questions and check answers.

## 7. Extra Features and Future Improvements

Additional features include saving high scores to a file and allowing users to play multiple rounds.

If I had more time, I could add more trivia categories, additional question types, and separate high scores for team and player trivia.

## 8. How to Run the Program

1. Download or clone this GitHub repository.
2. Open the project in an IDE such as Visual Studio Code.
3. Make sure Java and Maven are installed.
4. Open a terminal in the project folder.
5. Compile the program by running:

   `mvn clean compile`

6. Run the program using the Java command with the required Jackson dependencies.
7. Follow the menu instructions to choose team or player trivia.

The program requires an internet connection to retrieve NFL information from the FootballStatLab API.

## 9. Conclusion

This project helped me practice Java programming concepts such as methods, loops, conditional statements, arrays, lists, file handling, and user input.

I also learned how to retrieve information from a Web API, process JSON using Jackson, and use that information to create an interactive application.