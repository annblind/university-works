package semester1.practice10.homework;

import java.util.Locale;

// Незмінний клас матриці з глибоким захисним копіюванням.
final class ImmutableMatrix2D {
    private final int rows;
    private final int cols;
    private final double[][] data;

    public ImmutableMatrix2D(double[][] source) {
        if (source == null || source.length == 0 || source[0] == null
                || source[0].length == 0) {
            throw new IllegalArgumentException("Матриця не може бути порожньою.");
        }

        this.rows = source.length;
        this.cols = source[0].length;
        this.data = new double[rows][cols];

        for (int i = 0; i < rows; i++) {
            if (source[i] == null || source[i].length != cols) {
                throw new IllegalArgumentException("Матриця повинна бути прямокутною.");
            }
            System.arraycopy(source[i], 0, this.data[i], 0, cols);
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public double get(int r, int c) {
        return data[r][c];
    }

    public double[][] getDataCopy() {
        double[][] copy = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            System.arraycopy(data[i], 0, copy[i], 0, cols);
        }
        return copy;
    }

    public double getTrace() {
        double trace = 0.0;
        for (int i = 0; i < Math.min(rows, cols); i++) {
            trace += data[i][i];
        }
        return trace;
    }

    public double getFrobeniusNorm() {
        double sum = 0.0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                sum += data[i][j] * data[i][j];
            }
        }
        return Math.sqrt(sum);
    }

    public double getDeterminant() {
        if (rows != cols) {
            throw new IllegalStateException("Визначник існує лише для квадратної матриці.");
        }

        if (rows == 2) {
            return data[0][0] * data[1][1] - data[0][1] * data[1][0];
        }

        if (rows == 3) {
            return data[0][0] * data[1][1] * data[2][2]
                    + data[0][1] * data[1][2] * data[2][0]
                    + data[0][2] * data[1][0] * data[2][1]
                    - data[0][2] * data[1][1] * data[2][0]
                    - data[0][1] * data[1][0] * data[2][2]
                    - data[0][0] * data[1][2] * data[2][1];
        }

        throw new IllegalStateException("Підтримуються матриці 2x2 та 3x3.");
    }

    public double maxAbsDifference(ImmutableMatrix2D other) {
        if (other == null || rows != other.rows || cols != other.cols) {
            throw new IllegalArgumentException("Розміри матриць повинні збігатися.");
        }

        double maxDifference = 0.0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                maxDifference = Math.max(
                        maxDifference, Math.abs(data[i][j] - other.data[i][j]));
            }
        }
        return maxDifference;
    }

    public void print() {
        for (int i = 0; i < rows; i++) {
            System.out.print("  [");
            for (int j = 0; j < cols; j++) {
                System.out.printf(Locale.US, "%10.4f", data[i][j]);
                if (j < cols - 1) {
                    System.out.print(" ");
                }
            }
            System.out.println(" ]");
        }
    }
}

// Контракт оборотного оператора.
interface InvertibleOperator {
    ImmutableMatrix2D applyInverse(ImmutableMatrix2D transformed);
}

// Ортогональний оператор обов'язково є оборотним.
interface OrthogonalOperator extends InvertibleOperator {
    default boolean verifyNormInvariance(
            ImmutableMatrix2D before, ImmutableMatrix2D after) {
        return Math.abs(before.getFrobeniusNorm()
                - after.getFrobeniusNorm()) < 1e-6;
    }
}

// Спільний абстрактний клас операторів.
abstract class AbstractMatrixOperator {
    private final String operatorName;

