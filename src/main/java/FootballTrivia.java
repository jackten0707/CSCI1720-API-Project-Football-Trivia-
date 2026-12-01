
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class FootballTrivia {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        boolean playAgain = true;

        // Keeps the program running until the user chooses to exit
        while (playAgain) {

            System.out.println("\n=================================");
            System.out.println("       NFL FOOTBALL TRIVIA");
            System.out.println("=================================");
            System.out.println("1. NFL Team Information");
            System.out.println("2. NFL Player Statistics");

            System.out.print("\nChoose an option: ");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                playAgain = askPlayAgain(scanner);
                continue;
            }

            String apiURL = buildApiUrl(scanner, choice);

            if (apiURL == null) {
                System.out.println("Invalid selection or input.");
                playAgain = askPlayAgain(scanner);
                continue;
            }

            try {
                String response = retrieveApiResponse(apiURL);

                System.out.println("\nNFL Information");
                System.out.println("---------------------------------");

                parseApiResponse(response, scanner);

            } catch (IOException e) {
                System.out.println("API Error: " + e.getMessage());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("API request was interrupted.");
                playAgain = false;
                continue;
            }

            // Ask whether the user wants another round
            playAgain = askPlayAgain(scanner);
        }

        System.out.println("\nThanks for playing NFL Football Trivia!");
        scanner.close();
    }

    // Asks the user whether they want to play another round
    public static boolean askPlayAgain(Scanner scanner) {

        System.out.print("\nWould you like to play again? (Y/N): ");

        String answer = scanner.nextLine().trim();

        while (!answer.equalsIgnoreCase("Y")
                && !answer.equalsIgnoreCase("N")) {

            System.out.print("Please enter Y or N: ");
            answer = scanner.nextLine().trim();
        }

        return answer.equalsIgnoreCase("Y");
    }

    // Builds an API URL based on user input
    public static String buildApiUrl(Scanner scanner, int choice) {

        if (choice == 1) {

            System.out.print("Enter an NFL team abbreviation (KC, SF, DAL): ");
            String team = scanner.nextLine().trim().toUpperCase();

            if (!team.matches("[A-Z]{2,3}")) {
                return null;
            }

            return "https://footballstatlab.com/api/v1/teams/" + team;

        } else if (choice == 2) {

            System.out.print("Enter a player position (QB, RB, WR, TE): ");
            String position = scanner.nextLine().trim().toUpperCase();

            if (!position.matches("QB|RB|WR|TE")) {
                return null;
            }

            return "https://footballstatlab.com/api/v1/players?group=" + position;
        }

        return null;
    }

    // Retrieves JSON data from the NFL Web API
    public static String retrieveApiResponse(String apiURL)
            throws IOException, InterruptedException {

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiURL))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() == 200) {
            return response.body();
        } else {
            throw new IOException(
                    "Request failed. Status code: " + response.statusCode()
            );
        }
    }

    // Parses JSON data into Java objects using Jackson
    public static void parseApiResponse(String jsonResponse, Scanner scanner)
            throws IOException {

        JsonNode root = mapper.readTree(jsonResponse);
        JsonNode data = root.path("data");

        if (data.isMissingNode() || data.isNull()) {
            System.out.println("No usable data was returned by the API.");
            return;
        }

        if (data.path("players").isArray()) {
            displayPlayerInformation(data);
            playPlayerTrivia(data, scanner);

        } else {
            displayTeamInformation(data);
            playTrivia(data, scanner);
        }
    }

    // Displays selected information extracted from team JSON
    public static void displayTeamInformation(JsonNode data) {

        String teamName = data.path("name").asText("Unknown Team");
        String abbreviation = data.path("team").asText("Unknown");

        JsonNode record = data.path("record");

        int wins = record.path("wins").asInt();
        int losses = record.path("losses").asInt();
        int ties = record.path("ties").asInt();

        int pointsFor = record.path("points_for").asInt();
        int pointsAgainst = record.path("points_against").asInt();

        JsonNode roster = data.path("roster");
        JsonNode schedule = data.path("schedule");

        System.out.println("Team: " + teamName);
        System.out.println("Abbreviation: " + abbreviation);

        System.out.println("\nSeason Record");
        System.out.println("Wins: " + wins);
        System.out.println("Losses: " + losses);
        System.out.println("Ties: " + ties);

        System.out.println("\nTeam Scoring");
        System.out.println("Points Scored: " + pointsFor);
        System.out.println("Points Allowed: " + pointsAgainst);

        if (roster.isArray()) {
            System.out.println("\nRoster Size: " + roster.size());
        }

        if (schedule.isArray()) {
            System.out.println("Scheduled Games: " + schedule.size());
        }
    }

    // Displays information about players returned by the API
    public static void displayPlayerInformation(JsonNode data) {

        JsonNode players = data.path("players");

        System.out.println("Position Group: "
                + data.path("group").asText("Unknown"));

        System.out.println("Players Found: " + players.size());

        if (players.isEmpty()) {
            System.out.println("No players were returned for this position.");
            return;
        }

        JsonNode player = players.get(0);

        System.out.println("\nPlayer Information");
        System.out.println("---------------------------------");
        System.out.println("Name: " + player.path("name").asText("Unknown"));
        System.out.println("Position: " + player.path("position").asText("Unknown"));
        System.out.println("Team: " + player.path("team").asText("Unknown"));
        System.out.println("Games Played: " + player.path("games").asInt());
    }

    // Starts team trivia using information from the API
    public static void playTrivia(JsonNode data, Scanner scanner) {

        String teamName = data.path("name").asText("Unknown Team");

        int wins = data.path("record").path("wins").asInt(-1);
        int pointsFor = data.path("record").path("points_for").asInt(-1);

        if (wins < 0 || pointsFor < 0) {
            System.out.println("\nUnable to generate trivia questions.");
            return;
        }

        int score = 0;

        System.out.println("\n=================================");
        System.out.println("       TRIVIA CHALLENGE");
        System.out.println("=================================");
        System.out.println("Answer two questions about the " + teamName + "!");

        if (askMultipleChoiceQuestion(
                "How many wins does the " + teamName + " have?",
                wins,
                scanner)) {
            score++;
        }

        if (askMultipleChoiceQuestion(
                "How many total points has the " + teamName + " scored?",
                pointsFor,
                scanner)) {
            score++;
        }

        displayResults(score, 2);
    }

    // Starts player trivia using statistics from the API
    public static void playPlayerTrivia(JsonNode data, Scanner scanner) {

        JsonNode players = data.path("players");

        if (!players.isArray() || players.isEmpty()) {
            System.out.println("\nNo players are available for trivia.");
            return;
        }

        int randomIndex = ThreadLocalRandom.current().nextInt(players.size());
        JsonNode player = players.get(randomIndex);

        String playerName = player.path("name").asText("Unknown Player");
        String team = player.path("team").asText("Unknown");

        System.out.println("\n=================================");
        System.out.println("       PLAYER TRIVIA CHALLENGE");
        System.out.println("=================================");
        System.out.println("Your player is: " + playerName + " (" + team + ")");

        String[] statNames = {
            "games",
            "passing_yards",
            "pass_tds",
            "interceptions",
            "rushing_yards",
            "rush_tds",
            "receiving_yards",
            "receptions",
            "rec_tds"
        };

        String[] questionNames = {
            "How many games has " + playerName + " played?",
            "How many passing yards does " + playerName + " have?",
            "How many passing touchdowns does " + playerName + " have?",
            "How many interceptions does " + playerName + " have?",
            "How many rushing yards does " + playerName + " have?",
            "How many rushing touchdowns does " + playerName + " have?",
            "How many receiving yards does " + playerName + " have?",
            "How many receptions does " + playerName + " have?",
            "How many receiving touchdowns does " + playerName + " have?"
        };

        int score = 0;
        int questionsAsked = 0;

        for (int i = 0; i < statNames.length && questionsAsked < 2; i++) {

            JsonNode stat = player.path(statNames[i]);

            if (!stat.isNumber() || !stat.canConvertToInt()) {
                continue;
            }

            int correctAnswer = stat.asInt();

            if (askMultipleChoiceQuestion(
                    questionNames[i],
                    correctAnswer,
                    scanner)) {
                score++;
            }

            questionsAsked++;
        }

        if (questionsAsked == 0) {
            System.out.println("Not enough player statistics to create trivia.");
            return;
        }

        displayResults(score, questionsAsked);
    }

    // Displays the final trivia score
    public static void displayResults(int score, int totalQuestions) {

        System.out.println("\n=================================");
        System.out.println("          GAME RESULTS");
        System.out.println("=================================");

        System.out.println("Your final score: " + score
                + " out of " + totalQuestions);

        saveHighScore(score);

        if (score == totalQuestions) {
            System.out.println("Perfect score! Great job!");
        } else if (score > 0) {
            System.out.println("Good effort! Keep practicing!");
        } else {
            System.out.println("Better luck next time!");
        }
    }

    // Saves the player's highest trivia score
    public static void saveHighScore(int score) {

        File file = new File("highscore.txt");
        int highScore = 0;

        try {

            if (file.exists()) {
                Scanner fileReader = new Scanner(file);

                if (fileReader.hasNextInt()) {
                    highScore = fileReader.nextInt();
                }

                fileReader.close();
            }

            if (score > highScore) {
                highScore = score;

                PrintWriter writer = new PrintWriter(new FileWriter(file));
                writer.println(highScore);
                writer.close();

                System.out.println("New high score!");
            }

            System.out.println("Your best score: " + highScore);

        } catch (IOException e) {
            System.out.println("Could not save high score.");
        }
    }

    // Creates and checks a multiple-choice trivia question
    public static boolean askMultipleChoiceQuestion(
            String question, int correctAnswer, Scanner scanner) {

        List<Integer> choices = createAnswerChoices(correctAnswer);

        Collections.shuffle(choices);

        System.out.println("\n" + question);

        for (int i = 0; i < choices.size(); i++) {
            System.out.println((i + 1) + ". " + choices.get(i));
        }

        int answer;

        while (true) {
            System.out.print("Your answer (1-4): ");

            try {
                answer = Integer.parseInt(scanner.nextLine().trim());

                if (answer >= 1 && answer <= 4) {
                    break;
                }

                System.out.println("Please choose a number from 1 to 4.");

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }

        if (choices.get(answer - 1) == correctAnswer) {
            System.out.println("Correct!");
            return true;
        } else {
            System.out.println("Incorrect! The correct answer was "
                    + correctAnswer + ".");
            return false;
        }
    }

    // Creates four answer choices with one correct answer
    public static List<Integer> createAnswerChoices(int correctAnswer) {

        List<Integer> choices = new ArrayList<>();

        choices.add(correctAnswer);

        int[] offsets = {-1, 1, -2, 2, -3, 3};

        for (int offset : offsets) {

            int option = correctAnswer + offset;

            if (option >= 0 && !choices.contains(option)) {
                choices.add(option);
            }

            if (choices.size() == 4) {
                break;
            }
        }

        return choices;
    }
}
