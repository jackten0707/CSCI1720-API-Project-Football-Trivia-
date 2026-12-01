import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.util.Scanner;

public class FootballTrivia {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("=================================");
        System.out.println("       NFL FOOTBALL TRIVIA");
        System.out.println("=================================");
        System.out.println("1. NFL Team Information");
        System.out.println("2. NFL Player Statistics");

        System.out.print("\nChoose an option: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        String apiURL = buildApiUrl(scanner, choice);

        if (apiURL == null) {
            System.out.println("Invalid selection.");
            scanner.close();
            return;
        }

        try {
            String response = retrieveApiResponse(apiURL);

            System.out.println("\nNFL API Response:");
            System.out.println("---------------------------------");
            System.out.println(response);

        } catch (IOException e) {
            System.out.println("API Error: " + e.getMessage());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("API request was interrupted.");
        }

        scanner.close();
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

            if (!position.matches("[A-Z]{1,4}")) {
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
}