    protected AbstractMatrixOperator(String operatorName) {
        this.operatorName = operatorName;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public abstract boolean canApply(ImmutableMatrix2D m);

    protected abstract ImmutableMatrix2D transform(ImmutableMatrix2D m);

    public final ImmutableMatrix2D execute(ImmutableMatrix2D m) {
        if (m == null || !canApply(m)) {
            throw new IllegalArgumentException(
                    "Оператор " + operatorName + " не може обробити цю матрицю.");
        }

        ImmutableMatrix2D result = transform(m);

        if (this instanceof OrthogonalOperator ort) {
            boolean preserved = ort.verifyNormInvariance(m, result);
            if (!preserved) {
                throw new IllegalStateException(
                        "Ортогональний оператор порушив збереження норми!");
            }
            System.out.printf(Locale.US,
                    " [Orthogonal: Норма %.4f збережена ✅]",
                    result.getFrobeniusNorm());
        }

        return result;
    }
}

// Множення матриці на ненульовий скаляр.
class NonZeroScaleOperator extends AbstractMatrixOperator
        implements InvertibleOperator {
    private final double factor;

    public NonZeroScaleOperator(double factor) {
        super("Scale(x" + factor + ")");
        if (factor == 0.0 || !Double.isFinite(factor)) {
            throw new IllegalArgumentException("Множник повинен бути скінченним і не дорівнювати нулю.");
        }
        this.factor = factor;
    }

    @Override
    public boolean canApply(ImmutableMatrix2D m) {
        return m != null;
    }

    @Override
    protected ImmutableMatrix2D transform(ImmutableMatrix2D m) {
        double[][] result = m.getDataCopy();
        for (int i = 0; i < result.length; i++) {
            for (int j = 0; j < result[i].length; j++) {
                result[i][j] *= factor;
            }
        }
        return new ImmutableMatrix2D(result);
    }

    @Override
    public ImmutableMatrix2D applyInverse(ImmutableMatrix2D transformed) {
        double[][] result = transformed.getDataCopy();
        for (int i = 0; i < result.length; i++) {
            for (int j = 0; j < result[i].length; j++) {
                result[i][j] /= factor;
            }
        }
        return new ImmutableMatrix2D(result);
    }
}

// Транспонування матриці.
class TransposeOperator extends AbstractMatrixOperator
        implements OrthogonalOperator {

    public TransposeOperator() {
        super("Transpose(A^T)");
    }

    @Override
    public boolean canApply(ImmutableMatrix2D m) {
        return m != null;
    }

    @Override
    protected ImmutableMatrix2D transform(ImmutableMatrix2D m) {
        double[][] result = new double[m.getCols()][m.getRows()];
        for (int i = 0; i < m.getRows(); i++) {
            for (int j = 0; j < m.getCols(); j++) {
                result[j][i] = m.get(i, j);
            }
        }
        return new ImmutableMatrix2D(result);
    }

    @Override
    public ImmutableMatrix2D applyInverse(ImmutableMatrix2D transformed) {
        return transform(transformed);
    }
}

// Поворот перших двох рядків матриці оператором Ґівенса.
class GivensRotationOperator extends AbstractMatrixOperator
        implements OrthogonalOperator {
    private final double angleRadians;

    public GivensRotationOperator(double angleDegrees) {
        super(String.format(Locale.US, "GivensRotation(%.1f°)", angleDegrees));
        this.angleRadians = Math.toRadians(angleDegrees);
    }

    private GivensRotationOperator(double angleRadians, String name) {
        super(name);
        this.angleRadians = angleRadians;
    }

    @Override
    public boolean canApply(ImmutableMatrix2D m) {
        return m != null && m.getRows() >= 2;
    }

    @Override
    protected ImmutableMatrix2D transform(ImmutableMatrix2D m) {
        double[][] result = m.getDataCopy();
        double cos = Math.cos(angleRadians);
        double sin = Math.sin(angleRadians);

        for (int j = 0; j < m.getCols(); j++) {
            double first = m.get(0, j);
            double second = m.get(1, j);

            result[0][j] = cos * first - sin * second;
            result[1][j] = sin * first + cos * second;
        }
        return new ImmutableMatrix2D(result);
    }

    @Override
    public ImmutableMatrix2D applyInverse(ImmutableMatrix2D transformed) {
        GivensRotationOperator inverse =
                new GivensRotationOperator(-angleRadians, "GivensRotation inverse");
        return inverse.transform(transformed);
    }
}

// Незворотна проєкція на верхню трикутну матрицю.
class UpperTriangularProjection extends AbstractMatrixOperator {

