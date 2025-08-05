import java.util.ArrayList;
import java.util.List;

public class Matrix {
    
    public static <T> List<List<T>> transpose(List<List<T>> matrix) {
        if (matrix == null || matrix.isEmpty()) {
            return new ArrayList<>();
        }  
        int maxCols = 0;
        for (List<T> row : matrix) {
            maxCols = Math.max(maxCols, row.size());
        }   
        List<List<T>> transposedMatrix = new ArrayList<>();
        for (int i = 0; i < maxCols; i++) {
            transposedMatrix.add(new ArrayList<>());
        }
    
        for (List<T> row : matrix) {
            for (int col = 0; col < row.size(); col++) {
                transposedMatrix.get(col).add(row.get(col));
            }
        }
        return transposedMatrix;
    }
    
    public static boolean allSameNumbers(List<Integer> list) {
        Integer firstNonZero = null;  
        boolean hasNonZero = false;  
    
        for (int num : list) {
            if (num != 0) {
                if (firstNonZero == null) {
                    firstNonZero = num;  
                } else if (num != firstNonZero) {
                    return false; 
                }
                hasNonZero = true;
            }
        }
        if (!hasNonZero || firstNonZero == null) {
            return true; 
        }
        for (int num : list) {
            if (num != 0 && num != firstNonZero) {
                return false;
            }
        }
        return true;  
    }

    
}
