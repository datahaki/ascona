// code by jph
package ch.alpine.ascona.aurora;

import java.io.IOException;
import java.nio.file.Path;

import ch.alpine.extern.HomeDirectory;
import ch.alpine.sophis.ref.d1h.Hermite1Subdivisions;
import ch.alpine.sophis.ref.d1h.HermiteLoConfig;
import ch.alpine.tensor.Parallelize;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.api.ScalarBinaryOperator;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.N;
import ch.alpine.tensor.sca.exp.Log;

class Hermite1ArrayShow extends HermiteArrayShow implements ScalarBinaryOperator {
  public static final CoordinateBoundingBox CBB = CoordinateBoundingBox.of( //
      Clips.interval(Rational.of(-2, 1), Rational.of(+5, 2)), //
      Clips.interval(Rational.of(-3, 4), Rational.of(-1, 6)));

  public Hermite1ArrayShow(String name, Scalar period, int levels) {
    super(name, period, levels);
  }

  @Override
  public Scalar apply(Scalar mu, Scalar lambda) {
    return process(Hermite1Subdivisions.of(HS_EXPONENTIAL, new HermiteLoConfig(lambda, mu)));
  }

  @Override // from HermiteArray
  Tensor compute(int rows, int cols) {
    Tensor lambda = Subdivide.of(Rational.of(-3, 4), Rational.of(-1, 6), rows - 1).maps(N.DOUBLE);
    Tensor mu = Subdivide.of(Rational.of(-2, 1), Rational.of(+5, 2), cols - 1).maps(N.DOUBLE);
    return Parallelize.matrix((i, j) -> apply(mu.Get(j), lambda.Get(i)), rows, cols);
    // return Parallelize.matrix((i, j) -> lambda.Get(i), rows, cols);
  }

  static void main() throws IOException {
    String name = "50Hz/20190701T163225_01.csv";
    int levels = 4;
    HermiteArrayShow hermiteArray = //
        new Hermite1ArrayShow(name, Quantity.of(1, "s"), levels);
    Path folder = HomeDirectory.Pictures.mk_dirs( //
        hermiteArray.getClass().getSimpleName(), String.format("xtb3_%1d", levels));
    Tensor matrix = hermiteArray.getMatrix();
    HermiteArrayShow.export(folder.resolve("id"), matrix);
    HermiteArrayShow.export(folder.resolve("ln"), matrix.maps(RealScalar.ONE::add).maps(Log.FUNCTION));
  }
}
