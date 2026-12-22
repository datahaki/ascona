// code by jph
package ch.alpine.ascona.aurora;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Function;

import ch.alpine.ascona.dat.GokartPosVel;
import ch.alpine.ascony.dat.Se2PosVelHz;
import ch.alpine.ascony.dis.Se2Display;
import ch.alpine.bridge.math.SI;
import ch.alpine.extern.Integers;
import ch.alpine.sophis.crv.d2.Curvature2D;
import ch.alpine.sophis.math.Do;
import ch.alpine.sophis.ref.d1h.HermiteSubdivision;
import ch.alpine.sophis.ref.d1h.TensorIteration;
import ch.alpine.sophus.hs.HomogeneousSpace;
import ch.alpine.sophus.lie.se2.Se2CoveringGroup;
import ch.alpine.sophus.lie.so2.So2Lift;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.col.ColorDataGradients;
import ch.alpine.tensor.img.Raster;
import ch.alpine.tensor.io.Export;

abstract class HermiteArrayShow {
  static final HomogeneousSpace HS_EXPONENTIAL = Se2CoveringGroup.INSTANCE;
  // private static final BiinvariantMean BIINVARIANT_MEAN = Se2CoveringBiinvariantMean.INSTANCE;
  static final Function<Scalar, ? extends Tensor> FUNCTION = ColorDataGradients.JET;
  private static final int ROWS = 135;
  private static final int COLS = 240;
  // ---
  private final int levels;
  private final Tensor control;
  private final Scalar delta;
  private Tensor matrix = null;

  /** @param name "20190701T163225_01"
   * @param period 1/2[s]
   * @param levels 4 */
  // TODO several concepts arg: period, levels, limit ! reduce !
  protected HermiteArrayShow(String name, int levels, int limit) {
    this.levels = Integers.requirePositive(levels);
    int stride = 1 << levels;
    Scalar period = SI.SECONDS.equipWithUnit(Rational.of(stride, 50));
    Se2PosVelHz posVelHz = GokartPosVel.INSTANCE.get(name, stride, limit);
    control = posVelHz.se2PosVel().getHermiteControlPoints(Se2Display.INSTANCE);
    control.set(new So2Lift(), Tensor.ALL, 0, 2);
    delta = SI.SECONDS.unitConvert(period);
  }

  final Tensor process(HermiteSubdivision hermiteSubdivision) {
    TensorIteration tensorIteration = hermiteSubdivision.string(delta, control);
    Tensor refined = Do.of(tensorIteration::iterate, levels);
    Tensor vector = Curvature2D.INSTANCE.string(TensorMap.of(point -> point.get(0).extract(0, 2), refined));
    // Tensor vector = Differences.of(Tensor.of(refined.stream().map(point -> point.get(1, 1))));
    // return Log.FUNCTION.apply(Norm._1.ofVector(vector).add(RealScalar.ONE));
    // Tensor vector = Flatten.of(Differences.of(Tensor.of(refined.stream().map(point -> point.get(1)))));
    // return Norm._1.ofVector(Differences.of(vector));
    return vector;
  }

  final Tensor getMatrix() {
    if (Objects.isNull(matrix))
      matrix = compute(ROWS, COLS);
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
