package semester1.practice09.homework;

import java.util.Locale;

class EncapsulatedMatrix {
    private final int rows;
    private final int cols;
    private final double[][] grid;

    public EncapsulatedMatrix(double[][] source) {
        if (source == null || source.length == 0
                || source[0] == null || source[0].length == 0) {
            throw new IllegalArgumentException("Matrix cannot be empty");
        }

        rows = source.length;
        cols = source[0].length;
        grid = new double[rows][cols];

        for (int i = 0; i < rows; i++) {
            if (source[i] == null || source[i].length != cols) {
                throw new IllegalArgumentException(
                        "Matrix must be rectangular"
                );
            }
            grid[i] = source[i].clone();
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public double[][] getGridCopy() {
        double[][] copy = new double[rows][cols];

        for (int i = 0; i < rows; i++) {
            copy[i] = grid[i].clone();
        }

        return copy;
    }

    public double getElement(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
                throw new IndexOutOfBoundsException("Invalid matrix index");
            }
            return grid[r][c];
        }

        public boolean isSquare() {
            return rows == cols;
        }

        public double getTrace() {
            if (!isSquare()) {
                throw new IllegalStateException(
                        "Trace is defined only for square matrices"
                );
            }

            double sum = 0;

            for (int i = 0; i < rows; i++) {
                sum += grid[i][i];
            }

            return sum;
        }

        public double getFrobeniusNorm() {
            double sum = 0;

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    sum += grid[i][j] * grid[i][j];
                }
            }

            return Math.sqrt(sum);
        }

        public double getDeterminant() {
            if (!isSquare()) {
                throw new IllegalStateException(
                        "Matrix must be square"
                );
            }

            if (rows == 2) {
                return grid[0][0] * grid[1][1]
                        - grid[0][1] * grid[1][0];
            }

            if (rows == 3) {
                return grid[0][0] * grid[1][1] * grid[2][2]
                        + grid[0][1] * grid[1][2] * grid[2][0]
                        + grid[0][2] * grid[1][0] * grid[2][1]
                        - grid[0][2] * grid[1][1] * grid[2][0]
                        - grid[0][1] * grid[1][0] * grid[2][2]
                        - grid[0][0] * grid[1][2] * grid[2][1];
            }

            throw new UnsupportedOperationException(
                    "Determinant supports only 2x2 and 3x3 matrices"
            );
        }

        @Override
        public String toString() {
            StringBuilder result = new StringBuilder();

            result.append(String.format(
                    Locale.US,
                    "Матриця (%dx%d | Норма Фробеніуса: %.2f",
                    rows, cols, getFrobeniusNorm()
            ));

            if (isSquare()) {
                result.append(String.format(
                        Locale.US,
                        " | Слід: %.2f",
                        getTrace()
                ));

                if (rows == 2 || rows == 3) {
                    result.append(String.format(
                            Locale.US,
                            " | det: %.2f",
                            getDeterminant()
                    ));
                }
            }

            result.append("):\n");

            for (int i = 0; i < rows; i++) {
                result.append("  [");

                for (int j = 0; j < cols; j++) {
                    result.append(String.format(
                            Locale.US,
                            "%8.2f",
                            grid[i][j]
                    ));

                    if (j < cols - 1) {
                        result.append(" ");
                    }
                }

                result.append(" ]\n");
            }

            return result.toString();
        }
    }

    abstract class AbstractMatrixOperator {
        private final String operatorName;
        public AbstractMatrixOperator(String operatorName) {
            this.operatorName = operatorName;
        }

        public String getOperatorName() {
            return operatorName;
        }

        public abstract boolean isApplicable(EncapsulatedMatrix input);

        public abstract EncapsulatedMatrix apply(
                EncapsulatedMatrix input
        );

        public final EncapsulatedMatrix executeSafely(
                EncapsulatedMatrix input
        ) {
            if (input != null && isApplicable(input)) {
                return apply(input);
            }

            System.out.println(
                    "Попередження: оператор '" + operatorName
                            + "' неможливо застосувати!"
            );

            return input;

        }
}

   class ScaleMatrixOperator extends AbstractMatrixOperator {
    private final double scaleFactor;
       public ScaleMatrixOperator(double scaleFactor) {
           super("Scale(x" + scaleFactor + ")");
           this.scaleFactor = scaleFactor;
       }

       @Override
       public boolean isApplicable(EncapsulatedMatrix input) {
           return input != null;
       }

       @Override
       public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
           double[][] result = input.getGridCopy();

           for (int i = 0; i < input.getRows(); i++) {
               for (int j = 0; j < input.getCols(); j++) {
                   result[i][j] *= scaleFactor;
               }
           }

           return new EncapsulatedMatrix(result);
       }
   }

class TransposeMatrixOperator extends AbstractMatrixOperator {
    public TransposeMatrixOperator() {
        super("Transpose(A^T)");
    }

    @Override
    public boolean isApplicable(EncapsulatedMatrix input) {
        return input != null;
    }

    @Override
    public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
        double[][] result =
                new double[input.getCols()][input.getRows()];

