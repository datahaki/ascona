// code by jph
package ch.alpine.ascona.aurora;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;

import ch.alpine.ascona.dat.GokartPosVel;
import ch.alpine.ascony.dat.Se2PosVelHz;
import ch.alpine.ascony.dis.Se2Display;
import ch.alpine.ascony.msh.Thinning;
import ch.alpine.bridge.math.SI;
import ch.alpine.sophis.math.Do;
import ch.alpine.sophis.ref.d1h.HermiteSubdivision;
import ch.alpine.sophis.ref.d1h.TensorIteration;
import ch.alpine.sophus.hs.HomogeneousSpace;
import ch.alpine.sophus.lie.se2.Se2CoveringGroup;
import ch.alpine.sophus.lie.so2.So2Lift;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.col.ColorDataGradients;
import ch.alpine.tensor.img.Raster;
import ch.alpine.tensor.io.Export;
import ch.alpine.tensor.nrm.Vector2Norm;

abstract class ProxyHermiteShow {
  static final HomogeneousSpace HS_EXPONENTIAL = Se2CoveringGroup.INSTANCE;
  // private static final BiinvariantMean BIINVARIANT_MEAN = Se2CoveringBiinvariantMean.INSTANCE;
  static final Function<Scalar, ? extends Tensor> FUNCTION = ColorDataGradients.JET;
  private static final int ROWS = 135 * 1;
  private static final int COLS = 240 * 1;
  // ---
  private final int levels;
  private final Tensor data;
  private final Tensor control;
  private final Scalar delta;
  private final Tensor matrix;
  boolean errorHint = true;

  /** @param name "50Hz/20190701T163225_01.csv"
   * @param levels 2 */
  protected ProxyHermiteShow(String name, int levels) {
    this.levels = levels;
    IO.println(levels);
    Scalar rate = SI.PER_SECOND.equipWithUnit(50);
    int delta2 = 1;
    for (int level = 0; level < levels; ++level) {
      delta2 *= 2;
      rate = rate.multiply(Rational.HALF);
    }
    delta = SI.SECONDS.unitConvert(rate.reciprocal());
    System.out.println("delta=" + delta);
    int samples = 10;
    Se2PosVelHz posVelHz = GokartPosVel.INSTANCE.get(name, delta2 * samples + 1);
    data = posVelHz.se2PosVel().getHermiteControlPoints(Se2Display.INSTANCE); // limit , delta2 * 20 + 1
    data.set(new So2Lift(), Tensor.ALL, 0, 2);
    System.out.println("data=" + Dimensions.of(data));
    control = Thinning.of(data, delta2);
    System.out.println("ctrl=" + Dimensions.of(control));
    matrix = compute(ROWS, COLS);
  }

  final Scalar process(HermiteSubdivision hermiteSubdivision) {
    System.out.println("ctrl=" + Dimensions.of(control));
    TensorIteration tensorIteration = hermiteSubdivision.string(delta, control);
    Tensor refined = Do.of(control, tensorIteration::iterate, levels);
    // ASCONA ALG not a distance
    if (refined.length() != data.length() && errorHint) {
      System.err.println("nonono refined=" + refined.length());
      errorHint = false;
    }
    Scalar total = RealScalar.ZERO;
    for (int index = 0; index < refined.length(); ++index) {
      Tensor p = refined.get(index, 0);
      Tensor q = data.get(index, 0);
      total = total.add(Vector2Norm.between(p.extract(0, 2), q.extract(0, 2)));
    }
    return total;
  }

  final Tensor getMatrix() {
    return matrix;
  }

  abstract Tensor compute(int rows, int cols);

  public static void export(Path directory, Tensor matrix) throws IOException {
    Files.createDirectories(directory);
    for (ColorDataGradients colorDataGradients : ColorDataGradients.values()) {
      Path path = directory.resolve(String.format("%s.png", colorDataGradients));
      Export.of(path, Raster.of(matrix, colorDataGradients));
    }
  }
}
