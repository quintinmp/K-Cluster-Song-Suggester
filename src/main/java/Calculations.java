import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Calculations {
    

    public static double getMean(List<Integer> ratings) {
        int sum = 0;
        int count = 0;
        for (int rating : ratings) {
            if (rating != 0) {
                sum += rating;
                count++;
            }
        }
        double mean = count == 0 ? 0 : (double) sum / count;
        //System.out.println("mean: " + mean);
        return mean;
    }

    public static double getStdDev(List<Integer> ratings) {
        double mean = getMean(ratings);
        double sqrDiff = 0;
        int count = 0;

        for (int num : ratings) {
            if (num != 0) {
                sqrDiff += Math.pow(num - mean, 2);
                count++;
            }
        }
        double stdDev = 0;
        if (count > 1) {
            double variance = sqrDiff / (count - 1);
            stdDev = Math.sqrt(variance);
        }
        //System.out.println("Standard Deviation: " + stdDev);
        return stdDev;
    }

    public static List<List<Double>> normalizeRatings(List<List<Integer>> ratings) {
        List<List<Double>> normalizedRatings = new ArrayList<>();
    
        for (List<Integer> songRatings : ratings) {
            double mean = getMean(songRatings);
            double stdDev = getStdDev(songRatings);
    
            List<Double> normalizedSongRatings = new ArrayList<>();
            for (int rating : songRatings) {
                if (rating != 0) {
                    double normalizedRating = (rating - mean) / stdDev;
                    normalizedSongRatings.add(normalizedRating);
                } else {
                    normalizedSongRatings.add(0.0);
                }
            }
            normalizedRatings.add(normalizedSongRatings);
        }
        return normalizedRatings;
    }

    public static List<List<Integer>> processRatings(List<List<Integer>> ratings) {
        List<List<Integer>> transposedRatings = Matrix.transpose(ratings);
        List<List<Integer>> processedRatings = new ArrayList<>();
        for (List<Integer> userRatings : transposedRatings) {
       
            if (!Matrix.allSameNumbers(userRatings)) {
   
                processedRatings.add(userRatings);
            }
        }
        return processedRatings;
    }

    public static boolean checkNonZeroRatingsPercentage(List<List<Integer>> ratings, double threshold) {
        int totalRatings = 0;
        int nonZeroRatings = 0;
    
        for (List<Integer> userRatings : ratings) {
            for (int rating : userRatings) {
                totalRatings++;
                if (rating != 0) {
                    nonZeroRatings++;
                }
            }
        }
    
        double percentageNonZero = (double) nonZeroRatings / totalRatings * 100;
        return percentageNonZero >= threshold;
    }

    public static List<List<Double>> calculateSimilarity(List<List<Double>> normalizedRatings) {
        List<List<Double>> similarityScores = new ArrayList<>();
    
        for (int i = 0; i < normalizedRatings.size(); i++) {
            List<Double> scores = new ArrayList<>();
            for (int j = 0; j < normalizedRatings.size(); j++) {
                double score = 0.0;
                List<Double> ratings1 = normalizedRatings.get(i);
                List<Double> ratings2 = normalizedRatings.get(j);
                for (int k = 0; k < ratings1.size(); k++) {
                    if (ratings1.get(k) != 0 && ratings2.get(k) != 0) {
                        double product = ratings1.get(k) * ratings2.get(k);
                        score += product;
                    }
                }
                scores.add(score);
            }
            similarityScores.add(scores);
        }
        return similarityScores;
    }


    public static double predictRanking(List<Double> userRatings, int userIndex, int songIndex,
                                    List<List<Double>> normalizedRatings, List<List<Double>> userSimilarityScores,
                                    double userMean, double userStdDev) {
    double maxSimilarity = Double.MIN_VALUE;
    double predictedRank = 0;

    for (int i = 0; i < normalizedRatings.size(); i++) {
        if (i != userIndex && normalizedRatings.get(i).get(songIndex) != 0) {
            double similarity = userSimilarityScores.get(userIndex).get(i);
            if (similarity > maxSimilarity) {
                maxSimilarity = similarity;
                predictedRank = normalizedRatings.get(i).get(songIndex);  
            }
        }
    }
   
    if (maxSimilarity == Double.MIN_VALUE) {
        return 0;  
    }

        return predictedRank;  
    }

    public static int roundToNearestInteger(double value) {
        return Math.min(Math.max((int) Math.round(value), 1), 5);
    }

    public static List<List<Integer>> performKMeansClustering(List<List<Double>> ratings, int K, int iterations) {

    List<List<Double>> clusterCenters = new ArrayList<>();
    List<List<Integer>> clusters = new ArrayList<>();


    for (int i = 0; i < K; i++) {
        clusterCenters.add(new ArrayList<>(ratings.get(i)));
        clusters.add(new ArrayList<>());
    }
   
    for (int iter = 0; iter < iterations; iter++) {
        

        for (List<Integer> cluster : clusters) {
            cluster.clear();
        }

        
        for (int songIndex = 0; songIndex < ratings.size(); songIndex++) {
            int closestCluster = 0;
            double minDistance = Double.MAX_VALUE;
            for (int clusterIndex = 0; clusterIndex < K; clusterIndex++) {
                double distance = calculateDistanceDouble(ratings.get(songIndex), clusterCenters.get(clusterIndex));
                if (distance < minDistance) {
                    minDistance = distance;
                    closestCluster = clusterIndex;
                }
            }
            clusters.get(closestCluster).add(songIndex);
        }

        for (int clusterIndex = 0; clusterIndex < K; clusterIndex++) {
            List<Double> newCenter = new ArrayList<>(Collections.nCopies(ratings.get(0).size(), 0.0));
            for (int songIndex : clusters.get(clusterIndex)) {
                for (int i = 0; i < ratings.get(songIndex).size(); i++) {
                    newCenter.set(i, newCenter.get(i) + ratings.get(songIndex).get(i));
                }
            }
            for (int i = 0; i < newCenter.size(); i++) {
                if (!clusters.get(clusterIndex).isEmpty()) {
                    newCenter.set(i, newCenter.get(i) / clusters.get(clusterIndex).size());
                }
            }
            clusterCenters.set(clusterIndex, newCenter);
        }

    }

    return clusters;
}

private static double calculateDistanceDouble(List<Double> a, List<Double> b) {
    double sum = 0;
    for (int i = 0; i < a.size(); i++) {
        double diff = a.get(i) - b.get(i);
        sum += Math.pow(diff, 2);
    }
    double distance = Math.sqrt(sum);
    return distance;
}

private static double calculateIntegerDistance(List<Integer> a, List<Double> b) {
    int size = Math.min(a.size(), b.size());
    double sum = 0;
    for (int i = 0; i < size; i++) {
        double diff = a.get(i) - b.get(i);
        sum += Math.pow(diff, 2);
    }
    double distance = Math.sqrt(sum);
    return distance;
}


public static List<Double> calculateUserInfluence(List<List<Integer>> predictedRatings, List<List<Integer>> clusters) {
    List<Double> userInfluenceScores = new ArrayList<>();

    // Transpose the predictedRatings array
    List<List<Integer>> transposedRatings = Matrix.transpose(predictedRatings);

    // Calculate the centroid of each cluster
    List<List<Double>> clusterCentroids = calculateClusterCentroids(transposedRatings, clusters);

    // Calculate the influence score for each user
    for (List<Integer> userRatings : predictedRatings) {
        double userInfluence = 0.0;

        for (int clusterIndex = 0; clusterIndex < clusters.size(); clusterIndex++) {
            double distance = calculateIntegerDistance(userRatings, clusterCentroids.get(clusterIndex));
            userInfluence += 1.0 / (distance + 1.0); // Add 1.0 to avoid division by zero
        }

        userInfluenceScores.add(userInfluence);
    }

    // Normalize the influence scores
    double maxInfluence = userInfluenceScores.stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
    userInfluenceScores = userInfluenceScores.stream().map(score -> score / maxInfluence).collect(Collectors.toList());

    // Check if all user influence scores are the same
    boolean allScoresSame = userInfluenceScores.stream().distinct().limit(2).count() <= 1;
    if (allScoresSame) {
        System.err.println("Error: All user influence scores are the same. The influence scores may not be informative.");
    }

    return userInfluenceScores;
}

private static List<List<Double>> calculateClusterCentroids(List<List<Integer>> transposedRatings, List<List<Integer>> clusters) {
    List<List<Double>> clusterCentroids = new ArrayList<>();

    for (List<Integer> cluster : clusters) {
        int numUsers = transposedRatings.get(0).size();
        List<Double> centroid = new ArrayList<>(Collections.nCopies(numUsers, 0.0));

        for (int songIndex : cluster) {
            List<Integer> songRatings = transposedRatings.get(songIndex);
            for (int userIndex = 0; userIndex < numUsers; userIndex++) {
                centroid.set(userIndex, centroid.get(userIndex) + songRatings.get(userIndex));
            }
        }

        for (int userIndex = 0; userIndex < numUsers; userIndex++) {
            if (!cluster.isEmpty()) {
                centroid.set(userIndex, centroid.get(userIndex) / cluster.size());
            }
        }

        clusterCentroids.add(centroid);
    }

    return clusterCentroids;
}

public static List<Integer> sortUsersByInfluence(List<Double> userInfluenceScores) {
List<Integer> sortedUserIndices = new ArrayList<>();

for (int i = 0; i < userInfluenceScores.size(); i++) {
    sortedUserIndices.add(i);
}

Collections.sort(sortedUserIndices, (i1, i2) -> Double.compare(userInfluenceScores.get(i2), userInfluenceScores.get(i1)));

return sortedUserIndices;
}
}
