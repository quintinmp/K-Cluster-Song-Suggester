import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

public class CS_214_Project {

    public static void main(String[] args) {
        if (args.length != 5) {
            System.err.println("Usage: java CS_214_Project inputFile1 inputFile2 outputFile K N");
            return;
        }

        String inputFile1 = args[0];
        String inputFile2 = args[1];
        String outputFile = args[2];
        int K = Integer.parseInt(args[3]);  // Number of clusters
        int N = Integer.parseInt(args[4]);  // Cluster of interest
        List<List<Integer>> ratingsRemovedUsers;
        List<List<Integer>> predictedRatings = new ArrayList<>();

        try {
            List<String> songTitles = FileOperations.readSongTitlesFromFile(inputFile1);
            List<List<Integer>> ratings = FileOperations.readRatingsFromFile(inputFile2);

            //before transpose, both input should have same num of rows
            if (songTitles.size() != ratings.size()) {
                System.err.println("Error: song file and ratings file do not have same row count");
                return;
            }

            // remove uncooperative users
            ratingsRemovedUsers = Calculations.processRatings(ratings);


            // Check if there is only one user and return error
            if (ratingsRemovedUsers.size() == 1) {
                System.err.println("Error: Only one user detected. User influence calculation is not applicable.");
                return;
            }

            // Check if the percentage of non-zero ratings meets threshold
            double threshold = 75.0; 
            if (!Calculations.checkNonZeroRatingsPercentage(ratingsRemovedUsers, threshold)) {
                System.err.println("Error: Insufficient non-zero ratings. Percentage of non-zero ratings is below the threshold of " + threshold + "%");
                return;
            }

            //normalize ratings
            List<List<Double>> normalizedScores = Calculations.normalizeRatings(ratingsRemovedUsers);

            List<List<Double>> userSimilarity = Calculations.calculateSimilarity(normalizedScores);

            // predictions
            List<Double> means = new ArrayList<>();
            List<Double> stdDevs = new ArrayList<>();

                for (List<Integer> userRawRatings : ratingsRemovedUsers) {
                    means.add(Calculations.getMean(userRawRatings));
                    stdDevs.add(Calculations.getStdDev(userRawRatings));
                }

                for (int userIndex = 0; userIndex < ratingsRemovedUsers.size(); userIndex++) {
                    List<Integer> userPredictedRatings = new ArrayList<>();
                    List<Integer> userRawRatings = ratingsRemovedUsers.get(userIndex);
                    double userMean = Calculations.getMean(userRawRatings);
                    double userStdDev = Calculations.getStdDev(userRawRatings);
                
                    for (int songIndex = 0; songIndex < userRawRatings.size(); songIndex++) {
                        if (userRawRatings.get(songIndex) == 0) {
                            double predictedRating = Calculations.predictRanking(normalizedScores.get(userIndex), userIndex, songIndex,
                                    normalizedScores, userSimilarity, userMean, userStdDev);
                            int roundedRating = Calculations.roundToNearestInteger(predictedRating);
                            userPredictedRatings.add(roundedRating);
                        } else {
                            userPredictedRatings.add(userRawRatings.get(songIndex));
                        }
                    }
                    predictedRatings.add(userPredictedRatings);
                }

            // K Means clustering
            List<List<Integer>> clusters = Calculations.performKMeansClustering(Matrix.transpose(normalizedScores), K, 10);

            // Calculate user influence scores
            List<Double> userInfluenceScores = Calculations.calculateUserInfluence(predictedRatings, clusters);

            // Sort users by influence scores
            List<Integer> sortedUserIndices = Calculations.sortUsersByInfluence(userInfluenceScores);

            // Output user influence results
            FileOperations.outputUserInfluence(sortedUserIndices, userInfluenceScores, outputFile);

        } catch (FileNotFoundException e) {
            System.err.println("Error: File not found: " + e.getMessage());
        } catch (FileOperations.InvalidInputException e) {
            System.err.println("Error: Invalid input: " + e.getMessage());
        }
    }
}