import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileOperations {

    public static List<String> readSongTitlesFromFile(String inputFile) throws FileNotFoundException {
        List<String> songTitles = new ArrayList<>();
        File file = new File(inputFile);

        try (Scanner s = new Scanner(file)) {
            while (s.hasNextLine()) {
                String line = s.nextLine().trim();
                if (!line.isEmpty()) {
                    songTitles.add(line);
                }
            }
        }

        return songTitles;
    }

    public static List<List<Integer>> readRatingsFromFile(String inputFile) throws InvalidInputException, FileNotFoundException {
        List<List<Integer>> ratings = new ArrayList<>();
        File file = new File(inputFile);
    
        try (Scanner scanner = new Scanner(file)) {
            int expectedSize = -1;
    
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] tokens = line.split("\\s+");
                List<Integer> rowRatings = new ArrayList<>();
    
                if (expectedSize != -1 && tokens.length != expectedSize) {
                    throw new InvalidInputException("Error: All users must have same amount of ratings per row");
                }
    
                for (String token : tokens) {
                    try {
                        int rating = Integer.parseInt(token);
                        if (rating < 0 || rating > 5) {
                            throw new InvalidInputException("Error: Rating must be between 0 and 5");
                        }
                        rowRatings.add(rating);
                    } catch (NumberFormatException e) {
                        throw new InvalidInputException("Error: Ratings must be integers between 0 and 5");
                    }
                } 
                ratings.add(rowRatings);
     
                if (expectedSize == -1) {
                    expectedSize = rowRatings.size();
                }
            }
        }  
        return ratings;
    }

    public static void outputUserInfluence(List<Integer> sortedUserIndices, List<Double> userInfluenceScores, String outputFile) {
    try (PrintWriter writer = new PrintWriter(new FileWriter(outputFile))) {
        writer.println("User Influence Scores in Order of Highest to Lowest:");
        for (int userIndex : sortedUserIndices) {
            String formattedScore = String.format("%.6f", userInfluenceScores.get(userIndex));
            writer.println("User " + (userIndex + 1) + ": " + formattedScore);
        }
        } catch (IOException e) {
            System.err.println("Error writing user influence scores to file: " + e.getMessage());
        }
    }

    public static class InvalidInputException extends Exception {
        public InvalidInputException(String message) {
            super(message);
        }
    }

}
