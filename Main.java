import java.util.Random;

class MatMulException extends Exception
{

}
public class Main {

    static float mult(int[][] mat1, float[][] mat2, int row, int col)
    {
        float ret = 0;
        for (int mat1Col = 0; mat1Col < mat1[0].length ; mat1Col++)
        {
            for (int mat2Row = 0; mat2Row < mat2.length; mat2Row++)
            {
                ret += mat1[row][mat1Col] * mat2[mat2Row][col];
            }
        }
        return ret;
    }

    static float[][] matMult(int[][] mat1, float[][] mat2) throws MatMulException
    {
        if (mat1[0].length != mat2.length)
            throw new MatMulException();
        float[][] ret = new float[mat1.length][mat2[0].length];
        for (int i = 0 ; i < mat1.length ; i++)
        {
            for (int j = 0 ; j < mat2[0].length ; j++)
            {
               ret[i][j] = mult(mat1, mat2, i, j);
            }
        }
        return ret;
    }

    public static void main(String args[])
    {
        String sentence = "There was a lion in the jungle";
        String[] vocab = sentence.split(" ");
        float[][] w_in = new float[vocab.length][2];
        int[][] x  = new int[1][vocab.length];
        int[][] y = new int[1][vocab.length];

        Random r = new Random();

        for (int i = 0 ; i < vocab.length ; i++)
        {
            w_in[i][0] = r.nextFloat();
            w_in[i][1] = r.nextFloat();
        }

        x[0][0] = 1;
        y[0][1] = 1;
        /* Let us do one round of learning for "There was" */
        try {
            float[][] h = matMult(x, w_in);
        }
        catch (Exception e)
        {

        }
        int contextSize = 1;

//        for (int i = 0 ; i < 10 ; i++)
//        {
//            System.out.println(r.nextDouble());
//        }

    }
}

