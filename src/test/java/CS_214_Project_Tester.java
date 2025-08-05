import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;


public class CS_214_Project_Tester {

  @Test
  public void testValidNumbers() {
      List<List<Integer>> ratings = new ArrayList<>();
      ratings.add(Arrays.asList(1, 2, 3));
      ratings.add(Arrays.asList(2, 3, 4));
      ratings.add(Arrays.asList(3, 4, 2));

      List<List<Integer>> transposedRatings = Matrix.transpose(ratings);

  
      double realMean = Calculations.getMean(transposedRatings.get(0));
      double realStdDev = Calculations.getStdDev(transposedRatings.get(0));

     
      double expectMean = 2.0;  
      double expectStdDev = 1.0; 

      assertEquals(expectMean, realMean, 0.1);
      assertEquals(expectStdDev, realStdDev, 0.1);
  }

  @Test
  public void testEmptyFile1() throws FileNotFoundException {

    String inputFile = "/workspaces/pa6-k-means-clustering-Quintin-Pavilonis/input_files/empty";

    try {
      List<String> songTitles = FileOperations.readSongTitlesFromFile(inputFile);
      assertTrue(songTitles.isEmpty());
    } catch (FileNotFoundException e) {
      fail("FileNotFoundException" + e.getMessage());
    }
  }

  @Test
    public void testEmptyFile2() {
        String inputFile = "/workspaces/pa6-k-means-clustering-Quintin-Pavilonis/input_files/empty";

        try {
            List<List<Integer>> ratings = FileOperations.readRatingsFromFile(inputFile);
            assertTrue(ratings.isEmpty());
        } catch (FileOperations.InvalidInputException e) {
            assertTrue(true);
        } catch (FileNotFoundException e) {
            fail("FileNotFoundException should not be thrown: " + e.getMessage());
        }
    }

    @Test
    public void testRatingBoundary() {
        String inputFile = "/workspaces/pa6-k-means-clustering-Quintin-Pavilonis/input_files/ratingtest-boundary";
        

        assertThrows(FileOperations.InvalidInputException.class, () -> {
            List<List<Integer>> ratings = FileOperations.readRatingsFromFile(inputFile);
        });
    }

@Test
public void testNonNumericChars() {
    String inputFile = "/workspaces/pa6-k-means-clustering-Quintin-Pavilonis/input_files/ratingtest-NaN";

    try {
        List<List<Integer>> ratings = FileOperations.readRatingsFromFile(inputFile);
        fail("InvalidInputException should have been thrown");
    } catch (FileOperations.InvalidInputException e) {
        assertNotNull(e.getMessage());
    } catch (FileNotFoundException e) {
        fail("FileNotFoundException should not have been thrown");
    }
}

  @Test
  public void testBlankLinesSongTitle() {
    String inputFile = "/workspaces/pa6-k-means-clustering-Quintin-Pavilonis/input_files/song-blankline";

    try {
      List<String> songTitles = FileOperations.readSongTitlesFromFile(inputFile);
      assertFalse(songTitles.isEmpty());

      assertTrue(songTitles.contains("Song A"));
      assertTrue(songTitles.contains("Song E"));

      assertFalse(songTitles.contains(""));
    } catch (FileNotFoundException e) {
      fail("FileNotFoundException should have been thrown" + e.getMessage());
    }
  }

  @Test
  public void testOutputFile() {
    try {
      String[] args = {"/workspaces/pa6-k-means-clustering-Quintin-Pavilonis/input_files/songtest", "/workspaces/pa6-k-means-clustering-Quintin-Pavilonis/input_files/ratingtest", "outputtest-empty"};
      CS_214_Project.main(args);

      String outputFilePath = "../../../output_files";
      String fileCheck = new String(Files.readAllBytes(Paths.get(outputFilePath)));

      assertFalse(fileCheck.isEmpty(), "Output file should not be empty");
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  @Test
    public void testPerformKMeansClustering() {
        List<List<Double>> ratings = new ArrayList<>();
        ratings.add(Arrays.asList(1.0, 2.0, 3.0));  
        ratings.add(Arrays.asList(2.0, 3.0, 4.0));  
        ratings.add(Arrays.asList(1.5, 2.5, 3.5));  
        ratings.add(Arrays.asList(5.0, 6.0, 7.0));  
        ratings.add(Arrays.asList(6.0, 7.0, 8.0)); 

        int K = 2;  
        int iterations = 10;  

    
        List<List<Integer>> resultClusters = Calculations.performKMeansClustering(ratings, K, iterations);

       
        assertNotNull(resultClusters);
        assertEquals(K, resultClusters.size()); 

       
        assertTrue(resultClusters.get(0).containsAll(Arrays.asList(0, 1, 2)) || resultClusters.get(1).containsAll(Arrays.asList(0, 1, 2)));
    }



    @Test
    public void testAllSameNumbersEmpty() {
        List<Integer> emptyList = Collections.emptyList();
        assertFalse(Matrix.allSameNumbers(emptyList));
    }

    @Test
    public void testAllSameNumbersSingleElement() {
        List<Integer> singleElementList = Collections.singletonList(5);
        assertTrue(Matrix.allSameNumbers(singleElementList));
    }

    @Test
    public void testAllSameNumbersAllSame() {
        List<Integer> sameNumbersList = Arrays.asList(7, 7, 7, 7);
        assertTrue(Matrix.allSameNumbers(sameNumbersList));
    }

    @Test
    public void testAllSameNumbersNotAllSame() {
        List<Integer> notSameNumbersList = Arrays.asList(4, 4, 4, 3);
        assertFalse(Matrix.allSameNumbers(notSameNumbersList));
    }

    @Test
    public void testAllSameNumbersAllZeros() {
        List<Integer> zerosList = Arrays.asList(0, 0, 0, 0);
        assertTrue(Matrix.allSameNumbers(zerosList));
    }


}
