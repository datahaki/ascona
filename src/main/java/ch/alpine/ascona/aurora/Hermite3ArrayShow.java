// code by jph
package ch.alpine.ascona.aurora;

import java.io.IOException;
import java.nio.file.Path;

import ch.alpine.extern.HomeDirectory;
import ch.alpine.sophis.ref.d1h.Hermite3Subdivisions;
import ch.alpine.sophis.ref.d1h.HermiteHiConfig;
import ch.alpine.tensor.Parallelize;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.nrm.Vector1Norm;
import ch.alpine.tensor.sca.Chop;
import ch.alpine.tensor.sca.exp.Log;

class Hermite3ArrayShow extends HermiteArrayShow {
  public Hermite3ArrayShow(String name, int levels, int limit) {
    super(name, levels, limit);
  }

  private Scalar h3(Scalar theta, Scalar omega) {
    Tensor vector = process(Hermite3Subdivisions.of(HS_EXPONENTIAL, Chop._08, new HermiteHiConfig(theta, omega)));
    return Vector1Norm.of(vector);
  }

  @Override // from HermiteArray
  Tensor compute(int rows, int cols) {
    Tensor theta = Subdivide.of(Rational.of(-1, 8), Rational.of(1, 8), rows - 1);
    Tensor omega = Subdivide.of(Rational.of(-1, 8), Rational.of(1, 8), cols - 1);
    return Parallelize.matrix((i, j) -> h3(theta.Get(i), omega.Get(j)), rows, cols);
  }

  static void main() throws IOException {
    int levels = 4;
    HermiteArrayShow hermiteArray = //
        new Hermite3ArrayShow("50Hz/20190701T163225_01.csv", levels, 1000);
    Path folder = HomeDirectory.Pictures.mk_dirs( //
        hermiteArray.getClass().getSimpleName(), String.format("cx_%1d", levels));
    Tensor matrix = hermiteArray.getMatrix();
    export(folder.resolve("id"), matrix);
    export(folder.resolve("ln"), matrix.maps(RealScalar.ONE::add).maps(Log.FUNCTION));
  }
}