    public UpperTriangularProjection() {
        super("UpperTriangularProjection");
    }

    @Override
    public boolean canApply(ImmutableMatrix2D m) {
        return m != null;
    }

    @Override
    protected ImmutableMatrix2D transform(ImmutableMatrix2D m) {
        double[][] result = m.getDataCopy();
        for (int i = 0; i < result.length; i++) {
            for (int j = 0; j < Math.min(i, result[i].length); j++) {
                result[i][j] = 0.0;
            }
        }
        return new ImmutableMatrix2D(result);
    }
}

// Головний клас запуску завдання №4.
public class Task4PolymorphicMatrixSpectralEngine {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        System.out.println("=============== СПЕКТРАЛЬНИЙ КОНВЕЄР МАТРИЧНИХ ОПЕРАТОРІВ ===============");

        ImmutableMatrix2D original = new ImmutableMatrix2D(new double[][]{
                {3.0, 4.0},
                {0.0, 5.0}
        });

        System.out.printf(Locale.US,
                "[ПОЧАТКОВА МАТРИЦЯ X0 (2x2 | Норма: %.4f | Слід: %.2f | det: %.2f)]:%n",
                original.getFrobeniusNorm(), original.getTrace(),
                original.getDeterminant());
        original.print();

        AbstractMatrixOperator[] pipeline = {
                new NonZeroScaleOperator(2.0),
                new TransposeOperator(),
                new GivensRotationOperator(60.0)
        };

        ImmutableMatrix2D current = original;

        System.out.println();
        System.out.println("--- ПРЯМИЙ ХІД КОНВЕЄРА (Forward Pass через final execute()) ---");

        for (int i = 0; i < pipeline.length; i++) {
            AbstractMatrixOperator operator = pipeline[i];
            current = operator.execute(current);

            System.out.printf(Locale.US,
                    "%n%d. Оператор '%s' -> Норма: %.4f | det: %.2f%n",
                    i + 1, operator.getOperatorName(),
                    current.getFrobeniusNorm(), current.getDeterminant());
        }

        ImmutableMatrix2D encrypted = current;

        System.out.println("[ЗАШИФРОВАНА МАТРИЦЯ Y ПІСЛЯ 3 ЕТАПІВ]:");
        encrypted.print();

        System.out.println();
        System.out.println("--- ЗВОРОТНИЙ ХІД ВІДНОВЛЕННЯ (Inverse Pass через instanceof InvertibleOperator) ---");

        current = encrypted;

        for (int i = pipeline.length - 1; i >= 0; i--) {
            AbstractMatrixOperator operator = pipeline[i];

            if (operator instanceof InvertibleOperator inverse) {
                current = inverse.applyInverse(current);

                String inverseName;
                if (operator instanceof GivensRotationOperator) {
                    inverseName = "GivensRotation(-60.0°)";
                } else if (operator instanceof TransposeOperator) {
                    inverseName = "Transpose((A^T)^T)";
                } else if (operator instanceof NonZeroScaleOperator) {
                    inverseName = "Scale(x0.5)";
                } else {
                    inverseName = operator.getOperatorName() + " inverse";
                }

                System.out.println("<- Декодування '" + inverseName + "' виконано...");
            } else {
                System.out.println("<- Оператор '" + operator.getOperatorName()
                        + "' не має оберненого перетворення.");
            }
        }

        ImmutableMatrix2D restored = current;

        System.out.println();
        System.out.println("[ВІДНОВЛЕНА МАТРИЦЯ X_restored]:");
        restored.print();

        double error = original.maxAbsDifference(restored);
        System.out.printf(Locale.US,
                "Максимальна похибка відновлення |X0 - X_restored|: %.2e%n",
                error);

        if (error < 1e-14) {
            System.out.println("БЕЗВТРАТНА ОБОРОТНІСТЬ ДОТРИМАНА!");
        } else {
            System.out.println("УВАГА: похибка перевищує очікувану точність.");
        }

        System.out.println("============================================================================");
    }
}