        for (int i = 0; i < input.getRows(); i++) {
            for (int j = 0; j < input.getCols(); j++) {
                result[j][i] = input.getElement(i, j);
            }
        }

        return new EncapsulatedMatrix(result);
    }
}

class DiagonalShiftOperator extends AbstractMatrixOperator {
    private final double lambda;

    public DiagonalShiftOperator(double lambda) {
        super("DiagonalShift(+" + lambda + "*I)");
        this.lambda = lambda;
    }

    @Override
    public boolean isApplicable(EncapsulatedMatrix input) {
        return input != null && input.isSquare();
    }

    @Override
    public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
        double[][] result = input.getGridCopy();

        for (int i = 0; i < input.getRows(); i++) {
            result[i][i] += lambda;
        }

        return new EncapsulatedMatrix(result);
    }
}
    class MultiplyByMatrixOperator extends AbstractMatrixOperator {
        private final EncapsulatedMatrix rightMatrix;

        public MultiplyByMatrixOperator(
                EncapsulatedMatrix rightMatrix
        ) {
            super("MultiplyByMatrix(B)");

            if (rightMatrix == null) {
                throw new IllegalArgumentException(
                        "Right matrix cannot be null"
                );
            }

            this.rightMatrix = new EncapsulatedMatrix(
                    rightMatrix.getGridCopy()
            );
        }

        @Override
        public boolean isApplicable(EncapsulatedMatrix input) {
            return input != null
                    && input.getCols() == rightMatrix.getRows();
        }

        @Override
        public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
            double[][] result = new double[
                    input.getRows()
                    ][
                    rightMatrix.getCols()
                    ];

            for (int i = 0; i < input.getRows(); i++) {
                for (int j = 0; j < rightMatrix.getCols(); j++) {
                    for (int k = 0; k < input.getCols(); k++) {
                        result[i][j] += input.getElement(i, k)
                                * rightMatrix.getElement(k, j);
                    }
                }
            }

            return new EncapsulatedMatrix(result);
        }
    }

    class MatrixPipeline {
        private final String pipelineName;
        private final AbstractMatrixOperator[] stages;
        private int stageCount;

        public MatrixPipeline(String pipelineName) {
            this.pipelineName = pipelineName;
            this.stages = new AbstractMatrixOperator[10];
            this.stageCount = 0;
        }

        public void addStage(AbstractMatrixOperator op) {
            if (op == null) {
                System.out.println("Оператор не може бути null!");
                return;
            }

            if (stageCount >= stages.length) {
                System.out.println("Конвеєр переповнений!");
                return;
            }

            stages[stageCount++] = op;
        }

        public EncapsulatedMatrix runPipeline(
                EncapsulatedMatrix initial
        ) {
            if (initial == null) {
                throw new IllegalArgumentException(
                        "Initial matrix cannot be null"
                );
            }

            EncapsulatedMatrix current = initial;

            System.out.
                    println("\nКонвеєр: " + pipelineName);

            for (int i = 0; i < stageCount; i++) {
                AbstractMatrixOperator operator = stages[i];

                EncapsulatedMatrix next =
                        operator.executeSafely(current);

                if (next != current) {
                    current = next;

                    System.out.println(
                            "\n---> Етап " + (i + 1)
                                    + ": Оператор '"
                                    + operator.getOperatorName()
                                    + "' виконано успішно:"
                    );

                    System.out.println(current);
                }
            }

            return current;
        }
    }

    public class Task4MatrixOperatorPipeline {
        public static void main(String[] args) {

            System.out.println(
                    "================ КОНВЕЄР МАТРИЧНИХ ОПЕРАТОРІВ ================"
            );

            double[][] source = {
                    {1, 2},
                    {3, 4}
            };

            EncapsulatedMatrix initial =
                    new EncapsulatedMatrix(source);

            source[0][0] = 999;

            System.out.println(
                    "\nПеревірка захисного копіювання:"
            );

            System.out.println(
                    "Перший елемент матриці після зміни зовнішнього масиву: "
                            + initial.getElement(0, 0)
            );

            System.out.println(
                    "\n[ВХІДНА МАТРИЦЯ X0]:"
            );

            System.out.println(initial);

            EncapsulatedMatrix identity =
                    new EncapsulatedMatrix(new double[][]{
                            {1, 0},
                            {0, 1}
                    });

            MatrixPipeline pipeline =
                    new MatrixPipeline("Матричний конвеєр");

            pipeline.addStage(new ScaleMatrixOperator(2.0));

            pipeline.addStage(new TransposeMatrixOperator());

            pipeline.addStage(new DiagonalShiftOperator(3.0));

            pipeline.addStage(
                    new MultiplyByMatrixOperator(identity)
            );

            EncapsulatedMatrix result =
                    pipeline.runPipeline(initial);

            System.out.println(
                    "\n[ФІНАЛЬНИЙ РЕЗУЛЬТАТ]:"
            );

            System.out.println(result);

            System.out.println(
                    "=============================================================="
            );
        }
    }
